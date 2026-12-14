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
package org.sopt.official.data.poke.implementation

import org.sopt.official.common.coroutines.suspendRunCatching
import org.sopt.official.data.poke.dto.request.GetFriendListDetailRequest
import org.sopt.official.data.poke.dto.request.GetPokeMessageListRequest
import org.sopt.official.data.poke.dto.request.GetPokeNotificationListRequest
import org.sopt.official.data.poke.dto.request.PokeUserRequest
import org.sopt.official.data.poke.source.local.PokeLocalDataSource
import org.sopt.official.data.poke.source.remote.PokeRemoteDataSource
import org.sopt.official.data.poke.source.remote.withServerMessage
import org.sopt.official.domain.poke.entity.CheckNewInPoke
import org.sopt.official.domain.poke.entity.FriendListDetail
import org.sopt.official.domain.poke.entity.FriendListSummary
import org.sopt.official.domain.poke.entity.PokeFriendOfFriendList
import org.sopt.official.domain.poke.entity.PokeMessageList
import org.sopt.official.domain.poke.entity.PokeNotificationList
import org.sopt.official.domain.poke.entity.PokeRandomUserList
import org.sopt.official.domain.poke.entity.PokeUser
import org.sopt.official.domain.poke.repository.PokeRepository
import org.sopt.official.domain.poke.type.PokeFriendType
import org.sopt.official.domain.poke.type.PokeMessageType
import javax.inject.Inject

class PokeRepositoryImpl @Inject constructor(
    private val localDataSource: PokeLocalDataSource,
    private val remoteDataSource: PokeRemoteDataSource,
) : PokeRepository {

    override suspend fun checkNewInPokeOnboarding(): Boolean {
        return localDataSource.isAnonymousInPokeOnboarding
    }

    override suspend fun updateNewInPokeOnboarding() {
        localDataSource.isAnonymousInPokeOnboarding = false
    }

    override suspend fun checkNewInPoke(): Result<CheckNewInPoke> = pokeRunCatching {
        remoteDataSource.checkNewInPoke()
    }

    override suspend fun getOnboardingPokeUserList(randomType: String?, size: Int): Result<PokeRandomUserList> = pokeRunCatching {
        remoteDataSource.getOnboardingPokeUserList(randomType, size)
    }

    override suspend fun getPokeMe(): Result<PokeUser> = pokeRunCatching {
        remoteDataSource.getPokeMe()
    }

    override suspend fun getPokeFriend(): Result<List<PokeUser>> = pokeRunCatching {
        remoteDataSource.getPokeFriend()
    }

    override suspend fun getPokeFriendOfFriendList(): Result<List<PokeFriendOfFriendList>> = pokeRunCatching {
        remoteDataSource.getPokeFriendOfFriendList()
    }

    override suspend fun getPokeNotificationList(page: Int): Result<PokeNotificationList> = pokeRunCatching {
        remoteDataSource.getPokeNotificationList(
            getPokeNotificationListRequest =
                GetPokeNotificationListRequest(
                    page = page,
                ),
        )
    }

    override suspend fun getFriendListSummary(): Result<FriendListSummary> = pokeRunCatching {
        remoteDataSource.getFriendListSummary()
    }

    override suspend fun getFriendListDetail(type: PokeFriendType, page: Int): Result<FriendListDetail> = pokeRunCatching {
        remoteDataSource.getFriendListDetail(
            getFriendListDetailRequest =
                GetFriendListDetailRequest(
                    type = type,
                    page = page,
                ),
        )
    }

    override suspend fun getPokeMessageList(messageType: PokeMessageType): Result<PokeMessageList> = pokeRunCatching {
        remoteDataSource.getPokeMessageList(
            getPokeMessageListRequest =
                GetPokeMessageListRequest(
                    messageType = messageType,
                ),
        )
    }

    override suspend fun pokeUser(userId: Int, isAnonymous: Boolean, message: String): Result<PokeUser> = pokeRunCatching {
        remoteDataSource.pokeUser(
            pokeUserRequest =
                PokeUserRequest(
                    userId = userId,
                    isAnonymous = isAnonymous,
                    message = message,
                ),
        )
    }

    /** 실패를 [PokeServerException] 으로 바꿔, 예외 메시지에는 서버가 내려준 에러 사유만 남긴다. */
    private suspend inline fun <R> pokeRunCatching(crossinline block: suspend () -> R): Result<R> =
        suspendRunCatching { block() }.fold(
            onSuccess = { Result.success(it) },
            onFailure = { Result.failure(it.withServerMessage()) },
        )
}
