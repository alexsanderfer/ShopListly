package io.alexsander.shoplistly.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.ui.components.ActionsBottomSheet
import io.alexsander.shoplistly.ui.components.CategoriesModalBottomSheet
import io.alexsander.shoplistly.ui.components.CategoryItem
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel
import io.alexsander.shoplistly.viewmodel.PremiumViewModel
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.text.ifEmpty

@ExperimentalMaterial3Api
@Composable
fun CategoriesScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: ShoppingViewModel = hiltViewModel(),
    isAdLoaded: Boolean,
    isPremium: Boolean,
    premiumViewModel: PremiumViewModel,
    onCategorySelected: (String) -> Unit,
    selectedCategory: String,
) {
    val categories by viewModel.categories.collectAsState(initial = emptyList())
    var isSortedAlphabetically by remember { mutableStateOf(true) }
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

    Scaffold(
        modifier = Modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.category),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                actions = {
                    IconButton(
                        onClick = { isSortedAlphabetically = !isSortedAlphabetically }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = if (isSortedAlphabetically) "Show original order" else "Sort alphabetically"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 0) {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(Destination.AddCategory)
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    modifier = Modifier.padding(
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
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
                            navController.navigate(Destination.EditCategory(category.id))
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
}