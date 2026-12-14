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
package org.sopt.official.feature.notification.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.sopt.official.domain.notification.usecase.GetNotificationDetailUseCase
import org.sopt.official.domain.notification.usecase.UpdateNotificationReadingStateUseCase
import org.sopt.official.feature.notification.detail.model.OfficialNoticeReadStatusType
import org.sopt.official.feature.notification.detail.model.NotificationDetailUiState
import org.sopt.official.feature.notification.detail.model.toUiModel
import timber.log.Timber

@HiltViewModel
class NotificationDetailViewModel @Inject constructor(
    private val getNotificationDetailUseCase: GetNotificationDetailUseCase,
    private val updateNotificationReadingStateUseCase: UpdateNotificationReadingStateUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val notificationId = savedStateHandle.get<String>("notificationId").orEmpty()
    private val _uiState = MutableStateFlow(NotificationDetailUiState())
    val uiState: StateFlow<NotificationDetailUiState> = _uiState.asStateFlow()

    init {
        getNotificationDetail(notificationId)
    }

    // TODO: 서버 구현 완료 이후 더미 삭제
    fun getNotificationDetail(id: String) {
        officialNoticeDummyUiState(id)?.let {
            _uiState.value = it
            return
        }
        viewModelScope.launch {
            getNotificationDetailUseCase(id).onSuccess {
                _uiState.value = NotificationDetailUiState(detail = it.toUiModel())
                updateNotificationReadingState(it.notificationId)
            }.onFailure {
                Timber.e(it)
            }
        }
    }

    // TODO: 서버 구현 완료 이후 실제 데이터 반영
    fun confirmOfficialNotice() {
        if (_uiState.value.detail?.isOfficialNotice != true) return
        _uiState.update { it.copy(detail = it.detail?.copy(isConfirmed = true)) }
    }

    // TODO: 서버 구현 완료 이후 api 연동
    fun onReadTabClick(tab: OfficialNoticeReadStatusType) {
        val members = officialNoticeDummyMembers(_uiState.value.detail?.notificationId, tab) ?: persistentListOf()
        _uiState.update { it.copy(selectedReadTab = tab, readStatusMembers = members) }
    }

    private suspend fun updateNotificationReadingState(id: String) {
        runCatching {
            updateNotificationReadingStateUseCase(id)
        }.onFailure {
            Timber.e(it)
        }
    }
}
