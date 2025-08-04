package io.alexsander.shoplistly.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.navigation.ListDetails
import io.alexsander.shoplistly.ui.components.EditListModal
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import io.alexsander.shoplistly.utils.dragContainer
import io.alexsander.shoplistly.utils.draggableItems
import io.alexsander.shoplistly.utils.rememberDragDropState

@ExperimentalFoundationApi
@Composable
fun ShoppingListScreen(
    viewModel: ShoppingListViewModel = hiltViewModel(),
    navController: NavController,
) {
    val context = LocalContext.current
    val originalLists by viewModel.shoppingLists.collectAsState()
    val showEditDialog = remember { mutableStateOf(false) }
    var listToEdit by remember { mutableStateOf<ShoppingList?>(null) }

    var displayedLists by remember { mutableStateOf(originalLists) }
    val lazyListState = rememberLazyListState()

    val dragDropState = rememberDragDropState(
        lazyListState = lazyListState,
        onMove = { fromIndex, toIndex ->
            displayedLists = displayedLists.toMutableList().apply {
                add(toIndex, removeAt(fromIndex))
            }
        },
        draggableItemsNum = displayedLists.size
    )

    LaunchedEffect(originalLists) {
        displayedLists = originalLists
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(top = 16.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .dragContainer(dragDropState),
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            draggableItems(
                items = displayedLists,
                dragDropState = dragDropState
            ) { modifier, list ->
                ShoppingListItem(
                    modifier = modifier,
                    list = list,
                    isDragged = dragDropState.draggingItemIndex == displayedLists.indexOf(list),
                    onItemClick = { listId ->
                        navController.navigate(ListDetails(listId))
                    },
                    onDeleteClick = { listId ->
                        viewModel.deleteList(list)
                    },
                    onEditClick = { currentList ->
                        listToEdit = currentList
                        showEditDialog.value = true
                    },

                    )
            }
        }

        if (showEditDialog.value) {
            listToEdit?.let { list ->
                var editedName by remember { mutableStateOf(list.name) }
                EditListModal(
                    currentName = editedName,
                    onSave = { newName ->
                        viewModel.updateList(list.copy(name = newName))
                        showEditDialog.value = false
                    },
                    onDismissRequest = {
                        showEditDialog.value = false
                    }
                )
            }
        }
    }
}

@ExperimentalFoundationApi
@Composable
fun ShoppingListItem(
    modifier: Modifier = Modifier,
    list: ShoppingList,
    isDragged: Boolean = false,
    onItemClick: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onEditClick: (ShoppingList) -> Unit
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val progress = if (list.totalItems > 0) {
        list.completedItems.toFloat() / list.totalItems.toFloat()
    } else {
        0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300)
    )

    LaunchedEffect(isDragged) {
        if (!isDragged) {
            offsetY = 0f
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .graphicsLayer {
                if (isDragged) {
                    translationY = offsetY
                }
                alpha = if (isDragged) 0.95f else 1f
            }
            .zIndex(if (isDragged) 1f else 0f),
        shape = MaterialTheme.shapes.small,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDragged) 12.dp else 4.dp
        ),
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Drag handle",
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 12.dp)
                        .alpha(0.4f)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = list.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (list.totalItems > 0) {
                        Text(
                            text = "${(progress * 100).toInt()}% completed",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (list.totalItems > 0 && list.completedItems == list.totalItems) {
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                "Completed",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            labelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Completo",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    )
                } else {
                    Text(
                        text = "${list.completedItems}/${list.totalItems}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = { expanded = true },
                    modifier = Modifier
                        .padding(start = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            onClick = {
                                onEditClick(list)
                                expanded = false
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, contentDescription = "Edit List")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = {
                                onDeleteClick(list.id)
                                expanded = false
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = "Delete List")
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(24.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(
                            color = when {
                                progress >= 1f -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                )

                if (progress >= 1f) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.CenterEnd)
                            .padding(end = 8.dp)
                    )
                }
            }
        }
    }
}
