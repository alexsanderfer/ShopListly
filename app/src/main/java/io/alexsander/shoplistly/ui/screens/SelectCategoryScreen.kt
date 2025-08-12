package io.alexsander.shoplistly.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.text.ifEmpty

@ExperimentalMaterial3Api
@Composable
fun SelectCategoryScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: ShoppingViewModel = hiltViewModel(),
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
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.select_category)) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    // Só mostra o ícone de ordenação na aba "Geral"
                    IconButton(
                        onClick = { isSortedAlphabetically = !isSortedAlphabetically }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = if (isSortedAlphabetically) "Show original order" else "Sort alphabetically"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 1) {
                ExtendedFloatingActionButton(
                    onClick = {
                        navController.navigate(Destination.AddCategory)
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    //modifier = Modifier.padding(bottom = if (bottomBarDisabled) 20.dp else 80.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = stringResource(R.string.save),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            stringResource(R.string.new_category),
                            style = MaterialTheme.typography.labelLarge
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
            // Exibe a categoria selecionada se houver uma
            if (selectedCategory.isNotEmpty()) {
                // Encontra a categoria selecionada para obter seus dados completos
                val selectedCategoryData = categories.find { it.name == selectedCategory }

                selectedCategoryData?.let { category ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Ícone com fundo colorido
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(category.color)))
                            ) {
                                Text(
                                    text = category.icon ?: "🛒",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // Nome da categoria
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )

                            // Ícone de seleção
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // TabRow
            TabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            // Conteúdo das abas
            when (selectedTabIndex) {
                0 -> {
                    // Aba Geral - Lista atual de categorias
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(sortedCategories) { category ->
                            CategoryItem(
                                category = category,
                                isSelected = category.name == selectedCategory,
                                onSelect = { onCategorySelected(category.name) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                onMenuClick = {
                                    selectedCategoryForModal = category
                                    showCategoryModal = true
                                },
                            )
                        }
                    }
                }

                1 -> {
                    // Aba Personalizadas
                    if (customCategories.isEmpty()) {
                        // Estado vazio - Mostrar mensagem e botão
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.personalized_categories),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.no_personalized_categories),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    } else {
                        // Lista de categorias personalizadas
                        val sortedCustomCategories = if (isSortedAlphabetically) {
                            customCategories.sortedBy { it.name }
                        } else {
                            customCategories
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(sortedCustomCategories) { category ->
                                CategoryItem(
                                    category = category,
                                    isSelected = category.name == selectedCategory,
                                    onSelect = { onCategorySelected(category.name) },
                                    modifier = Modifier
                                        .padding(
                                            horizontal = 16.dp,
                                            vertical = 8.dp,
                                        )
/*                                        .clickable {
                                            selectedCategoryForModal = category
                                            showCategoryModal = true
                                        },*/,
                                    onMenuClick = {
                                        selectedCategoryForModal = category
                                        showCategoryModal = true
                                    }
                                )
                            }
                        }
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
