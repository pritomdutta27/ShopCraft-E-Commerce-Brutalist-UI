package site.pritom.features.home.data.model.category


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductCategoryModel(
    @SerialName("name")
    val name: String,
    @SerialName("slug")
    val slug: String,
    @SerialName("url")
    val url: String
)