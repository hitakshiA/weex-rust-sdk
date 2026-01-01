package com.shoppy.kmp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val title: String = "",
    val link: String = "",
    val source: String = "",
    val price: String = "",
    val rating: Float? = null,
    val ratingCount: Int? = null,
    @SerialName("imageUrl")
    val imageUrl: String = "",
    val delivery: String? = null
)

@Serializable
data class ShoppingSearchResponse(
    val shopping: List<ShoppingResult> = emptyList()
)

@Serializable
data class ShoppingResult(
    val title: String = "",
    val link: String = "",
    val source: String = "",
    val price: String = "",
    val rating: Float? = null,
    val ratingCount: Int? = null,
    val imageUrl: String = "",
    val delivery: String? = null
) {
    fun toProduct(): Product = Product(
        title = title,
        link = link,
        source = source,
        price = price,
        rating = rating,
        ratingCount = ratingCount,
        imageUrl = imageUrl,
        delivery = delivery
    )
}
