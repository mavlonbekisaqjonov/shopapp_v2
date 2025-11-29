package com.example.shopapp.repository

import com.example.shopapp.DTO.ProductOrderStatsResponse
import com.example.shopapp.entity.*
import jakarta.persistence.EntityManager
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.Specification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.jpa.repository.support.JpaEntityInformation
import org.springframework.data.jpa.repository.support.SimpleJpaRepository
import org.springframework.data.repository.NoRepositoryBean
import org.springframework.data.repository.findByIdOrNull
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.*

@NoRepositoryBean
interface BaseRepository<T : BaseEntity> : JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    fun findByIdAndDeletedFalse(id: Long): T?
    fun trash(id: Long): T?
    fun trashList(ids: List<Long>): List<T?>
    fun findAllNotDeleted(): List<T>
    fun findAllNotDeleted(pageable: Pageable): Page<T>
}

class BaseRepositoryImpl<T : BaseEntity>(
    entityInformation: JpaEntityInformation<T, Long>,
    entityManager: EntityManager
) : SimpleJpaRepository<T, Long>(entityInformation, entityManager), BaseRepository<T> {

    val isNotDeletedSpecification = Specification<T> { root, _, cb ->
        cb.equal(root.get<Boolean>("deleted"), false)
    }

    override fun findByIdAndDeletedFalse(id: Long) = findByIdOrNull(id)?.run {
        if (deleted) null else this
    }

    @Transactional
    override fun trash(id: Long): T? = findByIdOrNull(id)?.run {
        deleted = true
        save(this)
    }

    override fun findAllNotDeleted(): List<T> = findAll(isNotDeletedSpecification)
    override fun findAllNotDeleted(pageable: Pageable): Page<T> = findAll(isNotDeletedSpecification, pageable)
    override fun trashList(ids: List<Long>): List<T?> = ids.map { trash(it) }
}

@Repository
interface UserRepository : BaseRepository<User> {
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email AND u.deleted = false")
    fun existsByEmailAndDeletedFalse(@Param("email") email: String): Boolean

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.username = :username AND u.deleted = false")
    fun existsByUsernameAndDeletedFalse(@Param("username") username: String): Boolean

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.username = :username AND u.id != :id AND u.deleted = false")
    fun existsByUsernameAndIdNotAndDeletedFalse(@Param("username") username: String, @Param("id") id: Long): Boolean

    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email AND u.id != :id AND u.deleted = false")
    fun existsByEmailAndIdNotAndDeletedFalse(@Param("email") email: String, @Param("id") id: Long): Boolean
}

@Repository
interface OrderRepository : BaseRepository<Order> {
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId AND o.deleted = false")
    fun findByUserIdAndDeletedFalse(@Param("userId") userId: Long, pageable: Pageable): Page<Order>

    @Query("""
        SELECT o FROM Order o 
        WHERE o.user.id = :userId 
        AND YEAR(o.createdDate) = :year 
        AND MONTH(o.createdDate) = :month 
        AND o.deleted = false
    """)
    fun findByUserIdAndYearAndMonthAndDeletedFalse(
        @Param("userId") userId: Long,
        @Param("year") year: Int,
        @Param("month") month: Int
    ): List<Order>

    @Query("""
        SELECT o FROM Order o 
        WHERE o.user.id = :userId 
        AND o.createdDate >= :startDate 
        AND o.createdDate <= :endDate 
        AND o.deleted = false
    """)
    fun findByUserIdAndCreatedDateBetweenAndDeletedFalse(
        @Param("userId") userId: Long,
        @Param("startDate") startDate: Date,
        @Param("endDate") endDate: Date
    ): List<Order>
}

@Repository
interface PaymentRepository : BaseRepository<Payment> {
    @Query("SELECT p FROM Payment p WHERE p.user.id = :userId AND p.deleted = false")
    fun findByUserIdAndDeletedFalse(@Param("userId") userId: Long): List<Payment>
}

@Repository
interface OrderItemRepository : BaseRepository<OrderItem> {
    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId AND oi.deleted = false")
    fun findByOrderIdAndDeletedFalse(@Param("orderId") orderId: Long): List<OrderItem>

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id IN :orderIds AND oi.deleted = false")
    fun findByOrderIdInAndDeletedFalse(@Param("orderIds") orderIds: List<Long>): List<OrderItem>

    @Query("SELECT oi FROM OrderItem oi WHERE oi.product.id = :productId AND oi.deleted = false")
    fun findByProductIdAndDeletedFalse(@Param("productId") productId: Long): List<OrderItem>

    @Query("""
        SELECT new com.example.shopapp.DTO.ProductOrderStatsResponse(
            oi.product.id,
            oi.product.name,
            CAST(SUM(oi.quantity) AS int),
            CAST(COUNT(DISTINCT oi.order.id) AS int),
            SUM(oi.totalPrice)
        )
        FROM OrderItem oi
        WHERE oi.order.id IN :orderIds AND oi.deleted = false
        GROUP BY oi.product.id, oi.product.name
    """)
    fun getProductStatsByOrderIds(@Param("orderIds") orderIds: List<Long>): List<ProductOrderStatsResponse>

    @Query("""
        SELECT COUNT(DISTINCT oi.order.user.id)
        FROM OrderItem oi
        WHERE oi.product.id = :productId AND oi.deleted = false
    """)
    fun countDistinctUsersByProductId(@Param("productId") productId: Long): Long
}

@Repository
interface ProductRepository : BaseRepository<Product> {
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.deleted = false")
    fun findByCategoryIdAndDeletedFalse(@Param("categoryId") categoryId: Long, pageable: Pageable): Page<Product>
}

@Repository
interface CategoryRepository : BaseRepository<Category>