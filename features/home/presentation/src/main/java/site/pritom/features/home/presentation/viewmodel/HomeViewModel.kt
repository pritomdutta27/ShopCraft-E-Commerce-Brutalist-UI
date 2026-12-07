package site.pritom.features.home.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import site.prito.dutta.core.common.NetworkResult
import site.pritom.features.home.domain.model.Product
import site.pritom.features.home.domain.usecase.GetCategoryUseCase
import site.pritom.features.home.domain.usecase.GetProductListUseCase
import site.pritom.features.home.presentation.state.ProductListUiState
import javax.inject.Inject
import kotlin.collections.plus
import kotlin.time.Duration.Companion.milliseconds

/** Created by Pritom Dutta on 1/10/26 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getProductListUseCase: GetProductListUseCase,
    private val getCategoryUseCase: GetCategoryUseCase,
) : ViewModel() {

    private val _productCategory = MutableStateFlow(ProductListUiState())
    val productCategory = _productCategory.asStateFlow()

    val products: Flow<PagingData<Product>> =
        getProductListUseCase()
            .cachedIn(viewModelScope)

    val totalCount: StateFlow<Int> = getProductListUseCase.getTotalLoadedListItem()


    fun getCategory() {
        viewModelScope.launch {
            when (val res = getCategoryUseCase()) {
                is NetworkResult.Error -> {

                }

                is NetworkResult.Success -> {
                    _productCategory.update { it.copy(productCategory = res.data + it.productCategory) }
                }
            }
        }
    }

    fun selectCategoryFilter(indexFilter: Int) {
        _productCategory.update { currentState ->
            val updatedList = currentState.productCategory.mapIndexed { index, category ->
                if (index == indexFilter) {
                    // Toggle selection for clicked category
                    category.copy(isSelected = !category.isSelected)
                } else {
                    // Deselect all other categories (Single selection)
                    category.copy(isSelected = false)
                }
            }
            currentState.copy(productCategory = updatedList)
        }
    }


}