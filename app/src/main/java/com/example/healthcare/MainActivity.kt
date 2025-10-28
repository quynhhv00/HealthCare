package com.example.healthcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.healthcare.ui.theme.HealthCareTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Khởi tạo Firebase
        FirebaseApp.initializeApp(this)
        println("✅ FirebaseApp đã được khởi tạo thành công!")

        // ✅ Gọi setContent để hiển thị giao diện
        setContent {
            HealthCareTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    // 🩺 Giả lập dữ liệu (bạn thay bằng ViewModel thực)
    var heartRate by remember { mutableStateOf(119) }
    var spo2 by remember { mutableStateOf(94) }
    var steps by remember { mutableStateOf(1755) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("❤️ Theo dõi sức khoẻ", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Nhịp tim: $heartRate bpm", style = MaterialTheme.typography.bodyLarge)
        Text("SpO₂: $spo2%", style = MaterialTheme.typography.bodyLarge)
        Text("Bước chân: $steps", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = { heartRate = (100..130).random() }) {
            Text("Cập nhật ngẫu nhiên")
        }
    }
}
