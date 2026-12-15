package com.lusanstudios.survivalatlas.feature

import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.lusanstudios.survivalatlas.R
import com.lusanstudios.survivalatlas.data.fieldMaterialKey
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.CardDefaults
import com.lusanstudios.survivalatlas.BuildConfig
import kotlinx.coroutines.launch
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.platform.testTag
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
import com.lusanstudios.survivalatlas.core.AtlasTheme
import com.lusanstudios.survivalatlas.core.FieldIcon
import com.lusanstudios.survivalatlas.data.Category
import com.lusanstudios.survivalatlas.data.Entry
import com.lusanstudios.survivalatlas.data.FieldNote
import com.lusanstudios.survivalatlas.data.Settings
import com.lusanstudios.survivalatlas.data.categories
import com.lusanstudios.survivalatlas.data.rankedSearch
import com.lusanstudios.survivalatlas.data.spellingSuggestions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale

private data class Tab(val route: String, val label: String, val icon: String, val compactLabel: String = label)
private val tabs = listOf(
    Tab("home", "Inicio", "home"), Tab("browse", "Explorar", "browse", "Guía"),
    Tab("tools", "Herramientas", "tools", "Útiles"), Tab("saved", "Guardados", "saved", "Mi lista"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Atlas(model: AtlasViewModel) {
    val entries by model.entries.collectAsStateWithLifecycle()
    val favorites by model.favorites.collectAsStateWithLifecycle()
    val visits by model.visits.collectAsStateWithLifecycle()
    val notes by model.notes.collectAsStateWithLifecycle()
    val waypoints by model.waypoints.collectAsStateWithLifecycle()
    val journal by model.journal.collectAsStateWithLifecycle()
    val notesByEntry = notes.orEmpty().associateBy { it.entryId }
    val settings by model.settings.collectAsStateWithLifecycle()
    val loading by model.loading.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    val current by nav.currentBackStackEntryAsState()
    val route = current?.destination?.route ?: "home"
    val readerEntry = if (route == "entry/{id}") entries.find { it.id == current?.arguments?.getString("id") } else null
    val context = LocalContext.current
    val editNote: (String) -> Unit = { nav.navigate("note/$it") }
    val openEntry: (String) -> Unit = { nav.navigate("entry/$it") { launchSingleTop = true } }
    val emergency = { nav.navigate("emergency") { launchSingleTop = true } }
    val topLevel = tabs.any { it.route == route }
    fun openTab(destination: String) {
        nav.navigate(destination) {
            popUpTo("home") { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val instrument: (String) -> Unit = { nav.navigate("instrument/$it") }
    AtlasTheme(settings) {
        Scaffold(
            topBar = {
                AtlasMasthead(
                    root = topLevel,
                    reader = route == "entry/{id}",
                    back = { nav.popBackStack() },
                ) {
                    if (readerEntry != null) {
                        val saved = readerEntry.id in favorites
                        ReaderToolbar(saved, { model.favorite(readerEntry.id) }, {
                            val share = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT,
                                    "${readerEntry.title} — Survival Atlas" +
                                        if (readerEntry.demo) "\nDemo / no revisada" else "")
                            }
                            openSystemIntent(context, android.content.Intent.createChooser(share, "Compartir ficha"))
                        }, { editNote(readerEntry.id) }, emergency, { nav.navigate("settings") })
                    } else {
                        if (topLevel) IconAction("moon", if (settings.theme == "Campo nocturno")
                            "Desactivar modo nocturno de campo" else "Activar modo nocturno de campo", model::toggleFieldNight)
                        if (route != "emergency" && route != "emergency-topic/{id}") {
                            IconAction("phone", "Acceso rápido a emergencias", emergency)
                        }
                        if (route != "settings") IconAction("settings", "Ajustes") { nav.navigate("settings") }
                    }
                }
            },
            bottomBar = {
                if (topLevel) AtlasTabBar {
                    val largeText = LocalDensity.current.fontScale > 1.35f
                    tabs.forEach { tab ->
                        AtlasTab(tab.label, if (largeText || tab.route == "tools") tab.compactLabel else tab.label,
                            tab.icon, route == tab.route, Modifier.weight(1f)) { openTab(tab.route) }
                    }
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let {
                    Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(it, Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { model.error.value = null; model.reload() }) { Text("Reintentar") }
                    }
                }
                NavHost(nav, startDestination = "home", modifier = Modifier.weight(1f).imePadding(),
                    enterTransition = { fadeIn(tween(110)) }, exitTransition = { fadeOut(tween(90)) }) {
                    composable("home") {
                        val recent = if (settings.history) visits.firstNotNullOfOrNull { id ->
                            entries.find { it.id == id }
                        } else null
                        FieldHome(entries, recent, settings.gearLists.active,
                            search = { nav.navigate("search") }, emergency = emergency,
                            checklist = { instrument("checklist") }, browse = { openTab("browse") },
                            tools = { openTab("tools") }, openInstrument = instrument,
                            openCollection = { nav.navigate("collection/$it") }, openEntry = openEntry,
                            academy = if (BuildConfig.DEBUG) ({ nav.navigate("academy") }) else null,
                            planner = { nav.navigate("expedition-planner") },
                            journal = { nav.navigate("expedition-journal") },
                            waypoints = { nav.navigate("waypoints") })
                    }
                    if (BuildConfig.DEBUG) {
                        composable("academy") { AcademyHome(settings.academyCorrect) { nav.navigate("academy/$it") } }
                        composable("academy/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { back ->
                            val module = com.lusanstudios.survivalatlas.data.academyModules.firstOrNull { it.id == back.arguments?.getString("id") }
                            if (module == null) Page { Text("Módulo no disponible.") }
                            else AcademyLesson(module, model::recordAcademyCorrect)
                        }
                    }
                    composable("collection/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { back ->
                        val collection = fieldCollections.first { it.id == back.arguments?.getString("id") }
                        CatalogList(collection.title, collection.entriesIn(entries), collection.summary, openEntry,
                            cover = categoryArt(collection.categories.first()))
                    }
                    composable("browse") {
                        var listMode by rememberSaveable { mutableStateOf(false) }
                        var query by rememberSaveable { mutableStateOf("") }
                        var difficulty by rememberSaveable { mutableStateOf("") }
                        var environment by rememberSaveable { mutableStateOf("") }
                        var type by rememberSaveable { mutableStateOf("") }
                        var order by rememberSaveable { mutableStateOf("relevance") }
                        val shown = remember(entries, query, difficulty, environment, type, order) {
                            entries.filter { it.passes(difficulty, environment, type) }.rankedSearch(query).inCatalogOrder(order)
                        }
                        val largeText = LocalDensity.current.fontScale > 1.35f
                        val filtering = listOf(difficulty, environment, type).any(String::isNotEmpty)
                        val results = query.isNotBlank() || filtering
                        LibraryList {
                            item(key = "header") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FieldTitle("Explorar", "browse")
                                    Text("Biblioteca de supervivencia · sin conexión", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    SearchField(query, { query = it }, submit = { model.rememberSearch(query) })
                                    Filters(entries, difficulty, { difficulty = it }, environment, { environment = it },
                                        type, { type = it })
                                    if (results) {
                                        CatalogResultsBar(shown.size, order) { order = it }
                                    } else Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${categories.size} categorías · ${fichaCount(shown.size)}",
                                            Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (!largeText) {
                                            IconAction(if (listMode) "browse" else "list",
                                                if (listMode) "Mostrar cuadrícula" else "Mostrar lista") {
                                                listMode = !listMode
                                            }
                                        }
                                    }
                                }
                            }
                            if (results) {
                                if (shown.isEmpty()) item {
                                    SearchEmptyState(
                                        query, entries.filter { it.passes(difficulty, environment, type) },
                                        onSuggestion = { query = it },
                                        clear = { query = ""; difficulty = ""; environment = ""; type = "" },
                                    )
                                }
                                items(shown, key = { it.id }) { entry ->
                                    EntryCard(entry) { id -> model.rememberSearch(query); openEntry(id) }
                                }
                            } else {
                                item(key = "categories") {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        CategoryGrid(categories, shown, listMode) { nav.navigate("category/$it") }
                                    }
                                }
                            }
                        }
                    }
                    composable("category/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { back ->
                        val category = categories.first { it.id == back.arguments?.getString("id") }
                        CatalogList(category.title, entries.filter { it.category == category.id }, category.description,
                            openEntry, cover = categoryArt(category.id))
                    }
                    composable("search") {
                        CatalogList("Buscar", entries, null, openEntry, settings.searches, model::rememberSearch)
                    }
                    composable("entry/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { back ->
                        val id = back.arguments?.getString("id")
                        val entry = entries.find { it.id == id }
                        if (entry == null) {
                            if (!loading) Page { Text("La ficha no está disponible en esta biblioteca.") }
                        } else {
                            LaunchedEffect(entry.id) { model.visit(entry.id) }
                            EntryPage(entry, entries, openEntry,
                                notesByEntry[entry.id], { editNote(entry.id) },
                                settings.gearLists.active, model::addMaterials, settings.checkedFieldMaterials) { material, checked ->
                                model.setFieldMaterial(entry.id, material, checked)
                            }
                        }
                    }
                    composable("saved") {
                        var query by rememberSaveable { mutableStateOf("") }
                        Page {
                            FieldTitle("Guardados", "saved")
                            NotesShortcut(notes.orEmpty().size) { nav.navigate("field-notes") }
                            val saved = entries.filter { it.id in favorites }
                            if (saved.isEmpty()) EmptySaved { openTab("browse") }
                            else {
                                SearchField(query, { query = it }, "Buscar en guardados")
                                val shown = saved.rankedSearch(query)
                                if (shown.isEmpty()) Plate { Text("Ninguna ficha guardada coincide con la búsqueda.") }
                                shown.forEach { entry ->
                                    EntryCard(entry, openEntry)
                                    TextButton(onClick = { model.favorite(entry.id) }) { Text("Quitar «${entry.title}»") }
                                }
                            }
                            if (settings.history) {
                                FieldSection("Lecturas recientes")
                                if (visits.isEmpty()) Text("Tus últimas lecturas aparecerán aquí.")
                                visits.mapNotNull { id -> entries.find { it.id == id } }.forEach { EntryCard(it, openEntry) }
                                if (visits.isNotEmpty()) TextButton(onClick = model::clearHistory) { Text("Borrar historial") }
                            }
                        }
                    }
                    composable("field-notes") { FieldNotesPage(notes.orEmpty(), entries, editNote, openEntry) }
                    composable("note/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { back ->
                        val id = back.arguments?.getString("id").orEmpty()
                        val note = notesByEntry[id]
                        val title = entries.firstOrNull { it.id == id }?.title ?: note?.title
                        if (notes == null || loading && title == null) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        } else if (title == null) {
                            Page { Text("Esta nota ya no está disponible.") }
                        } else {
                            FieldNoteEditor(id, title, note, model) {
                                if (nav.currentBackStackEntry == back) nav.popBackStack()
                            }
                        }
                    }
                    composable("tools") { ToolsPage(instrument, emergency) { nav.navigate("waypoints") } }
                    composable("instrument/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                        val id = it.arguments?.getString("id")
                        if (id == "checklist") {
                            val list = settings.gearLists.active
                            androidx.compose.runtime.key(list.id) { GearPage(list, model) { nav.navigate("gear-lists") } }
                        }
                        else InstrumentPage(id)
                    }
                    composable("waypoints") { WaypointsPage(waypoints, model) }
                    composable("expedition-journal") { ExpeditionJournalPage(journal, model) }
                    composable("expedition-planner") { back ->
                        ExpeditionPlanner(entries, model::createExpeditionList,
                            openList = { if (nav.currentBackStackEntry == back) nav.navigate("instrument/checklist") },
                            openCategory = { nav.navigate("category/$it") })
                    }
                    composable("gear-lists") {
                        GearListsPage(settings.gearLists, model,
                            openTemplates = if (BuildConfig.DEBUG) ({ nav.navigate("gear-templates") }) else null
                        ) { nav.popBackStack() }
                    }
                    if (BuildConfig.DEBUG) {
                        composable("gear-templates") {
                            GearTemplatesPage(model) { nav.popBackStack() }
                        }
                    }
                    composable("emergency") {
                        EmergencyPage(entries, openSignals = { instrument("signals") }) { id -> nav.navigate("emergency-topic/$id") }
                    }
                    composable("emergency-topic/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { back ->
                        val topic = emergencyTopics.firstOrNull { it.id == back.arguments?.getString("id") }
                        if (topic == null) Page { Text("Situación no disponible.") }
                        else EmergencyTopicPage(topic, entries, openEntry)
                    }
                    composable("settings") { SettingsPage(settings, model) }
                }
            }
        }
    }
}

@Composable
internal fun Page(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) { content() }
            }
        }
    }
}

@Composable
internal fun Heading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
}

@Composable
private fun CategoryGrid(categories: List<Category>, entries: List<Entry>, listMode: Boolean, open: (String) -> Unit) {
    val largeText = LocalDensity.current.fontScale > 1.35f
    val showList = listMode || largeText
    val counts = remember(entries) { entries.groupBy(Entry::category) }
    categories.chunked(if (showList) 1 else 2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { category ->
                val section = counts[category.id].orEmpty()
                val count = section.size
                val demos = section.count { it.demo }
                Card(onClick = { open(category.id) }, modifier = Modifier.weight(1f), shape = FieldShape,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    if (showList) {
                        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Cover(categoryArt(category.id), Modifier.size(if (largeText) 48.dp else 72.dp))
                            CategoryLabel(category, count, demos, Modifier.weight(1f))
                            if (!largeText) FieldIcon("chevron")
                        }
                    } else {
                        CategoryCover(categoryArt(category.id), category.id)
                        CategoryLabel(category, count, demos, Modifier.fillMaxWidth().padding(12.dp))
                    }
                }
            }
            if (!showList && row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun CategoryLabel(category: Category, count: Int, demos: Int, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(category.title, style = MaterialTheme.typography.titleLarge)
        Text(fichaCount(count), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)
        if (demos > 0) Text(if (demos == count) "Pendientes de revisión" else "$demos pendientes de revisión",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
    }
}

private fun Entry.passes(difficulty: String, environment: String, type: String) =
    (difficulty.isEmpty() || this.difficulty == difficulty) &&
        (environment.isEmpty() || environment in environments) && (type.isEmpty() || this.type == type)

private fun fichaCount(count: Int) = if (count == 1) "1 ficha" else "$count fichas"

private val catalogOrders = linkedMapOf(
    "relevance" to "Predeterminado",
    "shortest" to "Menor tiempo de lectura",
    "title" to "Título (A–Z)",
)

internal fun List<Entry>.inCatalogOrder(order: String): List<Entry> = when (order) {
    "shortest" -> sortedBy { it.minutes }
    "title" -> {
        val collator = java.text.Collator.getInstance(java.util.Locale.forLanguageTag("es"))
        sortedWith(Comparator { a, b -> collator.compare(a.title, b.title) })
    }
    else -> this
}

@Composable
private fun CatalogResultsBar(count: Int, order: String, onOrder: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val largeText = LocalDensity.current.fontScale > 1.35f
    val chooser: @Composable () -> Unit = {
        Box {
            TextButton(onClick = { expanded = true }, modifier = Modifier.testTag("catalog-order")) {
                Text("Orden: " + catalogOrders.getValue(order))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                catalogOrders.forEach { (key, label) ->
                    DropdownMenuItem(
                        text = { Text(if (key == order) "$label · Actual" else label) },
                        onClick = { onOrder(key); expanded = false },
                        modifier = Modifier.testTag("catalog-order-$key"),
                    )
                }
            }
        }
    }
    if (largeText) Column {
        Text(fichaCount(count), style = MaterialTheme.typography.labelLarge)
        if (count > 1 || order != "relevance") chooser()
    } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(fichaCount(count), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
        if (count > 1 || order != "relevance") chooser()
    }
}

@Composable
private fun LibraryList(content: LazyListScope.() -> Unit) {
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = 720.dp).fillMaxSize().testTag("library-list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

@Composable
private fun CatalogList(
    title: String, entries: List<Entry>, summary: String?, open: (String) -> Unit,
    searches: List<String> = emptyList(), rememberSearch: (String) -> Unit = {},
    cover: Int? = null,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var difficulty by rememberSaveable { mutableStateOf("") }
    var environment by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("") }
    var order by rememberSaveable { mutableStateOf("relevance") }
    val shown = remember(entries, query, difficulty, environment, type, order) {
        entries.filter { it.passes(difficulty, environment, type) }.rankedSearch(query).inCatalogOrder(order)
    }
    LibraryList {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cover?.let { Cover(it, Modifier.fillMaxWidth().aspectRatio(16f / 9f)) }
                FieldTitle(title, if (cover == null) "search" else "book")
                summary?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                SearchField(query, { query = it }, if (cover == null) "Buscar por tema" else "Buscar en esta guía") {
                    rememberSearch(query)
                }
                if (query.isBlank() && searches.isNotEmpty()) {
                    Choices("Búsquedas recientes", searches, query) { query = it }
                }
                Filters(entries, difficulty, { difficulty = it }, environment, { environment = it }, type, { type = it })
                CatalogResultsBar(shown.size, order) { order = it }
            }
        }
        if (shown.isEmpty()) item {
            SearchEmptyState(
                query, entries.filter { it.passes(difficulty, environment, type) },
                onSuggestion = { query = it },
                clear = { query = ""; difficulty = ""; environment = ""; type = "" },
            )
        }
        items(shown, key = { it.id }) { entry ->
            EntryCard(entry) { id -> rememberSearch(query); open(id) }
        }
    }
}

@Composable
private fun Filters(entries: List<Entry>, difficulty: String, setDifficulty: (String) -> Unit,
                    environment: String, setEnvironment: (String) -> Unit, type: String, setType: (String) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selected = listOf(difficulty, environment, type).filter(String::isNotEmpty)
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.heightIn(min = 48.dp)) {
            FieldIcon("settings")
            Spacer(Modifier.size(8.dp))
            Text(if (expanded) "Ocultar filtros" else if (selected.isEmpty()) "Filtros" else "Filtros (${selected.size})")
        }
        if (selected.isNotEmpty()) TextButton(onClick = {
            setDifficulty(""); setEnvironment(""); setType("")
        }) { Text("Limpiar") }
    }
    if (selected.isNotEmpty()) Surface(shape = FieldShape, color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
        Text("Filtros activos: " + selected.joinToString(" · "), Modifier.fillMaxWidth().padding(12.dp),
            style = MaterialTheme.typography.bodyMedium)
    }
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
                label = { Text(value) }, modifier = Modifier.heightIn(min = 48.dp).testTag("choice-$label-$value"))
        }
    }
}

@Composable
private fun SearchEmptyState(query: String, scoped: List<Entry>, onSuggestion: (String) -> Unit, clear: () -> Unit) {
    val suggestions = remember(query, scoped) { scoped.spellingSuggestions(query) }
    Plate {
        Text("No hay coincidencias", style = MaterialTheme.typography.titleMedium)
        Text("Prueba otro término o elimina los filtros. No se ha cambiado tu búsqueda.")
        if (suggestions.isNotEmpty()) {
            Choices("¿Querías buscar…?", suggestions, "") { onSuggestion(it) }
            Text("Estas son sugerencias de escritura, no identificaciones ni recomendaciones de seguridad.",
                style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = clear, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Limpiar búsqueda y filtros")
        }
    }
}

@Suppress("DiscouragedApi")
@Composable
internal fun EntryCard(entry: Entry, open: (String) -> Unit) {
    val context = LocalContext.current
    val category = categories.firstOrNull { it.id == entry.category }
    val preview = remember(entry, context) {
        entry.steps.sortedBy { if (it.asset?.startsWith("photo_") == true) 0 else 1 }.firstNotNullOfOrNull { step ->
            step.asset?.let { asset ->
                context.resources.getIdentifier(asset, "drawable", context.packageName)
                    .takeIf { it != 0 }?.let { it to asset.startsWith("photo_") }
            }
        }
    }
    val largeText = LocalDensity.current.fontScale > 1.35f
    Card(onClick = { open(entry.id) }, modifier = Modifier.fillMaxWidth(), shape = FieldShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top) {
            if (!largeText) {
                if (preview != null) {
                    Surface(shape = FieldShape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                        // Photographs are editorial thumbnails; instructional diagrams must remain uncropped.
                        Image(painterResource(preview.first), null,
                            Modifier.size(80.dp).padding(if (preview.second) 0.dp else 5.dp),
                            contentScale = if (preview.second) ContentScale.Crop else ContentScale.Fit)
                    }
                } else {
                    Cover(categoryArt(entry.category), Modifier.size(80.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(category?.title.orEmpty(), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary)
                Text(entry.title, style = MaterialTheme.typography.titleMedium)
                if (entry.demo) Surface(shape = FieldShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer) {
                    Text("Demo / no revisada", Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium)
                }
                if (entry.summary.isNotBlank()) Text(entry.summary, style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (largeText) 2 else 3, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FieldIcon("clock", dimension = 16)
                    Text("${entry.difficulty} · ${entry.minutes} min", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FieldIcon("chevron", dimension = 18)
                }
                if (preview != null) Text(
                    if (preview.second) "Incluye recreación fotográfica" else "Incluye ilustración",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EntryPage(
    entry: Entry, entries: List<Entry>, open: (String) -> Unit,
    note: FieldNote?, editNote: () -> Unit,
    gearList: com.lusanstudios.survivalatlas.data.GearList,
    addMaterials: (String, List<String>) -> Unit,
    checkedMaterials: Set<String>,
    setMaterial: (String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var linkError by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var indexOpen by rememberSaveable { mutableStateOf(false) }
    val sections = remember(entry) {
        buildList {
            add("Resumen")
            if (entry.warnings.isNotEmpty()) add("Precauciones")
            if (entry.materials.isNotEmpty()) add("Equipo")
            add("Guía")
            if (entry.mistakes.isNotEmpty()) add("Errores frecuentes")
            add("Límites")
            add("Fuentes y revisión")
        }.associateWith { BringIntoViewRequester() }
    }
    val colors = readerColors()
    Box(Modifier.fillMaxSize().background(colors.ground), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 680.dp).fillMaxSize().verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val category = categories.first { it.id == entry.category }
            ReaderHero(entry, category.title)
            ReaderShortcuts(entry, warnings = {
                scope.launch { sections.getValue("Precauciones").bringIntoView() }
            }, index = { indexOpen = true }, equipment = {
                scope.launch { sections.getValue("Equipo").bringIntoView() }
            })
            ReaderPanel("Resumen", "book", Modifier.bringIntoViewRequester(sections.getValue("Resumen"))
                .testTag("reader-summary"), art = R.drawable.reader_forest) {
                ReaderSummary(entry)
            }
            if (entry.warnings.isNotEmpty()) {
                ReaderPanel("Precauciones", "warning", Modifier.bringIntoViewRequester(sections.getValue("Precauciones"))
                    .testTag("reader-warnings"), warning = true) { ReaderWarnings(entry) }
            }
            if (entry.materials.isNotEmpty()) {
                ReaderPanel("Equipo", "reader-pack", Modifier.bringIntoViewRequester(sections.getValue("Equipo"))
                    .testTag("reader-equipment"), art = R.drawable.reader_map_compass) {
                    entry.materials.forEach { material ->
                        ReaderMaterial(material, fieldMaterialKey(entry.id, material) in checkedMaterials) {
                            setMaterial(material, it)
                        }
                    }
                }
            }
            GuidedPractice(entry, Modifier.bringIntoViewRequester(sections.getValue("Guía")))
            if (entry.materials.isNotEmpty()) {
                ReaderContinuation(Modifier.testTag("reader-material-import")) {
                    ReaderContinuationHeading("Preparar mi lista", "reader-pack")
                    MaterialImport(entry.materials, gearList, entry.demo, addMaterials, readerStyle = true)
                }
            }
            ReaderContinuation(Modifier.testTag("reader-personal-note")) {
                ReaderContinuationHeading("Notas de campo", "journal")
                if (note != null) {
                    ReaderBodyText(note.body)
                }
                ReaderAction(if (note == null) "Añadir nota personal" else "Leer o editar tu nota",
                    "journal", Modifier.fillMaxWidth(), click = editNote)
            }
            if (entry.mistakes.isNotEmpty()) {
                ReaderContinuation(Modifier.bringIntoViewRequester(sections.getValue("Errores frecuentes"))
                    .testTag("reader-mistakes"), warning = true) {
                    ReaderContinuationHeading("Errores frecuentes", "warning", warning = true)
                    entry.mistakes.forEachIndexed { index, mistake ->
                        if (index > 0) HorizontalDivider(color = colors.gold.copy(alpha = .25f))
                        ReaderBullet(mistake)
                    }
                }
            }
            ReaderContinuation(Modifier.bringIntoViewRequester(sections.getValue("Límites"))
                .testTag("reader-limits"), warning = true) {
                ReaderContinuationHeading("Límites", "warning", warning = true)
                ReaderBodyText(entry.limitations)
            }
            ReaderContinuation(Modifier.bringIntoViewRequester(sections.getValue("Fuentes y revisión"))
                .testTag("reader-sources")) {
                ReaderContinuationHeading("Fuentes y revisión", "reader-review")
                ReaderBodyText(if (entry.demo) {
                    if (entry.sources.isEmpty()) "Pendiente de revisión humana. Esta demo no contiene referencias verificadas."
                    else "Borrador con fuentes consultadas. Pendiente de revisión humana cualificada."
                } else "${entry.reviewer.orEmpty()} · ${entry.revision.orEmpty()}")
                entry.sources.forEach { source ->
                    ReaderAction("${source.organization} · ${source.title} · ${source.accessDate}", "book",
                        Modifier.fillMaxWidth()) {
                        linkError = !openSystemIntent(context, android.content.Intent(android.content.Intent.ACTION_VIEW,
                            android.net.Uri.parse(source.url)))
                    }
                }
                if (linkError) ReaderBodyText("No hay una aplicación disponible para abrir el enlace.")
            }
            val related = entry.related.mapNotNull { id -> entries.find { it.id == id } }
            if (related.isNotEmpty()) {
                ReaderContinuation(Modifier.testTag("reader-related")) {
                    ReaderContinuationHeading("Relacionadas", "reader-layers")
                    related.forEach { ReaderRelated(it, open) }
                }
            }
        }
    }
    if (indexOpen) AlertDialog(
        onDismissRequest = { indexOpen = false },
        title = { Text("Índice de la ficha") },
        text = {
            LazyColumn {
                items(sections.keys.toList()) { title ->
                    TextButton(onClick = {
                        indexOpen = false
                        scope.launch { sections.getValue(title).bringIntoView() }
                    }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(title)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { indexOpen = false }) { Text("Cerrar") } },
    )
}

@Composable
private fun GuideStep(index: Int, step: com.lusanstudios.survivalatlas.data.Step) {
    ReaderContinuation(Modifier.testTag("reader-step-${index + 1}")) {
        ReaderStepHeading(index)
        val photo = step.asset?.startsWith("photo_") == true
        if (photo) step.asset?.let {
            ReaderBodyText("Referencia visual de campo", quiet = true)
            EditorialImage(it, step.alt)
        }
        ReaderBodyText(step.text)
        if (!photo) step.asset?.let {
            ReaderBodyText("Ilustración de la técnica", quiet = true)
            EditorialImage(it, step.alt)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GuidedPractice(entry: Entry, modifier: Modifier = Modifier) {
    var guided by rememberSaveable(entry.id) { mutableStateOf(false) }
    var index by rememberSaveable(entry.id) { mutableStateOf(0) }
    var paused by rememberSaveable(entry.id) { mutableStateOf(false) }
    var completed by rememberSaveable(entry.id) { mutableStateOf(false) }
    if (entry.steps.isEmpty()) return
    if (!guided) {
        if (completed) {
            ReaderContinuation(Modifier.testTag("guided-completion")) {
                ReaderContinuationHeading("Recorrido guiado finalizado", "book")
                ReaderBodyText("Has recorrido los ${entry.steps.size} pasos de esta ficha.")
                ReaderBodyText("Completar la lectura no acredita dominio de la técnica ni sustituye la formación práctica.", quiet = true)
            }
        }
        if (paused) {
            ReaderContinuation(Modifier.testTag("guided-paused")) {
                ReaderContinuationHeading("Continuar la consulta", "book")
                ReaderBodyText("Retoma el paso ${index.coerceIn(0, entry.steps.lastIndex) + 1} de ${entry.steps.size}.")
                ReaderAction("Retomar práctica guiada", "reader-play", Modifier.fillMaxWidth(), primary = true) {
                    paused = false
                    guided = true
                }
            }
        }
        Box(modifier.fillMaxWidth()) {
            Image(painterResource(R.drawable.reader_forest), null,
                Modifier.matchParentSize(), contentScale = ContentScale.FillBounds, alpha = .46f)
            Box(Modifier.padding(horizontal = 4.dp, vertical = 5.dp)) {
                ReaderPracticeButton { index = 0; paused = false; completed = false; guided = true }
            }
        }
        entry.steps.forEachIndexed { i, step -> GuideStep(i, step) }
    } else {
        val current = index.coerceIn(0, entry.steps.lastIndex)
        val stepHeading = remember(entry.id) { BringIntoViewRequester() }
        LaunchedEffect(entry.id, current) {
            // The previous step may have been much longer than the new one.
            // Wait for composition/layout before revealing the new step heading.
            withFrameNanos { }
            stepHeading.bringIntoView()
        }
        Box(modifier.fillMaxWidth()) {
            ReaderContinuation(Modifier.testTag("reader-guided-panel")) {
                ReaderBodyText(when (entry.category) {
                    "knots" -> "Práctica sin carga"
                    "navigation" -> "Práctica de orientación"
                    "shelter" -> "Consulta guiada de refugio"
                    else -> "Consulta visual guiada"
                }, quiet = true)
                Text("Paso ${current + 1} de ${entry.steps.size}",
                    color = readerColors().text,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp, lineHeight = 26.sp),
                    modifier = Modifier.bringIntoViewRequester(stepHeading)
                        .testTag("guided-step-heading").semantics { heading() })
                LinearProgressIndicator(progress = { (current + 1).toFloat() / entry.steps.size },
                    modifier = Modifier.fillMaxWidth(), color = readerColors().gold, trackColor = readerColors().ground)
                Surface(shape = RoundedCornerShape(9.dp), color = readerColors().caution,
                    contentColor = readerColors().text) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top) {
                        FieldIcon("warning", readerColors().gold)
                        ReaderBodyText(when (entry.category) {
                            "knots" -> "No uses este ejercicio para asegurar personas ni objetos."
                            "navigation" -> "Ejercicio de preparación. No sustituye un mapa real ni una evaluación del terreno."
                            "weather" -> "Las imágenes son recreaciones orientativas. Consulta los avisos oficiales; no son un pronóstico."
                            else -> "Consulta las precauciones y límites de la ficha y las instrucciones del fabricante."
                        }, Modifier.weight(1f))
                    }
                }
            }
        }
        androidx.compose.runtime.key(current) { GuideStep(current, entry.steps[current]) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReaderAction("Anterior", "list", Modifier.weight(1f), enabled = current > 0) { index = current - 1 }
            ReaderAction(if (current == entry.steps.lastIndex) "Finalizar" else "Siguiente",
                "chevron", Modifier.weight(1f), primary = true) {
                if (current == entry.steps.lastIndex) {
                    completed = true
                    paused = false
                    guided = false
                    index = 0
                } else index = current + 1
            }
        }
        ReaderAction("Ver todos los pasos", "reader-layers", Modifier.fillMaxWidth()) {
            paused = true
            guided = false
        }
    }
}

@Suppress("DiscouragedApi")
@Composable
private fun EditorialImage(asset: String, alt: String?) {
    val context = LocalContext.current
    val resource = context.resources.getIdentifier(asset, "drawable", context.packageName)
    if (resource != 0) {
        var open by rememberSaveable(asset) { mutableStateOf(false) }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Image(painterResource(resource), alt, Modifier.fillMaxWidth(), contentScale = ContentScale.Fit)
            if (asset.startsWith("photo_")) {
                ReaderBodyText("Recreación fotográfica generada por IA", quiet = true)
            }
            ReaderAction(if (asset.startsWith("photo_")) "Ampliar imagen" else "Ampliar ilustración",
                "search", Modifier.fillMaxWidth()) { open = true }
        }
        if (open) IllustrationViewer(resource, alt) { open = false }
    }
}

@Composable
private fun SettingsPage(settings: Settings, model: AtlasViewModel) {
    var confirm by rememberSaveable { mutableStateOf(false) }
    Page {
        FieldTitle("Ajustes", "settings")
        Text("Personalización y datos de Survival Atlas", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Plate {
            SettingsTitle("settings", "Apariencia")
            Surface(shape = FieldShape, color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    FieldIcon(if (settings.theme == "Campo nocturno" || settings.theme == "Oscuro") "moon" else "settings", MaterialTheme.colorScheme.onPrimaryContainer)
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Tema actual: ${settings.theme}", style = MaterialTheme.typography.titleMedium)
                        Text("Tamaño del texto: ${settings.textSize}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            Choices("Tema", listOf("Sistema", "Claro", "Oscuro", "Campo nocturno"), settings.theme) {
                if (it.isNotEmpty()) model.theme(it)
            }
            Text("Campo nocturno: colores cálidos y superficies oscuras. Ajusta también el brillo del teléfono; las fotos, las señales y los diálogos de Android pueden seguir siendo luminosos.",
                style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            Choices("Tamaño del texto", listOf("Sistema", "Grande"), settings.textSize) {
                model.textSize(it.ifEmpty { "Sistema" })
            }
        }
        Plate {
            SettingsTitle("clock", "Historial")
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .toggleable(settings.history, role = Role.Switch, onValueChange = model::history),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Guardar búsquedas y lecturas recientes", Modifier.weight(1f))
                Switch(checked = settings.history, onCheckedChange = null)
            }
            Text(if (settings.history) "El historial se conserva en este dispositivo." else "No se guardan búsquedas ni lecturas recientes.", style = MaterialTheme.typography.bodyMedium)
            if (settings.history) OutlinedButton(onClick = model::clearHistory, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Borrar historial") }
        }
        Plate {
            SettingsTitle("shield", "Privacidad")
            Text("Tus guardados y ajustes se almacenan localmente. La consulta puntual de coordenadas no guarda automáticamente tu posición. El registro de rutas GPS se activa voluntariamente y puede continuar con la pantalla bloqueada hasta que lo detengas.")
            Text("El diario, los puntos de referencia, los recorridos y las expediciones se guardan en este dispositivo. Los archivos GPX que exportes quedan bajo tu control fuera de la aplicación.", style = MaterialTheme.typography.bodyMedium)
            Surface(shape = FieldShape, color = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Borrado de datos", style = MaterialTheme.typography.titleMedium)
                    Text("Elimina tu información local y restablece los ajustes. No elimina los archivos GPX ya exportados.")
                    OutlinedButton(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Borrar datos locales") }
                }
            }
        }
        Plate {
            SettingsTitle("book", "Fuentes y licencias")
            Text("Cada ficha indica sus referencias y estado de revisión. Textos e ilustraciones originales de Survival Atlas.")
        }
        Plate {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FieldIcon("brand", dimension = 38)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Survival Atlas", style = MaterialTheme.typography.headlineSmall)
                    Text("LUSAN STUDIOS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Survival Atlas ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)
                }
            }
            Text("Biblioteca e instrumentos de campo sin conexión.", style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(8.dp))
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("¿Borrar tus datos locales?") },
        text = { Text("Se detendrá el registro GPS y se borrarán los guardados, el historial, los ajustes, las listas de equipo personalizadas, las notas, el diario, los puntos de referencia, el recorrido activo, las expediciones archivadas y el progreso de aprendizaje. Los archivos GPX ya exportados no se borrarán. Esta acción no se puede deshacer.") },
        confirmButton = { TextButton(onClick = { model.reset(); confirm = false }) { Text("Borrar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } },
    )
}

@Composable
private fun SettingsTitle(icon: String, title: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        FieldIcon(icon)
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
    }
}
