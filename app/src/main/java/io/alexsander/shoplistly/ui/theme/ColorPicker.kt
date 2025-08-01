package io.alexsander.shoplistly.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import androidx.core.graphics.toColorInt


@Composable
fun ColorPicker(
    modifier: Modifier = Modifier,
    selectedColorHex: String,
    onColorSelected: (String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(selectedColorHex.toColorInt()))
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable { showDialog = true }
    )

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Select a color") },
            text = {
                Column {
                    // Cores pré-definidas
                    LazyRow {
                        items(listOf(
                            "#FF0000", "#00FF00", "#0000FF", "#FFFF00",
                            "#FFA500", "#800080", "#FFFFFF", "#000000", "#FFC0CB"
                        )) { colorHex ->
                            Box(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorHex.toColorInt()))
                                    .clickable {
                                        onColorSelected(colorHex)
                                        showDialog = false
                                    }
                            )
                        }
                    }

                    // Se quiser manter o seletor HSV também:
                    val controller = rememberColorPickerController()
                    HsvColorPicker(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(8.dp),
                        controller = controller,
                        onColorChanged = { colorEnvelope ->
                            onColorSelected("#${colorEnvelope.hexCode}")
                        },
                        initialColor = Color(selectedColorHex.toColorInt())
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
@Composable
fun ColorPickerDialog(
    initialColorHex: String,
    onDismiss: () -> Unit,
    onColorSelected: (String) -> Unit
) {
    val colors = listOf(
        "#FF0000", "#00FF00", "#0000FF", "#FFFF00",
        "#FFA500", "#800080", "#FFFFFF", "#000000", "#FFC0CB"
    )

    val controller = rememberColorPickerController()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select a color") },
        text = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HsvColorPicker(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(450.dp)
                        .padding(10.dp),
                    controller = controller,
                    onColorChanged = { colorEnvelope: ColorEnvelope ->
                        // do something
                    },
                    initialColor = Color(initialColorHex.toColorInt()),

                    )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Confirm")
            }
        }
    )
}
