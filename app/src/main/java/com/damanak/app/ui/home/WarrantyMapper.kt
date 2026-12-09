package com.damanak.app.ui.home

import com.damanak.app.data.local.entity.Warranty
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

fun Warranty.toWarrantyItem(storeName: String?): WarrantyItem {
    val purchaseLocalDate = Instant.ofEpochMilli(purchaseDate)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
    val expiryLocalDate = Instant.ofEpochMilli(expiryDate)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()

    return WarrantyItem(
        id = warrantyId.toString(),
        productName = productName,
        storeName = storeName ?: "",
        purchaseDate = purchaseLocalDate,
        expiryDate = expiryLocalDate
    )
}
