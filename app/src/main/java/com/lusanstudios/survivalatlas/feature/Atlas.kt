package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lusanstudios.survivalatlas.R
import com.lusanstudios.survivalatlas.core.AtlasTheme
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.data.Category
import com.lusanstudios.survivalatlas.data.Entry
import com.lusanstudios.survivalatlas.data.Settings
import com.lusanstudios.survivalatlas.data.categories

private data class Tab(val route: String, val label: String, val icon: String)
private val tabs = listOf(
    Tab("home", "Inicio", "home"), Tab("browse", "Explorar", "browse"),
    Tab("tools", "Herramientas", "tools"), Tab("saved", "Guardados", "saved"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Atlas(model: AtlasViewModel) {
    val entries by model.entries.collectAsStateWithLifecycle()
    val favorites by model.favorites.collectAsStateWithLifecycle()
    val visits by model.visits.collectAsStateWithLifecycle()
    val settings by model.settings.collectAsStateWithLifecycle()
    val loading by model.loading.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val route = current?.destination?.route
    val openEntry: (String) -> Unit = { nav.navigate("entry/$it") { launchSingleTop = true } }
    val emergency = { nav.navigate("emergency") }
    val topLevel = tabs.any { it.route == route }
    AtlasTheme(settings) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Survival Atlas") },
                    navigationIcon = {
                        if (!topLevel) TextButton(onClick = { nav.popBackStack() }) { Text("Atrás") }
                    },
                    actions = {
                        if (route != "settings") TextButton(onClick = { nav.navigate("settings") }) { Text("Ajustes") }
                    },
                )
            },
            bottomBar = {
                if (topLevel) NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route, icon = { FieldIcon(tab.icon) },
                            label = { Text(tab.label) },
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (loading) Text("Cargando biblioteca…", Modifier.padding(16.dp))
                error?.let {
                    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(it, Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { model.error.value = null; model.reload() }) { Text("Reintentar") }
                    }
                }
                NavHost(nav, startDestination = "home", modifier = Modifier.weight(1f).imePadding()) {
                    composable("home") {
                        Page {
                            Image(painterResource(R.drawable.landscape), "Ilustración de una cordillera",
                                Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Crop)
                            Heading("Guía de campo")
                            Button(onClick = { nav.navigate("search") }, modifier = Modifier.fillMaxWidth()) { Text("Buscar fichas") }
                            OutlinedButton(onClick = emergency, modifier = Modifier.fillMaxWidth()) { Text("Emergencias") }
                            (if (settings.history) visits else emptyList()).firstNotNullOfOrNull { id -> entries.find { it.id == id } }?.let {
                                Heading("Continuar leyendo")
                                EntryCard(it, openEntry)
                            }
                            Heading("Categorías")
                            CategoryGrid(categories.take(4), entries, false) { nav.navigate("category/$it") }
                            TextButton(onClick = { nav.navigate("browse") }) { Text("Ver las 16 categorías") }
                        }
                    }
                    composable("browse") {
                        var listMode by rememberSaveable { mutableStateOf(false) }
                        var difficulty by rememberSaveable { mutableStateOf("") }
                        var environment by rememberSaveable { mutableStateOf("") }
                        var type by rememberSaveable { mutableStateOf("") }
                        val shown = entries.filter { it.passes(difficulty, environment, type) }
                        Page {
                            Heading("Explorar")
                            Button(onClick = { nav.navigate("search") }) { Text("Buscar fichas") }
                            Filters(entries, difficulty, { difficulty = it }, environment, { environment = it }, type, { type = it })
                            OutlinedButton(onClick = { listMode = !listMode }) {
                                Text(if (listMode) "Mostrar cuadrícula" else "Mostrar lista")
                            }
                            CategoryGrid(categories, shown, listMode) { nav.navigate("category/$it") }
                        }
                    }
                    composable("category/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { back ->
                        val category = categories.first { it.id == back.arguments?.getString("id") }
                        CatalogList(category.title, entries.filter { it.category == category.id }, category.description, false, openEntry)
                    }
                    composable("search") {
                        CatalogList("Buscar", entries, null, true, openEntry, settings.searches, model::rememberSearch)
                    }
                    composable("entry/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { back ->
                        val id = back.arguments?.getString("id")
                        val entry = entries.find { it.id == id }
                        if (entry == null) {
                            if (!loading) Page { Text("La ficha no está disponible en esta biblioteca.") }
                        } else {
                            LaunchedEffect(entry.id) { model.visit(entry.id) }
                            EntryPage(entry, entries, entry.id in favorites, { model.favorite(entry.id) }, openEntry)
                        }
                    }
                    composable("saved") {
                        Page {
                            Heading("Guardados")
                            val saved = entries.filter { it.id in favorites }
                            if (saved.isEmpty()) Text("Guarda una ficha para encontrarla aquí.")
                            saved.forEach { entry ->
                                EntryCard(entry, openEntry)
                                TextButton(onClick = { model.favorite(entry.id) }) { Text("Quitar «${entry.title}»") }
                            }
                            if (settings.history) {
                                Heading("Lecturas recientes")
                                if (visits.isEmpty()) Text("Tus últimas lecturas aparecerán aquí.")
                                visits.mapNotNull { id -> entries.find { it.id == id } }.forEach { EntryCard(it, openEntry) }
                                if (visits.isNotEmpty()) TextButton(onClick = model::clearHistory) { Text("Borrar historial") }
                            }
                        }
                    }
                    composable("tools") { ToolsPage(settings, model::check, emergency) }
                    composable("emergency") { EmergencyPage() }
                    composable("settings") { SettingsPage(settings, model) }
                }
            }
        }
    }
}

@Composable
internal fun Page(content: @Composable () -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 12.dp)) { content() }
        }
    }
}

@Composable
internal fun Heading(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
}

@Composable
private fun CategoryGrid(categories: List<Category>, entries: List<Entry>, listMode: Boolean, open: (String) -> Unit) {
    categories.chunked(if (listMode) 1 else 2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { category ->
                val count = entries.count { it.category == category.id }
                Card(onClick = { open(category.id) }, modifier = Modifier.weight(1f).heightIn(min = 88.dp)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FieldIcon(category.id)
                        Text(category.title, style = MaterialTheme.typography.titleMedium)
                        Text(if (count == 1) "1 ficha" else "$count fichas")
                    }
                }
            }
        }
    }
}

private fun Entry.passes(difficulty: String, environment: String, type: String) =
    (difficulty.isEmpty() || this.difficulty == difficulty) &&
        (environment.isEmpty() || environment in environments) && (type.isEmpty() || this.type == type)

@Composable
private fun CatalogList(
    title: String, entries: List<Entry>, summary: String?, searchable: Boolean, open: (String) -> Unit,
    searches: List<String> = emptyList(), rememberSearch: (String) -> Unit = {},
) {
    val focus = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    var difficulty by rememberSaveable { mutableStateOf("") }
    var environment by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("") }
    val shown = entries.filter { it.matches(query) && it.passes(difficulty, environment, type) }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Heading(title)
                summary?.let { Text(it) }
                if (searchable) {
                    OutlinedTextField(query, { query = it }, label = { Text("Buscar por tema") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            rememberSearch(query)
                            focus.clearFocus()
                        }),
                    )
                    if (query.isBlank() && searches.isNotEmpty()) {
                        Choices("Búsquedas recientes", searches, query) { query = it }
                    }
                }
                Filters(entries, difficulty, { difficulty = it }, environment, { environment = it }, type, { type = it })
            }
        }
        if (shown.isEmpty()) item { Text("No hay fichas que coincidan. Prueba otro término o quita los filtros.") }
        items(shown, key = { it.id }) { entry ->
            EntryCard(entry) { id ->
                if (searchable) rememberSearch(query)
                open(id)
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun Filters(entries: List<Entry>, difficulty: String, setDifficulty: (String) -> Unit,
                    environment: String, setEnvironment: (String) -> Unit, type: String, setType: (String) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Ocultar filtros" else "Filtros") }
    if (!expanded) return
    Choices("Dificultad", entries.map { it.difficulty }.distinct(), difficulty, setDifficulty)
    Choices("Entorno", entries.flatMap { it.environments }.distinct().sorted(), environment, setEnvironment)
    Choices("Tipo", entries.map { it.type }.distinct(), type, setType)
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun Choices(label: String, options: List<String>, current: String, select: (String) -> Unit) {
    Text(label)
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { value ->
            FilterChip(selected = value == current, onClick = { select(if (value == current) "" else value) },
                label = { Text(value) }, modifier = Modifier.heightIn(min = 48.dp))
        }
    }
}

@Composable
private fun EntryCard(entry: Entry, open: (String) -> Unit) {
    Card(onClick = { open(entry.id) }, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FieldIcon(entry.category)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(entry.title, style = MaterialTheme.typography.titleMedium)
                Text("${entry.difficulty} · ${entry.minutes} min")
                if (entry.demo) Text("Demo / no revisada", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun EntryPage(entry: Entry, entries: List<Entry>, saved: Boolean, toggle: () -> Unit, open: (String) -> Unit) {
    val context = LocalContext.current
    var linkError by rememberSaveable { mutableStateOf(false) }
    Page {
        FieldIcon(entry.category)
        Heading(entry.title)
        if (entry.demo) Text("Demo / no revisada", color = MaterialTheme.colorScheme.error)
        Text("${entry.difficulty} · ${entry.minutes} min")
        Text(entry.summary)
        Button(onClick = toggle) { Text(if (saved) "Quitar de guardados" else "Guardar ficha") }
        if (entry.materials.isNotEmpty()) {
            Heading("Equipo")
            entry.materials.forEach { Text(it) }
        }
        if (entry.warnings.isNotEmpty()) {
            Heading("Precauciones")
            entry.warnings.forEach { Text(it) }
        }
        Heading("Guía")
        entry.steps.forEachIndexed { index, step ->
            Text("${index + 1}. ${step.text}")
            step.asset?.let { EditorialImage(it, step.alt) }
        }
        if (entry.mistakes.isNotEmpty()) {
            Heading("Errores frecuentes")
            entry.mistakes.forEach { Text(it) }
        }
        Heading("Límites")
        Text(entry.limitations)
        Heading("Fuentes y revisión")
        if (entry.demo) Text("Pendiente de revisión humana. Esta demo no contiene referencias verificadas.")
        else Text("${entry.reviewer.orEmpty()} · ${entry.revision.orEmpty()}")
        entry.sources.forEach { source ->
            TextButton(onClick = {
                linkError = !openSystemIntent(context, android.content.Intent(android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse(source.url)))
            }) { Text("${source.organization} · ${source.title} · ${source.accessDate}") }
        }
        if (linkError) Text("No hay una aplicación disponible para abrir el enlace.")
        val related = entry.related.mapNotNull { id -> entries.find { it.id == id } }
        if (related.isNotEmpty()) {
            HorizontalDivider()
            Heading("Relacionadas")
            related.forEach { EntryCard(it, open) }
        }
    }
}

@Suppress("DiscouragedApi")
@Composable
private fun EditorialImage(asset: String, alt: String?) {
    val context = LocalContext.current
    val resource = context.resources.getIdentifier(asset, "drawable", context.packageName)
    if (resource != 0) Image(painterResource(resource), alt, Modifier.fillMaxWidth())
}

@Composable
private fun SettingsPage(settings: Settings, model: AtlasViewModel) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    Page {
        Heading("Ajustes")
        Text("Idioma · Español")
        Choices("Tema", listOf("Sistema", "Claro", "Oscuro"), settings.theme) {
            model.theme(it.ifEmpty { "Sistema" })
        }
        Choices("Tamaño del texto", listOf("Sistema", "Grande"), settings.textSize) {
            model.textSize(it.ifEmpty { "Sistema" })
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Guardar búsquedas y lecturas recientes", Modifier.weight(1f))
            Switch(checked = settings.history, onCheckedChange = model::history,
                modifier = Modifier.heightIn(min = 48.dp))
        }
        if (settings.history) OutlinedButton(onClick = model::clearHistory) { Text("Borrar historial") }
        Heading("Privacidad")
        Text("Tus favoritos y ajustes se quedan en este dispositivo. Las coordenadas solo se muestran durante la consulta.")
        Heading("Fuentes y licencias")
        Text("Cada ficha indica su estado de revisión. Textos e ilustraciones originales de Survival Atlas.")
        Text("Survival Atlas 0.1.0")
        OutlinedButton(onClick = { confirm = true }) { Text("Borrar datos locales") }
        Spacer(Modifier.height(8.dp))
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("¿Borrar tus datos locales?") },
        text = { Text("Se borrarán los guardados, el historial y los ajustes.") },
        confirmButton = { TextButton(onClick = { model.reset(); confirm = false }) { Text("Borrar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } },
    )
}
