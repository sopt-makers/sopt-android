# Screen

## Structure

```text
feature/sopletter/     기능 모듈
  write/               화면
    XxxScreen.kt       XxxRoute, XxxScreen
    XxxViewModel.kt
    XxxContract.kt     XxxState, XxxSideEffect
    model/             XxxUiModel
    component/         이 화면에서만 쓰는 컴포저블
    navigation/        XxxNavigation.kt
  common/              기능 안 여러 화면이 같이 쓰는 코드
```

## Route and ViewModel

```kotlin
@Composable
fun XxxRoute(
    navigateUp: () -> Unit, // 이동은 navigateToX, navigateUp
    navigateToYyy: (id: Long) -> Unit,
    viewModel: XxxViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.sideEffect.flowWithLifecycle(lifecycleOwner.lifecycle).collect { sideEffect ->
            when (sideEffect) {
                is XxxSideEffect.NavigateToYyy -> navigateToYyy(sideEffect.id)
            }
        }
    }

    XxxScreen(
        uiState = uiState,
        onBackClick = navigateUp,
        onItemClick = viewModel::onItemClick,
    )
}

@Composable
private fun XxxScreen( // 상태와 콜백만 받고 이동할 목적지는 모른다
    uiState: XxxState,
    onBackClick: () -> Unit, // 콜백은 onXClick, onBackClick
    onItemClick: (id: Long) -> Unit,
    modifier: Modifier = Modifier,
) { ... }
```

```kotlin
@Immutable
data class XxxState( // API 응답 모양이 아니라 화면에 필요한 값
    val items: ImmutableList<XxxUiModel> = persistentListOf(),
    val isLoading: Boolean = false,
)

sealed interface XxxSideEffect { // 이동처럼 한 번만 일어나는 일
    data class NavigateToYyy(val id: Long) : XxxSideEffect
}
```

```kotlin
@HiltViewModel
class XxxViewModel @Inject constructor(
    private val xxxRepository: XxxRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(XxxState())
    val uiState: StateFlow<XxxState> = _uiState.asStateFlow()

    fun onItemClick(id: Long) {
        viewModelScope.launch { // 서버 호출은 ViewModel에서. Screen에서 suspend 함수를 부르지 않는다
            xxxRepository.getXxx(id)
                .onSuccess { ... }
                .onFailure { ... }
        }
    }
}
```

- `hiltViewModel`은 `androidx.hilt.lifecycle.viewmodel.compose`에서 import한다. `androidx.hilt.navigation.compose`는 deprecated다.
- Activity에는 화면 Composable을 두지 않는다. 대신 Route를 내비게이션 그래프에 등록한다.
