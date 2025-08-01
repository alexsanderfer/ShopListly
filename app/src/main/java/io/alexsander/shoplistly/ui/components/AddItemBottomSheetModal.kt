package io.alexsander.shoplistly.ui.components

import android.content.ContentValues.TAG
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.ui.theme.ColorPicker
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemBottomSheetModal(
    modifier: Modifier = Modifier,
    initialItem: ShoppingItem? = null,
    categories: List<Category>,
    onSaveItem: (
        String,
        Int,
        Int?,
        String?,
        Double?,
        String?,
        String?,
        String?,
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()

    var itemName by remember { mutableStateOf(initialItem?.name ?: "") }
    var itemQuantity by remember { mutableStateOf(initialItem?.quantity?.toString() ?: "") }
    var estimatedPrice by remember { mutableStateOf(initialItem?.estimatedPrice?.toString() ?: "") }
    var notes by remember { mutableStateOf(initialItem?.notes ?: "") }
    var storeName by remember { mutableStateOf(initialItem?.storeName ?: "") }
    var imageUri by remember { mutableStateOf(initialItem?.imageUri ?: "") }

    var categoryName by remember { mutableStateOf("") }
    var categoryColor by remember { mutableStateOf("#FFFFFF") }
    var selectedCategoryId by remember { mutableStateOf(initialItem?.categoryId) }

    // Estado para categoria
    var selectedCategory by remember {
        mutableStateOf<Category?>(
            initialItem?.categoryId?.let { id ->
                categories.find { it.id == id }
            }
        )
    }
    var newCategoryName by remember { mutableStateOf("") }
    var showCategoryDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = {
            coroutineScope.launch { sheetState.hide() }.invokeOnCompletion {
                onDismiss()
            }
        },
        sheetState = sheetState
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = if (initialItem != null) "Edit $itemName" else "Add a new item...",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "Add/Edit item",
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(124.dp)
                )

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    placeholder = { Text("Item name...") },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        capitalization = KeyboardCapitalization.Words,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            }

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = itemQuantity,
                onValueChange = { itemQuantity = it },
                placeholder = { Text("Quantity") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                maxLines = 1,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Seletor de cor
                ColorPicker(
                    selectedColorHex = selectedCategory?.colorHex ?: "#FFFFFF",
                    onColorSelected = { hex ->
                        categoryColor = hex
                        selectedCategory = selectedCategory?.copy(colorHex = hex)
                    },
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Dropdown de categorias existentes
                Box(modifier = Modifier.weight(1f)) {
                    var expanded by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.name ?: newCategoryName,
                            onValueChange = {
                                newCategoryName = it
                                selectedCategory = null
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            label = { Text("Select or create category") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            colors = ExposedDropdownMenuDefaults.textFieldColors(),
                            singleLine = true,
                            maxLines = 1,
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            // Opção para criar nova categoria
                            DropdownMenuItem(
                                text = { Text("Create new: $newCategoryName") },
                                onClick = {
                                    selectedCategory = Category(
                                        id = 0, // Novo ID será gerado pelo banco
                                        name = newCategoryName,
                                        colorHex = selectedCategory?.colorHex ?: "#FFFFFF"
                                    )
                                    expanded = false
                                },
                                enabled = newCategoryName.isNotBlank()
                            )

                            // Categorias existentes
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(category.colorHex.toColorInt()))
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(category.name)
                                        }
                                    },
                                    onClick = {
                                        selectedCategory = category
                                        categoryColor = category.colorHex
                                        newCategoryName = ""
                                        expanded = false

                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = estimatedPrice,
                onValueChange = { estimatedPrice = it },
                placeholder = { Text("Estimated price (e.g. 12.99)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                singleLine = true,
                maxLines = 1,
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                placeholder = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = storeName,
                onValueChange = { storeName = it },
                placeholder = { Text("Store name") },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                singleLine = true,
                maxLines = 1,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (itemName.isNotBlank()) {
                        val finalCategoryId = selectedCategory?.id ?: run {
                            if (newCategoryName.isNotBlank()) {
                                null
                            } else {
                                null
                            }
                        }
                        val finalCategoryColor = categoryColor.takeIf { it != "#FFFFFF" }


                        onSaveItem(
                            itemName,
                            itemQuantity.toIntOrNull() ?: 1,
                            finalCategoryId,
                            finalCategoryColor,
                            estimatedPrice.toDoubleOrNull(),
                            notes.takeIf { it.isNotBlank() },
                            storeName.takeIf { it.isNotBlank() },
                            imageUri.takeIf { it.isNotBlank() }
                        )
                    } else {
                        Toast.makeText(context, "Please enter item name", Toast.LENGTH_SHORT).show()
                    }

                    Log.d(
                        TAG, "AddItemBottomSheetModal: " +
                                "$itemName, " +
                                "$categoryName, " +
                                "$categoryColor, "
                                + "$selectedCategoryId, " +
                                "$estimatedPrice, " +
                                "$notes, " +
                                "$storeName, " +
                                imageUri
                    )

                },
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Save item",
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(if (initialItem != null) "Update item" else "Save item")
            }

        }
    }
}
