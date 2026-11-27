package com.example.strangerdirectory

private val searchWord = Regex("[\\p{L}\\p{N}]+")

internal fun searchDirectory(entities: List<StrangerEntity>, query: String): List<StrangerEntity> {
    val terms = searchWord.findAll(query.normalizedForSearch()).map { it.value }.toList()
    if (terms.isEmpty()) return entities

    return entities.filter { entity ->
        val searchableText = "${entity.name} ${entity.role}".normalizedForSearch()
        terms.all { searchableText.contains(it) }
    }
}

private fun String.normalizedForSearch(): String = lowercase().replace('ё', 'е')
