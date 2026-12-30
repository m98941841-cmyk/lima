package org.example.lima

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.lima.ui.LoginScreen
import org.example.lima.ui.StoreMainScreen
import org.example.lima.ui.theme.LimaStoreTheme
import org.example.lima.viewmodel.StoreViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LimaStoreTheme {
                val storeViewModel: StoreViewModel = viewModel()

                if (!storeViewModel.isLoggedIn) {
                    LoginScreen(viewModel = storeViewModel)
                } else {
                    StoreMainScreen(viewModel = storeViewModel, onNavigateToAdmin = {})
                }
            }
        }
    }
}
