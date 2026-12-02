package com.danzyyy.moneytracker.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.danzyyy.moneytracker.ui.theme.MoneyMotion
import com.danzyyy.moneytracker.ui.theme.MoneyRadius
import com.danzyyy.moneytracker.ui.theme.MoneySpacing
import com.danzyyy.moneytracker.ui.theme.MoneyTheme
import com.danzyyy.moneytracker.ui.theme.tactileClickable

@Composable
internal fun SheetHeader(
    title: String,
    subtitle: String? = null,
    onClose: () -> Unit
) {
    val c = MoneyTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = MoneySpacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = MoneySpacing.sm)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = c.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
        }
        Box(
            modifier = Modifier
                .size(MoneySpacing.touchTarget)
                .clip(CircleShape)
                .background(c.surfaceContainer)
                .semantics { contentDescription = "Tutup" }
                .tactileClickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            CloseVector(color = c.onSurface, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun SheetFieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MoneyTheme.colors.onSurfaceVariant
    )
}

@Composable
internal fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val c = MoneyTheme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) c.primaryContainer else c.surfaceLow,
        animationSpec = MoneyMotion.fastTween(),
        label = "selectChipBg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) c.primary else c.outlineVariant,
        animationSpec = MoneyMotion.fastTween(),
        label = "selectChipBorder"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) c.onPrimaryContainer else c.onSurface,
        animationSpec = MoneyMotion.fastTween(),
        label = "selectChipFg"
    )
    Row(
        modifier = Modifier
            .heightIn(min = MoneySpacing.touchTarget)
            .clip(MoneyRadius.smShape)
            .background(bg)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = border,
                shape = RoundedCornerShape(10.dp)
            )
            .tactileClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
internal fun CleanTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    errorText: String? = null,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val c = MoneyTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        isError = errorText != null,
        supportingText = errorText?.let { msg ->
            {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.negative
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        shape = MoneyRadius.mdShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = c.primary,
            unfocusedBorderColor = c.outlineVariant,
            errorBorderColor = c.negative,
            focusedContainerColor = c.surfaceLowest,
            unfocusedContainerColor = c.surfaceLowest,
            errorContainerColor = c.surfaceLowest
        ),
        modifier = modifier
    )
}

@Composable
internal fun AmountTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    currencySymbol: String,
    allowNegative: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    errorText: String? = null,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val c = MoneyTheme.colors
    val transformation = remember { ThousandSeparatorTransformation() }
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            onValueChange(sanitizeNumericInput(raw, allowNegative = allowNegative))
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        prefix = {
            Text(
                text = "$currencySymbol ",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = c.onSurfaceVariant
            )
        },
        singleLine = true,
        isError = errorText != null,
        supportingText = errorText?.let { msg ->
            {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.negative
                )
            }
        },
        visualTransformation = transformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
        keyboardActions = keyboardActions,
        textStyle = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
        shape = MoneyRadius.mdShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = c.primary,
            unfocusedBorderColor = c.outlineVariant,
            errorBorderColor = c.negative,
            focusedContainerColor = c.surfaceLowest,
            unfocusedContainerColor = c.surfaceLowest,
            errorContainerColor = c.surfaceLowest
        ),
        modifier = modifier
    )
}

/**
 * Dialog konfirmasi universal untuk seluruh tindakan hapus agar tidak terhapus tanpa sengaja.
 */
@Composable
fun DeleteConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Ya, Hapus",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = MoneyTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.surfaceLowest,
        titleContentColor = c.onSurface,
        textContentColor = c.onSurfaceVariant,
        shape = MoneyRadius.lgShape,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = c.onSurface
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = MoneyRadius.mdShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = c.negative,
                    contentColor = c.onNegative
                )
            ) {
                Text(
                    text = confirmLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.onSurfaceVariant
                )
            }
        }
    )
}
