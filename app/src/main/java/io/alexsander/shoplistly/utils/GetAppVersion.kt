package io.alexsander.shoplistly.utils

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.alexsander.shoplistly.R

@Composable
fun AppVersion() {
    val context = LocalContext.current
    val versionName: String = getAppVersion(context)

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