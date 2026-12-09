package com.lusanstudios.survivalatlas.data

/** Original, low-risk training prototypes. Not reviewed survival protocols. Debug only in UI. */
internal data class AcademyQuestion(
    val id: String, val prompt: String, val options: List<String>,
    val correct: Int, val explanation: String,
) {
    init { require(options.size >= 2 && correct in options.indices && options.distinct().size == options.size) }
    fun isCorrect(answer: Int) = answer == correct
}
internal data class AcademyModule(
    val id: String, val title: String, val summary: String, val category: String,
    val questions: List<AcademyQuestion>,
) {
    fun completed(correctIds: Set<String>) = questions.count { it.id in correctIds }
}
internal val academyModules = listOf(
    AcademyModule("prepare", "Organiza tu salida", "Practica la planificación y el uso de listas.", "equipment", listOf(
        AcademyQuestion("prepare_01_v1", "¿Qué diferencia hay entre una lista de equipo y una marca de material preparado?",
            listOf("Son lo mismo", "La lista reúne elementos; la marca registra los que ya has preparado", "La marca sustituye al material"),
            1, "La lista organiza el material y las marcas registran tu avance; conviene comprobar físicamente lo que llevas."),
        AcademyQuestion("prepare_02_v1", "Quieres reutilizar una lista sin perder la original. ¿Qué función de Survival Atlas puedes utilizar?",
            listOf("Duplicar la lista", "Borrar los datos locales", "Cambiar el tema"),
            0, "Duplicar conserva el material de la lista original y crea otra lista con marcas independientes."),
        AcademyQuestion("prepare_03_v1", "Una ficha propone varios materiales. ¿Cómo puedes organizarlos para una salida?",
            listOf("Marcar todos sin comprobarlos", "Guardar únicamente una captura", "Añadir los materiales pertinentes a tu lista y comprobarlos"),
            2, "Una lista personal permite decidir qué material necesitas y comprobarlo sin confundir una lista con una garantía de preparación.")
    )),
    AcademyModule("observe", "Observación de campo", "Entrena la descripción y el registro de lo observado.", "tracking", listOf(
        AcademyQuestion("observe_01_v1", "¿Cuál de estos apuntes distingue mejor una observación de una interpretación?",
            listOf("Sin duda era un lobo", "Vi una huella con cuatro marcas; desconozco la especie", "Seguro que el animal pasó hoy"),
            1, "Describir los rasgos visibles y expresar la incertidumbre evita convertir una hipótesis en un hecho."),
        AcademyQuestion("observe_02_v1", "¿Qué dato ayuda a comparar el tamaño aparente de dos fotografías de rastros?",
            listOf("El nombre del archivo", "El brillo de la pantalla", "Una referencia de escala documentada"),
            2, "Una referencia de escala ayuda a interpretar medidas; no confirma por sí sola la identidad de una especie."),
        AcademyQuestion("observe_03_v1", "Si no has podido identificar un rastro, ¿cómo lo registrarías?",
            listOf("Identidad sin confirmar y descripción de lo observado", "El nombre de la especie más conocida", "Una identificación inventada"),
            0, "Un registro de incertidumbre es útil y evita atribuir al rastro una identidad que no se ha comprobado.")
    )),
    AcademyModule("atlas", "Domina Survival Atlas", "Aprende a consultar la biblioteca y distinguir sus estados.", "navigation", listOf(
        AcademyQuestion("atlas_01_v1", "¿Qué indica la etiqueta «Demo / no revisada»?",
            listOf("Una ficha certificada", "Una instrucción de emergencia aprobada", "Un borrador pendiente de revisión"),
            2, "Los borradores no constituyen instrucciones aprobadas. El estado editorial distingue la demostración del contenido revisado."),
        AcademyQuestion("atlas_02_v1", "¿Qué ocurre al guardar una nota personal en una ficha?",
            listOf("Se modifica el contenido editorial", "La nota queda como apunte personal independiente", "Se publica automáticamente"),
            1, "Las notas personales se guardan en el dispositivo y no modifican el texto editorial de las fichas."),
        AcademyQuestion("atlas_03_v1", "¿Qué debes entender por una sugerencia ortográfica del buscador?",
            listOf("Una alternativa de escritura que puedes elegir", "Una identificación de una especie", "Un diagnóstico médico"),
            0, "El buscador sugiere términos para consultar. Una sugerencia no certifica identidades ni sustituye una valoración profesional.")
    )),
    AcademyModule("library", "Explora tu biblioteca", "Encuentra, guarda y consulta fichas con autonomía.", "knots", listOf(
        AcademyQuestion("library_01_v1", "¿Qué función permite recuperar una ficha sin volver a buscarla?",
            listOf("Cambiar el brillo", "Añadirla a favoritos", "Borrar el historial"), 1,
            "Los favoritos ofrecen acceso directo a las fichas que has elegido guardar."),
        AcademyQuestion("library_02_v1", "Si el dibujo de una ficha es pequeño, ¿qué puedes hacer cuando tiene visor?",
            listOf("Abrir la ilustración y ampliarla", "Cambiar la fecha del móvil", "Eliminar la ficha"), 0,
            "El visor permite ampliar y desplazar una ilustración disponible sin cambiar su contenido."),
        AcademyQuestion("library_03_v1", "¿Dónde puedes consultar los materiales propuestos en una ficha?",
            listOf("Solo en ajustes", "En el marcador telefónico", "En el apartado de equipo de la ficha"), 2,
            "El apartado de equipo recoge los materiales de esa ficha. Elige únicamente los pertinentes para tu lista.")
    )),
    AcademyModule("instruments", "Conoce tus instrumentos", "Interpreta las etiquetas y límites de las herramientas del móvil.", "weather", listOf(
        AcademyQuestion("instruments_01_v1", "¿Qué significa que la brújula muestre «Sin rumbo disponible»?",
            listOf("El rumbo es cero grados", "No hay una lectura utilizable en ese momento", "El teléfono apunta al norte"), 1,
            "La ausencia de lectura no es una dirección. No debes interpretarla como un rumbo de cero grados."),
        AcademyQuestion("instruments_02_v1", "¿Qué dato del panel de posición describe cuánto tiempo ha pasado desde la lectura?",
            listOf("La antigüedad de la lectura", "El tema de la aplicación", "El nombre del instrumento"), 0,
            "La antigüedad permite distinguir cuándo se obtuvo la lectura, no garantiza que siga representando la posición actual."),
        AcademyQuestion("instruments_03_v1", "¿Qué ofrece el barómetro de Survival Atlas?",
            listOf("Una alerta oficial de tormentas", "Un pronóstico garantizado", "Una lectura de presión ambiente si hay sensor"), 2,
            "El instrumento muestra presión del sensor y una referencia relativa opcional; no predice el tiempo.")
    )),
    AcademyModule("organize", "Prepara tu biblioteca offline", "Practica organización de notas, listas y recursos.", "shelter", listOf(
        AcademyQuestion("organize_01_v1", "¿Cómo compruebas si una lista nueva contiene lo que necesitas?",
            listOf("Revisando sus elementos antes de marcar los preparados", "Dando por completa cualquier plantilla", "Eligiendo el título más largo"), 0,
            "Las plantillas son puntos de partida; la revisión personal permite adaptar sus elementos."),
        AcademyQuestion("organize_02_v1", "¿Qué distingue un apunte personal de una ficha editorial?",
            listOf("El apunte cambia las fuentes de la ficha", "El apunte es independiente y se guarda localmente", "El apunte se publica al guardarlo"), 1,
            "Las notas personales no alteran las fichas ni se publican automáticamente."),
        AcademyQuestion("organize_03_v1", "¿Qué es útil comprobar antes de salir sin conexión?",
            listOf("Solo el color de la portada", "Que se borren todos los favoritos", "Que las fichas y herramientas que necesitas se abran"), 2,
            "Una comprobación previa ayuda a detectar qué recursos están disponibles localmente.")
    )),
)
internal val academyQuestionIds = academyModules.flatMap { it.questions }.map { it.id }.toSet()
internal fun academyRecordCorrect(previous: Set<String>, questionId: String): Set<String> =
    if (questionId in academyQuestionIds) previous + questionId else previous

/** Stable original indexes; ignore invalid or repeated input from a previous round. */
internal fun academyReviewIndexes(questionCount: Int, missed: IntArray): IntArray =
    missed.filter { it in 0 until questionCount }.distinct().toIntArray()
