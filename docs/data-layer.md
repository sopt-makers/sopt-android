# Data Layer

```kotlin
@Serializable
data class XxxResponse(
    @SerialName("xxxId") val xxxId: Long, // 모든 필드에 @SerialName. 코드에서 이름을 바꿔도 응답이 깨지지 않는다
    @SerialName("title") val title: String,
)

interface XxxService {
    @GET("xxx/{xxxId}")
    suspend fun getXxx(@Path("xxxId") xxxId: Long): BaseResponse<XxxResponse> // 공통 응답 형식. data가 null로 올 수 있으면 BaseResponse<XxxResponse?>
}

internal class XxxRepositoryImpl @Inject constructor( // internal로 만들고 @Binds로 domain 인터페이스에 연결한다
    private val xxxService: XxxService,
) : XxxRepository {
    override suspend fun getXxx(xxxId: Long): Result<Xxx> = suspendRunCatching { // runCatching 대신 suspendRunCatching. ViewModel에서 다시 감싸지 않는다
        xxxService.getXxx(xxxId).data.toDomain() // DTO는 모듈 밖으로 내보내지 않고 domain 모델을 돌려준다
    }
}
```

- Service는 `@AppRetrofit` Retrofit으로 만든다. 기본값이 인증 포함이고, 인증이 필요 없으면 `@AppRetrofit(false)`다. `@OperationRetrofit`, `@AuthRetrofit`은 기존 API 전용이다.
