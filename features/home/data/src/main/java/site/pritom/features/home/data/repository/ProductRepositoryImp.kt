package site.pritom.features.home.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import site.pritom.features.home.data.datasource.ProductRemoteDataSource
import site.pritom.features.home.data.paging.ProductsPagingSource
import site.pritom.features.home.domain.model.Product
import site.pritom.features.home.domain.repository.ProductRepository
import javax.inject.Inject

/** Created by Pritom Dutta on 1/10/26
 * https://codewithmandyal.medium.com/implementing-paging-3-with-clean-architecture-mvvm-hilt-coroutines-and-jetpack-compose-in-ea7f068d483d
 * */

class ProductRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProductRemoteDataSource,
    ) : ProductRepository {

    private val _totalCount = MutableStateFlow(0)
    override val onTotalLoaded: StateFlow<Int> = _totalCount


    override fun getProducts(): Flow<PagingData<Product>> {
        return Pager(
            config = PagingConfig(pageSize = 20,
                prefetchDistance = 5),
            pagingSourceFactory = {
                ProductsPagingSource(
                    remoteDataSource,
                    onTotalLoaded = { total->
                        _totalCount.value = total
                    }
                )
            },
        ).flow
    }
}