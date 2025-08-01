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