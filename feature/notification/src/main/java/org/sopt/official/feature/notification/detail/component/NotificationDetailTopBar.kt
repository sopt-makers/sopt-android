package org.sopt.official.feature.notification.detail.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.sopt.official.mds.MdsIcons
import org.sopt.official.mds.theme.SoptTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NotificationDetailTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = SoptTheme.typography.title5
            )
        },
        navigationIcon = {
            Icon(
                imageVector = ImageVector.vectorResource(MdsIcons.chevronLeftOutlined),
                contentDescription = null,
                modifier = Modifier
                    .padding(start = SoptTheme.spacing.s20)
                    .size(24.dp)
                    .clickable(onClick = onBackClick)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = SoptTheme.colors.bg.layer.basement,
            titleContentColor = SoptTheme.colors.fg.neutral.bold,
            navigationIconContentColor = SoptTheme.colors.fg.neutral.bold
        ),
        modifier = modifier
    )
}

@Preview
@Composable
private fun NotificationDetailTopBarPreview() {
    SoptTheme {
        NotificationDetailTopBar(
            title = "공식 공지",
            onBackClick = {}
        )
    }
}
