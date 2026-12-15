package dev.pritom.paging.offset

/**
 * One slice of an offset-paginated result set.
 *
 * @property items Items returned for the requested offset, in result order.
 * @property total Total number of items matching the request across all pages.
 */
data class OffsetPage<T : Any>(
    val items: List<T>,
    val total: Int
)