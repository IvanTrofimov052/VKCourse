package com.example.vkcourse.domain.usecase

import com.example.vkcourse.FakeAppRepository
import com.example.vkcourse.TestApps
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GetAppsUseCaseTest {
    @Test
    fun returnsCatalogFromRepository() = runTest {
        val useCase = GetAppsUseCase(FakeAppRepository(apps = TestApps.apps))

        assertEquals(TestApps.apps, useCase())
    }

    @Test
    fun delegatesToRepositoryExactlyOnce() = runTest {
        val repository = FakeAppRepository(apps = TestApps.apps)

        GetAppsUseCase(repository)()

        assertEquals(1, repository.getAppsCalls)
    }

    @Test
    fun returnsEmptyListWhenCatalogIsEmpty() = runTest {
        val apps = GetAppsUseCase(FakeAppRepository())()

        assertTrue(apps.isEmpty())
    }

    @Test
    fun keepsCatalogOrder() = runTest {
        val useCase = GetAppsUseCase(FakeAppRepository(apps = TestApps.apps))

        assertEquals(
            listOf(TestApps.featured.id, TestApps.showcase.id),
            useCase().map { it.id },
        )
    }

    @Test
    fun returnsRepositoryObjectsWithoutCopying() = runTest {
        val apps = GetAppsUseCase(FakeAppRepository(apps = TestApps.apps))()

        assertSame(TestApps.featured, apps.first())
        assertSame(TestApps.showcase, apps.last())
    }

    @Test
    fun propagatesRepositoryError() = runTest {
        val repository = FakeAppRepository()
        repository.failCatalogWith(IllegalStateException("no network"))

        val error = runCatching { GetAppsUseCase(repository)() }.exceptionOrNull()

        assertTrue(error is IllegalStateException)
        assertEquals("no network", error?.message)
    }
}
