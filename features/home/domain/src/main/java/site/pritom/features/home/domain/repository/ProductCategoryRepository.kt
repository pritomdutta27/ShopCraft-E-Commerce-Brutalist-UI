package site.pritom.features.home.domain.repository

import site.prito.dutta.core.common.NetworkResult
import site.pritom.features.home.domain.model.Category

interface ProductCategoryRepository {

    suspend fun getProductCategories(): NetworkResult<List<Category>>
}