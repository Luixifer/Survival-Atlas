package com.lusanstudios.survivalatlas.data

/** Explicit opt-in suggestions only. Never change a query or return fuzzy matches automatically. */
internal fun List<Entry>.spellingSuggestions(query: String): List<String> {
    val terms = searchTerms(query)
    if (terms.size != 1 || terms[0].length !in 4..32) return emptyList()
    val term = terms[0]
    if (any { it.searchMatches(query) }) return emptyList()
    return asSequence()
        .flatMap { searchTerms(it.title).asSequence() }
        .distinct()
        .filter { it.length >= 4 && singleEditApart(term, it) }
        .sorted()
        .filter { candidate -> any { it.searchMatches(candidate) } }
        .take(3)
        .toList()
}

/** One insertion, deletion, substitution or adjacent transposition; bounded cost. */
private fun singleEditApart(a: String, b: String): Boolean {
    if (a == b || kotlin.math.abs(a.length - b.length) > 1) return false
    if (a.length == b.length) {
        val differences = a.indices.filter { a[it] != b[it] }
        return differences.size == 1 || (differences.size == 2 &&
            differences[1] == differences[0] + 1 &&
            a[differences[0]] == b[differences[1]] &&
            a[differences[1]] == b[differences[0]])
    }
    val shorter = if (a.length < b.length) a else b
    val longer = if (a.length > b.length) a else b
    var i = 0
    var j = 0
    var skipped = false
    while (i < shorter.length && j < longer.length) {
        if (shorter[i] == longer[j]) { i++; j++ }
        else {
            if (skipped) return false
            skipped = true
            j++
        }
    }
    return true
}
