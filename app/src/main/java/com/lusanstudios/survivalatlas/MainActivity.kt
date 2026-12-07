package com.lusanstudios.survivalatlas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { Atlas(viewModel()) }
    }
}

private val light = lightColorScheme(
    primary = Color(0xFF375331), secondaryContainer = Color(0xFFDFE8D0),
    background = Color(0xFFF5F0E4), onBackground = Color(0xFF182820),
    surface = Color(0xFFFBF7EC), onSurface = Color(0xFF182820),
    surfaceVariant = Color(0xFFE9DFC7), onSurfaceVariant = Color(0xFF374438),
    error = Color(0xFF9A2D25)
)
private val dark = darkColorScheme(
    primary = Color(0xFFB8D3A3), secondaryContainer = Color(0xFF344A34),
    background = Color(0xFF15231D), onBackground = Color(0xFFF5F2E9),
    surface = Color(0xFF24362B), onSurface = Color(0xFFF5F2E9),
    surfaceVariant = Color(0xFF2E4235), onSurfaceVariant = Color(0xFFE9DFC7),
    error = Color(0xFFFFB4AB)
)
private val tabs = listOf("Inicio" to Icons.Default.Home, "Explorar" to Icons.AutoMirrored.Filled.List,
    "Herramientas" to Icons.Default.Build, "Guardados" to Icons.Default.Favorite)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Atlas(model: AtlasModel) {
    val theme by model.theme.collectAsStateWithLifecycle()
    val large by model.largeText.collectAsStateWithLifecycle()
    val cards by model.cards.collectAsStateWithLifecycle()
    val saved by model.saved.collectAsStateWithLifecycle()
    val recent by model.recent.collectAsStateWithLifecycle()
    val searches by model.searches.collectAsStateWithLifecycle()
    val loading by model.loading.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val isDark = theme == "Oscuro" || (theme == "Sistema" && isSystemInDarkTheme())
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }
    MaterialTheme(colorScheme = if (isDark) dark else light) {
        CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * if (large) 1.2f else 1f)) {
            val nav = rememberNavController()
            val entry by nav.currentBackStackEntryAsState()
            val route = entry?.destination?.route ?: "Inicio"
            val currentTab = tabs.any { it.first == route }
            val title = when (route) {
                "Inicio" -> "Survival Atlas"
                "category/{id}" -> categories[entry?.arguments?.getString("id")].orEmpty()
                "card/{id}" -> "Ficha de campo"
                else -> route
            }
            val open: (String) -> Unit = { nav.navigate(it) { launchSingleTop = true } }
            val openCard: (Card) -> Unit = { open("card/${it.id}") }
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(title, maxLines = 2) },
                        navigationIcon = {
                            if (!currentTab) IconButton(onClick = { nav.navigateUp() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Atrás")
                            }
                        },
                        actions = {
                            if (currentTab) IconButton(onClick = { open("Ajustes") }) {
                                Icon(Icons.Default.Settings, "Ajustes")
                            }
                        }
                    )
                },
                bottomBar = {
                    if (currentTab) NavigationBar {
                        tabs.forEach { (name, icon) ->
                            NavigationBarItem(selected = route == name, onClick = {
                                nav.navigate(name) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }, icon = { Icon(icon, null) }, label = { Text(name, maxLines = 2) })
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                    error?.let {
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(it.message, Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                            if (it.canReload) {
                                TextButton(onClick = model::load) { Text("Reintentar") }
                            } else {
                                TextButton(onClick = { model.error.value = null }) { Text("Cerrar") }
                            }
                        }
                    }
                    NavHost(nav, startDestination = "Inicio", modifier = Modifier.weight(1f)) {
                        composable("Inicio") {
                            val latest = recent.firstNotNullOfOrNull { id -> cards.find { it.id == id } }
                            FieldList {
                                item { Landscape() }
                                item { Text("Manual de campo", style = MaterialTheme.typography.headlineLarge) }
                                item { Text("Biblioteca y herramientas disponibles sin conexión.") }
                                item { FilledTonalButton(onClick = { open("Buscar") }) { Text("Buscar fichas") } }
                                item { EmergencyButton { open("Emergencias") } }
                                latest?.let { card ->
                                    item { Heading("Continuar leyendo") }
                                    item { CardRow(card) { openCard(card) } }
                                }
                                item { Heading("Categorías") }
                                items(categories.entries.take(4).toList()) { (id, name) ->
                                    CategoryTile(id, name, cards.count { it.category == id }) { open("category/$id") }
                                }
                                item { TextButton(onClick = { open("Explorar") }) { Text("Ver las 16 categorías") } }
                            }
                        }
                        composable("Explorar") { Explore(cards, open) }
                        composable("Buscar") {
                            Browse(cards, true, openCard, loading, searches = searches, recordSearch = model::recordSearch)
                        }
                        composable("category/{id}") { back ->
                            val id = back.arguments?.getString("id")
                            Browse(cards.filter { it.category == id }, false, openCard, loading,
                                categories[id]?.let { "Fichas de campo de ${it.lowercase()}." })
                        }
                        composable("card/{id}") { back ->
                            val id = back.arguments?.getString("id")
                            val card = cards.find { it.id == id }
                            if (card != null) {
                                LaunchedEffect(card.id) { model.record(card.id) }
                                Detail(card, card.id in saved, { model.save(card.id, card.id !in saved) }, cards, openCard)
                            } else if (!loading) Text("Ficha no disponible.", Modifier.padding(16.dp))
                        }
                        composable("Guardados") {
                            val favorites = cards.filter { it.id in saved }
                            val readings = recent.mapNotNull { id -> cards.find { it.id == id } }
                            FieldList {
                                item { Heading("Favoritos") }
                                if (favorites.isEmpty()) item { Text("Guarda una ficha para encontrarla aquí.") }
                                items(favorites, key = { "saved-${it.id}" }) { CardRow(it) { openCard(it) } }
                                item { Heading("Lecturas recientes") }
                                if (readings.isEmpty()) item { Text("Puedes activar el historial desde Ajustes.") }
                                items(readings, key = { "recent-${it.id}" }) { CardRow(it) { openCard(it) } }
                                if (readings.isNotEmpty()) item {
                                    TextButton(onClick = model::clearHistory) { Text("Borrar historial") }
                                }
                            }
                        }
                        composable("Herramientas") { ToolIndex(open) }
                        composable("Brújula") { CompassScreen() }
                        composable("Posición") { PositionScreen() }
                        composable("Linterna") { TorchScreen() }
                        composable("Lista de equipo") { KitScreen(model) }
                        composable("Emergencias") { EmergencyScreen() }
                        composable("Ajustes") { Settings(model) }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FieldList(content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

@Composable internal fun Heading(text: String) = Text(text, style = MaterialTheme.typography.titleLarge)

@Composable
private fun Landscape() {
    Canvas(Modifier.fillMaxWidth().height(148.dp).background(Color(0xFF304B3F), MaterialTheme.shapes.large)) {
        drawCircle(Color(0xFFDBBB77), size.minDimension * .14f, Offset(size.width * .76f, size.height * .28f))
        listOf(Color(0xFF627F6B), Color(0xFF456250), Color(0xFF263D32)).forEachIndexed { index, color ->
            val trail = Path()
            trail.moveTo(size.width * .03f, size.height * .89f)
            trail.lineTo(size.width * .24f, size.height * (.34f + index * .11f))
            trail.lineTo(size.width * .44f, size.height * (.71f + index * .03f))
            trail.lineTo(size.width * .63f, size.height * (.42f + index * .13f))
            trail.lineTo(size.width * .97f, size.height * .89f)
            trail.close()
            drawPath(trail, color)
        }
    }
}

@Composable
private fun CategoryTile(id: String, name: String, count: Int, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 88.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CatalogMark(id)
            Text(name, style = MaterialTheme.typography.titleMedium)
            Text(if (count == 1) "1 ficha" else "$count fichas", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun Explore(cards: List<Card>, open: (String) -> Unit) {
    var grid by rememberSaveable { mutableStateOf(true) }
    LazyVerticalGrid(
        columns = if (grid) GridCells.Adaptive(144.dp) else GridCells.Fixed(1),
        contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                FilledTonalButton(onClick = { open("Buscar") }) { Text("Buscar y filtrar fichas") }
                TextButton(onClick = { grid = !grid }) { Text(if (grid) "Vista de lista" else "Vista de cuadrícula") }
            }
        }
        items(categories.entries.toList(), key = { it.key }) { (id, name) ->
            CategoryTile(id, name, cards.count { it.category == id }) { open("category/$id") }
        }
    }
}

@Composable
private fun CardRow(card: Card, open: () -> Unit) {
    val data = remember(card) { card.details() }
    ElevatedCard(onClick = open, modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp)) {
        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CatalogMark(card.category)
            Column {
                Text(card.title, style = MaterialTheme.typography.titleMedium)
                val demo = if (data.getString("reviewStatus") == "draft") " · Demo sin revisar" else ""
                val duration = if (data.isNull("minutes")) "" else " · ${data.getInt("minutes")} min"
                Text("${data.getString("difficulty")}$duration$demo")
            }
        }
    }
}

@Composable
private fun Browse(
    cards: List<Card>,
    search: Boolean,
    open: (Card) -> Unit,
    loading: Boolean,
    description: String? = null,
    searches: List<String> = emptyList(),
    recordSearch: (String) -> Unit = {}
) {
    val focus = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    var difficulty by rememberSaveable { mutableStateOf("") }
    var environment by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("") }
    val indexed = remember(cards) { cards.map { it to it.details() } }
    val results = remember(indexed, query, difficulty, environment, type) {
        indexed.filter { (card, data) ->
            val words = listOf(card.title, data.getString("summary"), categories[card.category].orEmpty()) +
                data.getJSONArray("aliases").strings() + data.getJSONArray("tags").strings()
            matches(query, words.joinToString(" ")) &&
                (difficulty.isEmpty() || data.getString("difficulty") == difficulty) &&
                (environment.isEmpty() || environment in data.getJSONArray("environments").strings()) &&
                (type.isEmpty() || data.getString("type") == type)
        }.map { it.first }
    }
    FieldList {
        description?.let { item { Text(it) } }
        if (search) item {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Buscar por palabra") },
                leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { recordSearch(query); focus.clearFocus() }))
        }
        if (search && query.isBlank() && searches.isNotEmpty()) item {
            FilterMenu("Búsquedas recientes", "", searches) { query = it }
        }
        item { FilterMenu("Dificultad", difficulty, indexed.map { it.second.getString("difficulty") }, { difficulty = it }) }
        item { FilterMenu("Entorno", environment, indexed.flatMap { it.second.getJSONArray("environments").strings() }, { environment = it }) }
        item { FilterMenu("Tipo", type, indexed.map { it.second.getString("type") }, { type = it }) }
        if (results.isEmpty() && !loading) item { Text("No hay fichas para esta selección.") }
        items(results, key = Card::id) { card ->
            CardRow(card) {
                if (search) recordSearch(query)
                open(card)
            }
        }
    }
}

@Composable
private fun FilterMenu(label: String, value: String, choices: List<String>, select: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("$label · ${value.ifEmpty { "Todos" }}")
        }
        DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
            (listOf("") + choices.distinct().sorted()).forEach {
                DropdownMenuItem(text = { Text(it.ifEmpty { "Todos" }) }, onClick = { select(it); expanded = false })
            }
        }
    }
}

@Composable
private fun Detail(card: Card, saved: Boolean, toggle: () -> Unit, cards: List<Card>, open: (Card) -> Unit) {
    val data = remember(card) { card.details() }
    val warnings = data.getJSONArray("warnings").strings()
    val equipment = data.getJSONArray("materials").strings()
    val sources = data.getJSONArray("sources").objects()
    val ids = data.getJSONArray("relatedIds").strings()
    val context = androidx.compose.ui.platform.LocalContext.current
    FieldList {
        item { CatalogMark(card.category, Modifier.size(56.dp)) }
        item { Text(card.title, style = MaterialTheme.typography.headlineMedium) }
        if (data.getString("reviewStatus") == "draft") item {
            Text("Demo sin revisar", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium)
        }
        item { Text("Dificultad · ${data.getString("difficulty")}") }
        if (!data.isNull("minutes")) item { Text("Duración aproximada · ${data.getInt("minutes")} min") }
        item { Button(onClick = toggle) { Text(if (saved) "Quitar de favoritos" else "Guardar ficha") } }
        item { Heading("Objetivo"); Text(data.getString("objective")) }
        if (equipment.isNotEmpty()) item { Heading("Equipo"); equipment.forEach { Text(it) } }
        if (warnings.isNotEmpty()) item {
            Heading("Precauciones")
            warnings.forEach { Text(it, color = MaterialTheme.colorScheme.error) }
        }
        item {
            Heading("Guía de campo")
            data.getJSONArray("steps").objects().forEachIndexed { index, step -> Text("${index + 1}. ${step.getString("text")}") }
        }
        item { Heading("Límites"); Text(data.getString("limitations")) }
        item {
            Heading("Fuentes y revisión")
            if (sources.isEmpty()) Text("Pendientes de revisión editorial.")
            sources.forEach { source ->
                TextButton(onClick = {
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(source.getString("url")))
                    runCatching { context.startActivity(intent) }
                }) { Text(source.getString("title")) }
            }
            if (!data.isNull("revisionDate")) Text(data.getString("revisionDate"))
        }
        items(cards.filter { it.id in ids }) { CardRow(it) { open(it) } }
    }
}

@Composable
private fun Settings(model: AtlasModel) {
    val theme by model.theme.collectAsStateWithLifecycle()
    val history by model.history.collectAsStateWithLifecycle()
    val large by model.largeText.collectAsStateWithLifecycle()
    var confirm by rememberSaveable { mutableStateOf(false) }
    FieldList {
        item { Heading("Apariencia") }
        item { FilterMenu("Tema", theme, listOf("Sistema", "Claro", "Oscuro")) { model.setTheme(it.ifEmpty { "Sistema" }) } }
        item { ToggleRow("Texto ampliado", large, model::setLargeText) }
        item { Heading("Privacidad") }
        item { Text("Las fichas y los datos de uso se quedan en el dispositivo. Las coordenadas se muestran durante la consulta.") }
        item { ToggleRow("Historial de lecturas y búsquedas", history, model::setHistory) }
        if (history) item { TextButton(onClick = model::clearHistory) { Text("Borrar historial") } }
        item { TextButton(onClick = { confirm = true }) { Text("Borrar datos locales") } }
        item { Heading("Acerca de") }
        item { Text("Versión 0.1.0 · Español\nLas fuentes y el estado editorial aparecen en cada ficha.\nIlustraciones de interfaz originales de Survival Atlas.") }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false }, title = { Text("¿Borrar datos locales?") },
        text = { Text("Se borrarán los favoritos, las lecturas y los ajustes.") },
        confirmButton = { TextButton(onClick = { model.clearLocal(); confirm = false }) { Text("Borrar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } }
    )
}

@Composable
internal fun ToggleRow(text: String, checked: Boolean, changed: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(checked, role = Role.Switch, onValueChange = changed),
        verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f))
        Switch(checked, onCheckedChange = null, modifier = Modifier.padding(start = 12.dp))
    }
}
