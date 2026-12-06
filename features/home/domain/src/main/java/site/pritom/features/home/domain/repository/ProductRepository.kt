package site.pritom.features.home.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import site.pritom.features.home.domain.model.Product

/** Created by Pritom Dutta on 1/10/26 */
interface ProductRepository {

    val onTotalLoaded: StateFlow<Int>
    fun getProducts(): Flow<PagingData<Product>>
}