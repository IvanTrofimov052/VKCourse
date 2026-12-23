package com.example.vkcourse.domain.usecase

import com.example.vkcourse.domain.model.AppDetails
import com.example.vkcourse.domain.repository.AppRepository
import javax.inject.Inject

/**
 * Возвращает подробную карточку приложения.
 * null означает, что приложение с таким id не найдено.
 */
class GetAppDetailsUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    suspend operator fun invoke(id: String): AppDetails? = repository.getApp(id)
}
