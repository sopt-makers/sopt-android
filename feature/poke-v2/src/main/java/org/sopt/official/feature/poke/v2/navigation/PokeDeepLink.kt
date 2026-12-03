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

import android.content.Intent
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import org.sopt.official.feature.poke.v2.friend.navigation.PokeFriend
import org.sopt.official.feature.poke.v2.notification.navigation.PokeNotification
import org.sopt.official.feature.poke.v2.notification.navigation.navigateToPokeNotification

/**
 * 콕 찌르기 딥링크 구조.
 *
 * 콕 찌르기는 자체 URI 스킴 파서를 갖지 않고, `app` 모듈의 `NavigatorProviderIntent`가
 * `MainActivity`로 향하는 Intent 에 아래 extra 플래그를 실어 보내면
 * `feature:main`의 `MainScreen`이 [PokeDeepLinkArgs.from] 로 한 번에 파싱해 이동시킨다.
 * extra 키는 이 객체의 상수가 유일한 출처이며, 송신(app)과 수신(main) 모두 이를 참조한다.
 *
 * | 목적지            | 트리거 extra          | 부가 extra     |
 * |------------------|----------------------|---------------|
 * | 콕 찌르기 탭       | `isPokeDeepLink`     | -             |
 * | 콕 찌르기 알림     | `isPokeNotification` | -             |
 * | 친한 친구 리스트   | `isPokeFriendList`   | `friendType`  |
 *
 * 유저 상태는 Intent 로 넘기지 않는다. 수신 측인 `MainScreen`/[pokeGraph] 가 이미 알고 있다.
 *
 * 온보딩으로의 직접 딥링크는 없다. 홈 배너에서 `isNewPoke == true` 이면 화면 단에서
 * `navigateToPokeOnboarding` 로 분기한다.
 */
object PokeDeepLink {
    const val EXTRA_IS_POKE = "isPokeDeepLink"
    const val EXTRA_IS_POKE_NOTIFICATION = "isPokeNotification"
    const val EXTRA_IS_POKE_FRIEND_LIST = "isPokeFriendList"
    const val EXTRA_FRIEND_TYPE = "friendType"
}

/**
 * [Intent] 에서 파싱한 콕 찌르기 딥링크 목적지.
 */
sealed interface PokeDeepLinkArgs {
    /** 콕 찌르기 탭 진입(= 브릿지 화면부터 시작). 탭 전환은 호출 측(`MainNavigator`)이 맡는다. */
    data object Poke : PokeDeepLinkArgs

    /** 탭 내부의 특정 화면으로 직접 이동하는 딥링크. [navigateToPokeDeepLink] 로 처리한다. */
    sealed interface Screen : PokeDeepLinkArgs

    /** 콕 찌르기 알림 화면. */
    data object Notification : Screen

    /** 친한 친구 리스트 화면. [friendType] 은 `PokeFriendType.typeName`. */
    data class FriendList(val friendType: String?) : Screen

    companion object {
        /** 콕 찌르기 딥링크가 아니면 `null`. 우선순위는 알림 > 친구 리스트 > 탭 진입. */
        fun from(intent: Intent?): PokeDeepLinkArgs? {
            if (intent == null) return null
            return when {
                intent.getBooleanExtra(PokeDeepLink.EXTRA_IS_POKE_NOTIFICATION, false) -> Notification

                intent.getBooleanExtra(PokeDeepLink.EXTRA_IS_POKE_FRIEND_LIST, false) ->
                    FriendList(intent.getStringExtra(PokeDeepLink.EXTRA_FRIEND_TYPE))

                intent.getBooleanExtra(PokeDeepLink.EXTRA_IS_POKE, false) -> Poke

                else -> null
            }
        }
    }
}

/**
 * [PokeDeepLinkArgs.Screen] 목적지로 이동한다. 호출 측은 route/friendType 파싱 등
 * 콕 찌르기 내부 구조를 알 필요가 없다.
 */
fun NavController.navigateToPokeDeepLink(args: PokeDeepLinkArgs.Screen) {
    when (args) {
        PokeDeepLinkArgs.Notification -> {
            if (currentDestination?.hasRoute<PokeNotification>() != true) navigateToPokeNotification()
        }

        is PokeDeepLinkArgs.FriendList -> {
            val isAlreadyOnSameFriend = currentBackStackEntry
                ?.takeIf { it.destination.hasRoute<PokeFriend>() }
                ?.toRoute<PokeFriend>()
                ?.friendType == args.friendType

            if (!isAlreadyOnSameFriend) navigate(PokeFriend(args.friendType), PokeSingleTopNavOptions)
        }
    }
}

/** 처리 후 재진입 시 중복 내비게이션을 막기 위해 소비한 플래그를 내린다. */
fun Intent.consumePokeDeepLink() {
    putExtra(PokeDeepLink.EXTRA_IS_POKE, false)
    putExtra(PokeDeepLink.EXTRA_IS_POKE_NOTIFICATION, false)
    putExtra(PokeDeepLink.EXTRA_IS_POKE_FRIEND_LIST, false)
}
