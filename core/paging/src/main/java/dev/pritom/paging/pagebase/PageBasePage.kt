package dev.pritom.paging.pagebase

/**
 * One slice of an offset-paginated result set.
 *
 * @property items Items returned for the requested offset, in result order.
 * @property total Total number of items matching the request across all pages.
 */
data class PageBasePage<T : Any>(
    val items: List<T>,
    val totalPage: Int,
    val totalItems: Int,
)