package org.example.lima.model

data class Category(
    val id: String,
    val name: String
)

data class Review(
    val userName: String,
    val rating: Int, // 1 to 5
    val comment: String,
    val date: String
)

data class Product(
    val id: String,
    val title: String,
    val categoryId: String,
    val price: Double,
    val description: String,
    val imageUrl: String = "",
    val availableSizes: List<String> = listOf("S", "M", "L", "XL"),
    val availableColors: List<String> = listOf("زیتونی", "مشکی", "سفید", "سرمه‌ای"),
    val reviews: List<Review> = emptyList()
)

data class CartItem(
    val product: Product,
    val quantity: Int,
    val selectedSize: String = "M",
    val selectedColor: String = "زیتونی"
)

data class Order(
    val orderId: String,
    val items: List<CartItem>,
    val totalPrice: Double,
    val discountApplied: Double,
    val paymentMethod: String,
    val date: String,
    val status: String = "ثبت شده و در حال آماده‌سازی"
)

data class User(
    val name: String,
    val phone: String,
    val role: UserRole = UserRole.CUSTOMER
)

enum class UserRole {
    CUSTOMER, ADMIN
}
