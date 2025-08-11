package io.alexsander.shoplistly.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel
import kotlinx.coroutines.launch
import kotlin.random.Random

private val defaultEmojis = listOf(
    "🏷️", "🍷", "🐾", "👶", "🥕", "🧴", "🍴", "💻", "🍞", "🥫", "☕", "📍", "❄️",
    "🧀", "🧊", "💖", "🥖", "🌶️", "🐟", "🥒", "🍎", "👕", "🛠️", "🌿", "✏️", "🥚", "🛒"
)

private val popularEmojis = listOf(
    "😄", "😂", "😆", "🤣", "😊", "😌", "😉", "😍", "🥰", "😘", "😋", "🙂", "🙃", "🤗",
    "🤭", "🤫", "🤐", "😬", "🤪", "😜", "🤓", "😎", "🤑", "🤠", "🥸", "🤡", "🥳", "😇",
    "🤯", "😳", "🥺", "😢", "😭", "😤", "😠", "🤬", "😱", "😨", "😰", "😥", "😓", "🤔"
)

@ExperimentalMaterial3Api
@Composable
fun AddCategoryScreen(
    navController: NavController,
    viewModel: ShoppingViewModel = hiltViewModel(),
    onCategoryAdded: (String) -> Unit
) {
    var categoryName by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🛒") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.new_category)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
        ) {
            OutlinedTextField(
                value = categoryName,
                onValueChange = { categoryName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nome") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                leadingIcon = {
                    Text(text = selectedEmoji, fontSize = 20.sp)
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            EmojiSection(
                title = "Padrão",
                emojis = defaultEmojis, // Usando a constante
                selectedEmoji = selectedEmoji,
                onEmojiSelect = { selectedEmoji = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            EmojiSection(
                title = "Popular",
                emojis = popularEmojis, // Usando a constante
                selectedEmoji = selectedEmoji,
                onEmojiSelect = { selectedEmoji = it },
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    scope.launch {
                        try {
                            val newCategory = Category(
                                name = categoryName,
                                // OTIMIZAÇÃO 2: Forma mais robusta de gerar a cor hexadecimal
                                color = String.format("#%06X", Random.nextInt(0xFFFFFF + 1)),
                                icon = selectedEmoji
                            )
                            viewModel.addCategory(newCategory)
                            onCategoryAdded(newCategory.name)
                            navController.popBackStack()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Erro: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = categoryName.isNotBlank()
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Text("Salvar", modifier = Modifier.padding(start = 8.dp))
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // OTIMIZAÇÃO 3: Adicionar uma 'key' para ajudar o Compose a otimizar a lista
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