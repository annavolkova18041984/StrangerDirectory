package com.example.strangerdirectory

data class StrangerEntity(
    val id: Int,
    val name: String,
    val role: String,
    val isMonster: Boolean,
    val description: String = "Данные засекречены лабораторией Хоукинса.",
    val imageRes: Int? = null,
    val imageUrl: String? = null,
    val audioResId: Int? = null,
    // По умолчанию ставим "Мужчина", а женщинам и монстрам пропишем отдельно
    val gender: String = "Мужчина"
) {
    val imageModel: Any? get() = imageRes ?: imageUrl
}
