package com.example.healthcare.data

import com.google.firebase.database.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FirebaseRepository {

    // 🔗 Kết nối đến Firebase Realtime Database của bạn
    private val database = FirebaseDatabase.getInstance(
        "https://health-care-7302f-default-rtdb.asia-southeast1.firebasedatabase.app"
    )

    // Dữ liệu cảm biến mới nhất
    private val _latestSensorData = MutableStateFlow(SensorData())
    val latestSensorData: StateFlow<SensorData> = _latestSensorData

    // Dữ liệu cảnh báo
    private val _alertData = MutableStateFlow(AlertData())
    val alertData: StateFlow<AlertData> = _alertData

    init {
        listenToSensorData()
        listenToAlerts()
    }

    // 📡 Lắng nghe dữ liệu cảm biến
    private fun listenToSensorData() {
        val ref = database.getReference("sensor_data/device_1")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var latest: SensorData? = null
                var maxKey = -1

                // Duyệt qua các node con của device_1 (1, 2, 3, ...)
                for (child in snapshot.children) {
                    val key = child.key?.toIntOrNull() ?: continue  // Bỏ qua "last_id"
                    val data = child.getValue(SensorData::class.java)
                    if (key > maxKey && data != null) {
                        maxKey = key
                        latest = data
                    }
                }

                if (latest != null) {
                    println("🔥 Firebase cập nhật dữ liệu mới: $latest")
                    _latestSensorData.value = latest
                } else {
                    println("⚠️ Không có dữ liệu cảm biến hợp lệ trong device_1")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                println("❌ Lỗi khi đọc dữ liệu cảm biến: ${error.message}")
            }
        })
    }

    // 🚨 Lắng nghe cảnh báo
    private fun listenToAlerts() {
        val ref = database.getReference("alerts/device_1")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.getValue(AlertData::class.java)?.let {
                    println("🚨 Firebase cảnh báo mới: $it")
                    _alertData.value = it
                }
            }

            override fun onCancelled(error: DatabaseError) {
                println("❌ Lỗi khi đọc cảnh báo: ${error.message}")
            }
        })
    }
}
