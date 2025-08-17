package io.alexsander.shoplistly.ui.screens

import android.app.Activity
import android.util.Log
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.ShoppingList
import io.alexsander.shoplistly.data.model.ShoppingListWithItems
import io.alexsander.shoplistly.navigation.Destination
import io.alexsander.shoplistly.ui.components.ActionsBottomSheet
import io.alexsander.shoplistly.ui.components.EditListModal
import io.alexsander.shoplistly.utils.dragContainer
import io.alexsander.shoplistly.utils.draggableItems
import io.alexsander.shoplistly.utils.rememberDragDropState
import io.alexsander.shoplistly.viewmodel.ShoppingListViewModel
import kotlinx.coroutines.delay
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import io.alexsander.shoplistly.ui.screens.ShoppingListScreen.TAG
import io.alexsander.shoplistly.utils.AdUtils

object ShoppingListScreen {
    val bannerID = "ca-app-pub-3940256099942544/6300978111"
    val interstitialID = "ca-app-pub-3940256099942544/1033173712"
    val nativeID = "ca-app-pub-3940256099942544/2247696110"
    val rewardedID = "ca-app-pub-3940256099942544/5224354917"
    val TAG = "ShoppingListScreen"
}

class ManualReorderState {
    var isManualReorder by mutableStateOf(false)
    var pendingReorder by mutableStateOf<Pair<Int, Int>?>(null)
}

@ExperimentalFoundationApi
@Composable
fun ShoppingListScreen(
    modifier: Modifier = Modifier,
    viewModel: ShoppingListViewModel = hiltViewModel(),
    navController: NavController,
    isAdLoaded: Boolean = false,
) {
    val context = LocalContext.current
    MobileAds.initialize(context)
    val listsWithItems by viewModel.listsWithItems.collectAsState()
    val showEditDialog = remember { mutableStateOf(false) }
    var listToEdit by remember { mutableStateOf<ShoppingListWithItems?>(null) }
    var showCompletedLists by remember { mutableStateOf(true) }

    var loadedOnce by remember { mutableStateOf(false) }
    var interstitialAd by remember { mutableStateOf<InterstitialAd?>(null) }


    LaunchedEffect(Unit) {
        AdUtils.loadInterstitialAd(
            context = context,
            onAdLoaded = { ad ->
                interstitialAd = ad
            },
            onAdFailedToLoad = { _ ->
                interstitialAd = null
            }
        )
    }

    // Separate lists into completed and incomplete
    val (completedLists, incompleteLists) = remember(listsWithItems) {
        listsWithItems.partition { it.totalItems > 0 && it.completedItems == it.totalItems }
            .let { (completed, incomplete) ->
                Pair(
                    completed.sortedBy { it.list.position },
                    incomplete.sortedBy { it.list.position }
                )
            }
    }

    val manualReorderState = remember { ManualReorderState() }
    var displayedLists by remember { mutableStateOf(incompleteLists) }

    LaunchedEffect(listsWithItems) {
        if (!manualReorderState.isManualReorder) {
            displayedLists = incompleteLists.sortedBy { it.list.position }
        }
    }

    val lazyListState = rememberLazyListState()

    val dragDropState = rememberDragDropState(
        lazyListState = lazyListState,
        onMove = { fromIndex, toIndex ->
            manualReorderState.isManualReorder = true

            val newList = displayedLists.toMutableList().apply {
                val movedItem = removeAt(fromIndex)
                add(toIndex, movedItem)
            }

            // Atualiza as posições baseadas no novo índice
            val updatedLists = newList.mapIndexed { index, item ->
                item.list.copy(position = index)
            }

            displayedLists = newList
            viewModel.reorderLists(updatedLists)
        },
        draggableItemsNum = displayedLists.size
    )

    LaunchedEffect(manualReorderState.isManualReorder) {
        if (!manualReorderState.isManualReorder) {
            displayedLists = incompleteLists.sortedBy { it.list.position }
        }
    }

    LaunchedEffect(listsWithItems) {
        displayedLists = incompleteLists
    }

// Aplicando o modifier recebido da HomeScreen mas controlando o padding
    Box(modifier = modifier) {
        if (listsWithItems.isEmpty()) {
            EmptyListPlaceholder(
                modifier = Modifier.fillMaxSize(),
                navController = navController
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .dragContainer(dragDropState),
                state = lazyListState,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 16.dp) // Agora controlamos o padding interno
            ) {
                // Incomplete lists section
                draggableItems(
                    items = displayedLists,
                    dragDropState = dragDropState,
                ) { itemModifier, listWithItems ->
                    ShoppingListItem(
                        modifier = itemModifier,
                        listWithItems = listWithItems,
                        isDragged = dragDropState.draggingItemIndex == displayedLists.indexOf(
                            listWithItems
                        ),
                        onItemClick = { listId ->
                            navController.navigate(Destination.ListDetails(listId))
                        },
                        onDeleteClick = { toDelete ->
                            viewModel.deleteList(toDelete.list)
                        },
                        onEditClick = { toEdit ->
                            listToEdit = toEdit
                            showEditDialog.value = true
                        },
                        onCopyClick = { toCopy ->
                            viewModel.duplicateList(toCopy)
                            interstitialAd?.let { ad ->
                                ad.show(context as Activity)
                                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                                    override fun onAdDismissedFullScreenContent() {
                                        navController.popBackStack()
                                    }
                                }
                            }
                        }
                    )
                }

                // Completed lists section (if any)
                if (completedLists.isNotEmpty()) {
                    item {
                        CompletedListsHeader(
                            completedCount = completedLists.size,
                            showCompletedLists = showCompletedLists,
                            onToggle = { showCompletedLists = !showCompletedLists }
                        )
                    }

                    if (showCompletedLists) {
                        items(completedLists) { listWithItems ->
                            ShoppingListItem(
                                modifier = Modifier,
                                listWithItems = listWithItems,
                                onItemClick = { listId ->
                                    navController.navigate(Destination.ListDetails(listId))
                                },
                                onDeleteClick = { toDelete ->
                                    viewModel.deleteList(toDelete.list)
                                },
                                onEditClick = { toEdit ->
                                    listToEdit = toEdit
                                    showEditDialog.value = true
                                },
                                onCopyClick = { toCopy ->
                                    viewModel.duplicateList(toCopy)

                                }
                            )
                        }
                    }
                    if (isAdLoaded) {
                        item {
                            Spacer(modifier = Modifier.height(90.dp))
                        }
                    }
                }

                if (isAdLoaded) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }

        if (showEditDialog.value) {
            listToEdit?.let { listWithItems ->
                EditListModal(
                    currentName = listWithItems.list.name,
                    onSave = { newName ->
                        viewModel.updateList(listWithItems.list.copy(name = newName))
                        showEditDialog.value = false
                        listToEdit = null
                    },
                    onDismissRequest = {
                        showEditDialog.value = false
                        listToEdit = null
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
    listWithItems: ShoppingListWithItems,
    isDragged: Boolean = false,
    onItemClick: (Int) -> Unit,
    onDeleteClick: (ShoppingListWithItems) -> Unit,
    onEditClick: (ShoppingListWithItems) -> Unit,
    onCopyClick: (ShoppingListWithItems) -> Unit
) {
    val context = LocalContext.current
    var showActions by remember { mutableStateOf(false) }
    var offsetY by remember { mutableFloatStateOf(0f) }

    val list = listWithItems.list
    val total = listWithItems.totalItems
    val completed = listWithItems.completedItems

    val progress = if (total > 0) {
        completed.toFloat() / total.toFloat()
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300)
    )

    val elevation by animateDpAsState(
        targetValue = if (isDragged) 16.dp else 4.dp,
        animationSpec = tween(durationMillis = 250)
    )

    LaunchedEffect(isDragged) {
        if (!isDragged) {
            offsetY = 0f
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        onItemClick(list.id)
                    },
                )
            }
            .graphicsLayer {
                if (isDragged) {
                    translationY = offsetY
                }
                shadowElevation = if (isDragged) 8.dp.toPx() else 0f
                alpha = if (isDragged) 0.9f else 1f
            }
            .zIndex(if (isDragged) 1f else 0f)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = MaterialTheme.shapes.small,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = elevation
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

                    if (total > 0 && completed == total) {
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
                            text = "${completed}/${total}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // menu de três pontos tradicional
                    IconButton(
                        onClick = { showActions = true },
                        modifier = Modifier
                            .padding(start = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More options",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (showActions) {
                            ActionsBottomSheet(
                                listName = listWithItems.list.name,
                                onDeleteClick = {

                                    onDeleteClick(listWithItems)
                                    showActions = false
                                },
                                onEditClick = {
                                    onEditClick(listWithItems)
                                    showActions = false
                                },
                                onCopyClick = {
                                    onCopyClick(listWithItems)
                                    showActions = false
                                },
                                onDismissRequest = { showActions = false },
                            )
                        }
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

@Composable
private fun CompletedListsHeader(
    completedCount: Int,
    showCompletedLists: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "($completedCount) ${if (showCompletedLists) "Hide" else "Show"} completed lists",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Icon(
            imageVector = if (showCompletedLists) Icons.Default.Close else Icons.Default.Add,
            contentDescription = if (showCompletedLists) "Hide" else "Show",
            modifier = Modifier
                .size(16.dp)
                .padding(start = 4.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyListPlaceholder(modifier: Modifier, navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = { navController.navigate(Destination.NewList) },
            colors = IconButtonDefaults.iconButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.empty_list),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(48.dp)
            )
        }
        Text(
            text = stringResource(R.string.no_list),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.add_new_list),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}