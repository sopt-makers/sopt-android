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
package org.sopt.official.feature.notification.detail.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import kotlinx.serialization.Serializable
import org.sopt.official.core.navigation.Route
import org.sopt.official.feature.notification.detail.NotificationDetailRoute
import org.sopt.official.feature.notification.detail.NotificationDetailViewModel
import org.sopt.official.feature.notification.detail.readstatus.OfficialNoticeReadStatusRoute

@Serializable
internal data object NotificationDetail : Route

@Serializable
internal data object OfficialNoticeReadStatus : Route

internal fun NavController.navigateToOfficialNoticeReadStatus(
    navOptions: NavOptions? = null,
) {
    navigate(OfficialNoticeReadStatus, navOptions)
}

@Composable
internal fun NotificationDetailNavHost(
    viewModel: NotificationDetailViewModel,
    navigateUp: () -> Unit,
    navigateToNotificationList: () -> Unit,
    navigateToLink: (String) -> Unit,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NotificationDetail,
    ) {
        composable<NotificationDetail> {
            NotificationDetailRoute(
                viewModel = viewModel,
                navigateUp = navigateUp,
                navigateToNotificationList = navigateToNotificationList,
                navigateToReadStatus = {
                    navController.navigateToOfficialNoticeReadStatus(
                        navOptions = navOptions { launchSingleTop = true },
                    )
                },
                navigateToLink = navigateToLink,
            )
        }

        composable<OfficialNoticeReadStatus> {
            OfficialNoticeReadStatusRoute(
                viewModel = viewModel,
                navigateUp = navController::navigateUp,
            )
        }
    }
}
