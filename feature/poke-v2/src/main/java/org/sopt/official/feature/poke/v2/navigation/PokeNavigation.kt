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
package org.sopt.official.feature.poke.v2.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.sopt.official.core.navigation.MainTabRoute
import org.sopt.official.feature.poke.v2.bridge.PokeEntryRoute
import org.sopt.official.feature.poke.v2.bridge.navigation.PokeEntry
import org.sopt.official.feature.poke.v2.component.PokeScaffold
import org.sopt.official.feature.poke.v2.component.PokeSnackBarVisuals
import org.sopt.official.feature.poke.v2.friend.PokeFriendRoute
import org.sopt.official.feature.poke.v2.friend.navigation.PokeFriend
import org.sopt.official.feature.poke.v2.friend.navigation.navigateToPokeFriend
import org.sopt.official.feature.poke.v2.main.PokeMainRoute
import org.sopt.official.feature.poke.v2.main.navigation.PokeMain
import org.sopt.official.feature.poke.v2.notification.PokeNotificationRoute
import org.sopt.official.feature.poke.v2.notification.navigation.PokeNotification
import org.sopt.official.feature.poke.v2.notification.navigation.navigateToPokeNotification
import org.sopt.official.feature.poke.v2.onboarding.PokeOnboardingRoute
import org.sopt.official.feature.poke.v2.onboarding.navigation.PokeOnboarding
import org.sopt.official.model.UserStatus

@Serializable
data object PokeGraph : MainTabRoute

fun NavController.navigateToPoke(navOptions: NavOptions? = null) {
    navigate(PokeGraph, navOptions)
}

/**
 * 콕 찌르기 그래프.
 *
 * nav stack 과 controller 는 전부 `feature:main`의 [navController] 가 소유한다 — poke-v2 는
 * 자체 `NavHost`/`rememberNavController()` 를 두지 않고, 전달받은 [navController] 위에
 * 자신의 destination 들만 얹는다.
 *
 * [PokeGraph] 의 자손인 destination들은 [rememberPokeGraphSnackbarHostState] 를 통해 같은
 * `SnackbarHostState` 를 공유한다(예: [PokeEntry] -> [PokeOnboarding] 로 이동해도 동일 인스턴스).
 * [PokeFriend] 처럼 [PokeGraph] 바깥에 독립적으로 등록된 destination에서 호출하면, 조상에
 * [PokeGraph] 가 없다는 걸 감지해 예외 없이 로컬(비공유) `SnackbarHostState` 로 폴백한다.
 */
fun NavGraphBuilder.pokeGraph(
    navController: NavController,
    userStatus: UserStatus,
    navigateUp: () -> Unit,
    navigateToProfile: (userId: Int) -> Unit,
) {
    navigation<PokeGraph>(startDestination = PokeEntry) {
        // 브릿지 화면 - 로딩. 신규 유저 여부를 판별해 온보딩/메인으로 분기한다.
        composable<PokeEntry> {
            PokeEntryRoute(
                navigateToOnboarding = {
                    navController.navigate(PokeOnboarding(userStatus = userStatus.name)) {
                        popUpTo<PokeEntry> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                navigateToMain = {
                    navController.navigate(PokeMain) {
                        popUpTo<PokeEntry> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                navigateUp = navigateUp,
            )
        }

        pokeComposable<PokeOnboarding>(navController, navigateUp) { innerPadding, onShowSnackbar, navigateBack ->
            PokeOnboardingRoute(
                navigateUp = navigateBack,
                onShowSnackbar = onShowSnackbar,
                navigateToProfile = navigateToProfile,
                // 서로 콕을 찔러 친구가 되면 연출이 끝난 뒤 메인으로 이동한다. 온보딩은 백스택에서 제거한다.
                navigateToMain = {
                    navController.navigate(PokeMain) {
                        popUpTo<PokeOnboarding> { inclusive = true }
                        launchSingleTop = true
                    }
                },
                modifier = Modifier.padding(innerPadding),
            )
        }

        pokeComposable<PokeMain>(navController, navigateUp) { innerPadding, onShowSnackbar, _ ->
            PokeMainRoute(
                navigateToPokeNotification = navController::navigateToPokeNotification,
                navigateToPokeFriend = { navController.navigateToPokeFriend() },
                navigateToProfile = navigateToProfile,
                onShowSnackbar = onShowSnackbar,
                paddingValues = innerPadding,
            )
        }

        pokeComposable<PokeNotification>(navController, navigateUp) { innerPadding, onShowSnackbar, navigateBack ->
            PokeNotificationRoute(
                navigateUp = navigateBack,
                navigateToProfile = navigateToProfile,
                onShowSnackbar = onShowSnackbar,
                modifier = Modifier.padding(innerPadding),
            )
        }
    }

    // PokeGraph 밖의 독립 destination 이라 스낵바 호스트는 이 화면 전용(비공유)이다.
    pokeComposable<PokeFriend>(navController, navigateUp) { innerPadding, onShowSnackbar, navigateBack ->
        PokeFriendRoute(
            userStatus = userStatus,
            navigateUp = navigateBack,
            navigateToProfile = navigateToProfile,
            onShowSnackbar = onShowSnackbar,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/**
 * 콕 찌르기 화면 공통 destination 래퍼.
 *
 * [PokeGraph] 공유 스낵바 호스트를 연결한 [PokeScaffold] 로 [content] 를 감싸고,
 * 스낵바 표시 람다(`onShowSnackbar`)와 Scaffold 의 `innerPadding` 을 넘긴다.
 *
 * [content] 로 넘기는 `navigateBack` 은 이 destination 이 `RESUMED` 일 때만 [navigateUp] 을 실행한다.
 */
private inline fun <reified T : Any> NavGraphBuilder.pokeComposable(
    navController: NavController,
    noinline navigateUp: () -> Unit,
    crossinline content: @Composable (
        innerPadding: PaddingValues,
        onShowSnackbar: (PokeSnackBarVisuals) -> Unit,
        navigateBack: () -> Unit,
    ) -> Unit,
) {
    composable<T> { backStackEntry ->
        val snackbarHostState = rememberPokeGraphSnackbarHostState(navController, backStackEntry)
        val scope = rememberCoroutineScope()

        PokeScaffold(snackbarHostState = snackbarHostState) { innerPadding ->
            content(
                innerPadding,
                { visuals -> scope.launch { snackbarHostState.showSnackbar(visuals) } },
                {
                    if (backStackEntry.lifecycle.currentState == Lifecycle.State.RESUMED) navigateUp()
                },
            )
        }
    }
}
