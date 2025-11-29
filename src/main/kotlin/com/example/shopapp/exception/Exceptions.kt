package com.example.shopapp.exception

import com.example.shopapp.enum.ErrorCodes
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.context.support.ResourceBundleMessageSource
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import java.util.*

@ControllerAdvice
class GlobalExceptionHandler(
    private val errorMessageSource: ResourceBundleMessageSource,
) {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<Map<String, String?>> {
        val errors = ex.bindingResult.fieldErrors.associate { it.field to it.defaultMessage }
        return ResponseEntity.badRequest().body(errors)
    }

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrity(ex: DataIntegrityViolationException): ResponseEntity<BaseMessage> {
        val rootCause = ex.rootCause
        val message = if (rootCause?.message?.contains("long") == true) {
            "Username yoki boshqa maydon juda uzun"
        } else {
            "Ma'lumotlar bazasi xatosi"
        }
        return ResponseEntity.badRequest().body(BaseMessage(101, message))
    }

    @ExceptionHandler(ShopAppException::class)
    fun handleShopAppException(exception: ShopAppException): ResponseEntity<BaseMessage> {
        return ResponseEntity.badRequest().body(exception.getErrorMessage(errorMessageSource))
    }

    @ExceptionHandler(Throwable::class)
    fun handleOtherExceptions(exception: Throwable): ResponseEntity<BaseMessage> {
        exception.printStackTrace()
        return ResponseEntity.badRequest().body(
            BaseMessage(
                100, "Iltimos support bilan bog'laning"
            )
        )
    }
}

sealed class ShopAppException(message: String? = null) : RuntimeException(message) {
    abstract fun errorCode(): ErrorCodes
    protected open fun getErrorMessageArguments(): Array<Any>? = null
    fun getErrorMessage(errorMessageSource: ResourceBundleMessageSource): BaseMessage {
        return BaseMessage(
            errorCode().code, errorMessageSource.getMessage(
                errorCode().toString(), getErrorMessageArguments(), Locale(LocaleContextHolder.getLocale().language)
            )
        )
    }
}

class UserNotFoundException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.USER_NOT_FOUND
}

class UserAlreadyExistsException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.USER_ALREADY_EXISTS
}

class InvalidUserDataException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_USER_DATA
}

class CategoryNotFoundException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.CATEGORY_NOT_FOUND
}

class InvalidCategoryDataException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_CATEGORY_DATA
}

class ProductNotFoundException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.PRODUCT_NOT_FOUND
}

class InvalidProductDataException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_PRODUCT_DATA
}

class InsufficientStockException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.INSUFFICIENT_STOCK
}

class OrderNotFoundException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.ORDER_NOT_FOUND
}

class EmptyOrderItemsException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.EMPTY_ORDER_ITEMS
}

class InvalidQuantityException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_QUANTITY
}

class CannotCancelOrderException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.CANNOT_CANCEL_ORDER
}

class InvalidOrderStatusException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_ORDER_STATUS
}

class InvalidOrderDateRangeException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_ORDER_DATE_RANGE
}

class InvalidPaymentMethodException() : ShopAppException() {
    override fun errorCode() = ErrorCodes.INVALID_PAYMENT_METHOD
}
