package com.group8.campusspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.group8.campusspace.data.local.MockCampusDataSource
import com.group8.campusspace.data.repository.CampusRepositoryImpl
import com.group8.campusspace.data.session.SessionStore
import com.group8.campusspace.domain.repository.CampusRepository
import com.group8.campusspace.navigation.AppNavHost
import com.group8.campusspace.ui.theme.CampusSpaceTheme

class MainActivity : ComponentActivity() {

    // 数据源固定在 App 入口构造，页面与 ViewModel 只依赖 CampusRepository 接口
    private lateinit var repository: CampusRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = CampusRepositoryImpl(
            dataSource = MockCampusDataSource(),
            session = SessionStore()
        )
        enableEdgeToEdge()
        setContent {
            CampusSpaceTheme {
                AppNavHost(repository = repository)
            }
        }
    }
}
