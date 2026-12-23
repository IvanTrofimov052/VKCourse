package com.example.vkcourse.data.mapper

import com.example.vkcourse.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryMapperTest {
    @Test
    fun mapsRussianApiValuesToDomainCategories() {
        assertEquals(Category.GAME, CategoryMapper.toDomain("Игры"))
        assertEquals(Category.PRODUCTIVITY, CategoryMapper.toDomain("Производительность"))
        assertEquals(Category.PHOTOGRAPHY, CategoryMapper.toDomain("Фото и видео"))
        assertEquals(Category.HEALTH, CategoryMapper.toDomain("Здоровье и фитнес"))
        assertEquals(Category.MAPS, CategoryMapper.toDomain("Навигация"))
    }

    @Test
    fun mapsEnglishApiValuesToDomainCategories() {
        assertEquals(Category.GAME, CategoryMapper.toDomain("games"))
        assertEquals(Category.SOCIAL, CategoryMapper.toDomain("social"))
        assertEquals(Category.BOOKS, CategoryMapper.toDomain("books"))
        assertEquals(Category.UTILITIES, CategoryMapper.toDomain("utilities"))
    }

    @Test
    fun ignoresCaseAndWhitespace() {
        assertEquals(Category.GAME, CategoryMapper.toDomain("  иГрЫ "))
        assertEquals(Category.MUSIC, CategoryMapper.toDomain(" MUSIC "))
    }

    @Test
    fun mapsDomainCategoriesToApiValues() {
        assertEquals("Игры", CategoryMapper.toApi(Category.GAME))
        assertEquals("Производительность", CategoryMapper.toApi(Category.PRODUCTIVITY))
        assertEquals("Фото и видео", CategoryMapper.toApi(Category.PHOTOGRAPHY))
        assertEquals("Здоровье и фитнес", CategoryMapper.toApi(Category.HEALTH))
        assertEquals("Навигация", CategoryMapper.toApi(Category.MAPS))
    }

    @Test
    fun everyDomainCategorySurvivesRoundTrip() {
        Category.entries.forEach { category ->
            assertEquals(category, CategoryMapper.toDomain(CategoryMapper.toApi(category)))
        }
    }

    @Test
    fun unknownAndNullValuesFallBackToApp() {
        assertEquals(Category.APP, CategoryMapper.toDomain("unknown category"))
        assertEquals(Category.APP, CategoryMapper.toDomain(null))
    }
}
