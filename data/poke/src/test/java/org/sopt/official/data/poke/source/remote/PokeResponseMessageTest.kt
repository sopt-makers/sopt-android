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

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class PokeResponseMessageTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun errorResponse(code: Int, body: String): Response<Unit> =
        Response.error(code, body.toResponseBody("application/json".toMediaType()))

    @Test
    fun `실패 응답이면 에러 본문의 message 를 사용한다`() {
        val response = errorResponse(409, """{"message":"이미 찌르기를 보낸 친구입니다.","status":"CONFLICT","errors":[]}""")

        assertEquals("이미 찌르기를 보낸 친구입니다.", response.responseMessage(json))
    }

    @Test
    fun `에러 본문을 파싱할 수 없으면 상태 문구로 대체한다`() {
        val response = errorResponse(500, "not a json")

        assertEquals(response.message(), response.responseMessage(json))
    }

    @Test
    fun `에러 본문의 message 가 비어 있으면 상태 문구로 대체한다`() {
        val response = errorResponse(404, """{"message":"","status":"NOT_FOUND","errors":[]}""")

        assertEquals(response.message(), response.responseMessage(json))
    }

    @Test
    fun `성공 응답이면 상태 문구를 그대로 사용한다`() {
        val response = Response.success(Unit)

        assertEquals(response.message(), response.responseMessage(json))
    }
}
