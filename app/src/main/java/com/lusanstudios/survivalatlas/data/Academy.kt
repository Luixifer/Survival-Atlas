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
)
internal val academyQuestionIds = academyModules.flatMap { it.questions }.map { it.id }.toSet()
internal fun academyRecordCorrect(previous: Set<String>, questionId: String): Set<String> =
    if (questionId in academyQuestionIds) previous + questionId else previous
