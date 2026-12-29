package dev.pritom.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import dev.pritom.paging.offset.OffsetPage
import dev.pritom.paging.offset.OffsetPagingSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.fail
import org.junit.Test

/*
* Short page means the API returns fewer items than requested.
* */
/** Created by Pritom Dutta on 17/12/26 */
class OffsetPagingSourceTest {
    @Test
    fun `initial refresh starts at zero and publishes total`() = runTest {
        val totals = mutableListOf<Int>()
        val source = OffsetPagingSource(
            loadPage = { limit, offset ->
                assertEquals(4, limit)
                assertEquals(0, offset)
                OffsetPage(listOf("a", "b", "c", "d"), total = 10)
            },
            onTotalLoaded = { totals.add(it) }
        )

        val result = source.load(LoadParams.Refresh(key = null, loadSize = 4, placeholdersEnabled = false))

        assertEquals(LoadResult.Page(listOf("a", "b", "c", "d"), prevKey = null, nextKey = 4), result)
        assertEquals(listOf(10), totals)
    }

    /*
    * A short page should advance the offset by the number of items received,
    * not the requested page size, to avoid skipping items.
    * */
    @Test
    fun `short append advances by items received instead of requested size`() = runTest {
        val source = OffsetPagingSource(loadPage = { limit, offset ->
            assertEquals(5, limit)
            assertEquals(8, offset)
            OffsetPage(listOf("i", "j"), total = 20)
        })

        val result = source.load(LoadParams.Append(key = 8, loadSize = 5, placeholdersEnabled = false))

        assertEquals(LoadResult.Page(listOf("i", "j"), prevKey = null, nextKey = 10), result)
    }

    @Test
    fun `keyed refresh forwards supplied offset`() = runTest {
        val source = OffsetPagingSource(loadPage = { limit, offset ->
            assertEquals(2, limit)
            assertEquals(6, offset)
            OffsetPage(listOf("g", "h"), total = 11)
        })

        val result = source.load(LoadParams.Refresh(key = 6, loadSize = 2, placeholdersEnabled = false))

        assertEquals(LoadResult.Page(listOf("g", "h"), prevKey = null, nextKey = 8), result)
    }

    @Test
    fun `append stops exactly at the reported total`() = runTest {
        val source =
            OffsetPagingSource(loadPage = { _, _ -> OffsetPage(listOf("e", "f"), total = 6) })

        val result = source.load(LoadParams.Append(key = 4, loadSize = 2, placeholdersEnabled = false))

        assertEquals(LoadResult.Page<Int, String>(listOf("e", "f"), prevKey = null, nextKey = null), result)
    }

    @Test
    fun `append preserves returned items when they exceed the reported total`() = runTest {
        val source =
            OffsetPagingSource(loadPage = { _, _ -> OffsetPage(listOf("e", "f"), total = 5) })

        val result = source.load(LoadParams.Append(key = 4, loadSize = 2, placeholdersEnabled = false))

        assertEquals(LoadResult.Page<Int, String>(listOf("e", "f"), prevKey = null, nextKey = null), result)
    }

    @Test
    fun `empty append terminates even when the reported total is higher`() = runTest {
        val totals = mutableListOf<Int>()
        val source = OffsetPagingSource(
            loadPage = { _, _ -> OffsetPage(emptyList<String>(), total = 10) },
            onTotalLoaded = { totals.add(it) }
        )

        val result = source.load(LoadParams.Append(key = 4, loadSize = 2, placeholdersEnabled = false))

        assertEquals(LoadResult.Page<Int, String>(emptyList(), prevKey = null, nextKey = null), result)
        assertEquals(listOf(10), totals)
    }

    @Test
    fun `loader failure preserves exception and does not publish a total`() = runTest {
        val failure = IllegalStateException("load failed")
        val totals = mutableListOf<Int>()
        val source = OffsetPagingSource<String>(
            loadPage = { _, _ -> throw failure },
            onTotalLoaded = { totals.add(it) }
        )

        val result = source.load(LoadParams.Refresh(key = null, loadSize = 2, placeholdersEnabled = false))

        assertSame(failure, (result as LoadResult.Error).throwable)
        assertEquals(emptyList<Int>(), totals)
    }

    @Test
    fun `loader cancellation propagates without publishing a total`() = runTest {
        val cancellation = CancellationException("load cancelled")
        val source = OffsetPagingSource<String>(
            loadPage = { _, _ -> throw cancellation },
            onTotalLoaded = { fail("Cancelled loads must not publish a total") }
        )

        try {
            source.load(LoadParams.Refresh(key = null, loadSize = 2, placeholdersEnabled = false))
            fail("Expected loader cancellation to propagate")
        } catch (actual: CancellationException) {
            assertSame(cancellation, actual)
        }
    }

    @Test
    fun `refresh restarts from zero even with an anchor in a loaded page`() {
        val source = OffsetPagingSource<String>(loadPage = { _, _ -> error("Unexpected load") })
        val state = PagingState<Int, String>(
            pages = listOf(LoadResult.Page(listOf("e", "f"), prevKey = null, nextKey = 6)),
            anchorPosition = 1,
            config = PagingConfig(pageSize = 2, enablePlaceholders = false),
            leadingPlaceholderCount = 0
        )

        assertNull(source.getRefreshKey(state))
    }
}
