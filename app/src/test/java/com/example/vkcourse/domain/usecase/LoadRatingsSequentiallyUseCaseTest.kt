package com.example.vkcourse.domain.usecase

import com.example.vkcourse.FakeAppRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadRatingsSequentiallyUseCaseTest {
    private val ids = listOf("id-0", "id-1", "id-2")

    @Test
    fun returnsRatingsForEveryRequestedId() = runTest {
        val result = LoadRatingsSequentiallyUseCase(FakeAppRepository())(ids)

        assertEquals(ids, result.ratings.keys.toList())
        assertEquals(ids.associateWith { 4.5f }, result.ratings)
    }

    @Test
    fun usesSequentialRepositoryMethodOnly() = runTest {
        val repository = FakeAppRepository()

        LoadRatingsSequentiallyUseCase(repository)(ids)

        assertEquals(1, repository.sequentialRatingsCalls)
        assertEquals(0, repository.parallelRatingsCalls)
    }

    @Test
    fun returnsElapsedTimeFromRepository() = runTest {
        val repository = FakeAppRepository().apply {
            ratingsElapsedSequentialMillis = 1_234L
        }

        val result = LoadRatingsSequentiallyUseCase(repository)(ids)

        assertEquals(1_234L, result.elapsedMillis)
    }

    @Test
    fun emptyIdListReturnsEmptyResult() = runTest {
        val result = LoadRatingsSequentiallyUseCase(FakeAppRepository())(emptyList())

        assertTrue(result.ratings.isEmpty())
    }

    @Test
    fun delegatesIdsInOriginalOrder() = runTest {
        val repository = FakeAppRepository()
        val orderedIds = listOf("third", "first", "second")

        val result = LoadRatingsSequentiallyUseCase(repository)(orderedIds)

        assertEquals(orderedIds, result.ratings.keys.toList())
    }

    @Test
    fun propagatesRepositoryError() = runTest {
        val repository = FakeAppRepository()
        repository.failRatingsWith(IllegalStateException("timeout"))

        val error = runCatching {
            LoadRatingsSequentiallyUseCase(repository)(ids)
        }.exceptionOrNull()

        assertTrue(error is IllegalStateException)
        assertEquals("timeout", error?.message)
    }
}
