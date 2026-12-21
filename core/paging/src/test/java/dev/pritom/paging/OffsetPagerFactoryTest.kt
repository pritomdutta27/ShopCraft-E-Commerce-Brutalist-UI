package dev.pritom.paging

import androidx.paging.LoadState
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import dev.pritom.paging.offset.OffsetPage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test
/** Created by Pritom Dutta on 17/12/26 */
@OptIn(ExperimentalCoroutinesApi::class)
class OffsetPagerFactoryTest {
    private val factory = PagerFactory()

   /* Verify that creating a session does not trigger a request and that
      collecting it starts the initial load with default parameters.
    */
    @Test
    fun `session loads lazily and uses the default initial limit`() = runTest {
        val requests = mutableListOf<Request>()
        val session = factory.createOffsetBase  { limit, offset ->
            requests.add(Request(limit, offset))
            OffsetPage(emptyList<Int>(), total = 0)
        }

        assertNull(session.total.value)
        assertEquals(emptyList<Request>(), requests)

        val presenter = collect(session)

        assertEquals(listOf(Request(limit = 20, offset = 0)), requests)
        assertEquals(0, session.total.value)
        assertEquals(emptyList<Int>(), presenter.snapshot().items)
    }

    @Test
    fun `item access appends with configured limit and updates total without placeholders`() = runTest {
        val requests = mutableListOf<Request>()
        val session = factory.createOffsetBase(pageSize = 2, initialLoadSize = 3, prefetchDistance = 1) { limit, offset ->
            requests.add(Request(limit, offset))
            when (offset) {
                0 -> OffsetPage(listOf(0, 1, 2), total = 8)
                3 -> OffsetPage(listOf(3, 4), total = 5)
                else -> error("Unexpected offset: $offset")
            }
        }
        val presenter = collect(session)

        assertEquals(listOf(Request(limit = 3, offset = 0)), requests)
        assertEquals(3, presenter.size)
        assertEquals(8, session.total.value)

        assertEquals(1, presenter[1])
        runCurrent()
        assertEquals(listOf(Request(limit = 3, offset = 0)), requests)

        assertEquals(2, presenter[2])
        runCurrent()
        assertEquals(listOf(Request(limit = 3, offset = 0), Request(limit = 2, offset = 3)), requests)
        assertEquals(listOf(0, 1, 2, 3, 4), presenter.snapshot().items)
        assertEquals(5, session.total.value)
        assertEquals(LoadState.NotLoading(endOfPaginationReached = true), presenter.loadStateFlow.value?.append)
    }

    @Test
    fun `retry after initial failure loads the same offset and publishes total`() = runTest {
        val failure = IllegalStateException("temporary load failure")
        val requests = mutableListOf<Request>()
        val session = factory.createOffsetBase(pageSize = 2) { limit, offset ->
            requests.add(Request(limit, offset))
            if (requests.size == 1) throw failure
            OffsetPage(listOf(7), total = 1)
        }
        val presenter = collect(session)

        assertSame(failure, (presenter.loadStateFlow.value?.refresh as LoadState.Error).error)
        assertNull(session.total.value)

        presenter.retry()
        runCurrent()

        assertEquals(List(2) { Request(limit = 2, offset = 0) }, requests)
        assertEquals(listOf(7), presenter.snapshot().items)
        assertEquals(1, session.total.value)
    }

    @Test
    fun `refresh restarts at zero and leaves other sessions independent`() = runTest {
        val requests = mutableListOf<Request>()
        val session = factory.createOffsetBase(pageSize = 2, prefetchDistance = 1) { limit, offset ->
            requests.add(Request(limit, offset))
            when (requests.size) {
                1 -> OffsetPage(listOf(0, 1), total = 3)
                2 -> OffsetPage(listOf(2), total = 3)
                else -> OffsetPage(listOf(9), total = 1)
            }
        }
        val otherSession = factory.createOffsetBase { _, _ -> OffsetPage(listOf(8), total = 1) }
        val presenter = collect(session)
        val otherPresenter = collect(otherSession)

        assertEquals(1, presenter[1])
        runCurrent()
        assertEquals(2, presenter[2])
        assertEquals(3, session.total.value)
        assertEquals(1, otherSession.total.value)

        presenter.refresh()
        runCurrent()

        assertEquals(listOf(Request(2, 0), Request(2, 2), Request(2, 0)), requests)
        assertEquals(listOf(9), presenter.snapshot().items)
        assertEquals(1, session.total.value)
        assertEquals(listOf(8), otherPresenter.snapshot().items)
        assertEquals(1, otherSession.total.value)
    }

    private fun TestScope.collect(session: PagingSession<Int>): PagingDataPresenter<Int> {
        val presenter = object : PagingDataPresenter<Int>(StandardTestDispatcher(testScheduler)) {
            override suspend fun presentPagingDataEvent(event: PagingDataEvent<Int>) = Unit
        }
        backgroundScope.launch {
            session.data.collectLatest { presenter.collectFrom(it) }
        }
        runCurrent()
        return presenter
    }

    private data class Request(val limit: Int, val offset: Int)
}
