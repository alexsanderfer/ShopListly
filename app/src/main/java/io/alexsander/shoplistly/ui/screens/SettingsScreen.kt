/*
 * Copyright (c) 2025. Created by Alexsander at 10/9. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.ui.screens

import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.MeasurementUnit
import io.alexsander.shoplistly.data.model.getDisplayName
import io.alexsander.shoplistly.navigation.CurrencySelectionScreenRoute
import io.alexsander.shoplistly.navigation.LanguageSelectionScreenRoute
import io.alexsander.shoplistly.navigation.ThemeSelectionScreenRoute
import io.alexsander.shoplistly.navigation.UnitSelectionScreenRoute
import io.alexsander.shoplistly.utils.UserPreferences

@ExperimentalMaterial3Api
@Composable
fun SettingsScreen(
    modifier: Modifier,
    navController: NavController,
    onActionButtonClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val userPreferences = UserPreferences(context)

    // Coletando as preferências atuais do usuário
    val currentTheme by userPreferences.getThemePreference().collectAsState(initial = "system")
    val currentLanguage by userPreferences.getLanguagePreference()
        .collectAsState(initial = "system")
    val currentCurrency by userPreferences.getCurrencyPreference()
        .collectAsState(initial = "system")
    val currentUnit by userPreferences.getMeasurementUnit()
        .collectAsState(initial = MeasurementUnit.UNIT)

    LocalActivity.current
        ?: throw IllegalStateException("LoginScreen must be hosted in an Activity")

    Scaffold(
        modifier = Modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
    ) { paddingValues ->
        SettingsScreenContent(
            modifier = Modifier.padding(paddingValues),
            navController = navController,
            currentTheme = getThemeDisplayName(currentTheme),
            currentLanguage = getLanguageDisplayName(currentLanguage),
            currentCurrency = getCurrencyDisplayName(currentCurrency),
            currentUnit = currentUnit.getDisplayName()
        )
    }
}

@ExperimentalMaterial3Api
@Composable
fun SettingsScreenContent(
    modifier: Modifier = Modifier,
    navController: NavController,
    currentTheme: String,
    currentLanguage: String,
    currentCurrency: String,
    currentUnit: String
) {

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item {
            AppearanceOptionsUI(
                currentTheme = currentTheme,
                currentLanguage = currentLanguage,
                onThemeClick = {
                    navController.navigate(ThemeSelectionScreenRoute)
                },
                onLanguageClick = {
                    navController.navigate(LanguageSelectionScreenRoute)
                }
            )
        }

        item {
            PreferencesOptionsUI(
                currentUnit = currentUnit,
                currentLanguage = currentLanguage,
                onUnitClick = {
                    navController.navigate(UnitSelectionScreenRoute)
                },
                onLanguageClick = {
                    navController.navigate(LanguageSelectionScreenRoute)
                },
                currentCurrency = currentCurrency,
                onCurrencyClick = {
                    navController.navigate(CurrencySelectionScreenRoute)
                },
                onDefaultCategoryClick = {
                    // navController.navigate(Destination.DefaultCategorySelectionScreen)
                },
                onPriceSettingsClick = {
                    // navController.navigate(Destination.PriceSettingsScreen)
                },
                onSortingClick = {
                    // navController.navigate(Destination.SortingScreen)
                }
            )
        }

        item {
            GeneralOptionsUI(
                onNotificationsClick = {
                    // Navegar para configurações de notificação
                }
            )
        }

        item {
            SupportOptionsUI(
                onAboutClick = {
                },
                onSecurityClick = {
                    // Navegar para configurações de segurança
                },
                navigateToLogin = {
                }
            )
        }

        item {
            AppVersion()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Termos de Uso",
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {

                    }
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "&",
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Politica de Privacidade",
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {

                    }
                )
                Text(text = ".")
            }
        }

        item {
            Spacer(modifier = Modifier.height(90.dp))
        }


    }
}

@Composable
fun getThemeDisplayName(themeCode: String): String {
    return when (themeCode) {
        "light" -> stringResource(R.string.light_mode)
        "dark" -> stringResource(R.string.dark_mode)
        "system" -> stringResource(R.string.theme_automatic)
        else -> stringResource(R.string.theme_automatic)
    }
}

@Composable
fun getLanguageDisplayName(languageCode: String): String {
    return when (languageCode) {
        "pt" -> "Português (BR)"
        "en" -> "English (US)"
        "es" -> "Español"
        "system" -> stringResource(R.string.system_language)
        else -> stringResource(R.string.system_language)
    }
}

@Composable
fun getCurrencyDisplayName(currencyCode: String): String {
    return when (currencyCode) {
        "BRL" -> "Real (R$)"
        "USD" -> "Dólar ($)"
        "EUR" -> "Euro (€)"
        "system" -> stringResource(R.string.system_default)
        else -> stringResource(R.string.system_default)
    }
}

@Composable
fun AppVersion() {
    val context = LocalContext.current
    val versionName = getAppVersion(context)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = versionName,
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 10.sp,
        )
    }
}

fun getAppVersion(context: Context): String {
    return try {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        packageInfo.versionName
            ?: context.getString(R.string.unknown_version)
    } catch (e: PackageManager.NameNotFoundException) {
        context.getString(R.string.unknown_version)
    }
}

@Composable
fun ProfileCardUI(
    modifier: Modifier = Modifier,
    onViewProfileClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp), colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Olá, ",
                        fontWeight = FontWeight.Bold,
                    )
                }

                Button(
                    modifier = Modifier.padding(top = 10.dp),
                    onClick = {
                        onViewProfileClick()
                    },
                    colors = ButtonDefaults.buttonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = PaddingValues(horizontal = 30.dp),
                ) {
                    Text(
                        text = "Visualizar",
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(15.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_profile_card_image),
                contentDescription = "",
                modifier = Modifier.height(140.dp),
            )
        }
    }
}

@Composable
fun AppearanceOptionsUI(
    currentTheme: String,
    currentLanguage: String,
    onThemeClick: () -> Unit,
    onLanguageClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.general),
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        AccountOptionsItemWithSelection(
            icon = R.drawable.ic_sun,
            mainText = stringResource(R.string.theme),
            currentSelection = currentTheme,
            onClick = onThemeClick
        )
        AccountOptionsItemWithSelection(
            icon = R.drawable.ic_language,
            mainText = stringResource(R.string.language_and_region),
            currentSelection = currentLanguage,
            onClick = onLanguageClick
        )
    }
}

@Composable
fun PreferencesOptionsUI(
    currentUnit: String,
    currentLanguage: String,
    onUnitClick: () -> Unit,
    onLanguageClick: () -> Unit,
    currentCurrency: String,
    onCurrencyClick: () -> Unit,
    onDefaultCategoryClick: () -> Unit,
    onPriceSettingsClick: () -> Unit,
    onSortingClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 14.dp)
            .padding(top = 10.dp)
    ) {
        Text(
            text = stringResource(R.string.preferences),
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        AccountOptionsItemWithSelection(
            icon = R.drawable.ic_double_arrow,
            mainText = stringResource(R.string.default_unit),
            currentSelection = currentUnit,
            onClick = onUnitClick
        )
        AccountOptionsItemWithSelection(
            icon = R.drawable.ic_premium,
            mainText = "Currency",
            currentSelection = currentCurrency,
            onClick = onCurrencyClick
        )
        AccountOptionsItem(
            icon = R.drawable.ic_more,
            mainText = "Categoria padrão",
            onClick = onDefaultCategoryClick
        )
        AccountOptionsItem(
            icon = R.drawable.baseline_person_24, // Usar ícone de preço quando disponível
            mainText = "Configurações de preço",
            onClick = onPriceSettingsClick
        )
        AccountOptionsItem(
            icon = R.drawable.ic_more,
            mainText = "Ordenação",
            onClick = onSortingClick
        )
    }
}


@Composable
fun AccountOptionsItem(
    icon: Int,
    mainText: String,
    onClick: () -> Unit
) {
    Card(
        onClick = { onClick() },
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = "",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.offset(y = (2).dp)
                ) {
                    Text(
                        text = mainText,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow),
                contentDescription = "",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// Nova versão com seleção atual
@Composable
fun AccountOptionsItemWithSelection(
    icon: Int,
    mainText: String,
    currentSelection: String,
    onClick: () -> Unit
) {
    Card(
        onClick = { onClick() },
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = "",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.offset(y = (2).dp)
                ) {
                    Text(
                        text = mainText,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Mostrar seleção atual
            Text(
                text = currentSelection,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(end = 8.dp)
            )

            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow),
                contentDescription = "",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun GeneralOptionsUI(
    onNotificationsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 14.dp)
            .padding(top = 10.dp)
    ) {
        Text(
            text = "Notificações",
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        GeneralSettingItem(
            icon = R.drawable.ic_rounded_notification,
            mainText = "Notificações push",
            subText = "Receber lembretes e avisos",
            onClick = onNotificationsClick
        )
    }
}

@Composable
fun GeneralSettingItem(
    icon: Int,
    mainText: String,
    subText: String,
    onClick: () -> Unit
) {
    Card(
        onClick = { onClick() },
        modifier = Modifier
            .padding(bottom = 8.dp)
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = "",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp),
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.offset(y = (2).dp)
                ) {
                    Text(
                        text = mainText,
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Text(
                        text = subText,
                        color = Color.Gray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.offset(y = (-4).dp)
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow),
                contentDescription = "",
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun SupportOptionsUI(
    onAboutClick: () -> Unit,
    onSecurityClick: () -> Unit,
    navigateToLogin: () -> Unit
) {
    rememberCoroutineScope()
    LocalContext.current

    Column(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(top = 10.dp)
    ) {
        Text(
            text = "Suporte e Segurança",
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        SupportItem(
            icon = R.drawable.security,
            mainText = "Segurança",
            onClick = onSecurityClick
        )
        SupportItem(
            icon = R.drawable.ic_contact,
            mainText = stringResource(R.string.contact),
            onClick = {}
        )
        SupportItem(
            icon = R.drawable.ic_feedback,
            mainText = stringResource(R.string.feedback),
            onClick = {}
        )
        SupportItem(
            icon = R.drawable.ic_feedback,
            mainText = stringResource(R.string.rate_us),
            onClick = {}
        )
        SupportItem(
            icon = R.drawable.ic_about,
            mainText = stringResource(R.string.about),
            onClick = onAboutClick
        )
    }
}

@Composable
fun SupportItem(icon: Int, mainText: String, onClick: () -> Unit) {
    Card(
        onClick = { onClick() },
        modifier = Modifier
            .padding(bottom = 8.dp)
            .height(50.dp)
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = "",
                        modifier = Modifier.padding(6.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mainText,
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow),
                contentDescription = "",
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}