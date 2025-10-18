/*
 * Copyright (c) 2025. Created by Alexsander at 10/18. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.data.repository

import io.alexsander.shoplistly.data.dao.ShoppingListDao
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.model.ShoppingListWithItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ShoppingListRepositoryImpl @Inject constructor(
    private val shoppingListDao: ShoppingListDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ShoppingListRepository {

    override fun getAllLists(): Flow<List<ShoppingListWithItems>> {
        return shoppingListDao.getAllLists()
    }

    override fun getListById(id: Int): Flow<ShoppingList?> {
        return shoppingListDao.getListByIdFlow(id)
    }


    override suspend fun insertList(list: ShoppingList): Long {
        return withContext(ioDispatcher) {
            shoppingListDao.insertList(list)
        }
    }

    override suspend fun updateList(list: ShoppingList) {
        withContext(ioDispatcher) {
            shoppingListDao.updateList(list)
        }
    }

    override suspend fun deleteList(list: ShoppingList) {
        withContext(ioDispatcher) {
            shoppingListDao.deleteList(list)
        }
    }

    override suspend fun incrementTotalItems(listId: Int) {
        withContext(ioDispatcher) {
            shoppingListDao.incrementTotalItems(listId)
        }
    }

    override suspend fun incrementCompletedItems(listId: Int) {
        withContext(ioDispatcher) {
            shoppingListDao.incrementCompletedItems(listId)
        }
    }

    override suspend fun decrementCompletedItems(listId: Int) {
        withContext(ioDispatcher) {
            shoppingListDao.decrementCompletedItems(listId)
        }
    }

    override suspend fun updateListsOrder(lists: List<ShoppingList>) {
        withContext(ioDispatcher) {
            shoppingListDao.updateAllLists(lists)
        }
    }


}