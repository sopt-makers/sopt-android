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
package org.sopt.official.feature.main.profile

import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.sopt.official.localstorage.source.UserStorage
import org.sopt.official.model.UserStatus

class ProfileSetupManagerTest {
    private val userStorage: UserStorage = mockk(relaxed = true)
    private val manager = ProfileSetupManager(userStorage)

    @Test
    fun `플래그가 켜져 있으면 등록 화면을 띄우고 플래그를 해제한다`() = runTest {
        every { userStorage.needProfileSetup } returns flowOf(true)

        assertTrue(manager.consumeProfileSetup(UserStatus.ACTIVE))
        coVerify(exactly = 1) { userStorage.saveNeedProfileSetup(false) }
    }

    @Test
    fun `플래그가 꺼져 있으면 등록 화면을 띄우지 않는다`() = runTest {
        every { userStorage.needProfileSetup } returns flowOf(false)

        assertFalse(manager.consumeProfileSetup(UserStatus.ACTIVE))
    }

    @Test
    fun `비회원이면 등록 화면을 띄우지 않고 플래그를 유지한다`() = runTest {
        every { userStorage.needProfileSetup } returns flowOf(true)

        assertFalse(manager.consumeProfileSetup(UserStatus.UNAUTHENTICATED))
        coVerify(exactly = 0) { userStorage.saveNeedProfileSetup(any()) }
    }
}
