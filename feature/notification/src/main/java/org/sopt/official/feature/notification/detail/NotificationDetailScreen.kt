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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.persistentListOf
import org.sopt.official.feature.notification.detail.component.NotificationDetailTopBar
import org.sopt.official.feature.notification.detail.component.OfficialNoticeConfirmBottomBar
import org.sopt.official.feature.notification.detail.component.OfficialNoticeImage
import org.sopt.official.feature.notification.detail.component.OfficialNoticeImageModal
import org.sopt.official.feature.notification.detail.model.NotificationDetailModel
import org.sopt.official.feature.notification.detail.model.NotificationDetailUiState
import org.sopt.official.feature.notification.detail.model.OfficialNoticeReadStatusType
import org.sopt.official.mds.MdsIcons
import org.sopt.official.mds.components.button.MdsActionButton
import org.sopt.official.mds.components.button.MdsActionButtonSize
import org.sopt.official.mds.components.button.MdsActionButtonType
import org.sopt.official.mds.theme.SoptTheme

@Composable
internal fun NotificationDetailRoute(
    viewModel: NotificationDetailViewModel,
    navigateUp: () -> Unit,
    navigateToNotificationList: () -> Unit,
    navigateToReadStatus: () -> Unit,
    navigateToLink: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NotificationDetailScreen(
        uiState = uiState,
        onBackClick = navigateUp,
        onBackToListClick = navigateToNotificationList,
        onLinkClick = navigateToLink,
        onConfirmClick = viewModel::confirmOfficialNotice,
        onReadMembersClick = {
            viewModel.onReadTabClick(OfficialNoticeReadStatusType.UNREAD)
            navigateToReadStatus()
        },
    )
}

@Composable
private fun NotificationDetailScreen(
    uiState: NotificationDetailUiState,
    onBackClick: () -> Unit,
    onBackToListClick: () -> Unit,
    onLinkClick: (String) -> Unit,
    onConfirmClick: () -> Unit,
    onReadMembersClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val detail = uiState.detail
    val isOfficialNotice = detail?.isOfficialNotice == true
    val topBarTitle = if (isOfficialNotice || uiState.isDeleted) "공식 공지" else "알림"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SoptTheme.colors.bg.layer.basement,
        topBar = {
            NotificationDetailTopBar(
                title = topBarTitle,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            when {
                detail != null && detail.isOfficialNotice -> OfficialNoticeConfirmBottomBar(
                    readCount = detail.readCount,
                    isConfirmed = detail.isConfirmed,
                    onReadMembersClick = onReadMembersClick,
                    onConfirmClick = onConfirmClick
                )

                uiState.isDeleted -> MdsActionButton(
                    text = "목록으로 돌아가기",
                    type = MdsActionButtonType.PRIMARY,
                    size = MdsActionButtonSize.LARGE,
                    onClick = onBackToListClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = SoptTheme.spacing.s20)
                        .padding(bottom = SoptTheme.spacing.s16)
                )

                detail?.link != null -> MdsActionButton(
                    text = "바로가기",
                    type = MdsActionButtonType.PRIMARY,
                    size = MdsActionButtonSize.LARGE,
                    onClick = { onLinkClick(detail.link.orEmpty()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            vertical = SoptTheme.spacing.s16,
                            horizontal = SoptTheme.spacing.s20,
                        )
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isDeleted) {
            DeletedNotificationContent(
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            NotificationDetailContent(
                detail = detail,
                onLinkClick = onLinkClick,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun NotificationDetailContent(
    detail: NotificationDetailModel?,
    onLinkClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var zoomImageUrl by rememberSaveable { mutableStateOf<String?>(null) }
    val isOfficialNotice = detail?.isOfficialNotice == true
    val imageUrls = detail?.imageUrls.orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = SoptTheme.spacing.s20,
                vertical = SoptTheme.spacing.s16,
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(SoptTheme.radius.r10))
                .background(SoptTheme.colors.bg.neutral.ghost)
                .padding(SoptTheme.spacing.s20),
        ) {
            Text(
                text = detail?.title.orEmpty(),
                style = SoptTheme.typography.title4,
                color = SoptTheme.colors.fg.neutral.bold
            )

            if (isOfficialNotice && detail.createdAt.isNotBlank()) {
                Text(
                    text = detail.createdAt,
                    style = SoptTheme.typography.label4,
                    color = SoptTheme.colors.fg.neutral.subtle,
                    modifier = Modifier.padding(top = SoptTheme.spacing.s4)
                )
            }

            Spacer(modifier = Modifier.height(SoptTheme.spacing.s12))

            HorizontalDivider(color = SoptTheme.colors.stroke.neutral.default)

            Text(
                text = detail?.content.orEmpty(),
                style = SoptTheme.typography.body1,
                color = SoptTheme.colors.fg.neutral.bold,
                modifier = Modifier.padding(top = SoptTheme.spacing.s20),
            )

            if (imageUrls.isNotEmpty()) {
                Spacer(modifier = Modifier.height(SoptTheme.spacing.s14))

                Column(
                    verticalArrangement = Arrangement.spacedBy(SoptTheme.spacing.s16)
                ) {
                    imageUrls.forEach { imageUrl ->
                        OfficialNoticeImage(
                            imageUrl = imageUrl,
                            onZoomClick = { zoomImageUrl = imageUrl }
                        )
                    }
                }
            }

            if (isOfficialNotice) {
                detail.link?.let { link ->
                    Spacer(modifier = Modifier.height(SoptTheme.spacing.s14))

                    MdsActionButton(
                        text = link,
                        type = MdsActionButtonType.SECONDARY,
                        size = MdsActionButtonSize.SMALL,
                        prefixIcon = MdsIcons.arrowUpRightOutlined,
                        onClick = { onLinkClick(link) }
                    )
                }
            }
        }
    }

    zoomImageUrl?.let { imageUrl ->
        OfficialNoticeImageModal(
            imageUrl = imageUrl,
            onDismiss = { zoomImageUrl = null }
        )
    }
}

@Composable
private fun DeletedNotificationContent(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(MdsIcons.alertCircleOutlined),
            contentDescription = null,
            tint = SoptTheme.colors.fg.neutral.subtle,
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "삭제된 공지예요.",
            style = SoptTheme.typography.label1,
            color = SoptTheme.colors.fg.neutral.subtle
        )

        Spacer(modifier = Modifier.height(SoptTheme.spacing.s8))

        Text(
            text = "더 이상 내용을 확인할 수 없어요.",
            style = SoptTheme.typography.label3,
            color = SoptTheme.colors.fg.neutral.ghost
        )
    }
}

private val previewNotice = NotificationDetailModel(
    notificationId = "1",
    title = "SOPT Playground 멘토링 오픈 공지",
    content = "안녕하세요 😊\n플레이그라운드 팀입니다.\n\n플레이그라운드의 새로운 기능으로 SOPT 회원들 간의 멘토링을 경험하실 수 있습니다.",
    createdAt = "2026.10.31 18:00",
    deepLink = null,
    webLink = "https://www.sopt.org",
    isOfficialNotice = true,
    imageUrls = persistentListOf("https://example.com/image1.png", "https://example.com/image2.png"),
    readCount = 4,
    unreadCount = 10,
)

@Preview
@Composable
private fun OfficialNoticeDetailPreview() {
    SoptTheme {
        NotificationDetailScreen(
            uiState = NotificationDetailUiState(detail = previewNotice),
            onBackClick = {},
            onBackToListClick = {},
            onLinkClick = {},
            onConfirmClick = {},
            onReadMembersClick = {}
        )
    }
}

@Preview
@Composable
private fun NotificationDetailPreview() {
    SoptTheme {
        NotificationDetailScreen(
            uiState = NotificationDetailUiState(detail = previewNotice.copy(isOfficialNotice = false, imageUrls = persistentListOf())),
            onBackClick = {},
            onBackToListClick = {},
            onLinkClick = {},
            onConfirmClick = {},
            onReadMembersClick = {}
        )
    }
}

@Preview
@Composable
private fun DeletedNotificationPreview() {
    SoptTheme {
        NotificationDetailScreen(
            uiState = NotificationDetailUiState(isDeleted = true),
            onBackClick = {},
            onBackToListClick = {},
            onLinkClick = {},
            onConfirmClick = {},
            onReadMembersClick = {}
        )
    }
}
