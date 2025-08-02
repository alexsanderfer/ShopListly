package io.alexsander.shoplistly.ui.components

import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.MeasurementUnit
import io.alexsander.shoplistly.ui.screens.ItemImageAvatar
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun EditItemModal(
    currentName: String,
    itemId: Int? = null,
    imageUri: android.net.Uri? = null,
    onRemoveImage: (() -> Unit)? = null,
    onSave: (String, Category?) -> Unit,
    onDismissRequest: () -> Unit,
    viewModel: ShoppingViewModel = hiltViewModel()
) {
    val modalState = rememberModalBottomSheetState()
    var editedName by remember { mutableStateOf(currentName) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    val categories by viewModel.categories.collectAsState()

    // Colete o item e a categoria como estado
    val item by viewModel.getItemById(itemId ?: 0).collectAsState(initial = null)
    val category by viewModel.getCategoryById(item?.categoryId ?: 0).collectAsState(initial = null)

    // Atualize o nome quando o item for carregado
    LaunchedEffect(item) {
        if (item != null) {
            editedName = item?.name ?: currentName
        }
    }

    // Atualize a categoria quando ela for carregada
    LaunchedEffect(category) {
        selectedCategory = category
    }

    var openCategoriesModal by remember { mutableStateOf(false) }

    var itemQtd by remember { mutableIntStateOf(1) }
    var itemNotes by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var itemPrice by remember { mutableStateOf("0.00") }
    var selectedUnit by remember { mutableStateOf(MeasurementUnit.UNIT) }

    val context = LocalContext.current



    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = modalState,
        tonalElevation = 16.dp,
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = "Edit Item Name",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 48.dp),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Card com campo e imagem
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Imagem acima do TextField

                    // Campo de texto
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it },
                        label = { Text("Item Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        singleLine = true
                    )

                    // Campo de categoria
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "",
                        onValueChange = { selectedCategory?.name = it },
                        label = { Text(selectedCategory?.name ?: "Category") },
                        modifier = Modifier.fillMaxWidth().clickable(
                            onClick = {
                                openCategoriesModal = true
                            }
                        ),
                        shape = MaterialTheme.shapes.large,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        singleLine = true,
                        readOnly = true,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Botões de ação
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onDismissRequest,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("CANCEL")
                }

                Button(
                    onClick = {
                        if (editedName.isNotBlank()) {
                            onSave(editedName, selectedCategory)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = MaterialTheme.shapes.large,
                    enabled = editedName.isNotBlank()
                ) {
                    Text("SAVE")
                }
            }

            Spacer(modifier = Modifier.padding(16.dp))
        }


        if (openCategoriesModal) {
            CategoriesModal(
                categories = categories,
                onDismissRequest = {
                    openCategoriesModal = false
                },
                onCategorySelected = { category ->
                    selectedCategory = category
                    openCategoriesModal = false
                }
            )
        }

    }
}
