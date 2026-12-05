package org.sopt.official.feature.notification.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.sopt.official.mds.MdsIcons
import org.sopt.official.mds.theme.SoptTheme

@Composable
internal fun OfficialNoticeImage(
    imageUrl: String,
    onZoomClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(3f / 2f)
            .clip(RoundedCornerShape(SoptTheme.radius.r10))
            .border(
                width = 1.dp,
                color = SoptTheme.colors.stroke.neutral.subtle,
                shape = RoundedCornerShape(SoptTheme.radius.r10)
            )
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Icon(
            imageVector = ImageVector.vectorResource(MdsIcons.zoomInOutlined),
            contentDescription = null,
            tint = SoptTheme.colors.fg.neutral.bold,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(SoptTheme.spacing.s16)
                .clip(CircleShape)
                .clickable(onClick = onZoomClick)
                .background(SoptTheme.colors.bg.dim.default)
                .padding(SoptTheme.spacing.s6)
                .size(20.dp)
        )
    }
}

@Preview
@Composable
private fun OfficialNoticeImagePreview() {
    SoptTheme {
        OfficialNoticeImage(
            imageUrl = "",
            onZoomClick = {},
        )
    }
}
