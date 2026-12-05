package org.sopt.official.feature.notification.detail.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.sopt.official.domain.notification.entity.Notification

@Immutable
data class NotificationDetailModel(
    val notificationId: String,
    val title: String,
    val content: String,
    val createdAt: String,
    val deepLink: String?,
    val webLink: String?,
    val isOfficialNotice: Boolean = false,
    val imageUrls: ImmutableList<String> = persistentListOf(),
    val isConfirmed: Boolean = false,
    val readMembers: ImmutableList<OfficialNoticeMemberModel> = persistentListOf(),
    val unreadMembers: ImmutableList<OfficialNoticeMemberModel> = persistentListOf(),
) {
    val link: String?
        get() = webLink?.takeIf(String::isNotBlank) ?: deepLink?.takeIf(String::isNotBlank)
}

// TODO: 공식 공지 필드 매핑
fun Notification.toUiModel(): NotificationDetailModel = NotificationDetailModel(
    notificationId = notificationId,
    title = title,
    content = content.orEmpty(),
    createdAt = createdAt.formatCreatedAt(),
    deepLink = deepLink,
    webLink = webLink,
)
