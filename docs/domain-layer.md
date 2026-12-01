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
    private val xxxRepository: XxxRepository,
) : ViewModel()
```

- UseCase는 비즈니스 로직뿐 아니라 기능의 의도 표현과 계층 간 의존성 분리를 위해 쓸 수 있다. 명확한 책임 없이 레포지토리 함수를 넘기기만 하는 UseCase는 만들지 않는다.
