package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Order
import com.example.data.model.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val stock: Int,
    val imagesJson: String, // Stored as comma-separated or JSON array string
    val categoryId: String,
    val vendorId: String
) {
    fun toDomain(): Product {
        return Product(
            id = id,
            title = title,
            description = description,
            price = price,
            stock = stock,
            images = if (imagesJson.isBlank()) emptyList() else imagesJson.split(";;;"),
            categoryId = categoryId,
            vendorId = vendorId
        )
    }

    companion object {
        fun fromDomain(product: Product): ProductEntity {
            return ProductEntity(
                id = product.id,
                title = product.title,
                description = product.description,
                price = product.price,
                stock = product.stock,
                imagesJson = product.images.joinToString(";;;"),
                categoryId = product.categoryId,
                vendorId = product.vendorId
            )
        }
    }
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val totalAmount: Double,
    val paymentStatus: String,
    val paymentMethod: String,
    val orderStatus: String,
    val createdAt: String
) {
    fun toDomain(): Order {
        return Order(
            id = id,
            customerId = customerId,
            totalAmount = totalAmount,
            paymentStatus = paymentStatus,
            paymentMethod = paymentMethod,
            orderStatus = orderStatus,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(order: Order): OrderEntity {
            return OrderEntity(
                id = order.id,
                customerId = order.customerId,
                totalAmount = order.totalAmount,
                paymentStatus = order.paymentStatus,
                paymentMethod = order.paymentMethod,
                orderStatus = order.orderStatus,
                createdAt = order.createdAt
            )
        }
    }
}
