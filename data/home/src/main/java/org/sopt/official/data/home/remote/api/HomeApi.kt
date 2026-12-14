/*
 * MIT License
 * Copyright 2023-2026 SOPT - Shout Our Passion Together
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
package org.sopt.official.data.home.remote.api

import org.sopt.official.data.home.remote.response.HomeAppServicesResponseDto
import org.sopt.official.data.home.remote.response.HomeDescriptionResponseDto
import org.sopt.official.data.home.remote.response.HomeFloatingToastDto
import org.sopt.official.data.home.remote.response.HomeLatestPostsResponseDto
import org.sopt.official.data.home.remote.response.HomePopularPostsResponseDto
import org.sopt.official.data.home.remote.response.HomeReviewFormResponseDto
import org.sopt.official.common.network.BaseResponse
import retrofit2.http.GET

internal interface HomeApi {

    @GET("home/description")
    suspend fun getHomeDescription(): BaseResponse<HomeDescriptionResponseDto>

    // TODO: isAppjamMode 소유권이 tab-app-service-info로 옮겨가 이 응답의 isAppjamMode는 더 이상 쓰지 않음. 우선 필드는 남겨둠.
    @GET("home/app-service")
    suspend fun getHomeAppService(): BaseResponse<HomeAppServicesResponseDto>

    @GET("home/tab-app-service-info")
    suspend fun getTabAppService(): BaseResponse<HomeAppServicesResponseDto>

    @GET("home/review-form")
    suspend fun getReviewForm(): BaseResponse<HomeReviewFormResponseDto>

    @GET("home/floating-button")
    suspend fun getHomeFloatingToast(): BaseResponse<HomeFloatingToastDto>

    @GET("home/posts/popular")
    suspend fun getHomePopularPosts(): BaseResponse<HomePopularPostsResponseDto>

    @GET("home/posts/latest")
    suspend fun getHomeLatestPosts(): BaseResponse<HomeLatestPostsResponseDto>
}
