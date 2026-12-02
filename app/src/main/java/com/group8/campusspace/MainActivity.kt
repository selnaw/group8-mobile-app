package com.group8.campusspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.group8.campusspace.data.repository.MockRoomRepository
import com.group8.campusspace.data.repository.RoomRepository
import com.group8.campusspace.navigation.AppNavHost
import com.group8.campusspace.ui.theme.CampusSpaceTheme

class MainActivity : ComponentActivity() {

    // 示例阶段直接使用 Mock；接入 A 的 Repository 后只需替换这一处
    private val repository: RoomRepository = MockRoomRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusSpaceTheme {
                AppNavHost(repository = repository)
            }
        }
    }
}
