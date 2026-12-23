package com.example.vkcourse.domain.usecase

import com.example.vkcourse.domain.model.RatingsLoadResult
import com.example.vkcourse.domain.repository.AppRepository
import javax.inject.Inject

/** Последовательно загружает рейтинги приложений. */
class LoadRatingsSequentiallyUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    suspend operator fun invoke(ids: List<String>): RatingsLoadResult =
        repository.loadRatingsSequentially(ids)
}
