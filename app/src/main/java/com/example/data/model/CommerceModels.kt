package com.example.data.model

import java.util.UUID

data class Product(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val price: Double,
    val stock: Int,
    val images: List<String> = emptyList(),
    val categoryId: String,
    val vendorId: String
)

data class Order(
    val id: String = UUID.randomUUID().toString(),
    val customerId: String,
    val totalAmount: Double,
    val paymentStatus: String, // Paid / Pending / COD
    val paymentMethod: String, // Mada / Apple Pay / Tabby / Tamara
    val orderStatus: String, // Processing / Shipped / Delivered
    val createdAt: String = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).format(java.util.Date())
)
