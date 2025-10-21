/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.main.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.utils.UserPreferences
import kotlinx.coroutines.launch
import java.util.Currency
import java.util.Locale

data class CurrencyInfo(
    val displayName: String,
    val country: String,
    val code: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencySelectionScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    onBack: () -> Unit = { navController.navigateUp() },
) {
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Pesquisar moedas...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Limpar"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = { /* Opcional: ação ao pressionar search */ }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(text = stringResource(id = R.string.currency_selection))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isSearchActive) {
                            isSearchActive = false
                            searchQuery = ""
                        } else {
                            navController.navigateUp()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    if (!isSearchActive) {
                        IconButton(onClick = { isSearchActive = true }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Pesquisar"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        CurrencySelectionContent(
            modifier = Modifier.padding(paddingValues),
            navController = navController,
            searchQuery = searchQuery,
            isSearchActive = isSearchActive,
            onSearchActiveChange = { isSearchActive = it }
        )
    }
}

@Composable
fun CurrencySelectionContent(
    modifier: Modifier,
    navController: NavController,
    searchQuery: String = "",
    isSearchActive: Boolean = false,
    onSearchActiveChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()

    // Obter a moeda atual do dispositivo
    val deviceCurrency = try {
        Currency.getInstance(Locale.getDefault())
    } catch (e: Exception) {
        Currency.getInstance("USD") // Fallback para USD
    }

    val currentCurrency by userPreferences.getCurrencyPreference()
        .collectAsStateWithLifecycle(initialValue = deviceCurrency.currencyCode)

    // Lista de moedas disponíveis
    val availableCurrencies = remember {
        listOf(
            CurrencyInfo(
                displayName = "Moeda do Sistema",
                country = "Sistema",
                code = "system"
            ),
            CurrencyInfo(
                displayName = "Real Brasileiro",
                country = "Brasil",
                code = "BRL"
            ),
            CurrencyInfo(
                displayName = "US Dollar",
                country = "Estados Unidos",
                code = "USD"
            ),
            CurrencyInfo(
                displayName = "Euro",
                country = "União Europeia",
                code = "EUR"
            ),
            CurrencyInfo(
                displayName = "Peso Argentino",
                country = "Argentina",
                code = "ARS"
            ),
            CurrencyInfo(
                displayName = "Libra Esterlina",
                country = "Reino Unido",
                code = "GBP"
            ),
            CurrencyInfo(
                displayName = "Iene Japonês",
                country = "Japão",
                code = "JPY"
            ),
            CurrencyInfo(
                displayName = "Franco Suíço",
                country = "Suíça",
                code = "CHF"
            ),
            CurrencyInfo(
                displayName = "Dólar Canadense",
                country = "Canadá",
                code = "CAD"
            ),
            CurrencyInfo(
                displayName = "Dólar Australiano",
                country = "Austrália",
                code = "AUD"
            ),
            CurrencyInfo(
                displayName = "Won Sul-Coreano",
                country = "Coreia do Sul",
                code = "KRW"
            )
        )
    }

    // Filtrar moedas baseado na pesquisa
    val filteredCurrencies = remember(searchQuery) {
        if (searchQuery.isEmpty()) {
            availableCurrencies
        } else {
            availableCurrencies.filter { currency ->
                currency.displayName.contains(searchQuery, ignoreCase = true) ||
                        currency.country.contains(searchQuery, ignoreCase = true) ||
                        currency.code.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(modifier = modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(
            text = stringResource(R.string.currency),
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Mostrar mensagem quando não há resultados
        if (filteredCurrencies.isEmpty() && searchQuery.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Nenhuma moeda encontrada",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Tente pesquisar por nome, país ou código da moeda",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            LazyColumn {
                items(filteredCurrencies) { currency ->
                    val isSelected = when (currency.code) {
                        "system" -> currentCurrency == deviceCurrency.currencyCode
                        else -> currentCurrency == currency.code
                    }

                    Card(
                        onClick = {
                            scope.launch {
                                if (currentCurrency != currency.code) {
                                    userPreferences.saveCurrencyPreference(currency.code)
                                }
                                navController.navigateUp()
                            }
                        },
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${currency.displayName} (${currency.code})",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    text = currency.country,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal,
                                )
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    scope.launch {
                                        if (currentCurrency != currency.code) {
                                            userPreferences.saveCurrencyPreference(currency.code)
                                        }
                                        navController.navigateUp()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        if (filteredCurrencies.isNotEmpty()) {
            Text(
                text = stringResource(id = R.string.more_currencies_soon),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}