package io.alexsander.shoplistly.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.ContentValues.TAG
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.Category
import io.alexsander.shoplistly.data.model.MeasurementUnit
import io.alexsander.shoplistly.data.model.ShoppingItem
import io.alexsander.shoplistly.ui.components.ImageSourceModal
import io.alexsander.shoplistly.ui.components.UnitSelector
import io.alexsander.shoplistly.utils.emojiList
import io.alexsander.shoplistly.utils.isEmoji
import io.alexsander.shoplistly.viewmodel.SaveItemUiState
import io.alexsander.shoplistly.viewmodel.ShoppingViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import kotlin.random.Random

@ExperimentalMaterial3Api
@Composable
fun ItemEditorScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    listId: Int,
    itemId: Int? = null,
    viewModel: ShoppingViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState()
    val saveState by viewModel.saveState.collectAsState()


    // Estados (mantidos os mesmos)
    var itemName by remember { mutableStateOf("") }
    var itemCategory by remember { mutableStateOf("") }
    var itemQtd by remember { mutableIntStateOf(1) }
    var itemQtdText by remember {
        mutableStateOf(
            TextFieldValue(
                text = itemQtd.toString(),
                selection = TextRange(itemQtd.toString().length)
            )
        )
    }
    var itemPrice by remember { mutableStateOf("0.00") }
    var itemNotes by remember { mutableStateOf("") }
    var openBottomSheet by remember { mutableStateOf(false) }
    var showImageSourceModal by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ShoppingItem?>(null) }

    val bottomSheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    var showCategoryModal by remember { mutableStateOf(false) }
    val categories by viewModel.categories.collectAsState(initial = emptyList())

    val currencyFormat = NumberFormat.getCurrencyInstance()

    val allUnits = MeasurementUnit.entries.toTypedArray()
    var selectedUnit by remember { mutableStateOf(MeasurementUnit.UNIT) }

    val tempImageUri = remember { mutableStateOf<Uri?>(null) }

    var showEmojiPicker by remember { mutableStateOf(false) }
    var selectedIcon by remember { mutableStateOf("🛒") }

    // Launcher para tirar foto e salvar na URI
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            tempImageUri.value?.let {
                viewModel.itemImageUri = it
            }
        } else {
            Toast.makeText(context, "Falha ao capturar imagem", Toast.LENGTH_SHORT).show()
        }
    }

    // Pedido de permissão de câmera
    val requestCameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // cria URI de destino antes de tirar a foto
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "item_${System.currentTimeMillis()}.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            }
            val uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )
            uri?.let {
                tempImageUri.value = it
                takePictureLauncher.launch(it)
            } ?: run {
                Toast.makeText(
                    context,
                    "Não foi possível criar URI para imagem",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            Toast.makeText(context, "Permissão de câmera negada", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.itemImageUri = it
        }
    }


    LaunchedEffect(itemId) {
        if (itemId != null) {
            isLoading = true
            try {
                val item = viewModel.getItemById(itemId)
                item?.let {
                    itemName = it.name
                    itemQtd = it.quantity
                    selectedUnit = it.unit
                    itemPrice = "%.2f".format(it.estimatedPrice ?: 0.0)
                    itemNotes = it.notes

                    // Carregar categoria se existir
                    it.categoryId?.let { categoryId ->
                        viewModel.getCategoryById(categoryId)?.let { category ->
                            itemCategory = category.name
                        }
                    }

                    // Carregar imagem se existir
                    it.imageUri?.let { uriString ->
                        viewModel.itemImageUri = Uri.parse(uriString)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading item", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }


    LaunchedEffect(itemQtd) {
        val newText = itemQtd.toString()
        if (itemQtdText.text != newText) {
            itemQtdText = TextFieldValue(
                text = newText,
                selection = TextRange(newText.length)
            )
        }
    }

    LaunchedEffect(saveState) {
        when (saveState) {
            is SaveItemUiState.Loading -> { /* talvez mostrar progress indicator */
            }

            is SaveItemUiState.Success -> {
                navController.popBackStack()
                viewModel.resetSaveState()
            }

            is SaveItemUiState.Error -> {
                val msg = (saveState as SaveItemUiState.Error).message
                scope.launch {
                    // mostrar snackbar
                    scaffoldState.snackbarHostState.showSnackbar(msg)
                }
                viewModel.resetSaveState()
            }

            else -> {}
        }
    }

    val screenTitle =
        if (itemId == null) stringResource(R.string.add_item) else stringResource(R.string.edit_item)

    Scaffold(
        snackbarHost = { scaffoldState.snackbarHostState },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        screenTitle,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            // Open a bottom sheet modal, para abrir a camera ou galeria
                            showImageSourceModal = true
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (itemName.isBlank()) {
                        Toast.makeText(context, "Item name cannot be empty", Toast.LENGTH_SHORT)
                            .show()
                        return@ExtendedFloatingActionButton
                    }

                    val price = itemPrice.toDoubleOrNull() ?: 0.0
                    val categoryNameOrNull = itemCategory.trim().takeIf { it.isNotBlank() }

                    // Obter a categoria existente ou gerar uma nova cor e ícone
                    val existingCategory = categories.find { it.name == itemCategory }
                    val categoryColor = existingCategory?.color ?: "#${"%06x".format(Random.nextInt(0xFFFFFF))}"
                    val categoryIcon = existingCategory?.icon ?: "🛒"

                    val item = ShoppingItem(
                        id = itemId ?: 0,
                        name = itemName.trim(),
                        quantity = itemQtd,
                        unit = selectedUnit,
                        estimatedPrice = price,
                        notes = itemNotes,
                        categoryId = null, // Será definido no saveItem
                        listId = listId,
                        imageUri = viewModel.itemImageUri?.toString()
                    )

                    viewModel.saveItem(item, categoryNameOrNull, categoryColor, categoryIcon)
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        stringResource(R.string.save),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                )

        ) {

            // Form Container
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.extraLarge
                    )
                    .padding(24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ItemImageAvatar(viewModel = viewModel)

                }
                Spacer(modifier = Modifier.height(16.dp))

                // Item Name
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    label = {
                        Text(
                            stringResource(R.string.item_name),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                )

                Button(
                    onClick = { showCategoryModal = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (itemCategory.isNotBlank()) {
                            categories.find { it.name == itemCategory }?.let {
                                Color(android.graphics.Color.parseColor(it.color)).copy(alpha = 0.2f)
                            } ?: MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (itemCategory.isNotBlank()) {
                            val selectedCategory = categories.find { it.name == itemCategory }
                            selectedCategory?.let { category ->
                                // Ícone da categoria
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(android.graphics.Color.parseColor(category.color)))
                                ) {
                                    Text(
                                        text = category.icon ?: "🛒",
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                // Nome da categoria
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Start
                                )
                            }
                        } else {
                            // Ícone padrão
                            Text(
                                text = "🛒",
                                style = MaterialTheme.typography.bodyLarge
                            )

                            // Texto padrão
                            Text(
                                text = stringResource(R.string.select_category),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Start
                            )

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = ""
                            )
                        }
                    }
                }

                // Quantity and Unit Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quantity Field
                    OutlinedTextField(
                        value = itemQtdText,
                        onValueChange = { newValue ->
                            val digits = newValue.text.filter { it.isDigit() }
                            val newQtd = digits.toIntOrNull()?.coerceAtLeast(1) ?: 1
                            itemQtd = newQtd
                            val selEnd = newValue.selection.end.coerceIn(0, digits.length)
                            itemQtdText = TextFieldValue(
                                text = digits,
                                selection = TextRange(selEnd)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        label = {
                            Text(
                                stringResource(R.string.quantity),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        shape = MaterialTheme.shapes.large,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        singleLine = true
                    )

                    // Unit Selector
                    UnitSelector(
                        selectedUnit = selectedUnit,
                        onUnitSelected = { newUnit ->
                            selectedUnit = newUnit
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Quantity Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    FilledIconButton(
                        onClick = { if (itemQtd > 1) itemQtd-- },
                        enabled = itemQtd > 1,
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
                        onClick = { itemQtd++ },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }

                // Price Field
                OutlinedTextField(
                    value = itemPrice,
                    onValueChange = { newValue ->
                        if (newValue.matches(Regex("^\\d*\\.?\\d{0,2}\$"))) {
                            itemPrice = newValue
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    label = {
                        Text(
                            stringResource(R.string.price),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Text(
                            currencyFormat.currency?.symbol ?: "$",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                    singleLine = true
                )

                // Notes Field
                OutlinedTextField(
                    value = itemNotes,
                    onValueChange = { itemNotes = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    label = {
                        Text(
                            stringResource(R.string.notes),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    shape = MaterialTheme.shapes.large,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                )
            }

            // Delete Button
            TextButton(
                onClick = { openBottomSheet = true },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete",
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.delete_item),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        if (showImageSourceModal) {
            ImageSourceModal(
                onDismissRequest = { showImageSourceModal = false },
                onCameraSelected = {
                    requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    showImageSourceModal = false
                },
                onGallerySelected = {
                    galleryLauncher.launch("image/*")
                    showImageSourceModal = false
                }
            )
        }

        // Delete Confirmation Bottom Sheet
        if (openBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { openBottomSheet = false },
                sheetState = bottomSheetState,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 16.dp,
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                                shape = CircleShape
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.padding(12.dp))

                    Text(
                        stringResource(R.string.delete_this_item),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.padding(8.dp))

                    Text(
                        stringResource(R.string.item_deletion_warning),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.padding(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedButton(
                            onClick = { openBottomSheet = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                width = 1.dp
                            )
                        ) {
                            Text(stringResource(R.string.cancel))
                        }

                        Button(
                            onClick = {
                                openBottomSheet = false
                                navController.popBackStack()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text(stringResource(R.string.delete))
                        }
                    }

                    Spacer(modifier = Modifier.padding(16.dp))
                }
            }
        }

        // Category Selection Modal
        if (showCategoryModal) {
            val categories by viewModel.categories.collectAsState(initial = emptyList())
            var newCategoryName by remember { mutableStateOf("") }
            val context = LocalContext.current
            val scope = rememberCoroutineScope()

            ModalBottomSheet(
                onDismissRequest = { showCategoryModal = false },
                sheetState = rememberModalBottomSheetState()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .navigationBarsPadding()
                ) {
                    // Título
                    Text(
                        text = stringResource(R.string.select_category),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Lista de categorias
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 500.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { category ->
                            CategoryItem(
                                category = category,
                                isSelected = category.name == itemCategory,
                                onSelect = {
                                    itemCategory = category.name
                                    showCategoryModal = false
                                },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }

                    // Divisor
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Campo para inserir o emoji
                        Button(
                            onClick = { showEmojiPicker = true },
                            modifier = Modifier.size(60.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text(
                                text = selectedIcon.ifEmpty { "?" },
                                fontSize = 24.sp
                            )
                        }

                        OutlinedTextField(
                            value = newCategoryName,
                            onValueChange = { newCategoryName = it },
                            modifier = Modifier.weight(1f),
                            label = { Text(stringResource(R.string.add_new_category)) },
                            singleLine = true,
                            isError = newCategoryName.isNotBlank() &&
                                    categories.any {
                                        it.name.equals(
                                            newCategoryName,
                                            ignoreCase = true
                                        )
                                    },
                            supportingText = {
                                if (newCategoryName.isNotBlank() &&
                                    categories.any {
                                        it.name.equals(
                                            newCategoryName,
                                            ignoreCase = true
                                        )
                                    }
                                ) {
                                    Text("Esta categoria já existe")
                                }
                            },
                            trailingIcon = {
                                if (newCategoryName.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            if (categories.none {
                                                    it.name.equals(
                                                        newCategoryName,
                                                        ignoreCase = true
                                                    )
                                                }) {
                                                scope.launch {
                                                    try {
                                                        val newCategory = Category(
                                                            name = newCategoryName,
                                                            color = "#${"%06x".format(Random.nextInt(0xFFFFFF))}",
                                                            icon = selectedIcon
                                                        )
                                                        viewModel.addCategory(newCategory)
                                                        itemCategory = newCategoryName
                                                        newCategoryName = ""
                                                        selectedIcon =
                                                            "🛒" // Reset para o ícone padrão
                                                        showCategoryModal = false
                                                    } catch (e: Exception) {
                                                        Toast.makeText(
                                                            context,
                                                            "Erro ao criar categoria: ${e.message}",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                }
                                            }
                                        },
                                        enabled = newCategoryName.isNotBlank() &&
                                                !categories.any {
                                                    it.name.equals(
                                                        newCategoryName,
                                                        ignoreCase = true
                                                    )
                                                }
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Add")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        if (showEmojiPicker) {
            AlertDialog(
                onDismissRequest = { showEmojiPicker = false },
                title = { Text("Selecione um emoji") },
                text = {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier.height(300.dp)
                    ) {
                        items(emojiList) { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 30.sp,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .clickable {
                                        selectedIcon = emoji
                                        showEmojiPicker = false
                                    }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { showEmojiPicker = false }
                    ) {
                        Text("Fechar")
                    }
                }
            )
        }

    }
}


@Composable
fun ItemImageAvatar(

    viewModel: ShoppingViewModel
) {
    val avatarSize = 80.dp // ajuste conforme quiser

    Box(
        modifier = Modifier.size(avatarSize),
        contentAlignment = Alignment.Center
    ) {
        if (viewModel.itemImageUri != null) {
            AsyncImage(
                model = viewModel.itemImageUri,
                contentDescription = "Selected image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
        } else {
            // Placeholder circula caso não tenha imagem
            Box(
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CategoryItem(
    category: Category,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp) // Altura fixa menor para cada item
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 8.dp) // Padding mais compacto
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
                    .size(36.dp) // Tamanho um pouco menor
                    .clip(CircleShape)
                    .background(Color(android.graphics.Color.parseColor(category.color)))
            ) {
                Text(
                    text = category.icon ?: "🛒",
                    fontSize = 16.sp, // Fonte um pouco menor
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Nome da categoria
            Text(
                text = category.name,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )

            // Ícone de seleção
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
