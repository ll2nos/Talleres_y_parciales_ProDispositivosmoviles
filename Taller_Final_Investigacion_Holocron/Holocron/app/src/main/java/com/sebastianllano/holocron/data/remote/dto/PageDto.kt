package com.sebastianllano.holocron.data.remote.dto

// next viene en null cuando ya no hay más páginas
data class PageDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
