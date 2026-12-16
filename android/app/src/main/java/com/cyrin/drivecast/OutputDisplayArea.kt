package com.cyrin.drivecast

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal data class OutputDisplayArea(val left: Int = 0, val right: Int = 0, val top: Int = 0, val bottom: Int = 0) {
    fun encode() = "$left,$right,$top,$bottom"

    fun bounded(width: Int, height: Int): OutputDisplayArea {
        val left = left.coerceIn(0, width - MIN_SIZE)
        val top = top.coerceIn(0, height - MIN_SIZE)
        return OutputDisplayArea(left, right.coerceIn(0, width - MIN_SIZE - left),
            top, bottom.coerceIn(0, height - MIN_SIZE - top))
    }

    companion object {
        const val MIN_SIZE = 64
        fun decode(value: String?): OutputDisplayArea {
            val margins = value?.split(",")?.mapNotNull(String::toIntOrNull)
            return if (margins?.size == 4) OutputDisplayArea(margins[0], margins[1], margins[2], margins[3])
            else OutputDisplayArea()
        }
    }
}

@Composable
internal fun OutputDisplayAreaDialog(
    model: InstrumentModel,
    initial: OutputDisplayArea,
    defaults: OutputDisplayArea,
    dismiss: () -> Unit,
    apply: (OutputDisplayArea) -> Unit,
) {
    val profile = requireNotNull(model.profile)
    val width = profile.width()
    val height = profile.height()
    var area by remember(model, initial) { mutableStateOf(initial.bounded(width, height)) }
    val accent = MaterialTheme.colorScheme.primary
    AlertDialog(
        onDismissRequest = dismiss,
        title = { Text("显示区域 · ${model.title}") },
        text = {
            Column(Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Canvas(Modifier.fillMaxWidth().height(140.dp)) {
                    val scale = minOf(size.width / width, size.height / height)
                    val left = (size.width - width * scale) / 2
                    val top = (size.height - height * scale) / 2
                    drawRect(Color.Black, Offset(left, top), Size(width * scale, height * scale))
                    drawRect(accent, Offset(left + area.left * scale, top + area.top * scale),
                        Size((width - area.left - area.right) * scale, (height - area.top - area.bottom) * scale))
                }
                Text("调整仪表四边留白，按当前仪表档位单独保存。每次调整 8 px。",
                    style = MaterialTheme.typography.bodySmall)
                MarginControl("左", area.left, width - area.right - OutputDisplayArea.MIN_SIZE) { area = area.copy(left = it) }
                MarginControl("右", area.right, width - area.left - OutputDisplayArea.MIN_SIZE) { area = area.copy(right = it) }
                MarginControl("上", area.top, height - area.bottom - OutputDisplayArea.MIN_SIZE) { area = area.copy(top = it) }
                MarginControl("下", area.bottom, height - area.top - OutputDisplayArea.MIN_SIZE) { area = area.copy(bottom = it) }
                TextButton(onClick = { area = defaults.bounded(width, height) }) { Text("恢复默认") }
            }
        },
        confirmButton = { TextButton(onClick = { apply(area) }) { Text("应用") } },
        dismissButton = { TextButton(onClick = dismiss) { Text("取消") } },
    )
}

@Composable
private fun MarginControl(label: String, value: Int, maximum: Int, set: (Int) -> Unit) {
    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text("$label  $value px", Modifier.weight(1f))
        TextButton(enabled = value > 0, onClick = { set((value - 8).coerceAtLeast(0)) }) { Text("缩小") }
        TextButton(enabled = value < maximum, onClick = { set((value + 8).coerceAtMost(maximum)) }) { Text("增大") }
    }
}
