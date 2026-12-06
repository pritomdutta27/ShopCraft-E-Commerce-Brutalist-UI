package site.pritom.features.home.data.repository

import site.prito.dutta.core.common.NetworkResult
import site.pritom.features.home.data.datasource.ProductRemoteDataSource
import site.pritom.features.home.data.mapper.toDomainCategory
import site.pritom.features.home.domain.model.Category
import site.pritom.features.home.domain.repository.ProductCategoryRepository
import site.pritom.network.utils.map
import site.pritom.network.utils.safeApiCall
import javax.inject.Inject

class ProductCategoryRepositoryImp @Inject constructor(private val remoteDataSource: ProductRemoteDataSource) :
    ProductCategoryRepository {

    override suspend fun getProductCategories(): NetworkResult<List<Category>> {
        return safeApiCall { remoteDataSource.getProductCategories() }
            .map { dtoList -> dtoList.map { category -> category.toDomainCategory() } }
    }
}