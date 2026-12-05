package org.sopt.official.feature.notification.detail.model

import androidx.compose.runtime.Immutable

@Immutable
data class NotificationDetailUiState(
    val detail: NotificationDetailModel? = null,
    val isDeleted: Boolean = false,
)
