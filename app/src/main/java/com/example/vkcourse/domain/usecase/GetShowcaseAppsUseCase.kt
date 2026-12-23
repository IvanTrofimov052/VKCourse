package com.example.vkcourse.domain.usecase

import com.example.vkcourse.domain.model.CatalogApp
import com.example.vkcourse.domain.repository.AppRepository
import javax.inject.Inject

/** Возвращает приложения для витрины на экране подробностей. */
class GetShowcaseAppsUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    suspend operator fun invoke(): List<CatalogApp> = repository.getShowcaseApps()
}
