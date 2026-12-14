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

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Response

/**
 * 기존 서버로 가는 요청을 통합 서버로 보내는 Interceptor
 *
 * Retrofit의 baseUrl이 생성 시점에 고정되어 요청마다 전환 여부 확인
 */
class IntegratedServerInterceptor(
    legacyServerUrls: List<String>,
    integratedServerUrl: String,
    private val isIntegratedServerEnabled: () -> Boolean,
) : Interceptor {
    private val legacyHosts = legacyServerUrls.map { it.toHttpUrl().host }.toSet()
    private val integratedHost by lazy { integratedServerUrl.toHttpUrl().host }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!isIntegratedServerEnabled() || request.url.host !in legacyHosts) {
            return chain.proceed(request)
        }
        val url = request.url.newBuilder().host(integratedHost).build()
        return chain.proceed(request.newBuilder().url(url).build())
    }
}
