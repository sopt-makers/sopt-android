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
package org.sopt.official.feature.notification.detail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import javax.inject.Inject
import org.sopt.official.analytics.Tracker
import org.sopt.official.analytics.trackViewType
import org.sopt.official.common.context.appContext
import org.sopt.official.common.navigator.NavigatorEntryPoint
import org.sopt.official.feature.notification.NotificationAnalyticsEvent
import org.sopt.official.feature.notification.NotificationAnalyticsPropertyKey
import org.sopt.official.feature.notification.detail.navigation.NotificationDetailNavHost
import org.sopt.official.feature.notification.toNotificationLinkType
import org.sopt.official.mds.theme.SoptTheme
import org.sopt.official.model.UserStatus
import org.sopt.official.model.toViewType

private val navigator by lazy {
    EntryPointAccessors.fromApplication(
        appContext,
        NavigatorEntryPoint::class.java
    ).navigatorProvider()
}

@AndroidEntryPoint
class NotificationDetailActivity : AppCompatActivity() {
    private val viewModel by viewModels<NotificationDetailViewModel>()
    private val userStatus by lazy {
        intent.getStringExtra(USER_STATUS)
            ?.let { runCatching { UserStatus.of(it) }.getOrNull() }
            ?: UserStatus.UNAUTHENTICATED
    }

    @Inject
    lateinit var tracker: Tracker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SoptTheme {
                NotificationDetailNavHost(
                    viewModel = viewModel,
                    navigateUp = onBackPressedDispatcher::onBackPressed,
                    navigateToNotificationList = ::navigateToNotificationList,
                    navigateToLink = ::navigateToLink,
                )
            }
        }
    }

    private fun navigateToNotificationList() {
        startActivity(
            navigator.getNotificationActivityIntent(userStatus)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
        finish()
    }

    private fun navigateToLink(link: String) {
        val notificationId = viewModel.uiState.value.detail?.notificationId.orEmpty()

        tracker.trackViewType(
            event = NotificationAnalyticsEvent.CLICK_LINK_BUTTON,
            viewType = userStatus.toViewType(),
            properties = buildMap {
                notificationId
                    .takeIf(String::isNotBlank)
                    ?.let { put(NotificationAnalyticsPropertyKey.NOTIFICATION_ID, it) }
                put(
                    NotificationAnalyticsPropertyKey.NOTIFICATION_LINK_TYPE,
                    link.toNotificationLinkType().value,
                )
            },
        )

        startActivity(
            navigator.getSchemeActivityIntent(
                notificationId = notificationId,
                link = link
            )
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val notificationId = intent.getStringExtra("notificationId").orEmpty()
        viewModel.getNotificationDetail(notificationId)
    }

    companion object {
        private const val NOTIFICATION_ID = "notificationId"
        private const val USER_STATUS = "userStatus"

        @JvmStatic
        fun getIntent(
            context: Context,
            notificationId: String,
            userStatus: UserStatus,
        ) = Intent(
            context,
            NotificationDetailActivity::class.java
        ).apply {
            putExtra(NOTIFICATION_ID, notificationId)
            putExtra(USER_STATUS, userStatus.value)
        }
    }
}
