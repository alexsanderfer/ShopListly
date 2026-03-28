package io.alexsander.shoplistly.data.repository

import androidx.room.withTransaction
import io.alexsander.shoplistly.data.dao.CategoryDao
import io.alexsander.shoplistly.data.dao.ShoppingListDao
import io.alexsander.shoplistly.data.local.AppDatabase
import io.alexsander.shoplistly.data.local.ShoppingItemWithCategory
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.model.ShoppingListWithItems
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShoppingRepositoryImpl @Inject constructor(
    private val shoppingListDao: ShoppingListDao,
    private val categoryDao: CategoryDao,
    private val appDatabase: AppDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ShoppingRepository {

    // Shopping List operations
    override fun getAllLists(): Flow<List<ShoppingListWithItems>> = shoppingListDao.getAllLists()

    override fun getListById(id: Int): Flow<ShoppingList?> = shoppingListDao.getListByIdFlow(id)

    override fun getListWithItemsById(id: Int): Flow<ShoppingListWithItems?> = 
        shoppingListDao.getListWithItemsById(id)

    override suspend fun insertList(list: ShoppingList): Long = withContext(ioDispatcher) {
        shoppingListDao.insertList(list)
    }

    override suspend fun updateList(list: ShoppingList) = withContext(ioDispatcher) {
        shoppingListDao.updateList(list)
    }

    override suspend fun deleteList(list: ShoppingList) = withContext(ioDispatcher) {
        shoppingListDao.deleteList(list)
    }

    override suspend fun updateListsOrder(lists: List<ShoppingList>) = withContext(ioDispatcher) {
        shoppingListDao.updateAllLists(lists)
    }

    // Shopping Item operations
    override fun getAllItems(): Flow<List<ShoppingItem>> = categoryDao.getAllItems()

    override fun getItemsForList(listId: Int): Flow<List<ShoppingItemWithCategory>> = 
        categoryDao.getItemsWithCategoryForList(listId)

    override suspend fun insertItem(item: ShoppingItem): Long = withContext(ioDispatcher) {
        appDatabase.withTransaction {
            val id = categoryDao.insertItem(item)
            updateListCounters(item.listId)
            id
        }
    }

    override suspend fun updateItem(item: ShoppingItem) = withContext(ioDispatcher) {
        appDatabase.withTransaction {
            val oldItem = categoryDao.getItemById(item.id)
            categoryDao.updateItem(item)
            
            updateListCounters(item.listId)
            // If item was moved to another list
            if (oldItem != null && oldItem.listId != item.listId) {
                updateListCounters(oldItem.listId)
            }
        }
    }

    override suspend fun deleteItem(item: ShoppingItem) = withContext(ioDispatcher) {
        appDatabase.withTransaction {
            categoryDao.deleteItem(item)
            updateListCounters(item.listId)
        }
    }

    override suspend fun updateItemCompletion(itemId: Int, completed: Boolean) = withContext(ioDispatcher) {
        appDatabase.withTransaction {
            categoryDao.updateItemCompletion(itemId, completed)
            val listId = categoryDao.getItemListId(itemId)
            updateListCounters(listId)
        }
    }

    override suspend fun getItemById(itemId: Int): ShoppingItem? = withContext(ioDispatcher) {
        categoryDao.getItemById(itemId)
    }

    override suspend fun saveShoppingItem(
        item: ShoppingItem,
        categoryName: String?,
        categoryColor: String,
        categoryIcon: String
    ) = withContext(ioDispatcher) {
        appDatabase.withTransaction {
            var categoryId: Int? = null
            val normalizedCategoryName = categoryName?.trim()
            
            if (!normalizedCategoryName.isNullOrEmpty()) {
                val category = categoryDao.getOrCreateCategory(
                    normalizedCategoryName, 
                    categoryColor, 
                    categoryIcon
                )
                categoryId = category.id
            }

            val itemToSave = item.copy(categoryId = categoryId)
            if (itemToSave.id == 0) {
                categoryDao.insertItem(itemToSave)
            } else {
                val oldItem = categoryDao.getItemById(itemToSave.id)
                categoryDao.updateItem(itemToSave)
                if (oldItem != null && oldItem.listId != itemToSave.listId) {
                    updateListCounters(oldItem.listId)
                }
            }
            updateListCounters(itemToSave.listId)
        }
    }

    private suspend fun updateListCounters(listId: Int) {
        val total = categoryDao.getItemCountForList(listId)
        val completed = categoryDao.getCheckedItemCountForList(listId)
        shoppingListDao.updateCounters(listId, total, completed)
    }

    // Category operations
    override fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()

    override fun getCustomCategories(): Flow<List<Category>> = categoryDao.getCustomCategories()

    override suspend fun getCategoryById(id: Int): Category? = withContext(ioDispatcher) {
        categoryDao.getCategoryById(id)
    }

    override suspend fun getCategoryByName(name: String): Category? = withContext(ioDispatcher) {
        categoryDao.getCategoryByName(name)
    }

    override suspend fun insertCategory(category: Category): Long = withContext(ioDispatcher) {
        categoryDao.insertCategory(category)
    }

    override suspend fun updateCategory(category: Category) = withContext(ioDispatcher) {
        categoryDao.updateCategory(category)
    }

    override suspend fun deleteCategory(category: Category) = withContext(ioDispatcher) {
        categoryDao.deleteCategory(category)
    }

    override suspend fun getOrCreateCategory(name: String, color: String, icon: String): Category = 
        withContext(ioDispatcher) {
            categoryDao.getOrCreateCategory(name, color, icon)
        }

    override suspend fun getCustomCategoryCount(): Int = withContext(ioDispatcher) {
        categoryDao.getCustomCategoryCount()
    }

    override suspend fun deleteAllCustomCategories() = withContext(ioDispatcher) {
        categoryDao.deleteAllCustomCategories()
    }

    override suspend fun deleteAllCategories() = withContext(ioDispatcher) {
        categoryDao.deleteAllCategories()
    }
}
