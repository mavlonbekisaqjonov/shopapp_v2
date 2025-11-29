package com.example.shopapp.entity

import com.example.shopapp.enum.OrderStatus
import com.example.shopapp.enum.PaymentMethod
import com.example.shopapp.enum.PaymentStatus
import jakarta.persistence.*
import jakarta.validation.constraints.Email
import org.hibernate.annotations.ColumnDefault
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.math.BigDecimal
import java.util.*

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
class BaseEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) var id: Long? = null,
    @CreatedDate @Temporal(TemporalType.TIMESTAMP) var createdDate: Date? = null,
    @LastModifiedDate @Temporal(TemporalType.TIMESTAMP) var modifiedDate: Date? = null,
    @CreatedBy var createdBy: String? = null,
    @LastModifiedBy var lastModifiedBy: String? = null,
    @Column(nullable = false) @ColumnDefault(value = "false") var deleted: Boolean = false,
)

@Entity
@Table(name = "users")
class User(
    @Column(unique = true, nullable = false, length = 50) var username: String,
    @Column(name = "full_name", nullable = false, length = 100) var fullName: String,
    @Column(unique = true, nullable = false, length = 100) @Email var email: String,
    @Column(columnDefinition = "text") var address: String? = null
) : BaseEntity()

@Entity
@Table(name = "orders")
class Order(
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false) var user: User,
    @Enumerated(EnumType.STRING) @Column(nullable = false) var status: OrderStatus,
    @Column(name = "total_amount", nullable = false) var totalAmount: BigDecimal
) : BaseEntity()

@Entity
@Table(name = "payment")
class Payment(
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "order_id", nullable = false) var order: Order,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false) var user: User,
    @Enumerated(EnumType.STRING) @Column(name = "payment_method", nullable = false) var paymentMethod: PaymentMethod,
    @Column(nullable = false) var amount: BigDecimal,
    @Enumerated(EnumType.STRING) @Column(nullable = false) var status: PaymentStatus
) : BaseEntity()

@Entity
@Table(name = "orderitem")
class OrderItem(
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "order_id", nullable = false) var order: Order,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "product_id", nullable = false) var product: Product,
    @Column(nullable = false) var quantity: Int,
    @Column(name = "unit_price", nullable = false) var unitPrice: BigDecimal,
    @Column(name = "total_price", nullable = false) var totalPrice: BigDecimal
) : BaseEntity()

@Entity
@Table(name = "product")
class Product(
    @Column(nullable = false, length = 100) var name: String,
    @Column(columnDefinition = "text") var description: String? = null,
    @Column(nullable = false) var price: BigDecimal,
    @Column(name = "stock_count", nullable = false) var stockCount: Int,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "category_id", nullable = false) var category: Category
) : BaseEntity()

@Entity
@Table(name = "category")
class Category(
    @Column(nullable = false, length = 50) var name: String,
    @Column(columnDefinition = "text") var description: String? = null
) : BaseEntity()
