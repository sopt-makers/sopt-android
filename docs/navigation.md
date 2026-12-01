# Navigation

```kotlin
@Serializable
data class Xxx(
    val id: Long, // id 같은 작은 값만. enum은 R8 빌드에서 크래시가 날 수 있으니 String으로 넘긴다
) : Route

fun NavController.navigateToXxx(id: Long, navOptions: NavOptions? = null) {
    navigate(Xxx(id = id), navOptions)
}

fun NavGraphBuilder.xxxNavGraph(
    navigateUp: () -> Unit,
    navigateToYyy: (id: Long) -> Unit,
) {
    composable<Xxx> { // 화면이 여러 개인 기능은 composable 등록을 기능의 navigation/ 한 곳에 모은다
        XxxRoute(navigateUp = navigateUp, navigateToYyy = navigateToYyy)
    }
}
```

- 푸시 알림, 딥링크로 들어오거나 흐름이 끝나 돌아갈 때는 `popUpTo`로 백스택을 정리한다.
- 개발 중인 화면의 임시 진입점은 `BuildConfig.DEBUG`일 때만 보이게 한다.
