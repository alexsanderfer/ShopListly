/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.main.lists

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import io.alexsander.shoplistly.ui.screens.ShoppingListScreen
import io.alexsander.shoplistly.utils.PremiumStatusHelper
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel
import kotlinx.coroutines.launch

@ExperimentalFoundationApi
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: ShoppingViewModel = hiltViewModel(),
    shoppingListViewModel: ShoppingListViewModel = hiltViewModel(),
    isAdLoaded: Boolean,
    isPremium: Boolean,
    premiumViewModel: PremiumViewModel,
    onNavigateToNewList: () -> Unit,
    onNavigateToListDetails: (Int) -> Unit,
    topBar: @Composable () -> Unit,
    floatingActionButton: @Composable () -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    var isSearchItemOpen by remember { mutableStateOf(false) }
    val navController = NavController(LocalContext.current)

    Column(modifier = modifier) {
        ShoppingListScreen(
            modifier = Modifier,
            navController = navController,
            viewModel = shoppingListViewModel,
            isAdLoaded = isAdLoaded,
            onNavigateToNewList = onNavigateToNewList,
            onNavigateToListDetails = onNavigateToListDetails,
        )

        if (isSearchItemOpen) {
            ModalBottomSheet(
                onDismissRequest = {
                    coroutineScope.launch { sheetState.hide() }.invokeOnCompletion {
                        isSearchItemOpen = false
                    }
                },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Search", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = { Text("Type to search...") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    isPremium: Boolean,
    premiumViewModel: PremiumViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    TopAppBar(
        title = {
            Text(
                stringResource(R.string.my_lists),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        },
        actions = {
            IconButton(
                onClick = {
                    if (isPremium) {
                        premiumViewModel.removePremium()
                        PremiumStatusHelper.showPremiumRemovedToast(context)
                    } else {
                        premiumViewModel.purchasePremium()
                        PremiumStatusHelper.showPremiumPurchaseToast(context)
                    }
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
fun HomeFloatingActionButton(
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
