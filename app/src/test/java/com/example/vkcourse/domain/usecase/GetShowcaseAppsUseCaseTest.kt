package com.example.vkcourse.domain.usecase

import com.example.vkcourse.FakeAppRepository
import com.example.vkcourse.TestApps
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetShowcaseAppsUseCaseTest {
    @Test
    fun returnsShowcaseFromRepository() = runTest {
        val showcase = listOf(TestApps.showcase)
        val useCase = GetShowcaseAppsUseCase(FakeAppRepository(showcaseApps = showcase))

        assertEquals(showcase, useCase())
    }

    @Test
    fun delegatesToRepositoryExactlyOnce() = runTest {
        val repository = FakeAppRepository(showcaseApps = listOf(TestApps.showcase))

        GetShowcaseAppsUseCase(repository)()

        assertEquals(1, repository.getShowcaseAppsCalls)
    }

    @Test
    fun doesNotLoadFullCatalog() = runTest {
        val repository = FakeAppRepository(
            apps = TestApps.apps,
            showcaseApps = listOf(TestApps.showcase),
        )

        GetShowcaseAppsUseCase(repository)()

        assertEquals(0, repository.getAppsCalls)
    }

    @Test
    fun returnsEmptyListWhenShowcaseIsEmpty() = runTest {
        val showcase = GetShowcaseAppsUseCase(FakeAppRepository())()

        assertTrue(showcase.isEmpty())
    }

    @Test
    fun keepsShowcaseOrder() = runTest {
        val showcase = GetShowcaseAppsUseCase(
            FakeAppRepository(showcaseApps = TestApps.apps),
        )()

        assertEquals(
            listOf(TestApps.featured.id, TestApps.showcase.id),
            showcase.map { it.id },
        )
    }

    @Test
    fun propagatesRepositoryError() = runTest {
        val repository = FakeAppRepository()
        repository.failShowcaseWith(IllegalStateException("no network"))

        val error = runCatching { GetShowcaseAppsUseCase(repository)() }.exceptionOrNull()

        assertTrue(error is IllegalStateException)
        assertEquals("no network", error?.message)
    }
}
