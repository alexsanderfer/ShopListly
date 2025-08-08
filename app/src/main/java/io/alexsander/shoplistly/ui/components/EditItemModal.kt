package io.alexsander.shoplistly.ui.components

import android.content.ContentValues
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.MeasurementUnit
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.data.repository.ItemsRepository
import io.alexsander.shoplistly.ui.screens.ItemImageAvatar
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun EditItemModal(
    item: ShoppingItem,
    onRemoveImage: (() -> Unit)? = null,
    onSave: (ShoppingItem) -> Unit,
    onDismissRequest: () -> Unit,
    viewModel: ShoppingViewModel = hiltViewModel()
) {
    val modalState = rememberModalBottomSheetState()
    var editedName by remember { mutableStateOf(item.name) }
    var editedQuantity by remember { mutableIntStateOf(item.quantity) }
    var editedUnit by remember { mutableStateOf(item.unit) }
    var editedNotes by remember { mutableStateOf(item.notes) }
    var editedPrice by remember { mutableStateOf(item.estimatedPrice?.toString() ?: "") }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    val categories by viewModel.categories.collectAsState()
    var openCategoriesModal by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    // A variável 'configuration' e 'maxHeight' foram removidas daqui.

    LaunchedEffect(item) {
        editedName = item.name
        editedQuantity = item.quantity
        editedUnit = item.unit
        editedNotes = item.notes
        editedPrice = item.estimatedPrice?.toString() ?: ""
        selectedCategory = categories.find { it.id == item.categoryId }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = modalState,
        tonalElevation = 16.dp,
        shape = MaterialTheme.shapes.large,
    ) {
        BoxWithConstraints {
            val maxHeight = this.maxHeight * 0.9f
            val minHeight = maxHeight * 0.5f

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(scrollState)
                    .heightIn(max = maxHeight, min = minHeight)
            ) {
                // Nome do Item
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

                Spacer(modifier = Modifier.height(16.dp))

                // Categoria
                TextButton(
                    onClick = { openCategoriesModal = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = "Categories"
                        )
                        Spacer(modifier = Modifier.width(18.dp))

                        Text(
                            selectedCategory?.name ?: "Select Category",
                            color = if (selectedCategory != null) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Select"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Quantidade e Unidade
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Campo de Quantidade
                    OutlinedTextField(
                        value = editedQuantity.toString(),
                        onValueChange = { newValue ->
                            editedQuantity = newValue.toIntOrNull()?.coerceAtLeast(1) ?: 1
                        },
                        modifier = Modifier.weight(1f),
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        shape = MaterialTheme.shapes.large,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        singleLine = true
                    )

                    // Seletor de Unidade
                    UnitSelector(
                        selectedUnit = editedUnit,
                        onUnitSelected = { newUnit ->
                            editedUnit = newUnit
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    FilledIconButton(
                        onClick = { if (editedQuantity > 1) editedQuantity-- },
                        enabled = editedQuantity > 1,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.38f
                            ),
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = 0.38f
                            )
                        ),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    FilledIconButton(
                        onClick = { editedQuantity++ },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }

                // Preço
                OutlinedTextField(
                    value = editedPrice,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d*$"))) {
                            editedPrice = newValue
                        }
                    },
                    label = { Text("Price (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    singleLine = true,
                    prefix = { Text("$") }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Notas
                OutlinedTextField(
                    value = editedNotes,
                    onValueChange = { editedNotes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))


                // Botões de Ação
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
                            val updatedItem = item.copy(
                                name = editedName,
                                quantity = editedQuantity,
                                unit = editedUnit,
                                notes = editedNotes,
                                estimatedPrice = editedPrice.toDoubleOrNull(),
                                categoryId = selectedCategory?.id
                            )
                            onSave(updatedItem)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = MaterialTheme.shapes.large,
                        enabled = editedName.isNotBlank()
                    ) {
                        Text(stringResource(R.string.save))
                    }
                }
            }
        }
    }

    // Modal de Categorias
    if (openCategoriesModal) {
        CategoriesModal(
            categories = categories,
            onDismissRequest = { openCategoriesModal = false },
            onCategorySelected = { category ->
                selectedCategory = category
                openCategoriesModal = false
            }
        )
    }
}