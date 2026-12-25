package com.gdevs.settleup.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.gdevs.settleup.ui.theme.NeoCream
import com.gdevs.settleup.ui.theme.NeoDisabled
import com.gdevs.settleup.ui.theme.NeoField
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.ui.theme.NeoYellow
import com.gdevs.settleup.ui.theme.neoSurface

/**
 * Cream card with an ink border and a hard shadow.
 * Pass [onClick] to make the whole card clickable.
 */
@Composable
fun NeoCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    background: Color = NeoCream,
    shadowOffset: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .neoSurface(shape = shape, background = background, shadowOffset = shadowOffset)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        content = content
    )
}

/** Yellow filled button with ink border and hard shadow (the main action). */
@Composable
fun NeoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(14.dp),
    background: Color = NeoYellow,
    contentColor: Color = NeoInk,
    content: @Composable RowScope.() -> Unit
) {
    val fill = if (enabled) background else NeoDisabled
    val ink = if (enabled) contentColor else NeoMuted
    Row(
        modifier = modifier
            .neoSurface(
                shape = shape,
                background = fill,
                borderColor = if (enabled) NeoInk else NeoMuted,
                shadowOffset = if (enabled) 4.dp else 0.dp
            )
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(LocalContentColor provides ink) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                content()
            }
        }
    }
}

/** Cream button with ink border and hard shadow (the second action). */
@Composable
fun NeoOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(14.dp),
    content: @Composable RowScope.() -> Unit
) {
    NeoButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        background = NeoCream,
        content = content
    )
}

/** Small pill shaped button without fill, used for text actions. */
@Composable
fun NeoTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    background: Color = NeoCream,
    content: @Composable RowScope.() -> Unit
) {
    NeoButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        background = background,
        content = content
    )
}

/** Round icon button with ink border and hard shadow. */
@Composable
fun NeoIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    background: Color = NeoYellow,
    size: Dp = 44.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .neoSurface(
                shape = CircleShape,
                background = if (enabled) background else NeoDisabled,
                shadowOffset = if (enabled) 3.dp else 0.dp
            )
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides NeoInk) {
            content()
        }
    }
}

/** Pill chip with ink border; yellow when selected, cream when not. */
@Composable
fun NeoChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .neoSurface(
                shape = shape,
                background = if (selected) NeoYellow else NeoCream,
                shadowOffset = 3.dp
            )
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = NeoInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Text field with cream fill, ink border and rounded corners. */
@Composable
fun NeoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    prefix: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        label = label,
        prefix = prefix,
        singleLine = singleLine,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = NeoInk,
            unfocusedTextColor = NeoInk,
            disabledTextColor = NeoMuted,
            focusedContainerColor = NeoField,
            unfocusedContainerColor = NeoField,
            disabledContainerColor = NeoField,
            cursorColor = NeoInk,
            focusedBorderColor = NeoInk,
            unfocusedBorderColor = NeoInk,
            disabledBorderColor = NeoMuted,
            focusedLabelColor = NeoInk,
            unfocusedLabelColor = NeoMuted,
            disabledLabelColor = NeoMuted,
            focusedPrefixColor = NeoInk,
            unfocusedPrefixColor = NeoInk,
            disabledPrefixColor = NeoMuted
        )
    )
}

/** Black rule used to separate rows inside cards. */
@Composable
fun NeoDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.5.dp)
            .background(NeoInk)
    )
}

/** Dialog with a cream panel, ink border and hard shadow. */
@Composable
fun NeoAlertDialog(
    onDismissRequest: () -> Unit,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismissRequest) {
        // The panel scrolls when the keyboard is open or the screen is short.
        // The action buttons sit one above the other so long labels never wrap.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoSurface(shape = RoundedCornerShape(22.dp), background = NeoCream, shadowOffset = 6.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            CompositionLocalProvider(LocalContentColor provides NeoInk) {
                title?.let {
                    ProvideTextStyle(MaterialTheme.typography.titleLarge) { it() }
                    Spacer(Modifier.height(8.dp))
                }
                text?.let {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium) { it() }
                }
                Spacer(Modifier.height(18.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    confirmButton()
                    dismissButton?.invoke()
                }
            }
        }
    }
}
