package dev.pritom.paging.pagebase

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlin.coroutines.cancellation.CancellationException

class PageBasePagingSource <T : Any>(
    private val loadPage: PageBasePageLoader<T>,
    private val onTotalLoaded: (Int) -> Unit = {}
) : PagingSource<Int, T>() {

    /**
     * Requests [LoadParams.loadSize] items from the offset in [LoadParams.key], which defaults to zero.
     *
     * The next key advances by the number of items returned. An empty page or a next offset at
     * or beyond the reported total ends pagination. Load failures produce [LoadResult.Error],
     * and coroutine cancellation propagates to the caller.
     */
    override suspend fun load(
        params: LoadParams<Int>
    ): LoadResult<Int, T> {

        val pageNumber = params.key ?: STARTING_PAGE_INDEX
        val limit = params.loadSize

        return try {

            val page = loadPage(limit, pageNumber)


            val endOfPaginationReached =
                page.items.isEmpty() ||
                        pageNumber >= page.totalPage

            onTotalLoaded(page.totalItems)

            LoadResult.Page(
                data = page.items,
                prevKey = if (pageNumber == STARTING_PAGE_INDEX) {
                    null
                } else {
                    pageNumber - 1
                },
                nextKey = if (endOfPaginationReached) {
                    null
                } else {
                    pageNumber + 1
                }
            )

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }
    private companion object {
        const val STARTING_PAGE_INDEX = 0
    }
}