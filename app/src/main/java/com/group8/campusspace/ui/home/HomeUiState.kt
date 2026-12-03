package com.group8.campusspace.ui.home

import androidx.annotation.StringRes
import com.group8.campusspace.R
import com.group8.campusspace.domain.model.CourseSession
import com.group8.campusspace.domain.model.RoomCard
import com.group8.campusspace.domain.model.TimeRange
import java.time.Instant
import java.time.LocalTime

enum class TimeFilter(@StringRes val labelRes: Int) {
    NOW(R.string.home_filter_now),
    ONE_HOUR(R.string.home_filter_one_hour),
    TWO_HOURS(R.string.home_filter_two_hours)
}

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val filter: TimeFilter = TimeFilter.NOW,
    val favoriteOnly: Boolean = false,
    val isClosed: Boolean = false,
    val lastUpdated: Instant? = null,
    val rangeLabel: String? = null,
    /** 当前筛选的查询区间；「现在」档为 null，卡片上改画一条“现在”竖线。 */
    val queryWindow: TimeRange? = null,
    val nowAtLoad: LocalTime? = null,
    /** 每间教室今天的课程，用于卡片底部的迷你占用条。 */
    val sessionsByRoom: Map<String, List<CourseSession>> = emptyMap(),
    val rooms: List<RoomCard> = emptyList(),
    val insufficientRooms: List<RoomCard> = emptyList()
)

