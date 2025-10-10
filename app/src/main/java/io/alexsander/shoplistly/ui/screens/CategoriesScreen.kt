/*
 * Copyright (c) 2025. Created by Alexsander at 10/10. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.ui.screens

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
    viewModel: ShoppingViewModel = hiltViewModel(),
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
    val categories by viewModel.categories.collectAsState(initial = emptyList())
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val customCategories by viewModel.customCategories.collectAsState(initial = emptyList())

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
                        viewModel.deleteCategory(category)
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
    isPremium: Boolean,
    premiumViewModel: PremiumViewModel,
    isSortedAlphabetically: Boolean,
    onSortToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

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
            bottom = if (!isPremium && isAdLoaded) 130.dp else 80.dp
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