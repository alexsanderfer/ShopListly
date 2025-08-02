    package io.alexsander.shoplistly.data.repository

    import androidx.room.withTransaction
    import io.alexsander.shoplistly.data.dao.CategoryDao
    import io.alexsander.shoplistly.data.dao.ShoppingItemDao
    import io.alexsander.shoplistly.data.dao.ShoppingListDao
    import io.alexsander.shoplistly.data.local.AppDatabase
    import io.alexsander.shoplistly.data.model.Category
    import io.alexsander.shoplistly.data.model.ShoppingItem
    import io.alexsander.shoplistly.data.model.ShoppingList
    import kotlinx.coroutines.CoroutineDispatcher
    import kotlinx.coroutines.Dispatchers
    import kotlinx.coroutines.flow.Flow
    import kotlinx.coroutines.flow.count
    import kotlinx.coroutines.flow.first
    import kotlinx.coroutines.withContext
    import javax.inject.Inject

    class ItemsRepositoryImpl @Inject constructor(
        private val shoppingItemDao: ShoppingItemDao,
        private val shoppingListDao: ShoppingListDao,
        private val categoryDao: CategoryDao,
        private val appDatabase: AppDatabase,
        private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
    ) : ItemsRepository {

        private suspend fun updateListCounters(listId: Int) {
            withContext(ioDispatcher) {
                val items = shoppingItemDao.getItemsForList(listId).first()
                var completedCount = 0

                items.forEach {
                    if (it.isChecked) completedCount++
                }

                shoppingListDao.updateList(
                    ShoppingList(
                        id = listId,
                        totalItems = items.size,
                        completedItems = completedCount,
                        name = shoppingListDao.getListById(listId)?.name ?: "",
                        createdAt = shoppingListDao.getListById(listId)?.createdAt ?: 0
                    )
                )
            }
        }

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
                updateListCounters(item.listId)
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

        override suspend fun saveShoppingItem(
            item: ShoppingItem,
            categoryName: String?,
            categoryColor: String?
        ) {
            withContext(ioDispatcher) {
                appDatabase.withTransaction {
                    var categoryId: Int? = null

                    val normalizedCategoryName = categoryName?.trim()
                    if (!normalizedCategoryName.isNullOrEmpty()) {
                        // tenta buscar
                        var category = categoryDao.getCategoryByName(normalizedCategoryName)
                        if (category == null) {
                            // cria nova categoria
                            val newCategory = Category(
                                name = normalizedCategoryName,
                                color = categoryColor ?: "#000000"
                            )
                            val newCategoryId = categoryDao.insertCategory(newCategory)
                            category = if (newCategoryId != -1L) {
                                categoryDao.getCategoryById(newCategoryId.toInt())!!
                            } else {
                                // inserção ignorada (conflito), recupera existente
                                categoryDao.getCategoryByName(normalizedCategoryName)!!
                            }
                        }
                        categoryId = category.id
                    }

                    val itemToSave = item.copy(categoryId = categoryId)
                    if (itemToSave.id == 0) {
                        shoppingItemDao.insertItem(itemToSave)
                    } else {
                        shoppingItemDao.updateItem(itemToSave)
                    }
                }
            }
        }

        override suspend fun getCheckedItemsForList(listId: Int): Flow<List<ShoppingItem>> {
            return withContext(ioDispatcher) {
                shoppingItemDao.getCheckedItemsForList(listId)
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