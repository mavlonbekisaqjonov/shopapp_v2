package com.example.shopapp.DTO

import com.example.shopapp.enum.OrderStatus
import com.example.shopapp.enum.PaymentMethod
import com.example.shopapp.enum.PaymentStatus
import java.math.BigDecimal
import java.util.*

data class UserCreateRequest(
    val username: String, val fullName: String, val email: String, val address: String?
)

data class UserUpdateRequest(
    val username: String?, val fullName: String?, val email: String?, val address: String?
)

data class UserResponse(
    val id: Long,
    val username: String,
    val fullName: String,
    val email: String,
    val address: String?,
    val createdDate: Date,
    val modifiedDate: Date?
)

data class CategoryCreateRequest(
    val name: String, val description: String?
)

data class CategoryUpdateRequest(
    val name: String?, val description: String?
)

data class CategoryResponse(
    val id: Long, val name: String, val description: String?, val createdDate: Date, val modifiedDate: Date?
)

data class ProductCreateRequest(
    val name: String, val description: String?, val price: BigDecimal, val stockCount: Int, val categoryId: Long
)

data class ProductUpdateRequest(
    val name: String?, val description: String?, val price: BigDecimal?, val stockCount: Int?, val categoryId: Long?
)

data class ProductResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val price: BigDecimal,
    val stockCount: Int,
    val category: CategoryResponse,
    val createdDate: Date,
    val modifiedDate: Date?
)

data class OrderItemRequest(
    val productId: Long, val quantity: Int
)

data class OrderCreateRequest(
    val userId: Long, val items: List<OrderItemRequest>, val paymentMethod: PaymentMethod
)

data class OrderItemResponse(
    val id: Long,
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: BigDecimal,
    val totalPrice: BigDecimal
)

data class OrderResponse(
    val id: Long,
    val userId: Long,
    val username: String,
    val status: OrderStatus,
    val totalAmount: BigDecimal,
    val items: List<OrderItemResponse>,
    val createdDate: Date,
    val modifiedDate: Date?
)

data class PaymentResponse(
    val id: Long,
    val orderId: Long,
    val userId: Long,
    val paymentMethod: PaymentMethod,
    val amount: BigDecimal,
    val status: PaymentStatus,
    val createdDate: Date
)

data class UserOrderStatsResponse(
    val userId: Long, val username: String, val totalOrders: Int, val totalAmount: BigDecimal
)

data class ProductOrderStatsResponse(
    val productId: Long,
    val productName: String,
    val totalQuantity: Int,
    val orderCount: Int,
    val totalAmount: BigDecimal
)

data class TimeRangeStatsResponse(
    val products: List<ProductOrderStatsResponse>, val totalAmount: BigDecimal
)

data class ProductUserStatsResponse(
    val productId: Long, val productName: String, val uniqueUsersCount: Int
)