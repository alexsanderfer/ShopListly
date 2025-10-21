/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.main.categories

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel
import kotlinx.coroutines.launch
import kotlin.random.Random

object AddCategoryScreen {
    const val interstitialID = "ca-app-pub-3940256099942544/1033173712"
    const val TAG = "AddCategoryScreen"
}

@ExperimentalMaterial3Api
@Composable
fun AddCategoryScreen(
    navController: NavController,
    viewModel: ShoppingViewModel = hiltViewModel(),
    onCategoryAdded: (String) -> Unit,
    categoryId: Int? = null,
    onBack: () -> Unit = { navController.navigateUp() },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    MobileAds.initialize(context)
    var interstitialAd by remember { mutableStateOf<InterstitialAd?>(null) }

    LaunchedEffect(Unit) {
        InterstitialAd.load(
            context,
            AddCategoryScreen.interstitialID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    Log.d(AddCategoryScreen.TAG, "Interstitial ad was loaded.")
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(
                        AddCategoryScreen.TAG,
                        "Interstitial ad failed to load: ${adError.message}"
                    )
                    interstitialAd = null
                }

            }
        )
    }

    val category by produceState<Category?>(initialValue = null) {
        if (categoryId != null) {
            value = viewModel.getCategoryById(categoryId)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadScreenData(categoryId)
    }

    val uiState by viewModel.uiState.collectAsState()

    var categoryName by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🛒") }

    LaunchedEffect(uiState.category) {
        uiState.category?.let { cat ->
            categoryName = cat.name
            selectedEmoji = cat.icon
        }
    }

    val scrollState = rememberScrollState()

    val executeActionWithAd: (suspend () -> Unit) -> Unit = { action ->
        scope.launch {
            try {
                action()

                interstitialAd?.let { ad ->
                    // Se temos anúncio, mostramos e navegamos no callback
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(AddCategoryScreen.TAG, "Ad dismissed, navigating to categories")
                            interstitialAd = null
                            navController.popBackStack()
                        }

                        override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                            Log.d(
                                AddCategoryScreen.TAG,
                                "Ad failed to show, navigating to categories"
                            )
                            interstitialAd = null
                            navController.popBackStack()
                        }

                        override fun onAdShowedFullScreenContent() {
                            interstitialAd = null
                        }
                    }
                    ad.show(context as Activity)
                } ?: run {
                    // Se não temos anúncio, navegamos imediatamente
                    Log.d(AddCategoryScreen.TAG, "No ad available, navigating immediately")
                    navController.popBackStack()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Erro: ${e.message ?: "Ocorreu um erro"}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (category != null) stringResource(R.string.edit_category) else stringResource(
                            R.string.add_new_category
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .weight(1f)
                ) {
                    OutlinedTextField(
                        value = categoryName,
                        onValueChange = { categoryName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.category_name)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (categoryName.isNotBlank()) {
                                    executeActionWithAd {
                                        if (category == null) {
                                            val newCategory = Category(
                                                name = categoryName,
                                                color = String.format(
                                                    "#%06X",
                                                    Random.nextInt(0xFFFFFF + 1)
                                                ),
                                                icon = selectedEmoji,
                                                isCustom = true
                                            )
                                            viewModel.addCategory(newCategory)
                                            Toast.makeText(
                                                context,
                                                "Categoria adicionada com sucesso",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } else {
                                            val updatedCategory = category!!.copy(
                                                name = categoryName,
                                                icon = selectedEmoji,
                                                color = category!!.color
                                            )
                                            viewModel.updateCategory(updatedCategory)
                                            onCategoryAdded(updatedCategory.name)
                                            Toast.makeText(
                                                context,
                                                "Categoria atualizada com sucesso",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            }
                        ),
                        leadingIcon = {
                            Text(text = selectedEmoji, fontSize = 20.sp)
                        }
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    EmojiSection(
                        title = stringResource(R.string.general),
                        emojis = uiState.defaultEmojis,
                        selectedEmoji = selectedEmoji,
                        onEmojiSelect = { selectedEmoji = it }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    EmojiSection(
                        title = stringResource(R.string.popular),
                        emojis = uiState.popularEmojis,
                        selectedEmoji = selectedEmoji,
                        onEmojiSelect = { selectedEmoji = it }
                    )
                }

                Button(
                    onClick = {
                        if (categoryName.isNotBlank()) {
                            executeActionWithAd {
                                if (category == null) {
                                    val newCategory = Category(
                                        name = categoryName,
                                        color = String.format(
                                            "#%06X",
                                            Random.nextInt(0xFFFFFF + 1)
                                        ),
                                        icon = selectedEmoji,
                                        isCustom = true
                                    )
                                    viewModel.addCategory(newCategory)
                                    Toast.makeText(
                                        context,
                                        "Categoria adicionada com sucesso",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    Log.d(AddCategoryScreen.TAG, "Category added successfully")
                                } else {
                                    val updatedCategory = category!!.copy(
                                        name = categoryName,
                                        icon = selectedEmoji,
                                        color = category!!.color
                                    )
                                    viewModel.updateCategory(updatedCategory)
                                    onCategoryAdded(updatedCategory.name)
                                    Toast.makeText(
                                        context,
                                        "Categoria atualizada com sucesso",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    Log.d(AddCategoryScreen.TAG, "Category updated successfully")
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 16.dp),
                    enabled = categoryName.isNotBlank()
                ) {
                    Text(
                        text = if (category == null) stringResource(R.string.add_category).uppercase() else stringResource(
                            R.string.save
                        ).uppercase(),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmojiSection(
    title: String,
    emojis: List<String>,
    selectedEmoji: String,
    onEmojiSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.height(220.dp)
        ) {
            items(items = emojis, key = { it }) { emoji ->
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (emoji == selectedEmoji) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent
                        )
                        .clickable { onEmojiSelect(emoji) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 20.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}