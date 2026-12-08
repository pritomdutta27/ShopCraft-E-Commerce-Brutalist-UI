package dev.pritom.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlin.coroutines.cancellation.CancellationException


class OffsetPagingSource<T : Any>(
    private val loadPage: OffsetPageLoader<T>,
    private val onTotalLoaded: (Int) -> Unit = {}
) : PagingSource<Int, T>() {

    override suspend fun load(
        params: LoadParams<Int>
    ): LoadResult<Int, T> {

        val offset = params.key ?: STARTING_OFFSET
        val limit = params.loadSize

        return try {

            val page = loadPage(limit, offset)

            val nextOffset = offset + page.items.size

            val endOfPaginationReached =
                page.items.isEmpty() ||
                        nextOffset >= page.total

            onTotalLoaded(page.total)

            LoadResult.Page(
                data = page.items,
                prevKey = null,
                nextKey = if (endOfPaginationReached) {
                    null
                } else {
                    nextOffset
                }
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(
        state: PagingState<Int, T>
    ): Int? = null

    private companion object {
        const val STARTING_OFFSET = 0
    }
}