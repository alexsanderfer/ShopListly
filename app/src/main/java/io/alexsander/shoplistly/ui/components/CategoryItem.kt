/*
 * Copyright (c) 2025. Created by Alexsander at 10/22. All rights reserved.
 * GitHub: https://github.com/alexsanderfer/
 * Portfolio: https://alexsanderfer.netlify.app/
 */

package io.alexsander.shoplistly.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import io.alexsander.shoplistly.data.model.Category

@Composable
fun CategoryItem(
    modifier: Modifier = Modifier,
    category: Category,
    isSelected: Boolean? = false,
    onSelect: (() -> Unit)? = null,
    onMenuClick: () -> Unit
) {
    val categoryColor = Color(category.color.toColorInt())

    // Calcula a luminosidade da cor (0 = preto, 1 = branco)
    val isDarkColor = categoryColor.luminance() < 0.5f

    val backgroundColor = if (isSelected == true) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        categoryColor // Usa a cor da categoria como fundo
    }

    // Define a cor do texto baseada na luminosidade do fundo
    val textColor = if (isDarkColor) {
        Color.White
    } else {
        Color.Black
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .border(
                width = 2.dp,
                color = Color.Black.copy(alpha = 0.4f).compositeOver(categoryColor),
                shape = MaterialTheme.shapes.medium
            )
            .clickable(enabled = onSelect != null, onClick = { onSelect?.invoke() })
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
            ) {
                Text(
                    text = category.icon,
                    fontSize = 16.sp,
                    color = textColor
                )
            }

            Text(
                text = category.name,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                modifier = Modifier.weight(1f)
            )

            if (isSelected == true) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = textColor
                )
            }

            IconButton(
                onClick = { onMenuClick() }
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "More",
                    tint = textColor
                )
            }
        }
    }
}