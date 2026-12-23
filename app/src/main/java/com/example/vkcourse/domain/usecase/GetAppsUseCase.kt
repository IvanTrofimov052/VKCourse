package com.example.vkcourse.domain.usecase

import com.example.vkcourse.domain.model.CatalogApp
import com.example.vkcourse.domain.repository.AppRepository
import javax.inject.Inject

/** Возвращает каталог приложений для главного экрана. */
class GetAppsUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    suspend operator fun invoke(): List<CatalogApp> = repository.getApps()
}
