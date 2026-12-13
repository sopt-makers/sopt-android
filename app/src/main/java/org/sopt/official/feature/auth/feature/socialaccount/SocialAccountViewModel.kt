/*
 * MIT License
 * Copyright 2025-2026 SOPT - Shout Our Passion Together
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
package org.sopt.official.feature.auth.feature.socialaccount

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.sopt.official.domain.auth.model.Auth
import org.sopt.official.domain.auth.model.User
import org.sopt.official.domain.auth.repository.AuthRepository
import org.sopt.official.feature.auth.model.AuthStatus
import org.sopt.official.localstorage.source.UserStorage
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SocialAccountViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userStorage: UserStorage,
) : ViewModel() {

    private val _state: MutableStateFlow<SocialAccountState> = MutableStateFlow(SocialAccountState())
    val state: StateFlow<SocialAccountState> = _state.asStateFlow()

    private val _sideEffect = MutableSharedFlow<SocialAccountSideEffect>()
    val sideEffect: SharedFlow<SocialAccountSideEffect> = _sideEffect.asSharedFlow()

    fun updateInitialState(
        status: String,
        name: String,
        phone: String
    ) {
        _state.update { currentState ->
            currentState.copy(
                status = status,
                name = name,
                phone = phone
            )
        }
    }

    fun connectSocialAccount(status: AuthStatus, token: String) {
        viewModelScope.launch {
            when (status) {
                AuthStatus.REGISTER -> signUp(token)
                AuthStatus.CHANGE_SOCIAL_PLATFORM -> changeAccount(token)
                else -> {}
            }
        }
    }

    private fun signUp(
        token: String,
    ) {
        viewModelScope.launch {
            authRepository.signUp(
                userRequest = User(
                    name = state.value.name,
                    phone = state.value.phone,
                    code = token,
                ),
                authRequest = Auth(
                    authPlatform = GOOGLE,
                )
            ).onSuccess {
                userStorage.saveNeedProfileSetup(true)
                _sideEffect.emit(SocialAccountSideEffect.NavigateToAuthMain)
            }.onFailure { showFailure(it) }
        }
    }

    private fun changeAccount(
        token: String,
    ) {
        viewModelScope.launch {
            authRepository.changeAccount(
                userRequest = User(
                    phone = state.value.phone,
                ),
                authRequest = Auth(
                    authPlatform = GOOGLE,
                    token = token,
                )
            ).onSuccess {
                _sideEffect.emit(SocialAccountSideEffect.NavigateToAuthMain)
            }.onFailure { showFailure(it) }
        }
    }

    private suspend fun showFailure(throwable: Throwable) {
        Timber.e(throwable)
        _sideEffect.emit(SocialAccountSideEffect.ShowToast(DEFAULT_ERROR_MESSAGE))
    }

    companion object {
        private const val GOOGLE = "GOOGLE"
        private const val DEFAULT_ERROR_MESSAGE = "요청에 실패했어요. 잠시 후 다시 시도해주세요."
    }
}
