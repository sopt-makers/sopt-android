/*
 * MIT License
 * Copyright 2026 SOPT - Shout Our Passion Together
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
package org.sopt.official.network.converter

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import org.sopt.official.common.network.BaseResponse
import retrofit2.Retrofit

class BaseResponseConverterFactoryTest {

    @Serializable
    data class Sample(val name: String)

    private interface SampleApi {
        fun wrapped(): BaseResponse<Sample>
        fun nullable(): BaseResponse<Sample?>
        fun empty(): BaseResponse<Unit?>
        fun raw(): Sample
    }

    private val factory = BaseResponseConverterFactory(Json { ignoreUnknownKeys = true })
    private val retrofit = Retrofit.Builder().baseUrl("https://example.com/").build()

    private fun convert(method: String, body: String): Any? {
        val type = SampleApi::class.java.getMethod(method).genericReturnType
        return factory.responseBodyConverter(type, emptyArray(), retrofit)!!
            .convert(body.toResponseBody("application/json".toMediaType()))
    }

    @Test
    fun `공통 형식 응답은 그대로 읽는다`() {
        val result = convert("wrapped", """{"success":true,"message":"성공","data":{"name":"솝트"}}""")

        assertEquals(BaseResponse(true, "성공", Sample("솝트")), result)
    }

    @Test
    fun `message가 없는 공통 형식 응답도 그대로 읽는다`() {
        val result = convert("wrapped", """{"success":true,"data":{"name":"솝트"}}""")

        assertEquals(BaseResponse(true, "", Sample("솝트")), result)
    }

    @Test
    fun `기존 형식 응답은 data로 감싸서 읽는다`() {
        val result = convert("wrapped", """{"name":"솝트"}""")

        assertEquals(BaseResponse(true, "", Sample("솝트")), result)
    }

    @Test
    fun `공통 형식의 data가 null이면 null로 읽는다`() {
        val result = convert("nullable", """{"success":true,"message":"성공","data":null}""")

        assertEquals(BaseResponse(true, "성공", null), result)
    }

    @Test
    fun `빈 응답은 data가 null인 응답으로 읽는다`() {
        val result = convert("empty", "")

        assertEquals(BaseResponse(true, "", null), result)
    }

    @Test
    fun `non-null 타입에 빈 응답이 와도 data를 null로 읽는다`() {
        val result = convert("wrapped", "")

        assertEquals(BaseResponse(true, "", null), result)
    }

    @Test
    fun `BaseResponse가 아닌 타입은 그대로 읽는다`() {
        val result = convert("raw", """{"name":"솝트"}""")

        assertEquals(Sample("솝트"), result)
    }
}
