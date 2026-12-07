package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing

val LocalSnackbarHostState = staticCompositionLocalOf<SnackbarHostState?> { null }

// =========================================================================
// REUSABLE BUTTONS (Primary, Secondary, Outline, Text, Icon, Loading, Disabled)
// 12dp corners, 48dp min touch target, subtle spring press micro-animation
// =========================================================================

@Composable
fun PetoraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.primary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isLoading) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btn_scale"
    )

    Button(
        onClick = { if (!isLoading) onClick() },
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(PetoraCorners.button),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor),
        contentPadding = PaddingValues(horizontal = PetoraSpacing.md, vertical = 12.dp),
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(Modifier.width(PetoraSpacing.sm))
        } else if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(PetoraSpacing.sm))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun PetoraSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isLoading) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sec_btn_scale"
    )

    FilledTonalButton(
        onClick = { if (!isLoading) onClick() },
        enabled = enabled && !isLoading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(PetoraCorners.button),
        contentPadding = PaddingValues(horizontal = PetoraSpacing.md, vertical = 12.dp),
        modifier = modifier
            .scale(scale)
            .defaultMinSize(minHeight = 48.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(PetoraSpacing.sm))
        } else if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(PetoraSpacing.sm))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun PetoraOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isDestructive: Boolean = false
) {
    val color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(PetoraCorners.button),
        border = BorderStroke(1.dp, if (enabled) color.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        contentPadding = PaddingValues(horizontal = PetoraSpacing.md, vertical = 12.dp),
        modifier = modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(PetoraSpacing.sm))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// =========================================================================
// REUSABLE INPUTS (Normal, Focus, Friendly Error, Success) & DROPDOWNS
// =========================================================================

@Composable
fun PetoraTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    errorText: String? = null,
    isSuccess: Boolean = false,
    helperText: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    enabled: Boolean = true
) {
    val ext = LocalPetoraColors.current
    val isError = !errorText.isNullOrBlank()
    val borderColor = when {
        isError -> ext.danger
        isSuccess -> ext.success
        else -> MaterialTheme.colorScheme.outline
    }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            maxLines = maxLines,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            label = { Text(label) },
            placeholder = if (placeholder != null) {
                { Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)) }
            } else null,
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = when {
                            isError -> ext.danger
                            isSuccess -> ext.success
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            } else null,
            trailingIcon = when {
                trailingContent != null -> trailingContent
                isError -> {
                    { Icon(Icons.Outlined.ErrorOutline, contentDescription = "Validation error", tint = ext.danger) }
                }
                isSuccess -> {
                    { Icon(Icons.Outlined.CheckCircle, contentDescription = "Valid input", tint = ext.success) }
                }
                else -> null
            },
            shape = RoundedCornerShape(PetoraCorners.input),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) ext.danger else MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = borderColor,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (isError) {
            Text(
                text = errorText!!,
                style = MaterialTheme.typography.bodySmall,
                color = ext.danger,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        } else if (!helperText.isNullOrBlank()) {
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = if (isSuccess) ext.success else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetoraDropdownField(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = if (leadingIcon != null) {
                { Icon(leadingIcon, contentDescription = null) }
            } else null,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = RoundedCornerShape(PetoraCorners.input),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            fontWeight = if (option == selectedOption) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

// =========================================================================
// CARDS, SEARCH BAR, RATING STARS, RADIO GROUP, SKELETON & STATES
// =========================================================================

@Composable
fun PetoraCard(
    modifier: Modifier = Modifier,
    elevation: Dp = PetoraElevation.small,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalPetoraColors.current.cardBorder.copy(alpha = 0.7f),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(PetoraCorners.card)
    if (onClick != null) {
        Card(
            onClick = onClick,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            border = BorderStroke(1.dp, borderColor),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(PetoraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm),
                content = content
            )
        }
    } else {
        Card(
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            border = BorderStroke(1.dp, borderColor),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(PetoraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm),
                content = content
            )
        }
    }
}

@Composable
fun PetoraSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    inputTestTag: String? = null,
    onFilterClick: (() -> Unit)? = null,
    hasActiveFilter: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
            trailingIcon = if (query.isNotBlank()) {
                {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(PetoraCorners.input),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .weight(1f)
                .let { if (inputTestTag != null) it.testTag(inputTestTag) else it }
        )
        if (onFilterClick != null) {
            FilledTonalIconButton(
                onClick = onFilterClick,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (hasActiveFilter) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
                modifier = Modifier.size(52.dp)
            ) {
                BadgedBox(
                    badge = {
                        if (hasActiveFilter) {
                            Badge(containerColor = MaterialTheme.colorScheme.secondary)
                        }
                    }
                ) {
                    Icon(Icons.Outlined.Tune, contentDescription = "Filter results")
                }
            }
        }
    }
}

@Composable
fun PetoraRadioGroup(
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { opt ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(PetoraCorners.input))
                    .clickable(role = Role.RadioButton) { onSelect(opt) }
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(horizontal = 4.dp)
            ) {
                RadioButton(selected = opt == selectedOption, onClick = null)
                Spacer(Modifier.width(8.dp))
                Text(opt, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun PetoraRatingStars(
    rating: Int,
    onRatingChange: ((Int) -> Unit)? = null,
    maxStars: Int = 5,
    modifier: Modifier = Modifier
) {
    val honey = LocalPetoraColors.current.accentHoney
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (i in 1..maxStars) {
            val filled = i <= rating
            if (onRatingChange != null) {
                IconButton(
                    onClick = { onRatingChange(i) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (filled) Icons.Outlined.Star else Icons.Outlined.StarOutline,
                        contentDescription = "$i stars",
                        tint = if (filled) honey else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Icon(
                    imageVector = if (filled) Icons.Outlined.Star else Icons.Outlined.StarOutline,
                    contentDescription = null,
                    tint = if (filled) honey else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PetoraSkeletonBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = PetoraCorners.card
) {
    val ext = LocalPetoraColors.current
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val brush = Brush.linearGradient(
        colors = listOf(ext.shimmerBase, ext.shimmerHighlight, ext.shimmerBase),
        start = Offset(translate - 300f, 0f),
        end = Offset(translate, 200f)
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

@Composable
fun PetoraDashboardSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
    ) {
        PetoraSkeletonBox(modifier = Modifier.fillMaxWidth().height(168.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
            PetoraSkeletonBox(modifier = Modifier.width(120.dp).height(48.dp), cornerRadius = 24.dp)
            PetoraSkeletonBox(modifier = Modifier.width(120.dp).height(48.dp), cornerRadius = 24.dp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
            repeat(4) {
                PetoraSkeletonBox(modifier = Modifier.weight(1f).height(84.dp))
            }
        }
        PetoraSkeletonBox(modifier = Modifier.fillMaxWidth().height(140.dp))
        PetoraSkeletonBox(modifier = Modifier.fillMaxWidth().height(120.dp))
    }
}

@Composable
fun PetoraStateBannerCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = LocalPetoraColors.current
    val container = if (isError) ext.dangerContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    val tint = if (isError) ext.danger else MaterialTheme.colorScheme.primary

    Card(
        shape = RoundedCornerShape(PetoraCorners.card),
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(PetoraSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(28.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                PetoraPrimaryButton(
                    text = actionLabel,
                    onClick = onAction,
                    containerColor = if (isError) ext.danger else MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
