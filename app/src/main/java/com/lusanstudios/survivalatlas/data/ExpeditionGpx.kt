package com.lusanstudios.survivalatlas.data

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.StringReader
import java.nio.ByteBuffer
import java.math.BigDecimal
import java.nio.charset.CodingErrorAction
import java.time.Instant
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.xml.sax.InputSource
import org.xml.sax.SAXException

internal const val gpxNamespace = "http://www.topografix.com/GPX/1/1"
internal const val atlasGpxNamespace = "https://lusanstudios.com/survival-atlas/gpx/1"
internal const val maxGpxBytes = 2 * 1024 * 1024
internal data class ImportedGpx(val name: String, val points: List<TrailPoint>)

private fun xmlText(value: String): String = buildString {
    var index = 0
    while (index < value.length) {
        val cp = Character.codePointAt(value, index)
        require(cp == 0x9 || cp == 0xA || cp == 0xD ||
            cp in 0x20..0xD7FF || cp in 0xE000..0xFFFD || cp in 0x10000..0x10FFFF) {
            "El nombre contiene caracteres no admitidos por XML"
        }
        when (cp) {
            '&'.code -> append("&amp;")
            '<'.code -> append("&lt;")
            '>'.code -> append("&gt;")
            '"'.code -> append("&quot;")
            '\''.code -> append("&apos;")
            '\r'.code -> append("&#13;")
            else -> appendCodePoint(cp)
        }
        index += Character.charCount(cp)
    }
}

private fun gpxDecimal(value: Double): String = BigDecimal.valueOf(value).toPlainString()

internal fun exportExpeditionGpx(expedition: SavedExpedition): String {
    require(validExpeditionName(expedition.name) && expedition.points.size in 1..(if (expedition.imported) maxImportedTrailPoints else maxTrailPoints) &&
        expedition.points.all { if (expedition.imported) validImportedTrailPoint(it) else validTrailPoint(it) })
    require(expedition.points.zipWithNext().all { (a, b) -> b.recordedAt > a.recordedAt }) {
        "Las fechas de los puntos deben estar en orden estrictamente creciente"
    }
    return buildString {
        append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        append("<gpx version=\"1.1\" creator=\"Survival Atlas\" xmlns=\"$gpxNamespace\" xmlns:atlas=\"$atlasGpxNamespace\">\n")
        append("<trk><name>${xmlText(expedition.name)}</name><desc>Recorded samples; straight connections may contain gaps and do not establish safe passage.</desc><trkseg>\n")
        expedition.points.forEach { p ->
            append("<trkpt lat=\"${gpxDecimal(p.latitude)}\" lon=\"${gpxDecimal(p.longitude)}\"><time>${Instant.ofEpochMilli(p.recordedAt)}</time>")
            if (p.accuracy != unknownImportedAccuracy) append("<extensions><atlas:accuracyMeters>${gpxDecimal(p.accuracy)}</atlas:accuracyMeters></extensions>")
            append("</trkpt>\n")
        }
        append("</trkseg></trk></gpx>\n")
    }
}

private fun Element.children(ns: String, local: String): List<Element> =
    (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
        .filter { it.namespaceURI == ns && it.localName == local }

internal fun importExpeditionGpx(input: InputStream): ImportedGpx {
    val bytes=ByteArrayOutputStream()
    val buffer=ByteArray(8192)
    while(true) {
        val n=input.read(buffer)
        if(n<0) break
        require(n>0 && bytes.size()+n<=maxGpxBytes) { "GPX demasiado grande" }
        bytes.write(buffer,0,n)
    }
    val xml=Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
        .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes.toByteArray())).toString()
        .removePrefix("\uFEFF")
    // Allow ordinary comments and CDATA (used by Wikiloc). DTDs/entities are never needed.
    require(!Regex("<!\\s*(DOCTYPE|ENTITY)", RegexOption.IGNORE_CASE).containsMatchIn(xml) && !xml.contains('\u0000')) { "DTD y entidades no admitidos" }
    val factory=DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware=true
        isValidating=false
    }
    val builder=factory.newDocumentBuilder()
    builder.setEntityResolver { _,_ -> throw SAXException("External entities disabled") }
    val root=builder.parse(InputSource(StringReader(xml))).documentElement
    require(root.namespaceURI==gpxNamespace && root.localName=="gpx" && root.getAttribute("version")=="1.1")
    require(root.children(gpxNamespace,"rte").isEmpty() && root.children(gpxNamespace,"wpt").isEmpty())
    val track=root.children(gpxNamespace,"trk").single()
    val name=track.children(gpxNamespace,"name").singleOrNull()?.textContent?.trim().orEmpty()
    require(validExpeditionName(name))
    val segment=track.children(gpxNamespace,"trkseg").single()
    val nodes=segment.children(gpxNamespace,"trkpt")
    require(nodes.size in 1..maxImportedTrailPoints)
    val points=nodes.map { node ->
        val lat=node.getAttribute("lat").toDouble()
        val lon=node.getAttribute("lon").toDouble()
        val time=Instant.parse(node.children(gpxNamespace,"time").single().textContent.trim()).toEpochMilli()
        val extensions = node.children(gpxNamespace,"extensions")
        require(extensions.size <= 1)
        val reported = extensions.flatMap { it.children(atlasGpxNamespace,"accuracyMeters") }
        require(reported.size <= 1)
        val accuracy = if (reported.isEmpty()) unknownImportedAccuracy else reported.single().textContent.trim().toDouble().also { require(it.isFinite() && it >= 0.0) }
        TrailPoint(lat,lon,accuracy,time).also { require(validImportedTrailPoint(it)) }
    }
    require(points.zipWithNext().all { (a,b) -> b.recordedAt>a.recordedAt })
    return ImportedGpx(name,points)
}
