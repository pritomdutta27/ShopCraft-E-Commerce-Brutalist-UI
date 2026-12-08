package site.pritom.features.home.presentation.state

import site.pritom.features.home.domain.model.Category

/** Created by Pritom Dutta on 5/10/26 */
data class ProductListUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val isAnyProductCategorySelected: Boolean = false,
    val productCategory: List<Category> = emptyList()
)
