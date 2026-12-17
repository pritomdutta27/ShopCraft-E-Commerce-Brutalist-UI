package dev.pritom.paging.pagebase

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlin.coroutines.cancellation.CancellationException

/**
 * A page-index based [PagingSource] whose keys are page numbers (0-indexed or 1-indexed).
 *
 * @param loadPage Loads a page slice for a requested page number and page size limit.
 * @param onTotalLoaded Receives the reported total item count after each successful loader call.
 */
class PageBasePagingSource <T : Any>(
    private val loadPage: PageBasePageLoader<T>,
    private val onTotalLoaded: (Int) -> Unit = {}
) : PagingSource<Int, T>() {

    /**
     * Requests [LoadParams.loadSize] items for the page number in [LoadParams.key], defaulting to page 0.
     *
     * The next key increments the page index by 1. An empty page or reaching [PageBasePage.totalPage]
     * ends pagination. Load failures produce [LoadResult.Error], and coroutine cancellation propagates to the caller.
     */
    override suspend fun load(
        params: LoadParams<Int>
    ): LoadResult<Int, T> {

        val pageNumber = params.key ?: STARTING_PAGE_INDEX
        val limit = params.loadSize

        return try {

            val page = loadPage(limit, pageNumber)

            val endOfPaginationReached =
                page.items.isEmpty() || pageNumber >= (page.totalPage - 1)

            onTotalLoaded(page.totalItems)

            LoadResult.Page(
                data = page.items,
                prevKey = if (pageNumber <= STARTING_PAGE_INDEX) {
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

    /**
     * Returns the closest page key to resume pagination from when data is refreshed or invalidated.
     */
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