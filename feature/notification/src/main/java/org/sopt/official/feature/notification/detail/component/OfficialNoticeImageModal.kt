package org.sopt.official.feature.notification.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import org.sopt.official.common.util.noRippleClickable
import org.sopt.official.mds.MdsIcons
import org.sopt.official.mds.theme.SoptTheme

@Composable
internal fun OfficialNoticeImageModal(
    imageUrl: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .noRippleClickable(onClick = onDismiss)
                .background(SoptTheme.colors.bg.dim.default)
                .padding(SoptTheme.spacing.s16),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(MdsIcons.xCloseOutlined),
                contentDescription = null,
                tint = SoptTheme.colors.fg.neutral.bold,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(onClick = onDismiss)
                    .padding(SoptTheme.spacing.s10)
                    .size(24.dp)
            )

            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(SoptTheme.radius.r10))
            )
        }
    }
}

@Preview
@Composable
private fun OfficialNoticeImageModalPreview() {
    SoptTheme {
        OfficialNoticeImageModal(
            imageUrl = "",
            onDismiss = {}
        )
    }
}
