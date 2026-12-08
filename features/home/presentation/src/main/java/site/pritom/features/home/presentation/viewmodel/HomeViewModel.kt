package site.pritom.features.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.pritom.paging.PagingSession
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import site.prito.dutta.core.common.NetworkResult
import site.pritom.features.home.domain.model.Product
import site.pritom.features.home.domain.model.ProductQuery
import site.pritom.features.home.domain.usecase.GetCategoryUseCase
import site.pritom.features.home.domain.usecase.GetProductListUseCase
import site.pritom.features.home.presentation.state.ProductListUiState
import javax.inject.Inject

/** Created by Pritom Dutta on 8/12/26 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getProductListUseCase: GetProductListUseCase,
    private val getCategoryUseCase: GetCategoryUseCase,
) : ViewModel() {

    private data class ProductPagingState(
        val query: ProductQuery,
        val session: PagingSession<Product>
    )

    private val _pagingState = MutableStateFlow(
        ProductPagingState(
            query = ProductQuery.All,
            session = getProductListUseCase()
        )
    )

    private val _categoryState = MutableStateFlow(
        ProductListUiState()
    )

    val products = _pagingState
        .flatMapLatest { it.session.data }
        .cachedIn(viewModelScope)

    val total = _pagingState
        .flatMapLatest { it.session.total }
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            null
        )

    val productCategory = combine(
        _categoryState,
        _pagingState
    ) { state, paging ->

        val selectedSlug =
            (paging.query as? ProductQuery.ByCategory)?.category

        state.copy(
            productCategory = state.productCategory.map { category ->
                category.copy(
                    isSelected = category.slug == selectedSlug
                )
            },
            isAnyProductCategorySelected = selectedSlug != null
        )

    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ProductListUiState()
    )

    fun getCategory() {
        viewModelScope.launch {

            when (val result = getCategoryUseCase()) {

                is NetworkResult.Success -> {
                    _categoryState.update {
                        it.copy(productCategory = result.data)
                    }
                }

                is NetworkResult.Error -> {
                    // Update your category error state.
                }
            }
        }
    }

    fun selectCategoryFilter(slug: String?) {

        val currentQuery = _pagingState.value.query

        val selectedQuery = slug
            ?.let { ProductQuery.ByCategory(it) }
            ?: ProductQuery.All

        val nextQuery = if (currentQuery == selectedQuery) {
            ProductQuery.All
        } else {
            selectedQuery
        }

        updateQuery(nextQuery)
    }

    private fun updateQuery(query: ProductQuery) {

        if (_pagingState.value.query == query) return

        _pagingState.value = ProductPagingState(
            query = query,
            session = getProductListUseCase(query)
        )
    }
}