/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.model.Category
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : CategoryRepository {

    override fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories()
    }

    override suspend fun deleteAllCustomCategories() {
        withContext(ioDispatcher) {
            categoryDao.deleteAllCustomCategories()
        }
    }

    override suspend fun deleteAllCategories() {
        withContext(ioDispatcher) {
            categoryDao.deleteAllCategories()
        }
    }

    override suspend fun getCustomCategoryCount(): Int {
        return withContext(ioDispatcher) {
            categoryDao.getCustomCategoryCount()
        }
    }

    override suspend fun getCategoryById(id: Int): Category? {
        return withContext(ioDispatcher) {
            categoryDao.getCategoryById(id)
        }
    }

    override suspend fun insertCategory(category: Category) {
        withContext(ioDispatcher) {
            categoryDao.insertCategory(category)
        }
    }

    override suspend fun updateCategory(category: Category) {
        withContext(ioDispatcher) {
            categoryDao.updateCategory(category)
        }
    }

    override suspend fun deleteCategory(category: Category) {
        withContext(ioDispatcher) {
            categoryDao.deleteCategory(category)
        }
    }
}