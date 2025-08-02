package io.alexsander.shoplistly.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.alexsander.shoplistly.data.model.MeasurementUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitSelector(
    selectedUnit: MeasurementUnit,
    onUnitSelected: (MeasurementUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    // Mapeia as unidades para exibição
    val unitDisplayNames = mapOf(
        MeasurementUnit.UNIT to "Unit",
        MeasurementUnit.KILOGRAM to "Kilogram",
        MeasurementUnit.GRAM to "Gram",
        MeasurementUnit.LITER to "Liter",
        MeasurementUnit.MILLILITER to "Milliliter",
        MeasurementUnit.OUNCE to "Ounce",
        MeasurementUnit.POUND to "Pound"
    )

    Box(modifier = modifier) {
        OutlinedTextField(
            value = unitDisplayNames[selectedUnit] ?: "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Unit") },
            readOnly = true,
            trailingIcon = {
                Icon(
                    imageVector = if (expanded)
                        Icons.Filled.ArrowDropUp
                    else
                        Icons.Filled.ArrowDropDown,
                    contentDescription = if (expanded) "Hide units" else "Show units"
                )
            },
            shape = MaterialTheme.shapes.large,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedLabelColor = MaterialTheme.colorScheme.primary
            ),
            interactionSource = remember { MutableInteractionSource() }
                .also { interactionSource ->
                    LaunchedEffect(interactionSource) {
                        interactionSource.interactions.collect {
                            if (it is PressInteraction.Release) {
                                expanded = true
                            }
                        }
                    }
                }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.4f)
        ) {
            MeasurementUnit.values().forEach { unit ->
                DropdownMenuItem(
                    text = {
                        Text(
                            unitDisplayNames[unit] ?: "",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    },
                    onClick = {
                        onUnitSelected(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}