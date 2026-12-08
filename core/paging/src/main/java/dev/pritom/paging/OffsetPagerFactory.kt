package dev.pritom.paging

import androidx.paging.Pager
import androidx.paging.PagingConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class OffsetPagerFactory @Inject constructor() {

    fun <T : Any> create(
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

    private companion object {
        const val DEFAULT_PAGE_SIZE = 20
        const val DEFAULT_PREFETCH_DISTANCE = 5
    }
}