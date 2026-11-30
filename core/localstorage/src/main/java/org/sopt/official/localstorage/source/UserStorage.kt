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
package org.sopt.official.localstorage.source

import kotlinx.coroutines.flow.Flow
import org.sopt.official.model.UserStatus

/**
 * 사용자 관련 로컬 저장소
 * @param userStatus 유저 상태
 * @param pushToken 푸시 토큰
 * @param platform 인증 플랫폼
 * @param isSopletterOnboardingCompleted 솝레터 온보딩 완료 여부
 * @param sopletterNickname 솝레터 프로필 닉네임
 * @param isAppjamMode 앱잼 모드 여부
 * @param isNotificationPermissionRequested 알림 권한 요청 여부
 * @param needProfileSetup 플그 프로필 등록 화면 노출 필요 여부 (회원가입 후 한 번 노출하기 전까지 true)
 * @param saveUserStatus 유저 상태 저장
 * @param savePushToken 푸시 토큰 저장
 * @param savePlatform 인증 플랫폼 저장
 * @param saveSopletterProfile 솝레터 온보딩 상태와 프로필 닉네임 저장
 * @param saveIsAppjamMode 앱잼 모드 여부 저장
 * @param saveNotificationPermissionRequested 알림 권한 요청 여부 저장
 * @param saveNeedProfileSetup 플그 프로필 등록 화면 노출 필요 여부 저장
 * @param clearUser 유저 정보 초기화
 * @param clearSopletterProfile 솝레터 온보딩 상태와 프로필 닉네임 캐시 초기화
 * */
interface UserStorage {
    val userStatus: Flow<UserStatus>
    val pushToken: Flow<String>
    val platform: Flow<String>
    val isSopletterOnboardingCompleted: Flow<Boolean?>
    val sopletterNickname: Flow<String?>
    val isAppjamMode: Flow<Boolean>
    val isNotificationPermissionRequested: Flow<Boolean>
    val needProfileSetup: Flow<Boolean>

    suspend fun saveUserStatus(status: UserStatus)
    suspend fun savePushToken(token: String)
    suspend fun savePlatform(platform: String)
    suspend fun saveSopletterProfile(isOnboarded: Boolean, nickname: String)
    suspend fun saveIsAppjamMode(isAppjamMode: Boolean)
    suspend fun saveNotificationPermissionRequested(isRequested: Boolean)
    suspend fun saveNeedProfileSetup(needProfileSetup: Boolean)
    suspend fun clearUser()
    suspend fun clearSopletterProfile()
}
