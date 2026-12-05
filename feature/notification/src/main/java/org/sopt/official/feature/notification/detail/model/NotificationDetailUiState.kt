package org.sopt.official.feature.notification.detail.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class NotificationDetailUiState(
    val detail: NotificationDetailModel? = null,
    val isDeleted: Boolean = false,
    val selectedReadTab: OfficialNoticeReadStatusType = OfficialNoticeReadStatusType.UNREAD,
    val readStatusMembers: ImmutableList<OfficialNoticeMemberModel> = persistentListOf(),
)
