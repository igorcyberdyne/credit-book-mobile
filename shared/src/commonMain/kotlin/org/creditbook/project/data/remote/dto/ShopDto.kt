package org.creditbook.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ShopDto(
    val uuid: String,
    val name: String,
    val address: String?,
    val postalCode: String?,
    val city: String?,
    val country: String?,
    val phone: String?,
    val currency: String?
)

@Serializable
data class UpdateShopCommand(
    val shopName: String,
    val address: String? = null,
    val postalCode: String? = null,
    val city: String? = null,
    val shopPhone: String? = null
)