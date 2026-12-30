package org.example.lima.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.example.lima.model.CartItem
import org.example.lima.model.Category
import org.example.lima.model.Order
import org.example.lima.model.Product
import org.example.lima.model.Review
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CustomerMember(
    val name: String,
    val phone: String,
    val joinDate: String
)

class StoreViewModel : ViewModel() {

    // Manager info
    val managerName: String = "آقای حبیب خانی"
    val adminPhone: String = "09120000000"

    // Store Contact & Address Info
    val storePhone: String = "021-88889999 | 09121234567"
    val storeAddress: String = "قزوین، محمدیه، مرکز خرید لیما، پلاک ۱۲"
    val storeInstagram: String = "@Lima_Clothing"
    val storeTelegram: String = "@Lima_Store"

    // Auth State
    var isLoggedIn by mutableStateOf(false)
    var currentUserName by mutableStateOf("")
    var currentUserPhone by mutableStateOf("")
    var welcomeMessage by mutableStateOf("")
    var isAdmin by mutableStateOf(false)

    // Registered members list for admin panel
    var registeredMembers by mutableStateOf(
        listOf(
            CustomerMember("علی رضایی", "09121112233", "۱۴۰۳/۰۸/۰۱"),
            CustomerMember("سارا عباسی", "09193334455", "۱۴۰۳/۰۸/۰۵")
        )
    )

    // Categories
    var categories by mutableStateOf(
        listOf(
            Category("cat_clothes", "لباس (پیراهن، شلوار، کاپشن)"),
            Category("cat_socks", "جوراب (نخی، مجلسی، ورزشی)"),
            Category("cat_underwear", "لباس زیر (مردانه و زنانه)")
        )
    )

    // Rich Products collection (Clothes, Socks, Underwear)
    var products by mutableStateOf(
        listOf(
            // Clothes
            Product(
                "1", "هودی زیتونی اسپرت لیما", "cat_clothes", 450000.0,
                "هودی بسیار باکیفیت و گرم، مناسب فصل، رنگ زیتونی خاص",
                availableSizes = listOf("M", "L", "XL", "XXL"),
                availableColors = listOf("زیتونی", "مشکی", "خاکستری"),
                reviews = listOf(Review("علی رضایی", 5, "کیفیت عالی و تن‌خور فوق‌العاده", "۱۴۰۳/۰۸/۱۰"))
            ),
            Product(
                "2", "پیراهن مردانه کتان کلاسیک", "cat_clothes", 380000.0,
                "پیراهن کتان درجه یک دوخت تمیز و شیک",
                availableSizes = listOf("S", "M", "L", "XL"),
                availableColors = listOf("سفید", "سرمه‌ای", "آبی روشن"),
                reviews = listOf(Review("محمد احمدی", 4, "جنس پارچه خیلی خوبه", "۱۴۰۳/۰۸/۱۲"))
            ),
            Product(
                "3", "شلوار جین اسلیم فیت مردانه", "cat_clothes", 620000.0,
                "شلوار جین کشی باکیفیت عالی و تن‌خور بی‌نظیر",
                availableSizes = listOf("30", "32", "34", "36"),
                availableColors = listOf("آبی تیره", "مشکی", "ذغالی"),
                reviews = emptyList()
            ),
            Product(
                "8", "کاپشن پفی زمستانی زیتونی", "cat_clothes", 950000.0,
                "کاپشن گرم ضد آب با لایه داخلی پشم شیشه مرغوب",
                availableSizes = listOf("M", "L", "XL"),
                availableColors = listOf("زیتونی", "مشکی"),
                reviews = emptyList()
            ),
            Product(
                "9", "تی‌شرت نخی یقه گرد اسپرت", "cat_clothes", 240000.0,
                "۱۰۰٪ پنبه اعلا، خنک و مناسب استفاده روزانه",
                availableSizes = listOf("S", "M", "L", "XL", "XXL"),
                availableColors = listOf("سفید", "مشکی", "سبز زیتونی", "طوسی"),
                reviews = emptyList()
            ),

            // Socks
            Product(
                "4", "جوراب نخی ساق‌دار طرح‌دار (بسته ۳ عددی)", "cat_socks", 95000.0,
                "100 درصد پنبه نرم و ضد بو",
                availableSizes = listOf("فری سایز (۳۷-۴۴)"),
                availableColors = listOf("رنگارنگ", "مشکی", "سفید"),
                reviews = listOf(Review("سارا عباسی", 5, "خیلی راحت و باکیفیت", "۱۴۰۳/۰۸/۱۵"))
            ),
            Product(
                "5", "جوراب پشمی زمستانی ضخیم", "cat_socks", 65000.0,
                "گرم و نرم مناسب روزهای سرد سال",
                availableSizes = listOf("فری سایز"),
                availableColors = listOf("طوسی", "کرمی", "زیتونی"),
                reviews = emptyList()
            ),
            Product(
                "10", "جوراب ورزشی مچی اسپرت (بسته ۲ عددی)", "cat_socks", 70000.0,
                "مناسب برای باشگاه و دویدن، کفی ضد لغزش",
                availableSizes = listOf("فری سایز"),
                availableColors = listOf("سفید", "مشکی"),
                reviews = emptyList()
            ),
            Product(
                "11", "جوراب مجلسی مردانه تمام ابریشم", "cat_socks", 85000.0,
                "بسیار لطیف، مناسب برای کت و شلوار رسمی",
                availableSizes = listOf("فری سایز"),
                availableColors = listOf("مشکی", "سرمه‌ای", "زغالی"),
                reviews = emptyList()
            ),

            // Underwear
            Product(
                "6", "ست لباس زیر نخی ضد حساسیت زنانه", "cat_underwear", 220000.0,
                "الیاف طبیعی لطیف و راحت",
                availableSizes = listOf("M", "L", "XL"),
                availableColors = listOf("سفید", "صورتی ملایم", "کرمی"),
                reviews = emptyList()
            ),
            Product(
                "7", "شورت باکسر مردانه پنبه‌ای", "cat_underwear", 110000.0,
                "کش نرم و راحت، تنفس‌پذیر عالی",
                availableSizes = listOf("M", "L", "XL", "XXL"),
                availableColors = listOf("سرمه‌ای", "مشکی", "طوسی"),
                reviews = emptyList()
            ),
            Product(
                "12", "زیرپوش رکابی نخی مردانه (بسته ۲ عددی)", "cat_underwear", 180000.0,
                "ضد حساسیت، خنک و با دوخت عالی",
                availableSizes = listOf("M", "L", "XL", "XXL"),
                availableColors = listOf("سفید", "طوسی"),
                reviews = emptyList()
            )
        )
    )

    // Cart & Checkout
    var cartItems by mutableStateOf(listOf<CartItem>())
        private set

    var orders by mutableStateOf(listOf<Order>())
        private set

    // Search and Sort
    var searchQuery by mutableStateOf("")
    var sortOption by mutableStateOf("پیش‌فرض")

    // Promo Code
    var promoCode by mutableStateOf("")
    var discountPercent by mutableStateOf(0.0)
    var promoMessage by mutableStateOf("")

    // Selected Category filter
    var selectedCategoryId by mutableStateOf<String?>(null)

    // Selected product for detail view
    var selectedProductForDetail by mutableStateOf<Product?>(null)

    fun login(name: String, phone: String) {
        currentUserName = name
        currentUserPhone = phone
        isLoggedIn = true
        welcomeMessage = "سلام $name عزیز! خوش آمدید به فروشگاه پوشاک لیما 🌿 مدیریت مجموعه: $managerName"
        isAdmin = (phone == adminPhone)

        // Add to registered members if not already present
        if (!registeredMembers.any { it.phone == phone }) {
            val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale("fa"))
            val currentDate = dateFormat.format(Date())
            registeredMembers = registeredMembers + CustomerMember(name, phone, currentDate)
        }
    }

    fun logout() {
        isLoggedIn = false
        currentUserName = ""
        currentUserPhone = ""
        welcomeMessage = ""
        isAdmin = false
        cartItems = emptyList()
        orders = emptyList()
    }

    fun addToCart(product: Product, size: String = "M", color: String = "زیتونی") {
        val existing = cartItems.find { it.product.id == product.id && it.selectedSize == size && it.selectedColor == color }
        if (existing != null) {
            cartItems = cartItems.map {
                if (it.product.id == product.id && it.selectedSize == size && it.selectedColor == color) {
                    it.copy(quantity = it.quantity + 1)
                } else {
                    it
                }
            }
        } else {
            cartItems = cartItems + CartItem(product, 1, size, color)
        }
    }

    fun removeFromCart(item: CartItem) {
        cartItems = cartItems.mapNotNull {
            if (it.product.id == item.product.id && it.selectedSize == item.selectedSize && it.selectedColor == item.selectedColor) {
                if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
            } else {
                it
            }
        }
    }

    fun getCartSubtotal(): Double {
        return cartItems.sumOf { it.product.price * it.quantity }
    }

    fun getDiscountAmount(): Double {
        return getCartSubtotal() * discountPercent
    }

    fun getCartTotalPrice(): Double {
        return getCartSubtotal() - getDiscountAmount()
    }

    fun applyPromoCode(code: String) {
        if (code.trim() == "LIMA2026") {
            discountPercent = 0.20
            promoMessage = "کد تخفیف ۲۰٪ لیما با موفقیت اعمال شد! 🎉"
        } else if (code.trim() == "LIMA10") {
            discountPercent = 0.10
            promoMessage = "کد تخفیف ۱۰٪ با موفقیت اعمال شد!"
        } else {
            discountPercent = 0.0
            promoMessage = "کد تخفیف معتبر نیست."
        }
    }

    fun createOrder(paymentMethod: String): Order {
        val totalPrice = getCartTotalPrice()
        val discount = getDiscountAmount()
        val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa"))
        val currentDate = dateFormat.format(Date())
        val orderId = "LIMA-${System.currentTimeMillis().toString().takeLast(6)}"

        val newOrder = Order(
            orderId = orderId,
            items = cartItems,
            totalPrice = totalPrice,
            discountApplied = discount,
            paymentMethod = paymentMethod,
            date = currentDate
        )

        orders = orders + newOrder
        cartItems = emptyList()
        promoCode = ""
        discountPercent = 0.0
        promoMessage = ""
        return newOrder
    }

    fun addReviewToProduct(productId: String, rating: Int, comment: String) {
        val dateFormat = SimpleDateFormat("yyyy/MM/dd", Locale("fa"))
        val date = dateFormat.format(Date())
        val newReview = Review(userName = currentUserName.ifEmpty { "مشتری لیما" }, rating = rating, comment = comment, date = date)

        products = products.map { product ->
            if (product.id == productId) {
                product.copy(reviews = product.reviews + newReview)
            } else {
                product
            }
        }
        if (selectedProductForDetail?.id == productId) {
            selectedProductForDetail = products.find { it.id == productId }
        }
    }

    // Admin operations
    fun addProduct(title: String, categoryId: String, price: Double, description: String) {
        val newId = (products.maxOfOrNull { it.id.toIntOrNull() ?: 0 } ?: 0) + 1
        val newProduct = Product(
            id = newId.toString(),
            title = title,
            categoryId = categoryId,
            price = price,
            description = description
        )
        products = products + newProduct
    }

    fun updateProduct(product: Product) {
        products = products.map { if (it.id == product.id) product else it }
    }

    fun deleteProduct(productId: String) {
        products = products.filter { it.id != productId }
    }

    fun addCategory(name: String) {
        val newId = "cat_${System.currentTimeMillis()}"
        categories = categories + Category(newId, name)
    }

    fun deleteCategory(categoryId: String) {
        categories = categories.filter { it.id != categoryId }
        products = products.filter { it.categoryId != categoryId }
    }
}
