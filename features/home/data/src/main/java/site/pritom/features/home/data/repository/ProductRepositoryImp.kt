package site.pritom.features.home.data.repository

import dev.pritom.paging.OffsetPagerFactory
import dev.pritom.paging.PagingSession
import site.pritom.features.home.data.datasource.ProductRemoteDataSource
import site.pritom.features.home.data.mapper.toOffsetPage
import site.pritom.features.home.domain.model.Product
import site.pritom.features.home.domain.model.ProductQuery
import site.pritom.features.home.domain.repository.ProductRepository
import site.pritom.network.utils.getOrThrow
import site.pritom.network.utils.safeApiCall
import javax.inject.Inject

/** Created by Pritom Dutta on 1/10/26
 * https://codewithmandyal.medium.com/implementing-paging-3-with-clean-architecture-mvvm-hilt-coroutines-and-jetpack-compose-in-ea7f068d483d
 * */

class ProductRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProductRemoteDataSource,
    private val pagerFactory: OffsetPagerFactory
) : ProductRepository {

    override fun getProducts(
        query: ProductQuery
    ): PagingSession<Product> {

        return pagerFactory.create { limit, offset ->

            safeApiCall {
                when (query) {

                    ProductQuery.All ->
                        remoteDataSource.getProductList(
                            limit = limit,
                            skip = offset
                        )

                    is ProductQuery.ByCategory ->
                        remoteDataSource.getProductsByCategory(
                            category = query.category,
                            limit = limit,
                            skip = offset
                        )
                }

            }.getOrThrow().toOffsetPage()
        }
    }
}