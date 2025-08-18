package io.alexsander.shoplistly.ui.screens

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.utils.AppVersion

data class SettingsState(
    val currency: String = "BRL",
    val language: String = "pt-BR",
    val theme: String = "system",
    val notifications: Boolean = true,
    val showPrices: Boolean = true,
    val autoCalculateTotal: Boolean = true,
    val defaultCategory: String = "Geral",
    val sortBy: String = "manual",
    val deleteConfirmation: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    settingsState: SettingsState = SettingsState(),
    onSettingsChange: (SettingsState) -> Unit = {}
) {
    var currentSettings by remember { mutableStateOf(settingsState) }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }

    val currencies = listOf(
        "BRL" to "Real (R$)",
        "USD" to "Dólar ($)",
        "EUR" to "Euro (€)",
        "GBP" to "Libra (£)"
    )

    val languages = listOf(
        "pt-BR" to "Português (Brasil)",
        "en-US" to "English (US)",
        "es-ES" to "Español",
        "fr-FR" to "Français"
    )

    val themes = listOf(
        "light" to "Claro",
        "dark" to "Escuro",
        "system" to "Sistema"
    )

    val categories = listOf(
        "Geral", "Alimentação", "Limpeza", "Higiene", "Casa", "Bebidas"
    )

    val sortOptions = listOf(
        "manual" to "Manual",
        "alphabetical" to "Alfabética",
        "category" to "Por categoria",
        "price" to "Por preço"
    )

    fun updateSettings(update: SettingsState.() -> SettingsState) {
        currentSettings = currentSettings.update()
        onSettingsChange(currentSettings)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Configurações",
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                )
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Seção: Aparência
            item {
                SectionHeader(title = "Aparência")
            }

            item {
                SettingsCard {
                    Column {
                        SettingsItem(
                            icon = Icons.Default.Palette,
                            title = "Tema",
                            subtitle = themes.find { it.first == currentSettings.theme }?.second
                                ?: "Sistema",
                            onClick = { showThemeDialog = true }
                        )

                        Divider(modifier = Modifier.padding(start = 56.dp))

                        SettingsItem(
                            icon = Icons.Default.Language,
                            title = "Idioma",
                            subtitle = languages.find { it.first == currentSettings.language }?.second
                                ?: "Português (Brasil)",
                            onClick = { showLanguageDialog = true }
                        )
                    }
                }
            }

            // Seção: Compras
            item {
                SectionHeader(title = "Compras")
            }

            item {
                SettingsCard {
                    Column {
                        SettingsItem(
                            icon = Icons.Default.AttachMoney,
                            title = "Moeda",
                            subtitle = currencies.find { it.first == currentSettings.currency }?.second
                                ?: "Real (R$)",
                            onClick = { showCurrencyDialog = true }
                        )

                        Divider(modifier = Modifier.padding(start = 56.dp))

                        SettingsItem(
                            icon = Icons.Default.Category,
                            title = "Categoria padrão",
                            subtitle = currentSettings.defaultCategory,
                            onClick = { showCategoryDialog = true }
                        )

                        Divider(modifier = Modifier.padding(start = 56.dp))

                        SettingsSwitchItem(
                            icon = Icons.Default.PriceCheck,
                            title = "Mostrar preços",
                            subtitle = "Exibir campo de preço nos itens",
                            checked = currentSettings.showPrices,
                            onCheckedChange = { updateSettings { copy(showPrices = it) } }
                        )

                        Divider(modifier = Modifier.padding(start = 56.dp))

                        SettingsSwitchItem(
                            icon = Icons.Default.Calculate,
                            title = "Calcular total automaticamente",
                            subtitle = "Soma automática dos preços",
                            checked = currentSettings.autoCalculateTotal,
                            onCheckedChange = { updateSettings { copy(autoCalculateTotal = it) } }
                        )

                        Divider(modifier = Modifier.padding(start = 56.dp))

                        SettingsItem(
                            icon = Icons.Default.Sort,
                            title = "Ordenação padrão",
                            subtitle = sortOptions.find { it.first == currentSettings.sortBy }?.second
                                ?: "Manual",
                            onClick = { showSortDialog = true }
                        )
                    }
                }
            }

            // Seção: Notificações
            item {
                SectionHeader(title = "Notificações")
            }

            item {
                SettingsCard {
                    SettingsSwitchItem(
                        icon = Icons.Default.Notifications,
                        title = "Notificações push",
                        subtitle = "Receber lembretes e avisos",
                        checked = currentSettings.notifications,
                        onCheckedChange = { updateSettings { copy(notifications = it) } }
                    )
                }
            }

            // Seção: Segurança
            item {
                SectionHeader(title = "Segurança")
            }

            item {
                SettingsCard {
                    SettingsSwitchItem(
                        icon = Icons.Default.DeleteForever,
                        title = "Confirmação ao excluir",
                        subtitle = "Pedir confirmação antes de excluir itens",
                        checked = currentSettings.deleteConfirmation,
                        onCheckedChange = { updateSettings { copy(deleteConfirmation = it) } }
                    )
                }
            }

            item {
                AppVersion()
            }

            // Espaço final
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Diálogos de seleção
    if (showCurrencyDialog) {
        SelectionDialog(
            title = "Selecionar moeda",
            options = currencies,
            currentSelection = currentSettings.currency,
            onSelectionChange = { updateSettings { copy(currency = it) } },
            onDismiss = { showCurrencyDialog = false }
        )
    }

    if (showLanguageDialog) {
        SelectionDialog(
            title = "Selecionar idioma",
            options = languages,
            currentSelection = currentSettings.language,
            onSelectionChange = { updateSettings { copy(language = it) } },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showThemeDialog) {
        SelectionDialog(
            title = "Selecionar tema",
            options = themes,
            currentSelection = currentSettings.theme,
            onSelectionChange = { updateSettings { copy(theme = it) } },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showCategoryDialog) {
        SelectionDialog(
            title = "Categoria padrão",
            options = categories.map { it to it },
            currentSelection = currentSettings.defaultCategory,
            onSelectionChange = { updateSettings { copy(defaultCategory = it) } },
            onDismiss = { showCategoryDialog = false }
        )
    }

    if (showSortDialog) {
        SelectionDialog(
            title = "Ordenação padrão",
            options = sortOptions,
            currentSelection = currentSettings.sortBy,
            onSelectionChange = { updateSettings { copy(sortBy = it) } },
            onDismiss = { showSortDialog = false }
        )
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
    )
}

@Composable
fun SettingsCard(
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        content()
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SelectionDialog(
    title: String,
    options: List<Pair<String, String>>,
    currentSelection: String,
    onSelectionChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Medium
            )
        },
        text = {
            Column {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = currentSelection == value,
                                onClick = {
                                    onSelectionChange(value)
                                    onDismiss()
                                }
                            )
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentSelection == value,
                            onClick = {
                                onSelectionChange(value)
                                onDismiss()
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = label,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}