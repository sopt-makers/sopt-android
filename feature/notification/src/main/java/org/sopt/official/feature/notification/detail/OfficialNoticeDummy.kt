/*
 * MIT License
 * Copyright 2026 SOPT - Shout Our Passion Together
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package org.sopt.official.feature.notification.detail

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.sopt.official.domain.notification.entity.NotificationItem
import org.sopt.official.feature.notification.all.NotificationCategory
import org.sopt.official.feature.notification.detail.model.NotificationDetailModel
import org.sopt.official.feature.notification.detail.model.NotificationDetailUiState
import org.sopt.official.feature.notification.detail.model.OfficialNoticeMemberModel
import org.sopt.official.feature.notification.detail.model.OfficialNoticeReadStatusType

// TODO: 서버 구현 완료 후 해당 파일 삭제.
private const val NOTICE_ID = "dummy_official_1"
private const val CONFIRMED_NOTICE_ID = "dummy_official_2"
private const val DELETED_NOTICE_ID = "dummy_official_deleted"

private const val NOTICE_TITLE = "SOPT Playground 멘토링 오픈 공지"
private const val NOTICE_CONTENT = "안녕하세요 ☺️\n플레이그라운드 팀입니다.\n\n" +
    "플레이그라운드의 새로운 기능으로 SOPT 회원들 간의 멘토링을 경험하실 수 있습니다. " +
    "여러 분야의 멘토분들이 취업준비, 커리어 고민 등 다양한 주제로 멘티분들을 기다리고 있으니 " +
    "많은 관심 부탁드립니다! 🙌\n\n" +
    "(인원 제한이 있어 빠르게 마감 될 수 있습니다.)"

private const val CONFIRMED_NOTICE_TITLE = "37기 2차 행사 일정 안내"
private const val CONFIRMED_NOTICE_CONTENT = "2차 행사 일정과 장소를 안내드립니다. 확인 후 '확인했어요'를 눌러주세요."

internal val officialNoticeDummyItems = listOf(
    NotificationItem(
        notificationId = NOTICE_ID,
        userId = 0,
        title = NOTICE_TITLE,
        content = NOTICE_CONTENT,
        category = NotificationCategory.OFFICIAL_NOTICE.serverCode,
        isRead = false,
        createdAt = "2026-10-31T18:00:00.000000",
    ),
    NotificationItem(
        notificationId = CONFIRMED_NOTICE_ID,
        userId = 0,
        title = CONFIRMED_NOTICE_TITLE,
        content = CONFIRMED_NOTICE_CONTENT,
        category = NotificationCategory.OFFICIAL_NOTICE.serverCode,
        isRead = true,
        createdAt = "2026-11-28T10:00:00.000000",
    ),
    NotificationItem(
        notificationId = DELETED_NOTICE_ID,
        userId = 0,
        title = "삭제된 공지 확인용",
        content = "누르면 삭제된 공지 화면이 열려요.",
        category = NotificationCategory.OFFICIAL_NOTICE.serverCode,
        isRead = true,
        createdAt = "2026-11-20T09:00:00.000000",
    ),
)

internal fun officialNoticeDummyUiState(notificationId: String): NotificationDetailUiState? =
    when (notificationId) {
        NOTICE_ID -> NotificationDetailUiState(
            detail = NotificationDetailModel(
                notificationId = notificationId,
                title = NOTICE_TITLE,
                content = NOTICE_CONTENT,
                createdAt = "2026.10.31 18:00",
                deepLink = null,
                webLink = null,
                isOfficialNotice = true,
                imageUrls = persistentListOf("", ""),
                readCount = 0,
                unreadCount = 7,
            ),
        )

        CONFIRMED_NOTICE_ID -> NotificationDetailUiState(
            detail = NotificationDetailModel(
                notificationId = notificationId,
                title = CONFIRMED_NOTICE_TITLE,
                content = CONFIRMED_NOTICE_CONTENT,
                createdAt = "2026.11.28 10:00",
                deepLink = null,
                webLink = null,
                isOfficialNotice = true,
                isConfirmed = true,
                readCount = 4,
                unreadCount = 0,
            ),
        )

        DELETED_NOTICE_ID -> NotificationDetailUiState(isDeleted = true)

        else -> null
    }

private val dummyMembers = listOf(
    OfficialNoticeMemberModel(1, "황보혜정", "", "33기 안드로이드"),
    OfficialNoticeMemberModel(2, "황보혜정", "", "33기 안드로이드"),
    OfficialNoticeMemberModel(3, "황보혜정", "", "33기 안드로이드"),
    OfficialNoticeMemberModel(4, "황보혜정", "", "33기 안드로이드"),
    OfficialNoticeMemberModel(5, "황보혜정", "", "33기 안드로이드"),
    OfficialNoticeMemberModel(6, "황보혜정", "", "33기 안드로이드"),
    OfficialNoticeMemberModel(7, "황보혜정", "", "33기 안드로이드"),
)

internal fun officialNoticeDummyMembers(
    notificationId: String?,
    tab: OfficialNoticeReadStatusType,
): ImmutableList<OfficialNoticeMemberModel>? {
    val detail = notificationId?.let(::officialNoticeDummyUiState)?.detail ?: return null
    val members = when (tab) {
        OfficialNoticeReadStatusType.READ -> dummyMembers.take(detail.readCount)
        OfficialNoticeReadStatusType.UNREAD -> dummyMembers.drop(detail.readCount).take(detail.unreadCount)
    }
    return members.toImmutableList()
}
