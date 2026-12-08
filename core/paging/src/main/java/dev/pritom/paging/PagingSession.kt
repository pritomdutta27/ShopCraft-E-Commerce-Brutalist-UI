package dev.pritom.paging

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * A paged result stream and its associated total for one query.
 *
 * @property data Cold flow of Paging generations. Use `cachedIn` with a lifecycle-owned
 *     coroutine scope when multiple collectors need to share the same paging stream.
 * @property total Latest full result count reported by the loader. Starts as `null` and
 *     retains its value until another successful load reports a count. Collecting this flow
 *     alone does not trigger a load.
 */
data class PagingSession<T : Any>(
    val data: Flow<PagingData<T>>,
    val total: StateFlow<Int?>
)