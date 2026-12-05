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
