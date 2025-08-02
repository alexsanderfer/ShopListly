package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.dao.ShoppingItemDao
import io.alexsander.shoplistly.data.model.ShoppingItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ItemsRepositoryImpl @Inject constructor(
    private val shoppingItemDao: ShoppingItemDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ItemsRepository {

    override fun getItemsForList(listId: Int): Flow<List<ShoppingItem>> {
        return shoppingItemDao.getItemsForList(listId)
    }

    override suspend fun insertItem(item: ShoppingItem) {
        withContext(ioDispatcher) {
            shoppingItemDao.insertItem(item)
        }
    }

    override suspend fun updateItem(item: ShoppingItem) {
        withContext(ioDispatcher) {
            shoppingItemDao.updateItem(item)
        }
    }

    override suspend fun deleteItem(itemId: Int) {
        withContext(ioDispatcher) {
            shoppingItemDao.deleteItem(shoppingItemDao.getItemById(itemId) ?: return@withContext)
        }
    }

    // Get item by ID
    override suspend fun getItemById(itemId: Int): ShoppingItem? {
        return withContext(ioDispatcher) {
            shoppingItemDao.getItemById(itemId)
        }
    }


    override suspend fun updateItemCompletion(itemId: Int, completed: Boolean) {
        withContext(ioDispatcher) {
            shoppingItemDao.updateItemCompletion(itemId, completed)
        }
    }

    override suspend fun getItemListId(itemId: Int): Int {
        return withContext(ioDispatcher) {
            shoppingItemDao.getItemListId(itemId)
        }
    }


}