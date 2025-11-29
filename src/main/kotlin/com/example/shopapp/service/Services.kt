package com.example.shopapp.service

import com.example.shopapp.DTO.*
import com.example.shopapp.entity.*
import com.example.shopapp.enum.OrderStatus
import com.example.shopapp.enum.PaymentStatus
import com.example.shopapp.exception.*
import com.example.shopapp.repository.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.*

@Service
@Transactional(readOnly = true)
class UserService(
    private val userRepository: UserRepository
) {
    @Transactional
    fun create(request: UserCreateRequest): UserResponse {
        if (request.username.isBlank() || request.username.length < 3 || request.fullName.isBlank() || request.fullName.length < 3 || request.email.isBlank() || request.email.length < 5) {
            throw InvalidUserDataException()
        }

        if (userRepository.existsByUsernameAndDeletedFalse(request.username) || userRepository.existsByEmailAndDeletedFalse(
                request.email
            )
        ) {
            throw UserAlreadyExistsException()
        }

        val user = User(
            username = request.username, fullName = request.fullName, email = request.email, address = request.address
        )
        return userRepository.save(user).toResponse()
    }

    @Transactional
    fun update(id: Long, request: UserUpdateRequest): UserResponse {
        val user = userRepository.findByIdAndDeletedFalse(id) ?: throw UserNotFoundException()

        request.username?.let {
            if (it.isBlank() || it.length < 3) throw InvalidUserDataException()
            if (userRepository.existsByUsernameAndIdNotAndDeletedFalse(it, id)) {
                throw UserAlreadyExistsException()
            }
            user.username = it
        }
        request.fullName?.let {
            if (it.isBlank() || it.length < 3) throw InvalidUserDataException()
            user.fullName = it
        }
        request.email?.let {
            if (it.isBlank() || it.length < 5) throw InvalidUserDataException()
            if (userRepository.existsByEmailAndIdNotAndDeletedFalse(it, id)) {
                throw UserAlreadyExistsException()
            }
            user.email = it
        }
        request.address?.let { user.address = it }

        return userRepository.save(user).toResponse()
    }

    fun getOne(id: Long): UserResponse =
        userRepository.findByIdAndDeletedFalse(id)?.toResponse() ?: throw UserNotFoundException()

    fun getAll(pageable: Pageable): Page<UserResponse> =
        userRepository.findAllNotDeleted(pageable).map { it.toResponse() }

    @Transactional
    fun delete(id: Long) {
        userRepository.trash(id) ?: throw UserNotFoundException()
    }
}

@Service
@Transactional(readOnly = true)
class CategoryService(
    private val categoryRepository: CategoryRepository
) {
    @Transactional
    fun create(request: CategoryCreateRequest): CategoryResponse {
        if (request.name.isBlank()) throw InvalidCategoryDataException()

        val category = Category(name = request.name, description = request.description)
        return categoryRepository.save(category).toResponse()
    }

    @Transactional
    fun update(id: Long, request: CategoryUpdateRequest): CategoryResponse {
        val category = categoryRepository.findByIdAndDeletedFalse(id) ?: throw CategoryNotFoundException()

        request.name?.let {
            if (it.isBlank()) throw InvalidCategoryDataException()
            category.name = it
        }
        request.description?.let { category.description = it }

        return categoryRepository.save(category).toResponse()
    }

    fun getOne(id: Long): CategoryResponse =
        categoryRepository.findByIdAndDeletedFalse(id)?.toResponse() ?: throw CategoryNotFoundException()

    fun getAll(pageable: Pageable): Page<CategoryResponse> =
        categoryRepository.findAllNotDeleted(pageable).map { it.toResponse() }

    @Transactional
    fun delete(id: Long) {
        categoryRepository.trash(id) ?: throw CategoryNotFoundException()
    }
}

@Service
@Transactional(readOnly = true)
class ProductService(
    private val productRepository: ProductRepository, private val categoryRepository: CategoryRepository
) {
    @Transactional
    fun create(request: ProductCreateRequest): ProductResponse {
        if (request.name.isBlank()) throw InvalidProductDataException()
        if (request.price < BigDecimal.ZERO) throw InvalidProductDataException()
        if (request.stockCount < 0) throw InvalidProductDataException()

        val category =
            categoryRepository.findByIdAndDeletedFalse(request.categoryId) ?: throw CategoryNotFoundException()

        val product = Product(
            name = request.name,
            description = request.description,
            price = request.price,
            stockCount = request.stockCount,
            category = category
        )
        return productRepository.save(product).toResponse()
    }

    @Transactional
    fun update(id: Long, request: ProductUpdateRequest): ProductResponse {
        val product = productRepository.findByIdAndDeletedFalse(id) ?: throw ProductNotFoundException()

        request.name?.let {
            if (it.isBlank()) throw InvalidProductDataException()
            product.name = it
        }
        request.description?.let { product.description = it }
        request.price?.let {
            if (it < BigDecimal.ZERO) throw InvalidProductDataException()
            product.price = it
        }
        request.stockCount?.let {
            if (it < 0) throw InvalidProductDataException()
            product.stockCount = it
        }
        request.categoryId?.let {
            val category = categoryRepository.findByIdAndDeletedFalse(it) ?: throw CategoryNotFoundException()
            product.category = category
        }

        return productRepository.save(product).toResponse()
    }

    fun getOne(id: Long): ProductResponse =
        productRepository.findByIdAndDeletedFalse(id)?.toResponse() ?: throw ProductNotFoundException()

    fun getAll(pageable: Pageable): Page<ProductResponse> =
        productRepository.findAllNotDeleted(pageable).map { it.toResponse() }

    @Transactional
    fun delete(id: Long) {
        productRepository.trash(id) ?: throw ProductNotFoundException()
    }
}

@Service
@Transactional(readOnly = true)
class OrderService(
    private val orderRepository: OrderRepository,
    private val orderItemRepository: OrderItemRepository,
    private val productRepository: ProductRepository,
    private val userRepository: UserRepository,
    private val paymentRepository: PaymentRepository
) {
    @Transactional
    fun createOrder(request: OrderCreateRequest): OrderResponse {
        val user = userRepository.findByIdAndDeletedFalse(request.userId) ?: throw UserNotFoundException()
        if (request.items.isEmpty()) throw EmptyOrderItemsException()
        if (request.items.any { it.quantity <= 0 }) throw InvalidQuantityException()

        val productQuantityMap =
            request.items.groupBy { it.productId }.mapValues { (_, items) -> items.sumOf { it.quantity } }

        productQuantityMap.forEach { (productId, totalQuantity) ->
            val product = productRepository.findByIdAndDeletedFalse(productId) ?: throw ProductNotFoundException()
            if (product.stockCount < totalQuantity) throw InsufficientStockException()
        }

        val order = Order(user = user, status = OrderStatus.PENDING, totalAmount = BigDecimal.ZERO)
        val savedOrder = orderRepository.save(order)

        val orderItems = mutableListOf<OrderItem>()
        var totalAmount = BigDecimal.ZERO

        productQuantityMap.forEach { (productId, totalQuantity) ->
            val product = productRepository.findByIdAndDeletedFalse(productId)!!

            val itemTotal = product.price.multiply(BigDecimal(totalQuantity))
            totalAmount = totalAmount.add(itemTotal)

            product.stockCount -= totalQuantity
            productRepository.save(product)

            orderItems.add(
                OrderItem(
                    order = savedOrder,
                    product = product,
                    quantity = totalQuantity,
                    unitPrice = product.price,
                    totalPrice = itemTotal
                )
            )
        }

        savedOrder.totalAmount = totalAmount
        orderRepository.save(savedOrder)
        orderItemRepository.saveAll(orderItems)

        val payment = Payment(
            order = savedOrder,
            user = user,
            paymentMethod = request.paymentMethod,
            amount = totalAmount,
            status = PaymentStatus.SUCCEED
        )
        paymentRepository.save(payment)

        return savedOrder.toResponse(orderItems)
    }

    fun getUserOrders(userId: Long, pageable: Pageable): Page<OrderResponse> {
        userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()

        val ordersPage = orderRepository.findByUserIdAndDeletedFalse(userId, pageable)

        return ordersPage.map { order ->
            val items = orderItemRepository.findByOrderIdAndDeletedFalse(order.id!!)
            order.toResponse(items)
        }
    }

    @Transactional
    fun cancelOrder(orderId: Long, userId: Long): OrderResponse {
        val order = orderRepository.findByIdAndDeletedFalse(orderId) ?: throw OrderNotFoundException()
        if (order.user.id != userId) throw CannotCancelOrderException()
        if (order.status != OrderStatus.PENDING) throw CannotCancelOrderException()

        val items = orderItemRepository.findByOrderIdAndDeletedFalse(orderId)
        items.forEach {
            it.product.stockCount += it.quantity
            productRepository.save(it.product)
        }

        order.status = OrderStatus.CANCELLED
        return orderRepository.save(order).toResponse(items)
    }

    @Transactional
    fun updateOrderStatus(orderId: Long, newStatus: OrderStatus): OrderResponse {
        val order = orderRepository.findByIdAndDeletedFalse(orderId) ?: throw OrderNotFoundException()
        if (order.status == OrderStatus.CANCELLED) throw InvalidOrderStatusException()
        order.status = newStatus
        val items = orderItemRepository.findByOrderIdAndDeletedFalse(orderId)
        return orderRepository.save(order).toResponse(items)
    }

    fun getMonthlyStats(userId: Long, year: Int, month: Int): UserOrderStatsResponse {
        val user = userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        if (month !in 1..12) throw InvalidOrderDateRangeException()

        val orders = orderRepository.findByUserIdAndYearAndMonthAndDeletedFalse(userId, year, month)

        return UserOrderStatsResponse(
            userId = user.id!!,
            username = user.username,
            totalOrders = orders.size,
            totalAmount = orders.sumOf { it.totalAmount })
    }

    fun getTimeRangeStats(userId: Long, startDate: Date, endDate: Date): TimeRangeStatsResponse {
        if (startDate > endDate) throw InvalidOrderDateRangeException()
        userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()

        val orders = orderRepository.findByUserIdAndCreatedDateBetweenAndDeletedFalse(userId, startDate, endDate)
        val orderIds = orders.mapNotNull { it.id }

        val productStats = if (orderIds.isEmpty()) {
            emptyList()
        } else {
            orderItemRepository.getProductStatsByOrderIds(orderIds)
        }

        return TimeRangeStatsResponse(
            products = productStats, totalAmount = orders.sumOf { it.totalAmount })
    }

    fun getProductUserStats(productId: Long): ProductUserStatsResponse {
        val product = productRepository.findByIdAndDeletedFalse(productId) ?: throw ProductNotFoundException()
        val uniqueUsersCount = orderItemRepository.countDistinctUsersByProductId(productId)

        return ProductUserStatsResponse(
            productId = product.id!!, productName = product.name, uniqueUsersCount = uniqueUsersCount.toInt()
        )
    }

    fun getUserPayments(userId: Long): List<PaymentResponse> {
        userRepository.findByIdAndDeletedFalse(userId) ?: throw UserNotFoundException()
        return paymentRepository.findByUserIdAndDeletedFalse(userId).map { it.toResponse() }
    }
}

fun User.toResponse() = UserResponse(
    id = id!!,
    username = username,
    fullName = fullName,
    email = email,
    address = address,
    createdDate = createdDate!!,
    modifiedDate = modifiedDate
)

fun Category.toResponse() = CategoryResponse(
    id = id!!, name = name, description = description, createdDate = createdDate!!, modifiedDate = modifiedDate
)

fun Product.toResponse() = ProductResponse(
    id = id!!,
    name = name,
    description = description,
    price = price,
    stockCount = stockCount,
    category = category.toResponse(),
    createdDate = createdDate!!,
    modifiedDate = modifiedDate
)

fun Order.toResponse(items: List<OrderItem>) = OrderResponse(
    id = id!!,
    userId = user.id!!,
    username = user.username,
    status = status,
    totalAmount = totalAmount,
    items = items.map { it.toResponse() },
    createdDate = createdDate!!,
    modifiedDate = modifiedDate
)

fun OrderItem.toResponse() = OrderItemResponse(
    id = id!!,
    productId = product.id!!,
    productName = product.name,
    quantity = quantity,
    unitPrice = unitPrice,
    totalPrice = totalPrice
)

fun Payment.toResponse() = PaymentResponse(
    id = id!!,
    orderId = order.id!!,
    userId = user.id!!,
    paymentMethod = paymentMethod,
    amount = amount,
    status = status,
    createdDate = createdDate!!
)