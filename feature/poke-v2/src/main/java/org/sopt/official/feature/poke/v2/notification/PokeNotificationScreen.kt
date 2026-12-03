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
package org.sopt.official.feature.poke.v2.notification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import org.sopt.official.designsystem.component.indicator.LoadingIndicator
import org.sopt.official.feature.poke.v2.component.PokeMessageBottomSheet
import org.sopt.official.feature.poke.v2.component.PokeMessageRow
import org.sopt.official.feature.poke.v2.component.PokeRelationChangeOverlay
import org.sopt.official.feature.poke.v2.component.PokeSnackBarType
import org.sopt.official.feature.poke.v2.component.PokeSnackBarVisuals
import org.sopt.official.feature.poke.v2.main.model.PokeMessageRowUiState
import org.sopt.official.feature.poke.v2.main.model.PokeUserUiState
import org.sopt.official.feature.poke.v2.model.PokeRelationChangeState
import org.sopt.official.feature.poke.v2.notification.component.PokeNotificationTopAppBar
import org.sopt.official.mds.theme.SoptTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokeNotificationRoute(
    navigateUp: () -> Unit,
    navigateToProfile: (Int) -> Unit,
    onShowSnackbar: (PokeSnackBarVisuals) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PokeNotificationViewModel = hiltViewModel()
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val notifications = viewModel.notifications.collectAsLazyPagingItems()
    val refreshState = notifications.loadState.refresh

    LaunchedEffect(refreshState) {
        if (refreshState is LoadState.Error) {
            onShowSnackbar(
                PokeSnackBarVisuals(
                    message = refreshState.error.message?.takeIf { it.isNotBlank() } ?: "문제가 발생했어요",
                    type = PokeSnackBarType.FAILURE
                )
            )
        }
    }

    var lottieState by remember { mutableStateOf<PokeRelationChangeState?>(null) }

    LaunchedEffect(viewModel.sideEffect, lifecycleOwner) {
        viewModel.sideEffect.flowWithLifecycle(lifecycleOwner.lifecycle)
            .collect { sideEffect ->
                when (sideEffect) {
                    is PokeNotificationSideEffect.ShowErrorSnackbar -> {
                        onShowSnackbar(PokeSnackBarVisuals(message = sideEffect.message, type = PokeSnackBarType.FAILURE))
                    }

                    is PokeNotificationSideEffect.ShowWarningSnackbar -> {
                        onShowSnackbar(PokeSnackBarVisuals(message = sideEffect.message, type = PokeSnackBarType.WARNING))
                    }

                    is PokeNotificationSideEffect.ShowSuccessSnackbar -> {
                        onShowSnackbar(PokeSnackBarVisuals(message = sideEffect.message, type = PokeSnackBarType.SUCCESS))
                    }

                    is PokeNotificationSideEffect.ShowLottie -> {
                        lottieState = sideEffect.state
                    }
                }
            }
    }

    PokeNotificationScreen(
        notifications = notifications,
        onNavigationIconClick = navigateUp,
        onProfileClick = navigateToProfile,
        onPokeClick = viewModel::onPokeButtonClick,
        onRefresh = viewModel::onRefresh,
        modifier = modifier,
    )

    if (uiState.bottomSheetVisibility) {
        PokeMessageBottomSheet(
            title = uiState.header,
            messages = uiState.pokeMessages,
            isAnonymous = uiState.isAnonymous,
            isAnonymousCheckboxLocked = uiState.target?.isAnonymousCheckboxLocked ?: false,
            onMessageClick = viewModel::onMessageClick,
            onDismissRequest = viewModel::closeBottomSheet,
            onAnonymousCheckboxClick = viewModel::toggleAnonymous
        )
    }

    val currentLottie = lottieState
    currentLottie?.let {
        PokeRelationChangeOverlay(
            relationChange = currentLottie,
            onRelationChangeLottieEnd = {
                lottieState =
                    if (currentLottie is PokeRelationChangeState.Soulmate) PokeRelationChangeState.SoulmateRevealed(currentLottie.user) else null
            },
            onSoulmateRevealEnd = { lottieState = null },
        )
    }
}

@Composable
private fun PokeNotificationScreen(
    notifications: LazyPagingItems<PokeMessageRowUiState>,
    onNavigationIconClick: () -> Unit,
    onProfileClick: (Int) -> Unit,
    onPokeClick: (PokeUserUiState) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val refreshState = notifications.loadState.refresh

    // loadState.refresh 는 첫 진입 로딩과 당겨서 새로고침을 구분하지 않으므로,
    // 인디케이터는 사용자가 당긴 경우에만 보여주고 첫 진입 로딩은 중앙 로딩으로 따로 그린다.
    var isPullRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(refreshState) {
        if (refreshState !is LoadState.Loading) isPullRefreshing = false
    }
    val isInitialLoading = refreshState is LoadState.Loading && !isPullRefreshing && notifications.itemCount == 0

    PullToRefreshBox(
        modifier = modifier,
        isRefreshing = isPullRefreshing,
        onRefresh = {
            isPullRefreshing = true
            onRefresh()
            notifications.refresh()
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            PokeNotificationTopAppBar(onNavigationIconClick = onNavigationIconClick)

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "누가 나를 찔렀어요",
                    style = SoptTheme.typography.title4,
                    color = SoptTheme.colors.fg.neutral.bold
                )

                Text(
                    text = "나도 찔러서 답장을 해보세요",
                    style = SoptTheme.typography.label4,
                    color = SoptTheme.colors.fg.neutral.subtle
                )
            }

            if (isInitialLoading) {
                LoadingIndicator()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        count = notifications.itemCount
                    ) { index ->
                        val notification = notifications[index]

                        notification?.let {
                            PokeMessageRow(
                                item = notification,
                                onProfileClick = onProfileClick,
                                onPokeClick = onPokeClick
                            )
                        }
                    }
                }
            }
        }
    }
}
