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
package org.sopt.official.feature.sopletter.write

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.sopt.official.domain.sopletter.repository.SopletterRepository
import org.sopt.official.domain.sopletter.onboarding.usecase.SopletterProfileUseCase
import org.sopt.official.feature.sopletter.common.util.isSopletterNotFound
import org.sopt.official.feature.sopletter.common.model.SopletterSnackbarType
import org.sopt.official.feature.sopletter.write.model.SopletterWriteSideEffect
import org.sopt.official.feature.sopletter.write.model.SopletterWriteUiState
import org.sopt.official.feature.sopletter.write.navigation.SopletterWrite
import org.sopt.official.sopletter.repository.SopletterWriteRepository
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class SopletterWriteViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sopletterWriteRepository: SopletterWriteRepository,
    private val profileUseCase: SopletterProfileUseCase,
    private val sopletterRepository: SopletterRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SopletterWriteUiState(selectedTopicId = savedStateHandle.toRoute<SopletterWrite>().topicId),
    )
    val uiState: StateFlow<SopletterWriteUiState> = _uiState.asStateFlow()

    private val _sideEffect = MutableSharedFlow<SopletterWriteSideEffect>()
    val sideEffect: SharedFlow<SopletterWriteSideEffect> = _sideEffect.asSharedFlow()

    init {
        fetchWriterProfile()
        fetchTopics()
    }

    private fun fetchWriterProfile() {
        viewModelScope.launch {
            val nickname = profileUseCase.cachedNickname()
                ?: profileUseCase.refresh().getOrNull()?.nickname
                ?: return@launch
            _uiState.update { it.copy(writerName = nickname) }
        }
    }

    private fun fetchTopics() {
        viewModelScope.launch {
            sopletterRepository.getTopics(type = null)
                .onSuccess { topics ->
                    _uiState.update { it.copy(topics = topics.toPersistentList()) }
                }
                .onFailure { error ->
                    Timber.e(error)
                    if (!showOnboardingDialogIfRequired(error)) {
                        _sideEffect.emit(SopletterWriteSideEffect.ShowSnackbar(message = "일시적인 오류가 발생했어요.", type = SopletterSnackbarType.FAILURE))
                    }
                }
        }
    }

    fun selectTopic(topicId: Long) {
        _uiState.update { it.copy(selectedTopicId = topicId) }
    }

    fun postSopletter(content: String) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false) }

            sopletterWriteRepository.postSopletter(
                topicId = _uiState.value.selectedTopicId,
                content = content
            ).onSuccess { response ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        writerName = response.authorNickname
                    )
                }
                _sideEffect.emit(SopletterWriteSideEffect.ShowSnackbar(message = "메세지 작성을 완료했어요.", type = SopletterSnackbarType.SUCCESS))
                _uiState.value.selectedTopicId?.let { topicId ->
                    _sideEffect.emit(SopletterWriteSideEffect.NavigateToMain(topicId = topicId))
                }

            }.onFailure { error ->
                val isOnboardingRequired = showOnboardingDialogIfRequired(error)
                _uiState.update { it.copy(isLoading = false, isError = !isOnboardingRequired) }

                if (!isOnboardingRequired) {
                    _sideEffect.emit(SopletterWriteSideEffect.ShowSnackbar(message = "일시적인 오류가 발생했어요.", type = SopletterSnackbarType.FAILURE))
                }
            }
        }
    }

    fun onLimitExceeded() {
        viewModelScope.launch {
            _sideEffect.emit(SopletterWriteSideEffect.ShowSnackbar(message = "공백 포함 350자 이하로만 작성할 수 있어요.", type = SopletterSnackbarType.WARNING))
        }
    }

    private suspend fun showOnboardingDialogIfRequired(error: Throwable): Boolean {
        if (!error.isSopletterNotFound()) return false
        val profile = profileUseCase.refresh().getOrNull() ?: return false
        if (profile.isOnboarded) return false

        _uiState.update { it.copy(isShowOnboardingDialog = true) }
        return true
    }
}
