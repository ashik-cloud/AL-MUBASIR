package com.example.repository

import com.example.data.database.OrderDao
import com.example.data.database.OrderEntity
import com.example.data.database.ProductDao
import com.example.data.model.Order
import com.example.data.model.Product
import com.example.data.network.ApiConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

data class CartItem(
    val product: Product,
    val quantity: Int
)

sealed class PlaceOrderResult {
    data class Success(
        val order: Order,
        val message: String,
        val paymentUrl: String
    ) : PlaceOrderResult()

    data class Error(val errorMessage: String) : PlaceOrderResult()
}

class CommerceRepository(
    private val productDao: ProductDao? = null,
    private val orderDao: OrderDao? = null
) {
    val apiEndpointOrders = ApiConfig.ENDPOINT_ORDERS

    suspend fun placeOrder(
        customerId: String,
        cartItems: List<CartItem>,
        paymentMethod: String
    ): PlaceOrderResult = withContext(Dispatchers.IO) {
        try {
            var totalBill = 0.0

            // Step 1: Check product stock & calculate total bill
            for (item in cartItems) {
                val dbProduct = productDao?.getProductById(item.product.id)?.toDomain() ?: item.product
                if (dbProduct.stock < item.quantity) {
                    return@withContext PlaceOrderResult.Error("${dbProduct.title} is out of stock / غير متوفر في المخزون")
                }
                totalBill += (dbProduct.price * item.quantity)
            }

            // Step 2: Create new order entity with Pending payment and Processing status
            val newOrder = Order(
                id = UUID.randomUUID().toString(),
                customerId = customerId,
                totalAmount = totalBill,
                paymentStatus = "Pending",
                paymentMethod = paymentMethod,
                orderStatus = "Processing"
            )

            orderDao?.insertOrder(OrderEntity.fromDomain(newOrder))

            // Step 3: Decrease stock for purchased products
            for (item in cartItems) {
                productDao?.decreaseStock(item.product.id, item.quantity)
            }

            // Step 4: Generate payment URL session link for redirect
            val paymentUrl = "${ApiConfig.BASE_URL}/pay/session/${newOrder.id}?method=$paymentMethod&amount=$totalBill"

            return@withContext PlaceOrderResult.Success(
                order = newOrder,
                message = "Order placed successfully! / تم إنشاء الطلب بنجاح",
                paymentUrl = paymentUrl
            )
        } catch (e: Exception) {
            return@withContext PlaceOrderResult.Error("Server error occurred. Please try again. / حدث خطأ في الخادم، يرجى المحاولة مرة أخرى.")
        }
    }
}
