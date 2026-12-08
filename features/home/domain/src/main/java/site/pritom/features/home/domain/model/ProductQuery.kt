package site.pritom.features.home.domain.model

sealed interface ProductQuery {

    data object All : ProductQuery

    data class ByCategory(val category: String) : ProductQuery
}