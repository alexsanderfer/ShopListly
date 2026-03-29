/*
 * Copyright (c) 2025. Created by Alexsander at 10/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.main.settings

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
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.data.model.MeasurementUnit
import io.alexsander.shoplistly.data.model.getDisplayName
import io.alexsander.shoplistly.navigation.AboutRoute
import io.alexsander.shoplistly.navigation.CurrencySelectionScreenRoute
import io.alexsander.shoplistly.navigation.DefaultCategorySelectionRoute
import io.alexsander.shoplistly.navigation.LanguageSelectionScreenRoute
import io.alexsander.shoplistly.navigation.NotificationsSettingsRoute
import io.alexsander.shoplistly.navigation.PriceSettingsRoute
import io.alexsander.shoplistly.navigation.SecuritySettingsRoute
import io.alexsander.shoplistly.navigation.SortingSettingsRoute
import io.alexsander.shoplistly.navigation.ThemeSelectionScreenRoute
import io.alexsander.shoplistly.navigation.UnitSelectionScreenRoute
import io.alexsander.shoplistly.ui.theme.ShopListlyTheme
import io.alexsander.shoplistly.utils.PremiumStatusHelper
import io.alexsander.shoplistly.utils.UserPreferences
import io.alexsander.shoplistly.viewmodel.PremiumViewModel

/**
 * Main entry point for the Settings Screen.
 * Handles preference collection and passes data to [SettingsScreenContent].
 *
 * @param modifier Modifier for the screen.
 * @param navController Controller for navigation between screens.
 * @param onActionButtonClick Callback for action button click (unused in current implementation).
 */
@ExperimentalMaterial3Api
@Composable
fun SettingsScreen(
    modifier: Modifier,
    navController: NavController,
    onActionButtonClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val userPreferences = UserPreferences(context)

    // Collect user preferences from DataStore
    val currentTheme by userPreferences.getThemePreference().collectAsState(initial = "system")
    val currentLanguage by userPreferences.getLanguagePreference()
        .collectAsState(initial = "system")
    val currentCurrency by userPreferences.getCurrencyPreference()
        .collectAsState(initial = "system")
    val currentUnit by userPreferences.getMeasurementUnit()
        .collectAsState(initial = MeasurementUnit.UNIT)

    LocalActivity.current
        ?: throw IllegalStateException("LoginScreen must be hosted in an Activity")

    SettingsScreenContent(
        modifier = modifier,
        navController = navController,
        currentTheme = getThemeDisplayName(currentTheme),
        currentLanguage = getLanguageDisplayName(currentLanguage),
        currentCurrency = getCurrencyDisplayName(currentCurrency),
        currentUnit = currentUnit.getDisplayName(),
    )
}

/**
 * The actual UI content of the Settings screen.
 * Displays various settings categories in a [LazyColumn].
 *
 * @param modifier Modifier for the layout.
 * @param navController Controller for navigation.
 * @param currentTheme Display name of the currently selected theme.
 * @param currentLanguage Display name of the currently selected language.
 * @param currentCurrency Display name of the currently selected currency.
 * @param currentUnit Display name of the currently selected measurement unit.
 */
@ExperimentalMaterial3Api
@Composable
fun SettingsScreenContent(
    modifier: Modifier = Modifier,
    navController: NavController,
    currentTheme: String,
    currentLanguage: String,
    currentCurrency: String,
    currentUnit: String,
) {

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        // Appearance section: Theme and Language
        item {
            AppearanceOptionsUI(
                currentTheme = currentTheme,
                currentLanguage = currentLanguage,
                onThemeClick = {
                    navController.navigate(ThemeSelectionScreenRoute)
                },
                onLanguageClick = {
                    navController.navigate(LanguageSelectionScreenRoute) {
                        popUpTo(LanguageSelectionScreenRoute) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // Preferences section: Units, Currency, Categories, etc.
        item {
            PreferencesOptionsUI(
                currentUnit = currentUnit,
                currentCurrency = currentCurrency,
                onUnitClick = {
                    navController.navigate(UnitSelectionScreenRoute)
                },
                onCurrencyClick = {
                    navController.navigate(CurrencySelectionScreenRoute)
                },
                onDefaultCategoryClick = {
                    navController.navigate(DefaultCategorySelectionRoute)
                },
                onPriceSettingsClick = {
                    navController.navigate(PriceSettingsRoute)
                },
                onSortingClick = {
                    navController.navigate(SortingSettingsRoute)
                }
            )
        }

        // Support section: Security, Contact, About, etc.
        item {
            SupportOptionsUI(
                onAboutClick = {
                    navController.navigate(AboutRoute)
                },
                onSecurityClick = {
                    navController.navigate(SecuritySettingsRoute)
                }
            )
        }

        // Footer: Version and Legal links
        item {
            AppVersion()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.terms_of_use),
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.and_conjunction),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.privacy_policy),
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { }
                )
            }
        }

        // Bottom spacer to avoid overlap with navigation bar
        item {
            Spacer(modifier = Modifier.height(90.dp))
        }
    }
}

/**
 * Maps theme internal code to a user-friendly display string.
 */
@Composable
fun getThemeDisplayName(themeCode: String): String {
    return when (themeCode) {
        "light" -> stringResource(R.string.light_mode)
        "dark" -> stringResource(R.string.dark_mode)
        "system" -> stringResource(R.string.theme_automatic)
        else -> stringResource(R.string.theme_automatic)
    }
}

/**
 * Maps language code to a user-friendly display string.
 */
@Composable
fun getLanguageDisplayName(languageCode: String): String {
    return when (languageCode) {
        "pt-BR", "pt" -> stringResource(R.string.language_portuguese_br)
        "en" -> stringResource(R.string.language_english_us)
        "es-ES", "es" -> stringResource(R.string.language_spanish_es)
        "system" -> stringResource(R.string.system_language)
        else -> stringResource(R.string.system_language)
    }
}

/**
 * Maps currency code to its translated name or "System Default".
 */
@Composable
fun getCurrencyDisplayName(currencyCode: String): String {
    return when (currencyCode) {
        "BRL" -> stringResource(R.string.currency_brl)
        "USD" -> stringResource(R.string.currency_usd)
        "EUR" -> stringResource(R.string.currency_eur)
        "system" -> stringResource(R.string.system_default)
        else -> stringResource(R.string.system_default)
    }
}

/**
 * Displays the current application version.
 */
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

/**
 * Retrieves the application's version name from the Package Manager.
 */
fun getAppVersion(context: Context): String {
    return try {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        packageInfo.versionName
            ?: context.getString(R.string.unknown_version)
    } catch (e: PackageManager.NameNotFoundException) {
        context.getString(R.string.unknown_version)
    }
}

/**
 * UI component for the profile card.
 *
 * @param modifier Layout modifier.
 * @param onViewProfileClick Callback for when the "View" profile button is clicked.
 */
@Composable
fun ProfileCardUI(
    modifier: Modifier = Modifier,
    onViewProfileClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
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
                        text = stringResource(R.string.hello_user),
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
                        text = stringResource(R.string.view),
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
                contentDescription = stringResource(R.string.profile_image_content_description),
                modifier = Modifier.height(140.dp),
            )
        }
    }
}

/**
 * UI section for Appearance settings (Theme and Language).
 */
@Composable
fun AppearanceOptionsUI(
    currentTheme: String,
    currentLanguage: String,
    onThemeClick: () -> Unit,
    onLanguageClick: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(horizontal = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.general),
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        SettingsItemWithSelection(
            icon = R.drawable.ic_sun,
            mainText = stringResource(R.string.theme),
            currentSelection = currentTheme,
            onClick = onThemeClick
        )
        SettingsItemWithSelection(
            icon = R.drawable.ic_language,
            mainText = stringResource(R.string.language_and_region),
            currentSelection = currentLanguage,
            onClick = onLanguageClick
        )
    }
}

/**
 * UI section for App Preferences (Units, Currency, Defaults).
 */
@Composable
fun PreferencesOptionsUI(
    currentUnit: String,
    currentCurrency: String,
    onUnitClick: () -> Unit,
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
        SettingsItemWithSelection(
            icon = R.drawable.ic_double_arrow,
            mainText = stringResource(R.string.default_unit),
            currentSelection = currentUnit,
            onClick = onUnitClick
        )
        SettingsItemWithSelection(
            icon = R.drawable.ic_currency,
            mainText = stringResource(R.string.moeda),
            currentSelection = currentCurrency,
            onClick = onCurrencyClick
        )
        SettingsItem(
            icon = R.drawable.ic_more,
            mainText = stringResource(R.string.default_category),
            onClick = onDefaultCategoryClick
        )
    }
}

/**
 * A generic settings item with an icon and main text.
 *
 * @param icon Drawable resource ID for the icon.
 * @param mainText Text to display for the setting.
 * @param onClick Callback when the item is tapped.
 */
@Composable
fun SettingsItem(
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
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mainText,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * A settings item that displays the current selection/value on the right.
 *
 * @param icon Drawable resource ID for the icon.
 * @param mainText Title of the setting.
 * @param currentSelection Currently selected value to display.
 * @param onClick Callback when the item is tapped.
 */
@Composable
fun SettingsItemWithSelection(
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
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = mainText,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = currentSelection,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp)
                )

                Icon(
                    painter = painterResource(id = R.drawable.ic_right_arrow),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * UI section for general app settings (e.g., Notifications).
 */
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
            text = stringResource(R.string.notifications_title),
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        SettingsItemWithSubtext(
            icon = R.drawable.ic_rounded_notification,
            mainText = stringResource(R.string.push_notifications),
            subText = stringResource(R.string.receive_reminders_and_warnings),
            onClick = onNotificationsClick
        )
    }
}

/**
 * A settings item with a title and a descriptive subtext.
 *
 * @param icon Drawable resource ID for the icon.
 * @param mainText Title of the setting.
 * @param subText Description or secondary information.
 * @param onClick Callback when the item is tapped.
 */
@Composable
fun SettingsItemWithSubtext(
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
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = mainText,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )

                    Text(
                        text = subText,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Icon(
                painter = painterResource(id = R.drawable.ic_right_arrow),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * UI section for Support and Security options.
 */
@Composable
fun SupportOptionsUI(
    onAboutClick: () -> Unit,
    onSecurityClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(horizontal = 14.dp)
            .padding(top = 10.dp)
    ) {
        Text(
            text = stringResource(R.string.support_and_security),
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        SettingsItem(
            icon = R.drawable.security,
            mainText = stringResource(R.string.security_title),
            onClick = onSecurityClick
        )
        SettingsItem(
            icon = R.drawable.ic_contact,
            mainText = stringResource(R.string.contact_feedback),
            onClick = {}
        )
        SettingsItem(
            icon = R.drawable.ic_feedback,
            mainText = stringResource(R.string.rate_us),
            onClick = {}
        )
        SettingsItem(
            icon = R.drawable.ic_about,
            mainText = stringResource(R.string.about),
            onClick = onAboutClick
        )
    }
}

/**
 * Custom TopAppBar for the Settings Screen.
 *
 * @param isPremium Boolean indicating if the user has premium status.
 * @param premiumViewModel ViewModel handling premium-related states.
 * @param modifier Layout modifier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTopBar(
    isPremium: Boolean,
    premiumViewModel: PremiumViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    TopAppBar(
        title = {
            Text(
                stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        },
        modifier = modifier
    )
}

/**
 * Preview for [SettingsScreenContent].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    ShopListlyTheme {
        SettingsScreenContent(
            navController = rememberNavController(),
            currentTheme = "Automatic",
            currentLanguage = "English (US)",
            currentCurrency = "USD",
            currentUnit = "Unit"
        )
    }
}
