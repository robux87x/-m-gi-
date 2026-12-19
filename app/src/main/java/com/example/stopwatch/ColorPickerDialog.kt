package com.example.stopwatch

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun ColorPickerDialog(
    title: String,
    initialColorArgb: Int,
    previewBackgroundArgb: Int,
    previewTextArgb: Int,
    isEditingBackground: Boolean,
    cancelLabel: String,
    applyLabel: String,
    hexLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    val initialHsv = remember(initialColorArgb) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColorArgb, it) }
    }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }
    var hexInput by remember { mutableStateOf(formatHexRgb(initialColorArgb)) }

    val currentColorInt = remember(hue, saturation, value) {
        android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
    }
    val currentColor = Color(currentColorInt)
    val previewBg = if (isEditingBackground) currentColor else Color(previewBackgroundArgb)
    val previewFg = if (isEditingBackground) Color(previewTextArgb) else currentColor

    val colors = MaterialTheme.colorScheme
    val r = (currentColorInt shr 16) and 0xFF
    val g = (currentColorInt shr 8) and 0xFF
    val b = currentColorInt and 0xFF

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(20.dp),
            color = colors.background,
            tonalElevation = 0.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = title,
                    color = colors.onBackground,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )

                // Live stopwatch contrast preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(previewBg)
                        .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "0.000",
                        color = previewFg,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 32.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        textAlign = TextAlign.Center,
                    )
                }

                // 2D Saturation / Value spectrum (full 16M color space with hue slider)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp)),
                ) {
                    val pureHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .testTag("color_picker_sv_canvas")
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    saturation = (offset.x / size.width).coerceIn(0f, 1f)
                                    value = (1f - offset.y / size.height).coerceIn(0f, 1f)
                                    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
                                    hexInput = formatHexRgb(argb)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    saturation = (change.position.x / size.width).coerceIn(0f, 1f)
                                    value = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                                    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
                                    hexInput = formatHexRgb(argb)
                                }
                            },
                    ) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.White, pureHueColor),
                            ),
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black),
                            ),
                        )
                        val cx = saturation * size.width
                        val cy = (1f - value) * size.height
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.6f),
                            radius = 11.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.dp.toPx()),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 9.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }

                // Hue spectrum slider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, colors.outlineVariant, RoundedCornerShape(10.dp)),
                ) {
                    val hueStops = remember {
                        listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Cyan,
                            Color.Blue,
                            Color.Magenta,
                            Color.Red,
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                            .testTag("color_picker_hue_canvas")
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    hue = ((offset.x / size.width).coerceIn(0f, 1f)) * 360f
                                    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
                                    hexInput = formatHexRgb(argb)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    hue = ((change.position.x / size.width).coerceIn(0f, 1f)) * 360f
                                    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
                                    hexInput = formatHexRgb(argb)
                                }
                            },
                    ) {
                        drawRect(brush = Brush.horizontalGradient(colors = hueStops))
                        val cx = (hue / 360f).coerceIn(0f, 1f) * size.width
                        val cy = size.height / 2f
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.65f),
                            radius = 12.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.dp.toPx()),
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 10.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }

                // Hex input & RGB readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { raw ->
                            val filtered = raw.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }.take(6)
                            hexInput = filtered
                            if (filtered.length == 6) {
                                val parsed = parseHexRgb(filtered)
                                if (parsed != null) {
                                    val hsv = FloatArray(3)
                                    android.graphics.Color.colorToHSV(parsed, hsv)
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    value = hsv[2]
                                }
                            }
                        },
                        label = { Text(hexLabel) },
                        prefix = { Text("#") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("color_picker_hex_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.onBackground,
                            unfocusedBorderColor = colors.outline,
                            focusedTextColor = colors.onBackground,
                            unfocusedTextColor = colors.onBackground,
                            focusedLabelColor = colors.onBackground,
                            unfocusedLabelColor = colors.onSurfaceVariant,
                            cursorColor = colors.onBackground,
                        ),
                    )

                    Text(
                        text = "RGB\n$r, $g, $b",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        ),
                        textAlign = TextAlign.End,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("color_picker_cancel"),
                    ) {
                        Text(cancelLabel, color = colors.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Button(
                        onClick = { onConfirm(currentColor.toArgb()) },
                        modifier = Modifier.testTag("color_picker_apply"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.onBackground,
                            contentColor = colors.background,
                        ),
                    ) {
                        Text(applyLabel)
                    }
                }
            }
        }
    }
}

fun formatHexRgb(argb: Int): String = String.format("%06X", argb and 0xFFFFFF)

fun parseHexRgb(hex: String): Int? {
    val clean = hex.removePrefix("#").trim()
    if (clean.length != 6) return null
    return try {
        (0xFF000000L or clean.toLong(16)).toInt()
    } catch (_: NumberFormatException) {
        null
    }
}
