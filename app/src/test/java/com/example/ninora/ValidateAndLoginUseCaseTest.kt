package com.example.ninora

import com.example.ninora.core.common.NinoraResult
import com.example.ninora.domain.model.UserProfile
import com.example.ninora.domain.model.UserRole
import com.example.ninora.domain.repository.AuthRepository
import com.example.ninora.domain.usecase.ValidateAndLoginUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateAndLoginUseCaseTest {

    private val authRepository: AuthRepository = mockk()
    private val useCase = ValidateAndLoginUseCase(authRepository)

    @Test
    fun `empty identifier returns validation error`() = runTest {
        val result = useCase("   ", "1234", UserRole.ELDERLY)
        assertTrue(result is NinoraResult.Error)
        coVerify(exactly = 0) { authRepository.login(any(), any(), any()) }
    }

    @Test
    fun `invalid identifier returns validation error`() = runTest {
        val result = useCase("not-an-email", "1234", UserRole.ELDERLY)
        assertTrue(result is NinoraResult.Error)
        coVerify(exactly = 0) { authRepository.login(any(), any(), any()) }
    }

    @Test
    fun `short password returns validation error`() = runTest {
        val result = useCase("rajesh@example.com", "12", UserRole.ELDERLY)
        assertTrue(result is NinoraResult.Error)
        coVerify(exactly = 0) { authRepository.login(any(), any(), any()) }
    }

    @Test
    fun `valid email invokes repository with role`() = runTest {
        val expected = UserProfile("u1", "Rajesh", "rajesh@example.com", UserRole.ELDERLY)
        coEvery { authRepository.login("rajesh@example.com", "pass123", UserRole.ELDERLY) } returns
            NinoraResult.Success(expected)

        val result = useCase("rajesh@example.com", "pass123", UserRole.ELDERLY)

        assertTrue(result is NinoraResult.Success)
        assertEquals(expected, (result as NinoraResult.Success).data)
    }

    @Test
    fun `valid 10-digit phone invokes repository`() = runTest {
        val expected = UserProfile("u2", "Ananya", "9840123456", UserRole.CAREGIVER)
        coEvery { authRepository.login("9840123456", "pass123", UserRole.CAREGIVER) } returns
            NinoraResult.Success(expected)

        val result = useCase("9840123456", "pass123", UserRole.CAREGIVER)

        assertTrue(result is NinoraResult.Success)
    }
}
