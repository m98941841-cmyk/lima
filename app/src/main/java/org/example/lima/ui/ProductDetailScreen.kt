@file:OptIn(ExperimentalMaterial3Api::class)

package org.example.lima.ui

import androidx.compose.foundation.background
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
import org.example.lima.model.Product
import org.example.lima.viewmodel.StoreViewModel

@Composable
fun ProductDetailScreen(viewModel: StoreViewModel, product: Product, onBack: () -> Unit) {
    var selectedSize by remember { mutableStateOf(product.availableSizes.firstOrNull() ?: "M") }
    var selectedColor by remember { mutableStateOf(product.availableColors.firstOrNull() ?: "زیتونی") }
    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewComment by remember { mutableStateOf("") }
    var reviewRating by remember { mutableIntStateOf(5) }
    var addedToCartMessage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("← بازگشت به فروشگاه")
            }
            Text(text = "جزئیات محصول", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = product.title,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${product.price.toInt()} تومان",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = product.description,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            // Size selection
            item {
                Text(text = "انتخاب سایز:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(product.availableSizes) { size ->
                        FilterChip(
                            selected = selectedSize == size,
                            onClick = { selectedSize = size },
                            label = { Text(size) }
                        )
                    }
                }
            }

            // Color selection
            item {
                Text(text = "انتخاب رنگ:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(product.availableColors) { color ->
                        FilterChip(
                            selected = selectedColor == color,
                            onClick = { selectedColor = color },
                            label = { Text(color) }
                        )
                    }
                }
            }

            // Reviews section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "نظرات مشتریان (${product.reviews.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    TextButton(onClick = { showReviewDialog = true }) {
                        Text("ثبت نظر ⭐")
                    }
                }
            }

            if (product.reviews.isEmpty()) {
                item {
                    Text("هنوز نظری برای این محصول ثبت نشده است.", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
                }
            } else {
                items(product.reviews) { review ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(review.userName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("⭐ ${review.rating}/5", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(review.comment, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(review.date, fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (addedToCartMessage) {
            Text(
                text = "✅ به سبد خرید اضافه شد (سایز: $selectedSize، رنگ: $selectedColor)",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = {
                viewModel.addToCart(product, selectedSize, selectedColor)
                addedToCartMessage = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("افزودن به سبد خرید 🛒", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("ثبت نظر برای محصول") },
            text = {
                Column {
                    Text("امتیاز (از ۱ تا ۵):")
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(1, 2, 3, 4, 5)) { star ->
                            FilterChip(
                                selected = reviewRating == star,
                                onClick = { reviewRating = star },
                                label = { Text("$star ⭐") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        label = { Text("متن نظر شما") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (reviewComment.isNotBlank()) {
                        viewModel.addReviewToProduct(product.id, reviewRating, reviewComment)
                        reviewComment = ""
                        showReviewDialog = false
                    }
                }) {
                    Text("ثبت")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}
