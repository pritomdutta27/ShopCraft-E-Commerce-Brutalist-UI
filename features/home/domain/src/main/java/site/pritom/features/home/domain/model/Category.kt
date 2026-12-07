package site.pritom.features.home.domain.model

data class Category(
    val name: String,
    val slug: String,
    val isSelected: Boolean = false,
)