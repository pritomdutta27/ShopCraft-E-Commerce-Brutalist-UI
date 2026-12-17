package dev.pritom.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import dev.pritom.paging.offset.OffsetPagingSource
import dev.pritom.paging.pagebase.PageBasePage
import dev.pritom.paging.pagebase.PageBasePagingSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.fail

class PageBasePagingSourceTest {

    @Test
    fun `initial refresh starts at zero and publishes total`() = runTest {
        val totals = mutableListOf<Int>()
        val dataList = listOf("a", "b", "c", "d")

        val source = PageBasePagingSource(
            loadPage = { limit, page ->
                assertEquals(4, limit)
                assertEquals(0, page)
                PageBasePage(dataList, totalPage = 3, totalItems = 10)
            },
            onTotalLoaded = { totals.add(it) }
        )

        val result = source.load(
            PagingSource.LoadParams.Refresh(
                key = 0,
                loadSize = 4,
                placeholdersEnabled = false
            )
        )

        assertEquals(
            PagingSource.LoadResult.Page(
                dataList,
                prevKey = null,
                nextKey = 1
            ),
            result
        )
        assertEquals(listOf(10), totals)
    }

    @Test
    fun `append returns correct previous and next page keys`() = runTest {
        val dataList = listOf("a", "b")

        val source = PageBasePagingSource(
            loadPage = { limit, page ->
                assertEquals(5, limit)
                assertEquals(2, page)
                PageBasePage(dataList, totalPage = 3, totalItems = 10)
            }
        )
        val result = source.load(
            PagingSource.LoadParams.Append(
                key = 2,
                loadSize = 5,
                placeholdersEnabled = false
            )
        )

        assertEquals(
            PagingSource.LoadResult.Page(
                dataList,
                prevKey = 1,
                nextKey = 3
            ),
            result
        )
    }

    @Test
    fun `append stop exactly at the page`() = runTest {
        val dataList = listOf("a", "b")
        val source = PageBasePagingSource(
            loadPage = { _, _ ->
                PageBasePage(dataList, 3, 5)
            }
        )
        val result = source.load(
            PagingSource.LoadParams.Append(
                key = 3,
                loadSize = 5,
                placeholdersEnabled = false
            )
        )

        assertEquals(
            PagingSource.LoadResult.Page(
                dataList,
                prevKey = 2,
                nextKey = null
            ),
            result
        )
    }

    // pageNumber > page total
    @Test
    fun `append preserves returned items when they exceed the reported total page`() = runTest {
        val dataList = listOf("e", "f")

        val source = PageBasePagingSource(
            loadPage = { _, _ ->
                PageBasePage(dataList, 2, 4)
            }
        )
        val result = source.load(
            PagingSource.LoadParams.Append(
                key = 3,
                loadSize = 2,
                placeholdersEnabled = false
            )
        )

        assertEquals(
            PagingSource.LoadResult.Page(
                dataList,
                prevKey = 2,
                nextKey = null
            ),
            result
        )
    }

    @Test
    fun `empty append terminates even when the reported total is higher`() = runTest {
        val dataList = emptyList<String>()

        val source = PageBasePagingSource(
            loadPage = { _, _ ->
                PageBasePage(items = emptyList<String>(), totalPage = 4, totalItems = 10)
            }
        )
        val result = source.load(
            PagingSource.LoadParams.Append(
                key = 2,
                loadSize = 5,
                placeholdersEnabled = false
            )
        )

        assertEquals(
            PagingSource.LoadResult.Page(
                data = dataList,
                prevKey = 1,
                nextKey = null
            ),
            result
        )
    }

    @Test
    fun `loader failure preserves exception and does not publish a total`() = runTest {
        val failure = IllegalStateException("load failed")
        val totals = mutableListOf<Int>()
        val source = PageBasePagingSource<String>(
            loadPage = { _, _ -> throw failure },
            onTotalLoaded = {totals.add(it)}
        )
        val result = source.load(
            PagingSource.LoadParams.Refresh(
                key = 0,
                loadSize = 5,
                placeholdersEnabled = false
            )
        )

        assertSame(failure, (result as PagingSource.LoadResult.Error).throwable)
        assertEquals(emptyList<Int>(), totals)
    }

    @Test
    fun `loader cancellation propagates without publishing a total`() = runTest {
        val failure = CancellationException("load cancel")

        val source = PageBasePagingSource<String>(
            loadPage = {_,_->
                throw failure
            },
            onTotalLoaded = {
                fail("Cancelled loads must not publish a total")
            }
        )

        try {
            source.load(
                PagingSource.LoadParams.Refresh(
                    key = 0,
                    loadSize = 5,
                    placeholdersEnabled = false
                )
            )
            fail("Expected load to throw a CancellationException")
        } catch (e: CancellationException){
            assertSame(failure, e)
        }
    }

    @Test
    fun `refresh returns the page containing the anchor position`() {
        val source = PageBasePagingSource<String>(
            loadPage = { _, _ -> error("Unexpected load") }
        )
        val state = PagingState<Int, String>(
            pages = listOf(
                LoadResult.Page(
                    data = listOf("e", "f"),
                    prevKey = 4,
                    nextKey = 6
                )
            ),
            anchorPosition = 1,
            config = PagingConfig(
                pageSize = 2,
                enablePlaceholders = false
            ),
            leadingPlaceholderCount = 0
        )

        assertEquals(5, source.getRefreshKey(state))
    }

}