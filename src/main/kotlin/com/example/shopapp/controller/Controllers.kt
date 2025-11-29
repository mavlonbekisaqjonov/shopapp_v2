package com.example.shopapp.controller

import com.example.shopapp.DTO.*
import com.example.shopapp.enum.OrderStatus
import com.example.shopapp.service.CategoryService
import com.example.shopapp.service.OrderService
import com.example.shopapp.service.ProductService
import com.example.shopapp.service.UserService
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.*
import java.util.*

@RestController
@RequestMapping("/users")
class UserController(
    private val userService: UserService
) {
    @PostMapping
    fun create(@RequestBody request: UserCreateRequest): UserResponse = userService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody request: UserUpdateRequest): UserResponse =
        userService.update(id, request)

    @GetMapping("/{id}")
    fun getOne(@PathVariable id: Long): UserResponse = userService.getOne(id)

    @GetMapping
    fun getAll(pageable: Pageable): Page<UserResponse> = userService.getAll(pageable)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) {
        userService.delete(id)
    }
}

@RestController
@RequestMapping("/categories")
class CategoryController(
    private val categoryService: CategoryService
) {
    @PostMapping
    fun create(@RequestBody request: CategoryCreateRequest): CategoryResponse = categoryService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody request: CategoryUpdateRequest): CategoryResponse =
        categoryService.update(id, request)

    @GetMapping("/{id}")
    fun getOne(@PathVariable id: Long): CategoryResponse = categoryService.getOne(id)

    @GetMapping
    fun getAll(pageable: Pageable): Page<CategoryResponse> = categoryService.getAll(pageable)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) {
        categoryService.delete(id)
    }
}

@RestController
@RequestMapping("/products")
class ProductController(
    private val productService: ProductService
) {
    @PostMapping
    fun create(@RequestBody request: ProductCreateRequest): ProductResponse = productService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody request: ProductUpdateRequest): ProductResponse =
        productService.update(id, request)

    @GetMapping("/{id}")
    fun getOne(@PathVariable id: Long): ProductResponse = productService.getOne(id)

    @GetMapping
    fun getAll(pageable: Pageable): Page<ProductResponse> = productService.getAll(pageable)

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: Long) {
        productService.delete(id)
    }
}

@RestController
@RequestMapping("/orders")
class OrderController(
    private val orderService: OrderService
) {
    @PostMapping
    fun createOrder(@RequestBody request: OrderCreateRequest): OrderResponse = orderService.createOrder(request)

    @GetMapping("/user/{userId}")
    fun getUserOrders(@PathVariable userId: Long, pageable: Pageable): Page<OrderResponse> =
        orderService.getUserOrders(userId, pageable)

    @PutMapping("/{orderId}/cancel")
    fun cancelOrder(@PathVariable orderId: Long, @RequestParam userId: Long): OrderResponse =
        orderService.cancelOrder(orderId, userId)

    @PutMapping("/{orderId}/status")
    fun updateOrderStatus(
        @PathVariable orderId: Long, @RequestParam status: OrderStatus
    ): OrderResponse = orderService.updateOrderStatus(orderId, status)

    @GetMapping("/stats/user/{userId}/monthly")
    fun getMonthlyStats(
        @PathVariable userId: Long, @RequestParam year: Int, @RequestParam month: Int
    ): UserOrderStatsResponse = orderService.getMonthlyStats(userId, year, month)

    @GetMapping("/stats/user/{userId}/range")
    fun getTimeRangeStats(
        @PathVariable userId: Long,
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") startDate: Date,
        @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") endDate: Date
    ): TimeRangeStatsResponse = orderService.getTimeRangeStats(userId, startDate, endDate)

    @GetMapping("/stats/product/{productId}/users")
    fun getProductUserStats(@PathVariable productId: Long): ProductUserStatsResponse =
        orderService.getProductUserStats(productId)
}

@RestController
@RequestMapping("/payments")
class PaymentController(
    private val orderService: OrderService
) {
    @GetMapping("/user/{userId}")
    fun getUserPayments(@PathVariable userId: Long): List<PaymentResponse> = orderService.getUserPayments(userId)
}
