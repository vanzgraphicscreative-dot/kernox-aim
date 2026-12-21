package com.aimbuddy.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aimbuddy.ProductKey
import com.aimbuddy.R
import com.aimbuddy.ui.components.PillButton
import com.aimbuddy.ui.theme.AppTheme
import com.aimbuddy.ui.theme.Space

/**
 * The product key gate shown on first launch. A key generated on the KERNØX key website unlocks the
 * app; once activated it is remembered on the phone and this screen is skipped.
 */
@Composable
fun ActivationScreen(onActivated: () -> Unit) {
    val palette = AppTheme.palette
    val context = LocalContext.current
    var text by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }

    fun tryActivate() {
        if (ProductKey.activate(context, text)) {
            error = false
            onActivated()
        } else {
            error = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Space.xl, vertical = Space.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.l),
        ) {
            BrandMark(modifier = Modifier.size(96.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = palette.text,
            )
            Text(
                text = stringResource(R.string.product_key_title),
                style = MaterialTheme.typography.titleMedium,
                color = palette.accent,
            )
            Text(
                text = stringResource(R.string.product_key_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textDim,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(Space.xs))
            val borderColor = if (error) palette.danger else palette.separator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface, MaterialTheme.shapes.medium)
                    .border(Space.hairline, borderColor, MaterialTheme.shapes.medium)
                    .padding(horizontal = Space.l, vertical = Space.m),
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = stringResource(R.string.product_key_hint),
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textDim.copy(alpha = 0.6f),
                    )
                }
                BasicTextField(
                    value = text,
                    onValueChange = {
                        text = it.uppercase()
                        error = false
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(color = palette.text),
                    cursorBrush = Brush.verticalGradient(listOf(palette.accent, palette.accent)),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        autoCorrectEnabled = false,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { tryActivate() }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (error) {
                Text(
                    text = stringResource(R.string.product_key_invalid),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.danger,
                    textAlign = TextAlign.Center,
                )
            }
            PillButton(
                text = stringResource(R.string.product_key_activate),
                onClick = { tryActivate() },
                modifier = Modifier.fillMaxWidth(),
                enabled = text.isNotBlank(),
            )
            Text(
                text = stringResource(R.string.product_key_footer),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textDim,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** The KERNØX mark: a purple gradient disc with the white round-capped K, same as the launcher icon. */
@Composable
private fun BrandMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF9F5CF5), Color(0xFF6D28D9), Color(0xFF2E1065)),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
        val path = Path().apply {
            moveTo(center.x - 0.14f * radius, center.y - 0.25f * radius)
            lineTo(center.x - 0.14f * radius, center.y + 0.25f * radius)
            moveTo(center.x - 0.14f * radius, center.y + 0.02f * radius)
            lineTo(center.x + 0.15f * radius, center.y - 0.25f * radius)
            moveTo(center.x - 0.10f * radius, center.y - 0.01f * radius)
            lineTo(center.x + 0.17f * radius, center.y + 0.25f * radius)
        }
        drawPath(
            path = path,
            color = Color.White,
            style = Stroke(width = 0.115f * radius, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
