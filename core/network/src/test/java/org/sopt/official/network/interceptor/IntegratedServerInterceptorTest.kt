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
package org.sopt.official.network.interceptor

import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test

class IntegratedServerInterceptorTest {

    private fun sentUrlOf(requestUrl: String, isIntegratedServerEnabled: Boolean): String {
        var sentUrl = ""
        val client = OkHttpClient.Builder()
            .addInterceptor(
                IntegratedServerInterceptor(
                    legacyServerUrls = listOf("https://app.example.com/api/v2/", "https://auth.example.com/"),
                    integratedServerUrl = "https://api.example.com/api/v2/",
                    isIntegratedServerEnabled = { isIntegratedServerEnabled },
                ),
            )
            .addInterceptor { chain ->
                sentUrl = chain.request().url.toString()
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("".toResponseBody())
                    .build()
            }
            .build()
        client.newCall(Request.Builder().url(requestUrl).build()).execute().close()
        return sentUrl
    }

    @Test
    fun `통합 서버를 쓰지 않으면 주소를 그대로 둔다`() {
        val sentUrl = sentUrlOf("https://app.example.com/api/v2/home", isIntegratedServerEnabled = false)

        assertEquals("https://app.example.com/api/v2/home", sentUrl)
    }

    @Test
    fun `통합 서버를 쓰면 기존 서버의 host만 통합 서버로 바꾼다`() {
        val sentUrl = sentUrlOf("https://auth.example.com/api/v1/auth/phone?type=APP", isIntegratedServerEnabled = true)

        assertEquals("https://api.example.com/api/v1/auth/phone?type=APP", sentUrl)
    }

    @Test
    fun `기존 서버가 아닌 주소는 바꾸지 않는다`() {
        val sentUrl = sentUrlOf("https://s3.example.com/image.png", isIntegratedServerEnabled = true)

        assertEquals("https://s3.example.com/image.png", sentUrl)
    }
}
