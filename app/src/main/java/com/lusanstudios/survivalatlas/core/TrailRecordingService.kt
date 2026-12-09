package com.lusanstudios.survivalatlas.core

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import com.lusanstudios.survivalatlas.MainActivity
import com.lusanstudios.survivalatlas.data.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

internal data class TrailRecordingState(val active: Boolean = false, val message: String = "", val economy: Boolean = false)

internal object TrailRecorder {
    const val channelId = "trail_recording"
    const val economyExtra = "trail_economy"
    const val stopAction = "com.lusanstudios.survivalatlas.STOP_TRAIL"
    private val mutable = MutableStateFlow(TrailRecordingState())
    val state = mutable.asStateFlow()
    fun publish(active: Boolean, message: String, economy: Boolean = mutable.value.economy) {
        mutable.value = TrailRecordingState(active,message,economy)
    }
    fun notificationsAllowed(context: Context): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return false
        return manager.areNotificationsEnabled() &&
            manager.getNotificationChannel(channelId)?.importance != NotificationManager.IMPORTANCE_NONE &&
            (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)
    }
    fun start(context: Context, economy: Boolean = false) {
        if(state.value.active) return
        if(!notificationsAllowed(context)) {
            publish(false,"Activa las notificaciones para poder controlar el registro.");return
        }
        publish(true,"Iniciando registro…",economy)
        try {
            context.startForegroundService(Intent(context,TrailRecordingService::class.java)
                .putExtra(economyExtra,economy))
        } catch (_: RuntimeException) {
            publish(false,"No se pudo iniciar el registro. Abre la pantalla e inténtalo de nuevo.")
        }
    }
    fun stop(context: Context) {
        if(!context.stopService(Intent(context,TrailRecordingService::class.java)))
            publish(false,"Registro detenido. Se conservan los puntos.")
    }
}

class TrailRecordingService : Service() {
    private val scope = CoroutineScope(SupervisorJob()+Dispatchers.Main.immediate)
    private var worker: Job? = null
    private var finalMessage = "Registro detenido. Se conservan los puntos."
    private val notifications by lazy { checkNotNull(getSystemService(NotificationManager::class.java)) }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if(intent?.action==TrailRecorder.stopAction){worker?.cancel();stopSelf();return START_NOT_STICKY}
        if(worker != null) return START_NOT_STICKY
        if(intent==null){stopSelf();return START_NOT_STICKY}
        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED ||
            !TrailRecorder.notificationsAllowed(this)){
            finalMessage="Registro no iniciado: permiso preciso o notificación no disponible."
            stopSelf();return START_NOT_STICKY
        }
        try {
            notifications.createNotificationChannel(NotificationChannel(TrailRecorder.channelId,"Registro de recorrido",NotificationManager.IMPORTANCE_LOW))
            val initial=notification("Iniciando registro…")
            if(Build.VERSION.SDK_INT>=29) startForeground(702,initial,ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
            else startForeground(702,initial)
        } catch (_: RuntimeException) {
            finalMessage="Android no permitió iniciar el registro GPS."
            stopSelf();return START_NOT_STICKY
        }
        val economy = intent.getBooleanExtra(TrailRecorder.economyExtra,false)
        val interval = automaticTrailIntervalMillis(economy)
        TrailRecorder.publish(true,"Iniciando registro…",economy)
        worker=scope.launch {
            val token=UUID.randomUUID().toString()
            try {
                TrailStore.begin(applicationContext,token)
                val source=Coordinates(applicationContext)
                while(isActive) {
                    if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED ||
                        !TrailRecorder.notificationsAllowed(applicationContext)){
                        finalMessage="Registro detenido: permiso o notificación no disponible.";break
                    }
                    if(!TrailStore.isCurrent(applicationContext,token)) {
                        finalMessage="Registro detenido: sesión finalizada.";break
                    }
                    val current=TrailStore.snapshot(applicationContext)
                    if(current.size>=maxTrailPoints){finalMessage="Límite de puntos alcanzado.";break}
                    val gps=getSystemService(LocationManager::class.java)
                    if(gps?.isProviderEnabled(LocationManager.GPS_PROVIDER)!=true){
                        finalMessage="Registro detenido: GPS desactivado o no disponible.";break
                    }
                    update("Buscando GPS · ${current.size}/$maxTrailPoints puntos")
                    val result=source.read(true)
                    if(result is Position.Disabled || result is Position.Missing || result is Position.Denied || result is Position.Error){
                        finalMessage="Registro detenido: GPS no disponible.";break
                    }
                    ensureActive()
                    if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)!=PackageManager.PERMISSION_GRANTED ||
                        !TrailRecorder.notificationsAllowed(applicationContext)) {
                        finalMessage="Registro detenido: permiso o notificación no disponible.";break
                    }
                    val loc=(result as? Position.Fixed)?.location
                    val point=loc?.takeIf{it.provider==LocationManager.GPS_PROVIDER && it.hasAccuracy() &&
                        trailSampleFresh(SystemClock.elapsedRealtimeNanos()-it.elapsedRealtimeNanos)}
                        ?.let{TrailPoint(it.latitude,it.longitude,it.accuracy.toDouble(),it.time)}
                        ?.takeIf(::validTrailPoint)
                    if(point!=null){
                        when(TrailStore.appendRecording(applicationContext,token,point)){
                            TrailWriteResult.SAVED -> update("Punto guardado · ${TrailStore.snapshot(applicationContext).size}/$maxTrailPoints")
                            TrailWriteResult.SKIPPED -> update("Posición omitida · separación o límite")
                            TrailWriteResult.ENDED -> {finalMessage="Registro detenido: recorrido borrado o sesión finalizada.";break}
                        }
                    } else update("Sin posición GPS reciente y precisa")
                    delay(interval)
                }
            } catch (cancelled: CancellationException){throw cancelled}
            catch (_: Exception){finalMessage="Registro detenido: error al consultar o guardar datos."}
            finally {
                // Commit the session close even when the worker is cancelled.
                // A hard process kill leaves the token as an interruption marker.
                withContext(NonCancellable) {
                    try {
                        TrailStore.end(applicationContext,token)
                    } catch (_: Exception) {
                        finalMessage="Registro detenido. No se pudo confirmar el cierre de la sesión."
                    } finally {
                        stopSelf()
                    }
                }
            }
        }
        return START_NOT_STICKY
    }
    @SuppressLint("MissingPermission") // Checked before starting and on each sampling iteration.
    private fun update(message:String){
        TrailRecorder.publish(true,message)
        notifications.notify(702,notification(message))
    }
    private fun notification(message:String):Notification {
        val open=PendingIntent.getActivity(this,701,Intent(this,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val stop=PendingIntent.getService(this,702,Intent(this,TrailRecordingService::class.java).setAction(TrailRecorder.stopAction),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this,TrailRecorder.channelId)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("Survival Atlas · Registro GPS")
            .setContentText(message).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PRIVATE)
            .addAction(Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,android.R.drawable.ic_menu_close_clear_cancel),"Detener",stop).build())
            .build()
    }
    override fun onDestroy(){
        scope.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        TrailRecorder.publish(false,finalMessage)
        super.onDestroy()
    }
}
