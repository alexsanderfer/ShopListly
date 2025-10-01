/*
 * Copyright (c) 2025. Created by Alexsander at 10/1. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.ui.screens

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.utils.UserPreferences
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectionScreen(
    navController: NavController,
    onBack: () -> Unit = { navController.navigateUp() },
) {
    var showInfoDialog by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.language_selection)) },
                modifier = Modifier.padding(end = 16.dp),
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                actions = {
                    Icon(
                        painter = painterResource(id = R.drawable.info),
                        contentDescription = null,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { showInfoDialog = true }
                    )
                }
            )
        }
    ) { paddingValues ->
        LanguageSelectionContent(
            modifier = Modifier.padding(paddingValues),
            navController = navController
        )


    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text(stringResource(R.string.ai_language)) },
            text = { Text(stringResource(R.string.ai_language_warning)) },
            confirmButton = {
                TextButton(onClick = {
                    showInfoDialog = false
                }) {
                    Text(text = "Enviar feedback".uppercase())
                }
            },
            dismissButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text(stringResource(id = R.string.ok))
                }
            }
        )
    }

}

@Composable
fun LanguageSelectionContent(modifier: Modifier, navController: NavController) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()
    val activity = LocalActivity.current

    val currentLanguage by userPreferences.getLanguagePreference()
        .collectAsStateWithLifecycle(initialValue = Locale.getDefault().language)
    var showLoadingDialog by remember { mutableStateOf(false) }

    val languageFlagMap = mapOf(
        "en" to R.drawable.flag_us,
        "pt-BR" to R.drawable.flag_br,
        "es-ES" to R.drawable.flag_spain,
    )

    val availableLanguages = listOf(
        Triple(
            stringResource(id = R.string.language_default),
            "system",
            R.drawable.ic_language
        ),
        Triple(
            stringResource(id = R.string.language_english),
            "en",
            R.drawable.flag_us
        ),
        Triple(
            stringResource(id = R.string.language_brazilian_portuguese),
            "pt-BR",
            R.drawable.flag_br
        ),
        Triple(
            stringResource(id = R.string.language_spanish),
            "es-ES",
            R.drawable.flag_spain
        ),
    )

    Column(modifier = modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(
            text = stringResource(R.string.language),
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        availableLanguages.forEach { (displayName, languageCode, defaultIconRes) ->

            val selected = when (languageCode) {
                "system" -> {
                    currentLanguage == Locale.getDefault().language
                }

                else -> {
                    currentLanguage == languageCode
                }
            }

            val iconToDisplay = if (selected) {
                when (languageCode) {
                    "system" -> R.drawable.ic_language
                    else -> defaultIconRes
                }
            } else {
                languageFlagMap[languageCode] ?: R.drawable.ic_language
            }

            Card(
                onClick = {
                    scope.launch {
                        if (currentLanguage != languageCode) {
                            userPreferences.saveLanguagePreference(languageCode)
                            activity?.recreate()
                        } else {
                            navController.navigateUp()
                        }
                    }
                },
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = iconToDisplay),
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                                .padding(end = 8.dp)
                        )
                        Column {
                            Text(
                                text = displayName,
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    RadioButton(
                        selected = currentLanguage == languageCode,
                        onClick = {
                            scope.launch {
                                if (currentLanguage != languageCode) {
                                    userPreferences.saveLanguagePreference(languageCode)
                                    activity?.recreate()
                                } else {
                                    navController.navigateUp()
                                }
                            }
                        }
                    )
                }
            }
        }

        // Diálogo de Loading
        if (showLoadingDialog) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text(stringResource(id = R.string.changing_language)) },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                        Text(stringResource(id = R.string.please_wait_changing_language))
                    }
                },
                confirmButton = {}
            )
        }

        Text(
            text = stringResource(id = R.string.more_languages_soon),
            modifier = Modifier
                .padding()
                .padding(16.dp)
                .fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center
        )
    }
}