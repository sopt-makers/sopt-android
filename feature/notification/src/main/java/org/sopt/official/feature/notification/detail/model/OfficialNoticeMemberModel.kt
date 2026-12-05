package org.sopt.official.feature.notification.detail.model

import androidx.compose.runtime.Immutable

@Immutable
data class OfficialNoticeMemberModel(
    val memberId: Long,
    val name: String,
    val profileImage: String,
    val generationPart: String,
)
