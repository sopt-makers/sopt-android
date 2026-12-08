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
package org.sopt.official.feature.notification.detail.readstatus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.sopt.official.feature.notification.detail.NotificationDetailViewModel
import org.sopt.official.feature.notification.detail.component.NotificationDetailTopBar
import org.sopt.official.feature.notification.detail.model.OfficialNoticeMemberModel
import org.sopt.official.feature.notification.detail.model.OfficialNoticeReadStatusType
import org.sopt.official.mds.MdsIcons
import org.sopt.official.mds.components.avatar.MdsAvatar
import org.sopt.official.mds.components.avatar.MdsAvatarFallbackType
import org.sopt.official.mds.components.chip.MdsChip
import org.sopt.official.mds.components.chip.MdsChipSize
import org.sopt.official.mds.components.chip.MdsChipType
import org.sopt.official.mds.theme.SoptTheme

@Composable
internal fun OfficialNoticeReadStatusRoute(
    viewModel: NotificationDetailViewModel,
    navigateUp: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OfficialNoticeReadStatusScreen(
        members = uiState.readStatusMembers,
        unreadCount = uiState.detail?.unreadCount ?: 0,
        readCount = uiState.detail?.readCount ?: 0,
        selectedTab = uiState.selectedReadTab,
        onTabClick = viewModel::onReadTabClick,
        onBackClick = navigateUp,
    )
}

@Composable
private fun OfficialNoticeReadStatusScreen(
    members: ImmutableList<OfficialNoticeMemberModel>,
    unreadCount: Int,
    readCount: Int,
    selectedTab: OfficialNoticeReadStatusType,
    onTabClick: (OfficialNoticeReadStatusType) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SoptTheme.colors.bg.layer.basement,
        topBar = {
            NotificationDetailTopBar(
                title = "공지 확인 현황",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(SoptTheme.spacing.s4),
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = SoptTheme.spacing.s20,
                    vertical = SoptTheme.spacing.s12,
                ),
                horizontalArrangement = Arrangement.spacedBy(SoptTheme.spacing.s10),
            ) {
                OfficialNoticeReadStatusType.entries.forEach { tab ->
                    val count = when (tab) {
                        OfficialNoticeReadStatusType.UNREAD -> unreadCount
                        OfficialNoticeReadStatusType.READ -> readCount
                    }
                    MdsChip(
                        text = "${tab.label} ${count}명",
                        selected = selectedTab == tab,
                        onClick = { onTabClick(tab) },
                        type = MdsChipType.SOLID,
                        size = MdsChipSize.SMALL
                    )
                }
            }

            if (members.isEmpty()) {
                OfficialNoticeReadStatusEmpty(selectedTab = selectedTab)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = members,
                        key = { it.memberId }
                    ) { member ->
                        OfficialNoticeMemberItem(member = member)
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialNoticeReadStatusEmpty(
    selectedTab: OfficialNoticeReadStatusType,
    modifier: Modifier = Modifier,
) {
    val (icon, message) = when (selectedTab) {
        OfficialNoticeReadStatusType.UNREAD -> MdsIcons.usersCheckFilled to "모든 회원이 공지를 읽었어요!"
        OfficialNoticeReadStatusType.READ -> MdsIcons.usersXFilled to "아직 공지를 읽은 회원이 없어요."
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(icon),
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = SoptTheme.colors.fg.neutral.ghost,
        )

        Spacer(modifier = Modifier.height(SoptTheme.spacing.s16))

        Text(
            text = message,
            style = SoptTheme.typography.body1,
            color = SoptTheme.colors.fg.neutral.ghost,
        )
    }
}

@Composable
private fun OfficialNoticeMemberItem(
    member: OfficialNoticeMemberModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = SoptTheme.spacing.s20,
                    vertical = SoptTheme.spacing.s10,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MdsAvatar(
                imageUrl = member.profileImage,
                size = 50.dp,
                fallbackType = MdsAvatarFallbackType.SUBTLE,
                strokeColor = SoptTheme.colors.stroke.neutral.defaultFocused
            )

            Text(
                text = member.name,
                style = SoptTheme.typography.heading4,
                color = SoptTheme.colors.fg.neutral.bold,
                modifier = Modifier.padding(start = SoptTheme.spacing.s10)
            )

            Text(
                text = member.generationPart,
                style = SoptTheme.typography.label4,
                color = SoptTheme.colors.fg.neutral.subtle,
                modifier = Modifier.padding(start = SoptTheme.spacing.s8)
            )
        }

        HorizontalDivider(color = SoptTheme.colors.stroke.neutral.ghost)
    }
}

@Preview
@Composable
private fun OfficialNoticeReadStatusScreenPreview() {
    SoptTheme {
        OfficialNoticeReadStatusScreen(
            members = persistentListOf(
                OfficialNoticeMemberModel(1, "황보혜정", "", "33기 안드로이드"),
                OfficialNoticeMemberModel(2, "황보혜정", "", "33기 안드로이드"),
                OfficialNoticeMemberModel(3, "황보혜정", "", "33기 안드로이드"),
            ),
            unreadCount = 10,
            readCount = 4,
            selectedTab = OfficialNoticeReadStatusType.UNREAD,
            onTabClick = {},
            onBackClick = {}
        )
    }
}
