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

import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.BufferedSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class PokeServerExceptionTest {
    private fun httpException(code: Int, body: String) =
        HttpException(Response.error<Unit>(code, body.toResponseBody("application/json".toMediaType())))

    @Test
    fun `에러 본문의 message 를 예외 메시지로 사용한다`() = runBlocking {
        val original = httpException(409, """{"message":"이미 찌르기를 보낸 친구입니다.","status":"CONFLICT","errors":[]}""")

        val result = original.withServerMessage()

        assertTrue(result is PokeServerException)
        assertEquals("이미 찌르기를 보낸 친구입니다.", result.message)
        assertSame(original, result.cause)
    }

    @Test
    fun `에러 본문을 파싱할 수 없으면 메시지는 null 이다`() = runBlocking {
        assertNull(httpException(500, "not a json").withServerMessage().message)
    }

    @Test
    fun `에러 본문의 message 가 비어 있으면 메시지는 null 이다`() = runBlocking {
        assertNull(httpException(404, """{"message":"","status":"NOT_FOUND","errors":[]}""").withServerMessage().message)
    }

    @Test
    fun `HttpException 이 아니면 시스템 메시지를 숨기고 원인만 보존한다`() = runBlocking {
        val error = IOException("Unable to resolve host")

        val result = error.withServerMessage()

        assertTrue(result is PokeServerException)
        assertNull(result.message)
        assertSame(error, result.cause)
    }

    @Test
    fun `본문을 읽는 중 취소되면 삼키지 않고 다시 던진다`() {
        val cancelingBody = object : ResponseBody() {
            override fun contentType() = "application/json".toMediaType()
            override fun contentLength() = -1L
            override fun source(): BufferedSource = throw CancellationException("canceled")
        }
        val exception = HttpException(Response.error<Unit>(500, cancelingBody))

        assertThrows(CancellationException::class.java) {
            runBlocking { exception.withServerMessage() }
        }
    }
}
