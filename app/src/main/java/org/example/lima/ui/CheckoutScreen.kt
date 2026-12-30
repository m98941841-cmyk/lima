package org.example.lima.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.lima.viewmodel.StoreViewModel

@Composable
fun CheckoutScreen(viewModel: StoreViewModel, onOrderCompleted: () -> Unit, onBack: () -> Unit) {
    var selectedPaymentMethod by remember { mutableStateOf("پرداخت اینترنتی امن (شتاب)") }
    var promoInput by remember { mutableStateOf(viewModel.promoCode) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var completedOrderId by remember { mutableStateOf("") }

    val paymentMethods = listOf("پرداخت اینترنتی امن (شتاب)", "پرداخت در محل (کارتخوان / وجه نقد)", "کارت به کارت")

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
                Text("← بازگشت به سبد خرید")
            }
            Text(text = "تکمیل خرید و پرداخت", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "کد تخفیف (مثال: LIMA2026)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = promoInput,
                        onValueChange = { promoInput = it },
                        label = { Text("کد تخفیف") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Button(
                        onClick = { viewModel.applyPromoCode(promoInput) },
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text("اعمال")
                    }
                }
                if (viewModel.promoMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(viewModel.promoMessage, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "روش پرداخت:", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                paymentMethods.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPaymentMethod == method,
                            onClick = { selectedPaymentMethod = method }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(method, fontSize = 14.sp)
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
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("مبلغ کل اقلام:")
                    Text("${viewModel.getCartSubtotal().toInt()} تومان")
                }
                if (viewModel.discountPercent > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("تخفیف لیما:")
                        Text("- ${viewModel.getDiscountAmount().toInt()} تومان", color = MaterialTheme.colorScheme.error)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("مبلغ قابل پرداخت نهایی:", fontWeight = FontWeight.Bold)
                    Text("${viewModel.getCartTotalPrice().toInt()} تومان", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                val order = viewModel.createOrder(selectedPaymentMethod)
                completedOrderId = order.orderId
                showSuccessDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("پرداخت و ثبت نهایی سفارش 🌿", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                onOrderCompleted()
            },
            title = { Text("سفارش با موفقیت ثبت شد 🎉") },
            text = {
                Column {
                    Text("کد سفارش: $completedOrderId")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("مدیر فروشگاه: ${viewModel.managerName}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("از خرید شما از فروشگاه پوشاک لیما سپاسگزاریم!")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onOrderCompleted()
                }) {
                    Text("تایید")
                }
            }
        )
    }
}
