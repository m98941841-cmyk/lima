package org.example.lima.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.example.lima.viewmodel.StoreViewModel

@Composable
fun ProfileScreen(viewModel: StoreViewModel, onNavigateToAdmin: () -> Unit) {
    var tapCount by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Profile Picture with 3-tap gesture for Admin Panel
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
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
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = viewModel.currentUserName.ifEmpty { "مهمان لیما" },
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = viewModel.currentUserPhone,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "🌿 اطلاعات فروشگاه",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("نام فروشگاه: پوشاک لیما (لباس، جوراب، لباس زیر)")
                Spacer(modifier = Modifier.height(4.dp))
                Text("مدیر مجموعه: ${viewModel.managerName}")
            }
        }

        if (viewModel.isAdmin || viewModel.currentUserPhone == viewModel.adminPhone) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onNavigateToAdmin,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("ورود به پنل مدیریت فروشگاه", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = { viewModel.logout() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("خروج از حساب کاربری", color = MaterialTheme.colorScheme.error)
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
