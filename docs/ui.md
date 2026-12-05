# UI

```kotlin
import org.sopt.official.mds.MdsIcons
import org.sopt.official.mds.components.button.MdsActionButton
import org.sopt.official.mds.theme.SoptTheme // org.sopt.official.designsystem.SoptTheme은 legacy라 새 UI에 쓰지 않는다

@Composable
fun XxxSection(
    onConfirmClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(SoptTheme.colors.bg.layer.basement) // 색, 간격, 모서리는 SoptTheme 토큰으로. 값을 직접 쓰지 않는다
            .padding(horizontal = SoptTheme.spacing.s20),
    ) {
        Text(
            text = stringResource(R.string.xxx_title),
            style = SoptTheme.typography.title4,
            color = SoptTheme.colors.fg.neutral.bold,
        )
        MdsActionButton( // 버튼, 태그, 칩, 다이얼로그는 Mds 컴포넌트가 있는지 먼저 찾는다
            text = stringResource(R.string.xxx_confirm),
            type = MdsActionButtonType.PRIMARY,
            size = MdsActionButtonSize.MEDIUM,
            prefixIcon = MdsIcons.checkCircleFilled,
            onClick = onConfirmClick,
        )
    }
}

@Preview
@Composable
private fun XxxSectionPreview() {
    SoptTheme {
        XxxSection(onConfirmClick = {})
    }
}
```

- MDS는 배포 전이라 `libs/mds`에 aar로 넣어 두었고, 배포되면 의존성으로 교체한다. 그 전까지 컴포넌트와 토큰 소스는 [sopt-makers/SOPT-Android-mds](https://github.com/sopt-makers/SOPT-Android-mds)의 `mds/src/main/java/org/sopt/official/mds/`에서 찾는다.
