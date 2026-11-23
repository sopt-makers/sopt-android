/*
 * MIT License
 * Copyright 2024 SOPT - Shout Our Passion Together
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

import kotlinx.serialization.SerialName
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException

/** 서버 에러 응답 본문. 예: `{"message":"이미 찌르기를 보낸 친구입니다.","status":"CONFLICT","errors":[]}` */
@Serializable
internal data class PokeErrorBody(
    @SerialName("message")
    val message: String = "",
)

/**
 * 도메인 응답(`responseMessage`)에 담을 메시지.
 *
 * [Response.message] 는 HTTP 상태 문구라 HTTP/2 에서는 항상 빈 값이다. 서버가 내려주는 실제 에러 사유는
 * 에러 본문(`errorBody`)에 있으므로, 실패 응답이면 본문의 `message` 를 우선하고 읽기(IOException)나 파싱(SerializationException)에 실패했을 때만 상태 문구로 대체한다.
 */
internal fun Response<*>.responseMessage(json: Json): String {
    if (isSuccessful) return message()

    val bodyMessage = try {
        errorBody()?.string()?.let { json.decodeFromString<PokeErrorBody>(it).message }
    } catch (e: SerializationException) {
        null
    } catch (e: IOException) {
        null
    }

    return bodyMessage?.takeIf { it.isNotBlank() } ?: message()
}
