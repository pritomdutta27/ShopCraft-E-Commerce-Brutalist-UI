package site.pritom.features.home.domain.repository

import dev.pritom.paging.PagingSession
import site.pritom.features.home.domain.model.Product
import site.pritom.features.home.domain.model.ProductQuery

/** Created by Pritom Dutta on 1/10/26 */
interface ProductRepository {

    fun getProducts(
        query: ProductQuery
    ): PagingSession<Product>
}