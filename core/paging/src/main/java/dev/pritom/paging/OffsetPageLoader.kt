package dev.pritom.paging

typealias OffsetPageLoader<T> = suspend (
    limit: Int,
    offset: Int
) -> OffsetPage<T>