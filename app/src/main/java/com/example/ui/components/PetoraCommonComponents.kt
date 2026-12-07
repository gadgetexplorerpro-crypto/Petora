package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Pet
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import java.io.File

@Composable
fun PetAvatar(
    pet: Pet?,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.primaryContainer
    val contentColor = MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val photoUri = pet?.photoUri
        if (!photoUri.isNullOrBlank()) {
            val model: Any = if (photoUri.startsWith("/")) File(photoUri) else photoUri
            AsyncImage(
                model = model,
                contentDescription = "${pet.name} profile photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = petTypeIcon(pet?.type ?: "Dog"),
                contentDescription = pet?.name ?: "Pet avatar",
                tint = contentColor,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

fun petTypeIcon(type: String): ImageVector {
    return when (type.lowercase()) {
        "dog" -> Icons.Outlined.Pets
        "cat" -> Icons.Outlined.CrueltyFree
        "bird" -> Icons.Outlined.FlutterDash
        "rabbit", "hamster", "guinea pig" -> Icons.Outlined.CrueltyFree
        "fish", "turtle" -> Icons.Outlined.Water
        "reptile" -> Icons.Outlined.Eco
        "horse" -> Icons.Outlined.Agriculture
        else -> Icons.Outlined.Pets
    }
}

@Composable
fun PetSelectorRow(
    pets: List<Pet>,
    selectedPet: Pet?,
    onSelectPet: (Long) -> Unit,
    onAddPetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        pets.forEach { pet ->
            val isSelected = selectedPet?.id == pet.id
            Surface(
                shape = CircleShape,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                tonalElevation = if (isSelected) 4.dp else 1.dp,
                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(
                    1.dp, LocalPetoraColors.current.cardBorder
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(CircleShape)
                    .clickable { onSelectPet(pet.id) }
                    .testTag("pet_switcher_chip_${pet.id}")
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                ) {
                    PetAvatar(pet = pet, size = 34.dp)
                    Column {
                        Text(
                            text = pet.name,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${pet.type} • ${PetoraFormatters.calculateAgeSummary(pet.dateOfBirthMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onAddPetClick,
            shape = CircleShape,
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("pet_switcher_add_button")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add Pet", modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add Pet")
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = PetoraSpacing.sm, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = PetoraSpacing.sm),
        shape = RoundedCornerShape(PetoraCorners.card),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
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
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionText != null && onActionClick != null) {
                Spacer(Modifier.height(4.dp))
                PetoraPrimaryButton(
                    text = actionText,
                    icon = Icons.Outlined.Add,
                    onClick = onActionClick
                )
            }
        }
    }
}

@Composable
fun VeterinaryDisclaimerBanner(modifier: Modifier = Modifier) {
    val ext = LocalPetoraColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PetoraCorners.card),
        color = ext.infoContainer.copy(alpha = 0.65f),
        border = androidx.compose.foundation.BorderStroke(1.dp, ext.info.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(PetoraSpacing.md),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.MedicalServices,
                contentDescription = "Veterinary notice",
                tint = ext.info,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Veterinary Recordkeeping & Safety Notice",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.vet_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ConfirmDestructiveDialog(
    title: String,
    message: String,
    confirmButtonText: String = "Delete",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = LocalPetoraColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(PetoraCorners.sheet),
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ext.dangerContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.WarningAmber,
                    contentDescription = "Warning",
                    tint = ext.danger
                )
            }
        },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm()
                    onDismiss()
                },
                shape = RoundedCornerShape(PetoraCorners.button),
                colors = ButtonDefaults.buttonColors(containerColor = ext.danger),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("confirm_destructive_button")
            ) {
                Text(confirmButtonText)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
