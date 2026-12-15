package site.pritom.features.home.data.mapper

import dev.pritom.paging.offset.OffsetPage
import site.prito.dutta.core.common.ext.firstLetterCapitalize
import site.pritom.features.home.data.model.ProductDto
import site.pritom.features.home.data.model.ResponseProductList
import site.pritom.features.home.domain.model.Product

/** Created by Pritom Dutta on 1/10/26 */

fun ProductDto.toDomainProduct(): Product {
    return Product(
        id = id,
        title = title,
        brand = brand ?: category.firstLetterCapitalize(),
        productImage = thumbnail,
        price = price,
        afterDiscountPrice = "%.2f".format(price - (price * (discountPercentage / 100))),
        totalComment = reviews.size,
        rating = rating,
        discountPercentage = discountPercentage,
        stock = stock,
        isAvailabilityProduct = availabilityStatus,
    )
}

fun ResponseProductList.toOffsetPage(): OffsetPage<Product> {

    return OffsetPage(
        items = products.map {
            it.toDomainProduct()
        },
        total = total
    )
}