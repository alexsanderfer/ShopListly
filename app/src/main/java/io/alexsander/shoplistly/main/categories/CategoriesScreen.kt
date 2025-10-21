/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.main.categories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.navigation.EditCategoryRoute
import io.alexsander.shoplistly.ui.components.CategoriesModalBottomSheet
import io.alexsander.shoplistly.ui.components.CategoryItem
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel

@ExperimentalMaterial3Api
@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    shoppingViewModel: ShoppingViewModel = hiltViewModel(),
    isAdLoaded: Boolean,
    topBar: @Composable () -> Unit,
    floatingActionButton: @Composable () -> Unit,
    isSortedAlphabetically: Boolean,
    onSortToggle: () -> Unit,
    isPremium: Boolean,
    premiumViewModel: PremiumViewModel,
    onCategorySelected: (String) -> Unit,
    selectedCategory: String,
) {
    val categories by shoppingViewModel.categories.collectAsState(initial = emptyList())
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val customCategories by shoppingViewModel.customCategories.collectAsState(initial = emptyList())

    var showCategoryModal by remember { mutableStateOf(false) }
    var selectedCategoryForModal by remember { mutableStateOf<Category?>(null) }

    val sortedCategories = if (isSortedAlphabetically) {
        categories.sortedBy { it.name }
    } else {
        categories
    }

    val tabTitles = listOf(
        stringResource(R.string.general).uppercase(),
        stringResource(R.string.my_categories).uppercase()
    )

    Column(modifier = modifier) {

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(sortedCategories) { category ->
                CategoryItem(
                    category = category,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    onMenuClick = {
                        selectedCategoryForModal = category
                        showCategoryModal = true
                    },
                )
            }

            if (isAdLoaded) {
                item {
                    Spacer(modifier = Modifier.height(280.dp))
                }
            } else {
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        if (showCategoryModal) {
            selectedCategoryForModal?.let { category ->
                CategoriesModalBottomSheet(
                    category = category,
                    onEditClick = {
                        navController.navigate(EditCategoryRoute(category.id))
                        showCategoryModal = false
                    },
                    onDeleteClick = {
                        shoppingViewModel.deleteCategory(category)
                        showCategoryModal = false
                    },
                    onDismissRequest = { showCategoryModal = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesTopBar(
    modifier: Modifier,
    isPremium: Boolean,
    premiumViewModel: PremiumViewModel,
    shoppingViewModel: ShoppingViewModel = hiltViewModel(),
    isSortedAlphabetically: Boolean,
    onSortToggle: () -> Unit,
) {
    val context = LocalContext.current
    var showMoreOptionsMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteOption by remember { mutableStateOf(DeleteOption.CUSTOM_ONLY) }

    // LaunchedEffect para verificar categorias customizadas quando o dialog for mostrado
    LaunchedEffect(showDeleteDialog) {
        if (showDeleteDialog) {
            val hasCustom = shoppingViewModel.hasCustomCategories()
            deleteOption = if (hasCustom) {
                DeleteOption.CUSTOM_ONLY
            } else {
                DeleteOption.ALL
            }
        }
    }

    TopAppBar(
        title = {
            Text(
                stringResource(R.string.categories),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        },
        actions = {
            // Botão de ordenação
            IconButton(
                onClick = onSortToggle
            ) {
                Icon(
                    imageVector = if (isSortedAlphabetically)
                        Icons.AutoMirrored.Filled.FormatListBulleted
                    else
                        Icons.Default.SortByAlpha,
                    contentDescription = if (isSortedAlphabetically)
                        "Desativar ordenação alfabética"
                    else
                        "Ativar ordenação alfabética"
                )
            }

            // Botão premium (mantido do código original)
            IconButton(
                onClick = {
                    // Ação do premium
                },
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = if (isPremium)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.no_ads_icon),
                    contentDescription = if (isPremium) "Remove Premium" else "Buy Premium"
                )
            }

            // More options button com dropdown menu
            IconButton(
                onClick = { showMoreOptionsMenu = true },
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_more_2),
                    contentDescription = "More Options",
                    modifier = Modifier.rotate(90f)
                )
            }

            // Dropdown Menu
            DropdownMenu(
                expanded = showMoreOptionsMenu,
                onDismissRequest = { showMoreOptionsMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Apagar todas as categorias") },
                    onClick = {
                        showMoreOptionsMenu = false
                        showDeleteDialog = true
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.delete),
                            contentDescription = "Apagar categorias"
                        )
                    }
                )
            }

            // Dialog para apagar categorias
            if (showDeleteDialog) {
                DeleteCategoriesDialog(
                    showAlertDialog = true,
                    onDismiss = { showDeleteDialog = false },
                    onConfirm = {
                        when (deleteOption) {
                            DeleteOption.CUSTOM_ONLY -> shoppingViewModel.deleteAllCustomCategories()
                            DeleteOption.ALL -> shoppingViewModel.deleteAllCategories()
                        }
                        showDeleteDialog = false
                    },
                    deleteOption = deleteOption
                )
            }
        },
        modifier = modifier
    )
}

@Composable
fun CategoriesFloatingActionButton(
    isPremium: Boolean,
    isAdLoaded: Boolean,
    onNavigateToNewList: () -> Unit,
    modifier: Modifier = Modifier
) {
    FloatingActionButton(
        onClick = onNavigateToNewList,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
        modifier = modifier.padding(
            bottom = if (!isPremium && !isAdLoaded) 50.dp else 0.dp
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = stringResource(R.string.save),
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
fun DeleteCategoriesDialog(
    showAlertDialog: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    deleteOption: DeleteOption
) {
    if (showAlertDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            ),
            title = {
                Text(
                    text = when (deleteOption) {
                        DeleteOption.CUSTOM_ONLY -> "Apagar categorias personalizadas"
                        DeleteOption.ALL -> "Apagar todas as categorias"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column {
                    Text(
                        text = when (deleteOption) {
                            DeleteOption.CUSTOM_ONLY ->
                                "Tem certeza que deseja apagar todas as categorias personalizadas?"

                            DeleteOption.ALL ->
                                "Tem certeza que deseja apagar TODAS as categorias? Isso inclui categorias padrão do sistema."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (deleteOption) {
                            DeleteOption.CUSTOM_ONLY ->
                                "As categorias padrão serão mantidas."

                            DeleteOption.ALL ->
                                "Esta ação removerá permanentemente todas as categorias e não pode ser desfeita."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirm,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = when (deleteOption) {
                            DeleteOption.CUSTOM_ONLY -> "Apagar Personalizadas"
                            DeleteOption.ALL -> "Apagar Todas"
                        },
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(
                        text = "Cancelar",
                        fontWeight = FontWeight.Normal
                    )
                }
            },
            shape = MaterialTheme.shapes.medium,
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

enum class DeleteOption {
    CUSTOM_ONLY, ALL
}