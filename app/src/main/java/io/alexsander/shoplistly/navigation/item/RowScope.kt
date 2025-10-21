/*
 * Copyright (c) 2025. Created by Alexsander at 10/21. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.navigation.item

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource

@Composable
fun RowScope.NavigationBarItem(
    item: BottomNavItem,
    selected: Boolean,
    label: @Composable (() -> Unit),
    onClick: () -> Unit,
) {
    NavigationBarItem(
        selected = selected,
        label = label,
        onClick = onClick,
        icon = {
            Icon(
                painter = painterResource(if (selected) item.selectIconRes else item.unselectIconRes),
                contentDescription = null,
            )
        },
    )
}