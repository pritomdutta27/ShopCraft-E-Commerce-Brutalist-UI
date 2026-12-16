package dev.pritom.paging.offset

import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlin.coroutines.cancellation.CancellationException


/**
 * Offset Paging forward-only [PagingSource] whose keys are zero-based item offsets.
 *
 * @param loadPage Loads the slice for a requested size and offset.
 * @param onTotalLoaded Receives the reported total after each successful loader call,
 *     including empty pages.
 */
class OffsetPagingSource<T : Any>(
    private val loadPage: OffsetPageLoader<T>,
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

    /** Returns `null` so each refresh starts at offset zero, regardless of the current anchor. */
    override fun getRefreshKey(
        state: PagingState<Int, T>
    ): Int? = null

    private companion object {
        const val STARTING_OFFSET = 0
    }
}