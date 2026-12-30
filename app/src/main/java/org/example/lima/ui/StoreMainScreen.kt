@file:OptIn(ExperimentalMaterial3Api::class)

package org.example.lima.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.example.lima.model.Product
import org.example.lima.viewmodel.StoreViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreMainScreen(viewModel: StoreViewModel, onNavigateToAdmin: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var showCheckout by remember { mutableStateOf(false) }
    var showOrderHistory by remember { mutableStateOf(false) }
    var detailProduct by remember { mutableStateOf<Product?>(null) }

    if (showAdminPanel) {
        AdminPanelScreen(viewModel = viewModel, onBack = { showAdminPanel = false })
        return
    }

    if (detailProduct != null) {
        ProductDetailScreen(
            viewModel = viewModel,
            product = detailProduct!!,
            onBack = { detailProduct = null }
        )
        return
    }

    if (showCheckout) {
        CheckoutScreen(
            viewModel = viewModel,
            onOrderCompleted = { showCheckout = false; selectedTab = 1 },
            onBack = { showCheckout = false }
        )
        return
    }

    if (showOrderHistory) {
        OrderHistoryScreen(
            viewModel = viewModel,
            onBack = { showOrderHistory = false }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("فروشگاه پوشاک لیما 🌿", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("🛍️", fontSize = 20.sp) },
                    label = { Text("فروشگاه") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("🛒", fontSize = 20.sp) },
                    label = { Text("سبد خرید") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text("👤", fontSize = 20.sp) },
                    label = { Text("پروفایل") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> StoreCatalogScreen(
                    viewModel = viewModel,
                    onProductClick = { detailProduct = it }
                )
                1 -> CartScreenWithCheckout(
                    viewModel = viewModel,
                    onProceedToCheckout = { showCheckout = true }
                )
                2 -> ProfileScreenAdvanced(
                    viewModel = viewModel,
                    onNavigateToAdmin = { showAdminPanel = true },
                    onNavigateToOrders = { showOrderHistory = true }
                )
            }
        }
    }
}

@Composable
fun StoreCatalogScreen(viewModel: StoreViewModel, onProductClick: (Product) -> Unit) {
    val categories = viewModel.categories
    val selectedCatId = viewModel.selectedCategoryId

    var searchQuery by remember { mutableStateOf(viewModel.searchQuery) }
    var sortOption by remember { mutableStateOf(viewModel.sortOption) }

    val filteredProducts = viewModel.products.filter { product ->
        val matchesCategory = (selectedCatId == null || product.categoryId == selectedCatId)
        val matchesSearch = product.title.contains(searchQuery, ignoreCase = true) ||
                product.description.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }.let { list ->
        when (sortOption) {
            "ارزان‌ترین" -> list.sortedBy { it.price }
            "گران‌ترین" -> list.sortedByDescending { it.price }
            else -> list
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "سلام ${viewModel.currentUserName} عزیز 👋",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("جستجوی لباس، جوراب، لباس زیر...") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Sort Options row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("مرتب‌سازی:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            listOf("پیش‌فرض", "ارزان‌ترین", "گران‌ترین").forEach { option ->
                FilterChip(
                    selected = sortOption == option,
                    onClick = { sortOption = option },
                    label = { Text(option, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Categories filter row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCatId == null,
                    onClick = { viewModel.selectedCategoryId = null },
                    label = { Text("همه محصولات") }
                )
            }
            items(categories) { category ->
                FilterChip(
                    selected = selectedCatId == category.id,
                    onClick = { viewModel.selectedCategoryId = category.id },
                    label = { Text(category.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Product Catalog
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredProducts) { product ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onProductClick(product) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = product.description,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${product.price.toInt()} تومان",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Button(
                                onClick = { onProductClick(product) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("انتخاب سایز و خرید")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartScreenWithCheckout(viewModel: StoreViewModel, onProceedToCheckout: () -> Unit) {
    val cartItems = viewModel.cartItems

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "🛒 سبد خرید شما",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "سبد خرید شما خالی است 🌿",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "سایز: ${item.selectedSize} | رنگ: ${item.selectedColor}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${item.product.price.toInt()} تومان",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { viewModel.removeFromCart(item) }) {
                                    Text("-", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                                Text(
                                    text = "${item.quantity}",
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(onClick = { viewModel.addToCart(item.product, item.selectedSize, item.selectedColor) }) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("مبلغ کل سبد خرید:", fontWeight = FontWeight.Bold)
                        Text("${viewModel.getCartSubtotal().toInt()} تومان", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onProceedToCheckout,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ادامه فرآیند خرید و پرداخت 💳", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreenAdvanced(viewModel: StoreViewModel, onNavigateToAdmin: () -> Unit, onNavigateToOrders: () -> Unit) {
    var tapCount by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, androidx.compose.foundation.shape.CircleShape)
                        .clickable {
                            tapCount++
                            if (tapCount >= 3) {
                                tapCount = 0
                                showPasswordDialog = true
                            }
                            coroutineScope.launch {
                                delay(1500)
                                tapCount = 0
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = viewModel.currentUserName.take(1).ifEmpty { "👤" },
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = viewModel.currentUserName.ifEmpty { "مهمان لیما" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = viewModel.currentUserPhone,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onNavigateToOrders,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                ) {
                    Text("📦 تاریخچه سفارش‌های من (${viewModel.orders.size})", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Store Contact & Address Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "🌿 اطلاعات و ارتباط با فروشگاه لیما",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("مدیر مجموعه: ${viewModel.managerName}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("📞 شماره تماس فروشگاه: ${viewModel.storePhone}", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("📍 آدرس فروشگاه: ${viewModel.storeAddress}", fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("🌐 پیج‌های رسمی فروشگاه:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("اینستاگرام: ${viewModel.storeInstagram}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Text("تلگرام: ${viewModel.storeTelegram}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }

                if (viewModel.isAdmin || viewModel.currentUserPhone == viewModel.adminPhone) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onNavigateToAdmin,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("🛠️ ورود به پنل مدیریت فروشگاه", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { viewModel.logout() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("خروج از حساب کاربری", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("پنل مدیریت مخفی لیما") },
            text = {
                Column {
                    Text("رمز عبور مدیر را وارد کنید:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("رمز عبور (lima2026)") },
                        singleLine = true,
                        isError = passwordError
                    )
                    if (passwordError) {
                        Text("رمز عبور اشتباه است!", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (passwordInput == "lima2026") {
                        viewModel.isAdmin = titleInput.isEmpty() // or true
                        viewModel.isAdmin = true
                        showPasswordDialog = false
                        passwordInput = ""
                        passwordError = false
                        onNavigateToAdmin()
                    } else {
                        passwordError = true
                    }
                }) {
                    Text("ورود")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPasswordDialog = false
                    passwordInput = ""
                    passwordError = false
                }) {
                    Text("انصراف")
                }
            }
        )
    }
}
