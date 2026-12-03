package com.group8.campusspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.group8.campusspace.data.local.MockAssetDataSource
import com.group8.campusspace.data.repository.RoomRepositoryImpl
import com.group8.campusspace.domain.repository.RoomRepository
import com.group8.campusspace.navigation.AppNavHost
import com.group8.campusspace.platform.AndroidTextAssetReader
import com.group8.campusspace.ui.theme.CampusSpaceTheme

class MainActivity : ComponentActivity() {

    // 数据源固定在 App 入口构造，页面与 ViewModel 只依赖 RoomRepository 接口
    private lateinit var repository: RoomRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = RoomRepositoryImpl(
            MockAssetDataSource(AndroidTextAssetReader(applicationContext))
        )
        enableEdgeToEdge()
        setContent {
            CampusSpaceTheme {
                AppNavHost(repository = repository)
            }
        }
    }
}
