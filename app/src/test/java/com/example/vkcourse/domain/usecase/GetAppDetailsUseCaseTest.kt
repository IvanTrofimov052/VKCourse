package com.example.vkcourse.domain.usecase

import com.example.vkcourse.FakeAppRepository
import com.example.vkcourse.TestApps
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GetAppDetailsUseCaseTest {
    @Test
    fun returnsDetailsForExistingApp() = runTest {
        val useCase = GetAppDetailsUseCase(
            FakeAppRepository(details = TestApps.details),
        )

        assertEquals(TestApps.showcaseDetails, useCase(TestApps.showcase.id))
    }

    @Test
    fun passesRequestedIdToRepository() = runTest {
        val repository = FakeAppRepository(details = TestApps.details)

        GetAppDetailsUseCase(repository)("custom-id")

        assertEquals(listOf("custom-id"), repository.requestedAppIds)
    }

    @Test
    fun returnsNullForUnknownApp() = runTest {
        val details = GetAppDetailsUseCase(FakeAppRepository())("missing")

        assertNull(details)
    }

    @Test
    fun requestsDetailsOnlyOncePerCall() = runTest {
        val repository = FakeAppRepository(details = TestApps.details)
        val useCase = GetAppDetailsUseCase(repository)

        useCase(TestApps.featured.id)
        useCase(TestApps.showcase.id)

        assertEquals(
            listOf(TestApps.featured.id, TestApps.showcase.id),
            repository.requestedAppIds,
        )
    }

    @Test
    fun returnsDetailsWithAllDomainFields() = runTest {
        val details = GetAppDetailsUseCase(
            FakeAppRepository(details = listOf(TestApps.featuredDetails)),
        )(TestApps.featured.id)

        assertEquals(TestApps.featuredDetails, details)
    }

    @Test
    fun propagatesRepositoryError() = runTest {
        val repository = FakeAppRepository(details = TestApps.details)
        repository.failDetailsWith(IllegalStateException("server error"))

        val error = runCatching {
            GetAppDetailsUseCase(repository)(TestApps.featured.id)
        }.exceptionOrNull()

        assertTrue(error is IllegalStateException)
        assertEquals("server error", error?.message)
    }
}
