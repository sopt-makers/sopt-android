package org.sopt.official.feature.notification.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.sopt.official.mds.MdsIcons
import org.sopt.official.mds.components.button.MdsActionButton
import org.sopt.official.mds.components.button.MdsActionButtonSize
import org.sopt.official.mds.components.button.MdsActionButtonType
import org.sopt.official.mds.theme.SoptTheme

@Composable
internal fun OfficialNoticeConfirmBottomBar(
    readCount: Int,
    isConfirmed: Boolean,
    onReadMembersClick: () -> Unit,
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SoptTheme.colors.bg.layer.basement)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = SoptTheme.colors.stroke.neutral.subtle)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = SoptTheme.spacing.s20,
                    vertical = SoptTheme.spacing.s16,
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = SoptTheme.colors.fg.information.default
                        )
                    ) {
                        append("${readCount}명")
                    }
                    append("이 확인했어요")
                },
                style = SoptTheme.typography.label3,
                color = SoptTheme.colors.fg.neutral.bold
            )

            Row(
                modifier = Modifier.clickable(onClick = onReadMembersClick),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SoptTheme.spacing.s2),
            ) {
                Text(
                    text = "확인한 멤버 보기",
                    style = SoptTheme.typography.label3,
                    color = SoptTheme.colors.fg.neutral.subtle
                )

                Icon(
                    imageVector = ImageVector.vectorResource(MdsIcons.chevronRightOutlined),
                    contentDescription = null,
                    tint = SoptTheme.colors.fg.neutral.subtle,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        MdsActionButton(
            text = if (isConfirmed) "확인 완료" else "공지 확인하기",
            enabled = !isConfirmed,
            type = MdsActionButtonType.PRIMARY,
            size = MdsActionButtonSize.LARGE,
            onClick = onConfirmClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SoptTheme.spacing.s20)
        )

        Text(
            text = "버튼을 누르면 확인한 멤버로 표시됩니다.",
            style = SoptTheme.typography.body2,
            color = SoptTheme.colors.fg.neutral.ghost,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = SoptTheme.spacing.s8)
        )
    }
}

@Preview
@Composable
private fun OfficialNoticeConfirmBottomBarPreview() {
    SoptTheme {
        Column {
            OfficialNoticeConfirmBottomBar(
                readCount = 4,
                isConfirmed = false,
                onReadMembersClick = {},
                onConfirmClick = {}
            )
            OfficialNoticeConfirmBottomBar(
                readCount = 4,
                isConfirmed = true,
                onReadMembersClick = {},
                onConfirmClick = {}
            )
        }
    }
}
