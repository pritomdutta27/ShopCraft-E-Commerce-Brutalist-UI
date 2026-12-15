package dev.pritom.paging.offset

/**
 * Loads up to `limit` items starting at the zero-based item `offset`.
 *
 * Return items in a consistent order across requests and include the full result count in
 * [OffsetPage.total]. A short, nonempty page can be followed by another request at
 * `offset + items.size`. Return an empty page to signal the end of the result set.
 * Throw request failures so Paging can expose them as load errors and retry the load.
 */
typealias OffsetPageLoader<T> = suspend (
    limit: Int,
    offset: Int
) -> OffsetPage<T>