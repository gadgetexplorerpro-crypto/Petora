package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HealthRecord
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import java.util.Calendar

// =========================================================================
// MATERIAL 3 DATE PICKER & TIME PICKER FIELDS
// =========================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetoraDatePickerField(
    label: String,
    selectedMillis: Long,
    onDateSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = selectedMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { onDateSelected(it) }
                    showPicker = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    OutlinedTextField(
        value = PetoraFormatters.formatDate(selectedMillis),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = { showPicker = true }) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = "Pick date")
            }
        },
        shape = RoundedCornerShape(PetoraCorners.input),
        modifier = modifier
            .fillMaxWidth()
            .clickable { showPicker = true }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetoraTimePickerField(
    label: String,
    hour: Int,
    minute: Int,
    onTimeSelected: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        val timeState = rememberTimePickerState(
            initialHour = hour.coerceIn(0, 23),
            initialMinute = minute.coerceIn(0, 59),
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(label) },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    onTimeSelected(timeState.hour, timeState.minute)
                    showPicker = false
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        )
    }

    OutlinedTextField(
        value = PetoraFormatters.formatTime(hour, minute),
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton(onClick = { showPicker = true }) {
                Icon(Icons.Outlined.Schedule, contentDescription = "Pick time")
            }
        },
        shape = RoundedCornerShape(PetoraCorners.input),
        modifier = modifier
            .fillMaxWidth()
            .clickable { showPicker = true }
    )
}

// =========================================================================
// PET WEIGHT TREND CHART (Real HealthRecord weights plotted cleanly)
// =========================================================================

@Composable
fun PetWeightTrendChart(
    petName: String,
    currentWeightKg: Double,
    healthRecords: List<HealthRecord>,
    modifier: Modifier = Modifier
) {
    val weightPoints = remember(healthRecords, currentWeightKg) {
        val recorded = healthRecords
            .filter { it.weightKg != null && it.weightKg > 0.0 }
            .sortedBy { it.dateMillis }
            .map { it.dateMillis to (it.weightKg ?: 0.0) }
        if (recorded.isNotEmpty()) recorded
        else if (currentWeightKg > 0.0) listOf(System.currentTimeMillis() to currentWeightKg)
        else emptyList()
    }

    PetoraCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$petName Weight Trend",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (weightPoints.size > 1) "${weightPoints.size} weight logs plotted" else "Latest recorded weight",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusPill(
                text = "${String.format("%.1f", weightPoints.lastOrNull()?.second ?: currentWeightKg)} kg",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        if (weightPoints.isEmpty()) {
            Text(
                text = "Log a health record with weight to visualize trends.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val primaryColor = MaterialTheme.colorScheme.primary
            val fillBrush = Brush.verticalGradient(
                listOf(primaryColor.copy(alpha = 0.28f), primaryColor.copy(alpha = 0.02f))
            )
            val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .padding(vertical = PetoraSpacing.sm)
            ) {
                val minW = weightPoints.minOf { it.second }
                val maxW = weightPoints.maxOf { it.second }
                val range = (maxW - minW).coerceAtLeast(1.0)
                val padY = 12f
                val usableH = (size.height - padY * 2).coerceAtLeast(10f)

                // Horizontal reference lines
                for (i in 0..2) {
                    val y = padY + (usableH * i / 2f)
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                }

                val coords = if (weightPoints.size == 1) {
                    val y = size.height / 2f
                    listOf(Offset(24f, y), Offset(size.width - 24f, y))
                } else {
                    weightPoints.mapIndexed { idx, (_, w) ->
                        val x = (idx.toFloat() / (weightPoints.size - 1).toFloat()) * (size.width - 24f) + 12f
                        val normY = ((w - minW) / range).toFloat()
                        val y = padY + usableH * (1f - normY)
                        Offset(x, y)
                    }
                }

                val linePath = Path().apply {
                    coords.forEachIndexed { idx, pt ->
                        if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                    }
                }
                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, size.height)
                    lineTo(coords.first().x, size.height)
                    close()
                }
                drawPath(path = areaPath, brush = fillBrush)
                drawPath(path = linePath, color = primaryColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
                coords.forEach { pt ->
                    drawCircle(color = primaryColor, radius = 8f, center = pt)
                    drawCircle(color = androidx.compose.ui.graphics.Color.White, radius = 4f, center = pt)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = PetoraFormatters.formatDate(weightPoints.first().first),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = PetoraFormatters.formatDate(weightPoints.last().first),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
