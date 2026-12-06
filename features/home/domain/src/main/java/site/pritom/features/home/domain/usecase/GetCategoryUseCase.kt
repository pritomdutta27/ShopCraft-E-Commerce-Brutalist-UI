package site.pritom.features.home.domain.usecase

import site.pritom.features.home.domain.repository.ProductCategoryRepository
import javax.inject.Inject

class GetCategoryUseCase @Inject constructor(
    private val productCategoryRepository: ProductCategoryRepository
) {

    suspend operator fun invoke() = productCategoryRepository.getProductCategories()
}