package dev.pritom.paging

import androidx.paging.Pager
import androidx.paging.PagingConfig
import dev.pritom.paging.offset.OffsetPageLoader
import dev.pritom.paging.offset.OffsetPagingSource
import dev.pritom.paging.pagebase.PageBasePageLoader
import dev.pritom.paging.pagebase.PageBasePagingSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * Creates independent Paging sessions for offset-based data sources.
 */
class PagerFactory @Inject constructor() {

    /**
     * Creates a session with forward pagination and placeholders disabled.
     * Paging starts loading when the session's data is collected and presented.
     *
     * @param pageSize Requested size for subsequent loads. Defaults to 20.
     * @param initialLoadSize Requested size for the initial load. Defaults to [pageSize].
     * @param prefetchDistance Number of items from the loaded edge at which Paging begins
     *     prefetching. Defaults to 5. Must be positive because placeholders are disabled.
     * @param loadPage Loader for the query and sort order associated with this session.
     * @return A session exposing paged items and the latest total reported by the loader.
     */
    fun <T : Any> createOffsetBase(
        pageSize: Int = DEFAULT_PAGE_SIZE,
        initialLoadSize: Int = pageSize,
        prefetchDistance: Int = DEFAULT_PREFETCH_DISTANCE,
        loadPage: OffsetPageLoader<T>
    ): PagingSession<T> {

        val total = MutableStateFlow<Int?>(null)

        val pagingFlow = Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = initialLoadSize,
                prefetchDistance = prefetchDistance,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                OffsetPagingSource(
                    loadPage = loadPage,
                    onTotalLoaded = { count ->
                        total.value = count
                    }
                )
            }
        ).flow

        return PagingSession(
            data = pagingFlow,
            total = total.asStateFlow()
        )
    }


    fun <T : Any> createPageBase(
        pageSize: Int = DEFAULT_PAGE_SIZE,
        initialLoadSize: Int = pageSize,
        prefetchDistance: Int = DEFAULT_PREFETCH_DISTANCE,
        loadPage: PageBasePageLoader<T>
    ): PagingSession<T> {

        val total = MutableStateFlow<Int?>(null)

        val pagingFlow = Pager(
            config = PagingConfig(
                pageSize = pageSize,
                initialLoadSize = initialLoadSize,
                prefetchDistance = prefetchDistance,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                PageBasePagingSource(
                    loadPage = loadPage,
                    onTotalLoaded = { count ->
                        total.value = count
                    }
                )
            }
        ).flow

        return PagingSession(
            data = pagingFlow,
            total = total.asStateFlow()
        )
    }

    private companion object {
        const val DEFAULT_PAGE_SIZE = 20
        const val DEFAULT_PREFETCH_DISTANCE = 5
    }
}