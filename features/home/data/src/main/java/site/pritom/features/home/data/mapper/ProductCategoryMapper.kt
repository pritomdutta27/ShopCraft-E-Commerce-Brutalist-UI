package site.pritom.features.home.data.mapper

import site.pritom.features.home.data.model.category.ProductCategoryDTO
import site.pritom.features.home.domain.model.Category


fun ProductCategoryDTO.toDomainCategory(): Category{
    return Category(
        name = name,
        slug = slug
    )
}