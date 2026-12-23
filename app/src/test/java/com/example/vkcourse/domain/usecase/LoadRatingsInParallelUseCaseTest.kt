package com.example.vkcourse.domain.usecase

import com.example.vkcourse.FakeAppRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadRatingsInParallelUseCaseTest {
    private val ids = listOf("id-0", "id-1", "id-2")

    @Test
    fun returnsRatingsForEveryRequestedId() = runTest {
        val result = LoadRatingsInParallelUseCase(FakeAppRepository())(ids)

        assertEquals(ids, result.ratings.keys.toList())
        assertEquals(ids.associateWith { 4.5f }, result.ratings)
    }

    @Test
    fun usesParallelRepositoryMethodOnly() = runTest {
        val repository = FakeAppRepository()

        LoadRatingsInParallelUseCase(repository)(ids)

        assertEquals(1, repository.parallelRatingsCalls)
        assertEquals(0, repository.sequentialRatingsCalls)
    }

    @Test
    fun returnsElapsedTimeFromRepository() = runTest {
        val repository = FakeAppRepository().apply {
            ratingsElapsedParallelMillis = 321L
        }

        val result = LoadRatingsInParallelUseCase(repository)(ids)

        assertEquals(321L, result.elapsedMillis)
    }

    @Test
    fun emptyIdListReturnsEmptyResult() = runTest {
        val result = LoadRatingsInParallelUseCase(FakeAppRepository())(emptyList())

        assertTrue(result.ratings.isEmpty())
    }

    @Test
    fun everyIdReceivesRating() = runTest {
        val result = LoadRatingsInParallelUseCase(FakeAppRepository())(ids)

        assertEquals(ids.size, result.ratings.size)
        assertTrue(result.ratings.values.all { it == 4.5f })
    }

    @Test
    fun propagatesRepositoryError() = runTest {
        val repository = FakeAppRepository()
        repository.failRatingsWith(IllegalStateException("offline"))

        val error = runCatching {
            LoadRatingsInParallelUseCase(repository)(ids)
        }.exceptionOrNull()

        assertTrue(error is IllegalStateException)
        assertEquals("offline", error?.message)
    }
}
