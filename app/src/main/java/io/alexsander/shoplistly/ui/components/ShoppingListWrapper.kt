package io.alexsander.shoplistly.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel

@Composable
fun ShoppingListWrapper(
    modifier: Modifier = Modifier,
    viewModel: ShoppingListViewModel,
    navController: NavController,
    isAdLoaded: Boolean,
    isPremium: Boolean
) {
    // Aqui você colocaria o conteúdo do seu ShoppingListScreen atual
    // Por enquanto, vou criar uma estrutura básica
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = if (isAdLoaded && !isPremium) 50.dp else 0.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Aqui você moveria todos os items do seu ShoppingListScreen atual
        // items(shoppingLists) { list ->
        //     ShoppingListItem(list = list, ...)
        // }

        // Espaçador adicional no final
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}