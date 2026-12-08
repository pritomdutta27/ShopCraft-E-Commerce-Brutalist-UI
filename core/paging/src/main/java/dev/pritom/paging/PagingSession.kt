package dev.pritom.paging

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

data class PagingSession<T : Any>(
    val data: Flow<PagingData<T>>,
    val total: StateFlow<Int?>
)