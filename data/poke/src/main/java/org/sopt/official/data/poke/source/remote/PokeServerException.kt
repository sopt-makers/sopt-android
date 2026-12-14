/*
 * MIT License
 * Copyright 2024-2026 SOPT - Shout Our Passion Together
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package org.sopt.official.data.poke.source.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.sopt.official.common.coroutines.suspendRunCatching
import retrofit2.HttpException

/** 서버 에러 응답 본문. 예: `{"message":"이미 찌르기를 보낸 친구입니다.","status":"CONFLICT","errors":[]}` */
@Serializable
private data class PokeErrorBody(
    @SerialName("message")
    val message: String = "",
)

private val errorJson = Json { ignoreUnknownKeys = true }

/**
 * 사용자에게 보여줘도 되는 서버 사유만 [message] 로 가지는 예외.
 *
 * [HttpException.message] 의 "HTTP 409 " 나 타임아웃/네트워크 예외의 영문 시스템 메시지는 사용자에게 보여줄 수 없다.
 * 서버 사유가 없거나 비어 있으면 [message] 는 `null` 이라, 화면은 기본 문구로 대체할 수 있다.
 */
class PokeServerException(
    message: String?,
    cause: Throwable,
) : Exception(message, cause)

/**
 * 실패를 [PokeServerException] 으로 바꿔, [Throwable.message] 에 서버가 준 사유만 남긴다.
 * [HttpException] 이면 에러 본문의 `message` 를 담고, 본문을 읽거나 파싱하지 못하거나 그 외 예외(타임아웃, 네트워크 등)이면 `null` 로 둔다.
 */
internal suspend fun Throwable.withServerMessage(): Throwable {
    val bodyMessage = (this as? HttpException)?.let { exception ->
        withContext(Dispatchers.IO) {
            suspendRunCatching {
                exception.response()?.errorBody()?.string()?.let { errorJson.decodeFromString<PokeErrorBody>(it).message }
            }.getOrNull()
        }
    }
    return PokeServerException(bodyMessage?.takeIf { it.isNotBlank() }, this)
}
