package dev.pritom.paging

data class OffsetPage<T : Any>(
    val items: List<T>,
    val total: Int
)