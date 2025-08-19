package io.alexsander.shoplistly.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import io.alexsander.shoplistly.R
import io.alexsander.shoplistly.navigation.Destination
import kotlinx.coroutines.launch

@ExperimentalMaterial3Api
@Composable
fun SettingsScreen(
    modifier: Modifier,
    navController: NavController,
    onActionButtonClick: () -> Unit = {}
) {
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
        }
    ) { paddingValues ->
        SettingsScreenContent(
            modifier = Modifier.padding(paddingValues),
            navController = navController
        )
    }
}


@ExperimentalMaterial3Api
@Composable
fun SettingsScreenContent(
    modifier: Modifier = Modifier,
    navController: NavController
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item {
            AppearanceOptionsUI(
                onThemeClick = {
                    navController.navigate(Destination.ThemeSelectionScreen)
                },
                onLanguageClick = {
                    navController.navigate(Destination.LanguageSelectionScreen)
                }
            )
        }

        item {
            ShoppingOptionsUI(
                onCurrencyClick = {
                    navController.navigate(Destination.CurrencySelectionScreen)
                },
                onDefaultCategoryClick = {
                    // Navegar para seleção de categoria padrão
                },
                onPriceSettingsClick = {
                    // Navegar para configurações de preço
                },
                onSortingClick = {
                    // Navegar para configurações de ordenação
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
        }

        item {
            Spacer(modifier = Modifier.height(90.dp))
        }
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
        AccountOptionsItem(
            icon = R.drawable.ic_sun,
            mainText = stringResource(R.string.theme),
            subText = stringResource(R.string.light_dark_or_automatic),
            onClick = {
                onThemeClick()
            }
        )
        AccountOptionsItem(
            icon = R.drawable.ic_language,
            mainText = stringResource(R.string.language),
            subText = stringResource(R.string.languages_subtext),
            onClick = {
                onLanguageClick()
            }
        )
    }
}

@Composable
fun ShoppingOptionsUI(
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
            text = "Compras",
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        AccountOptionsItem(
            icon = R.drawable.ic_premium,
            mainText = "Moeda",
            subText = "Real (R$), Dólar ($), Euro (€), Libra (£)",
            onClick = {
                onCurrencyClick()
            }
        )
        AccountOptionsItem(
            icon = R.drawable.ic_more,
            mainText = "Categoria padrão",
            subText = "Categoria para novos itens",
            onClick = {
                onDefaultCategoryClick()
            }
        )
        AccountOptionsItem(
            icon = R.drawable.baseline_person_24, // Usar ícone de preço quando disponível
            mainText = "Configurações de preço",
            subText = "Mostrar preços e cálculo automático",
            onClick = {
                onPriceSettingsClick()
            }
        )
        AccountOptionsItem(
            icon = R.drawable.ic_more,
            mainText = "Ordenação",
            subText = "Como organizar os itens da lista",
            onClick = {
                onSortingClick()
            }
        )
    }
}

@Composable
fun AccountOptionsItem(
    icon: Int, mainText: String, subText: String, onClick: () -> Unit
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
            onClick = {
                onNotificationsClick()
            }
        )
    }
}

@Composable
fun GeneralSettingItem(
    icon: Int, mainText: String, subText: String, onClick: () -> Unit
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

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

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
            onClick = {
                onSecurityClick()
            }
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
            onClick = {
                onAboutClick()
            }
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