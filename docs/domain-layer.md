# Domain Layer

```kotlin
// 레포지토리 여러 개를 조합할 때
class GetXxxDetailUseCase @Inject constructor(
    private val xxxRepository: XxxRepository,
    private val yyyRepository: YyyRepository,
) {
    suspend operator fun invoke(id: Long): Result<XxxDetail> = ...
}

// 여러 화면이 같이 쓰는 규칙
class ValidateXxxUseCase @Inject constructor() {
    operator fun invoke(value: String): XxxValidation = ...
}

class XxxViewModel @Inject constructor(
    private val validateXxx: ValidateXxxUseCase,
    private val xxxRepository: XxxRepository, // 호출 한 번으로 끝나면 레포지토리를 바로 쓴다
) : ViewModel()
```

- 레포지토리 함수 하나를 넘기기만 하는 UseCase는 만들지 않는다.
