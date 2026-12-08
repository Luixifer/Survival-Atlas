package com.lusanstudios.survivalatlas.data

private val searchSeparators = Regex("[^\\p{L}\\p{N}]+")
internal fun searchPhrase(value: String): String =
    normalized(value).replace(searchSeparators, " ").trim()

internal fun searchTerms(query: String): List<String> =
    searchPhrase(query).split(' ').filter(String::isNotEmpty).distinct()

/** Blank queries preserve catalogue order. Punctuation alone is not a search term. */
fun Entry.searchMatches(query: String): Boolean {
    if (query.isBlank()) return true
    val terms = searchTerms(query)
    if (terms.isEmpty()) return false
    val index = searchPhrase(searchText)
    return terms.all(index::contains)
}

/** Relevance is local and deterministic. Ties retain the supplied catalogue order. */
fun List<Entry>.rankedSearch(query: String): List<Entry> {
    if (query.isBlank()) return this
    val phrase = searchPhrase(query)
    val terms = searchTerms(query)
    if (terms.isEmpty()) return emptyList()
    return mapNotNull { entry ->
        val index = searchPhrase(entry.searchText)
        if (!terms.all(index::contains)) return@mapNotNull null
        val title = searchPhrase(entry.title)
        val summary = searchPhrase(entry.summary)
        val titleWords = title.split(' ').toSet()
        val indexWords = index.split(' ').toSet()
        val tier = when {
            title == phrase -> 4
            (" " + title + " ").contains(" " + phrase + " ") -> 3
            terms.all { it in titleWords } -> 2
            terms.all(title::contains) -> 1
            else -> 0
        }
        val score = tier * 1000 +
            terms.count { it in titleWords }.coerceAtMost(20) * 20 +
            terms.count(summary::contains).coerceAtMost(20) * 5 +
            terms.count { it in indexWords }.coerceAtMost(20)
        entry to score
    }.sortedByDescending { it.second }.map { it.first }
}
