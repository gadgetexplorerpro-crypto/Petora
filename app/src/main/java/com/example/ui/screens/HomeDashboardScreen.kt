package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CareGuideCatalog
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import com.example.viewmodel.ActiveDialog
import com.example.viewmodel.CareSubTab
import com.example.viewmodel.MainNavSection
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    uiState: PetoraUiState,
    viewModel: PetoraViewModel,
    modifier: Modifier = Modifier
) {
    val ext = LocalPetoraColors.current
    val selectedPet = uiState.selectedPet
    val currency = uiState.preferences.currencySymbol
    val now = System.currentTimeMillis()
    val twoWeeksMs = 14L * 24L * 60L * 60L * 1000L

    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }

    val dailyTipArticle = remember {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        CareGuideCatalog.articles[dayOfYear % CareGuideCatalog.articles.size]
    }

    val petId = selectedPet?.id
    val petReminders = uiState.reminders.filter { petId == null || it.petId == null || it.petId == petId }
    val pendingReminders = petReminders.filter { !it.isCompleted }
    val petFeedings = uiState.feedingSchedules.filter { petId == null || it.petId == petId }
    val petVaccines = uiState.vaccinations.filter { petId == null || it.petId == petId }
    val upcomingVaccine = petVaccines
        .filter { it.nextDueDateMillis != null }
        .minByOrNull { it.nextDueDateMillis ?: Long.MAX_VALUE }

    val petAppointments = uiState.appointments
        .filter { (petId == null || it.petId == petId) && it.status == "UPCOMING" }
        .sortedBy { it.dateTimeMillis }
    val nextAppointment = petAppointments.firstOrNull()

    val petGroomings = uiState.groomingRecords
        .filter { petId == null || it.petId == petId }
        .sortedBy { it.nextGroomingDateMillis ?: Long.MAX_VALUE }
    val nextGrooming = petGroomings.firstOrNull()

    val recentActivities = uiState.activities
        .filter { petId == null || it.petId == petId }
        .take(3)

    val recentHealth = uiState.healthRecords
        .filter { petId == null || it.petId == petId }
        .take(3)

    val monthlyExpensesTotal = uiState.expenses
        .filter { (petId == null || it.petId == null || it.petId == petId) && PetoraFormatters.isSameMonth(it.dateMillis, now) }
        .sumOf { it.amount }

    val allPetsMonthlyExpensesTotal = uiState.expenses
        .filter { PetoraFormatters.isSameMonth(it.dateMillis, now) }
        .sumOf { it.amount }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            scope.launch {
                isRefreshing = true
                delay(450)
                isRefreshing = false
                viewModel.showMessage("Pet care dashboard refreshed.")
            }
        },
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .testTag("home_dashboard_list"),
                contentPadding = PaddingValues(horizontal = PetoraSpacing.md, vertical = PetoraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
            ) {
                // 1. Hero Welcome Banner
                item {
                    Card(
                        shape = RoundedCornerShape(PetoraCorners.card),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = PetoraElevation.medium),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_petora_hero_1796456458310),
                                contentDescription = "Petora companion pets",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(176.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.22f),
                                                Color.Black.copy(alpha = 0.74f)
                                            )
                                        )
                                    )
                                    .padding(PetoraSpacing.md),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                                        ) {
                                            Text(
                                                text = if (uiState.preferences.isProSubscriber) "PETORA PRO" else "PETORA CARE",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                            )
                                        }
                                        if (!uiState.preferences.isProSubscriber) {
                                            FilledTonalButton(
                                                onClick = { viewModel.openDialog(ActiveDialog.PetoraProSheet) },
                                                shape = CircleShape,
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 36.dp)
                                                    .testTag("home_upgrade_pro_btn")
                                            ) {
                                                Icon(Icons.Outlined.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Petora Pro", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "$greeting, ${uiState.preferences.ownerName}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Everything Your Pet Needs, In One Place.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Pet Switcher & Active Pet Summary Card
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                        PetSelectorRow(
                            pets = uiState.activePets,
                            selectedPet = selectedPet,
                            onSelectPet = { viewModel.selectPet(it) },
                            onAddPetClick = { viewModel.openDialog(ActiveDialog.AddOrEditPet(null)) }
                        )

                        if (selectedPet != null) {
                            PetoraCard(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f),
                                elevation = PetoraElevation.small,
                                onClick = { viewModel.navigateToSection(MainNavSection.MY_PETS) },
                                modifier = Modifier.testTag("selected_pet_summary_card")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
                                ) {
                                    PetAvatar(pet = selectedPet, size = 64.dp)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                                        ) {
                                            Text(
                                                text = selectedPet.name,
                                                style = MaterialTheme.typography.headlineSmall
                                            )
                                            StatusPill(
                                                text = selectedPet.type,
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                        Text(
                                            text = "${selectedPet.breed.ifBlank { "Companion Pet" }} • ${PetoraFormatters.calculateAgeSummary(selectedPet.dateOfBirthMillis)} • ${selectedPet.weightKg} kg",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (selectedPet.veterinarianClinic.isNotBlank()) {
                                            Text(
                                                text = "Vet: ${selectedPet.veterinarianName.ifBlank { selectedPet.veterinarianClinic }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.openDialog(ActiveDialog.ShareablePetCard(selectedPet)) },
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            .testTag("share_pet_card_btn")
                                    ) {
                                        Icon(
                                            Icons.Outlined.Badge,
                                            contentDescription = "View shareable pet ID card",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        } else {
                            EmptyStateCard(
                                icon = Icons.Outlined.Pets,
                                title = "No Pet Profiles Yet",
                                message = "Create your first pet profile to unlock personalized feeding schedules, health timelines, and vaccination tracking.",
                                actionText = "Add Your First Pet",
                                onActionClick = { viewModel.openDialog(ActiveDialog.AddOrEditPet(null)) }
                            )
                        }
                    }
                }

                // 3. Daily Care Tip Spotlight
                item {
                    PetoraCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                        elevation = PetoraElevation.small,
                        onClick = { viewModel.markGuideRead(dailyTipArticle) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.TipsAndUpdates,
                                    contentDescription = "Daily Care Tip",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "DAILY CARE TIP • ${dailyTipArticle.category.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = dailyTipArticle.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dailyTipArticle.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 4. Quick Actions Grid (Consistent Outline Icons, 16dp Rounded Cards)
                item {
                    SectionHeader(
                        title = "Quick Actions",
                        subtitle = if (selectedPet != null) "Log care for ${selectedPet.name}" else "Instant pet care tools"
                    )
                    Spacer(Modifier.height(4.dp))
                    val quickActions = listOf(
                        QuickActionItem("Add Pet", Icons.Outlined.Pets, "qa_add_pet") {
                            viewModel.openDialog(ActiveDialog.AddOrEditPet(null))
                        },
                        QuickActionItem("Add Health", Icons.Outlined.FavoriteBorder, "qa_add_health") {
                            viewModel.openDialog(ActiveDialog.AddHealthRecord(selectedPet?.id))
                        },
                        QuickActionItem("Appointment", Icons.Outlined.EventAvailable, "qa_schedule_appt") {
                            viewModel.openDialog(ActiveDialog.AddAppointment(selectedPet?.id))
                        },
                        QuickActionItem("Add Feeding", Icons.Outlined.Restaurant, "qa_add_feeding") {
                            viewModel.openDialog(ActiveDialog.AddFeedingSchedule(selectedPet?.id))
                        },
                        QuickActionItem("Medication", Icons.Outlined.Medication, "qa_add_med") {
                            viewModel.openDialog(ActiveDialog.AddMedication(selectedPet?.id))
                        },
                        QuickActionItem("Reminder", Icons.Outlined.NotificationsActive, "qa_add_reminder") {
                            viewModel.openDialog(ActiveDialog.AddReminder(selectedPet?.id))
                        },
                        QuickActionItem("Expense", Icons.Outlined.Payments, "qa_add_expense") {
                            viewModel.openDialog(ActiveDialog.AddExpense(selectedPet?.id))
                        },
                        QuickActionItem("Care History", Icons.Outlined.History, "qa_care_history") {
                            viewModel.navigateToCareSubTab(CareSubTab.HEALTH)
                        }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                        quickActions.chunked(4).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                            ) {
                                rowItems.forEach { item ->
                                    Surface(
                                        shape = RoundedCornerShape(PetoraCorners.card),
                                        color = MaterialTheme.colorScheme.surface,
                                        tonalElevation = 1.dp,
                                        shadowElevation = PetoraElevation.small,
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp, ext.cardBorder.copy(alpha = 0.7f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 82.dp)
                                            .clip(RoundedCornerShape(PetoraCorners.card))
                                            .clickable { item.onClick() }
                                            .testTag(item.tag)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = item.icon,
                                                    contentDescription = item.label,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = item.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Today's Care Checklist & Next Meal
                item {
                    SectionHeader(
                        title = "Today's Care & Feeding",
                        subtitle = "Mark daily meals and reminders complete",
                        actionLabel = "All Reminders",
                        onActionClick = { viewModel.navigateToSection(MainNavSection.CALENDAR) }
                    )

                    PetoraCard(elevation = PetoraElevation.small) {
                        if (petFeedings.isNotEmpty()) {
                            val nextMeal = petFeedings.first()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Outlined.Restaurant,
                                            contentDescription = "Feeding",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Next Meal: ${nextMeal.mealType} (${PetoraFormatters.formatTime(nextMeal.timeHour, nextMeal.timeMinute)})",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = "${nextMeal.foodName} • ${nextMeal.portionAmount}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                PetoraSecondaryButton(
                                    text = "Fed",
                                    icon = Icons.Outlined.Check,
                                    onClick = {
                                        viewModel.markMealOrWaterCompleted(
                                            petId = nextMeal.petId,
                                            scheduleId = nextMeal.id,
                                            mealType = nextMeal.mealType,
                                            foodConsumed = nextMeal.foodName,
                                            portionConsumed = nextMeal.portionAmount,
                                            waterIntakeMl = 250
                                        )
                                    },
                                    modifier = Modifier.testTag("dashboard_complete_meal_btn")
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        }

                        if (pendingReminders.isEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = ext.success)
                                Text(
                                    text = "All scheduled care tasks are caught up!",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        } else {
                            pendingReminders.take(4).forEach { rem ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Checkbox(
                                            checked = rem.isCompleted,
                                            onCheckedChange = { viewModel.toggleReminderCompleted(rem) },
                                            modifier = Modifier
                                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                .testTag("dashboard_reminder_check_${rem.id}")
                                        )
                                        Column {
                                            Text(
                                                text = rem.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${rem.category} • ${PetoraFormatters.formatDateTime(rem.scheduledDateTimeMillis)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    StatusPill(
                                        text = rem.recurrence,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. Status-Colored Milestones & Monthly Spend
                item {
                    SectionHeader(
                        title = "Upcoming Care & Monthly Spend",
                        subtitle = "Real-time status calculated from saved records"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                        ) {
                            DashboardMetricCard(
                                title = "Vet Appointment",
                                primaryValue = nextAppointment?.purpose ?: "None Scheduled",
                                secondaryText = if (nextAppointment != null) {
                                    "${PetoraFormatters.formatDate(nextAppointment.dateTimeMillis)} • ${nextAppointment.clinicName}"
                                } else {
                                    "Tap to schedule visit"
                                },
                                icon = Icons.Outlined.LocalHospital,
                                accentColor = ext.info,
                                onClick = { viewModel.navigateToCareSubTab(CareSubTab.VET_VISITS) },
                                modifier = Modifier.weight(1f)
                            )

                            val dueMillis = upcomingVaccine?.nextDueDateMillis
                            val isOverdue = dueMillis != null && dueMillis < now
                            val isDueSoon = dueMillis != null && !isOverdue && (dueMillis - now) <= twoWeeksMs
                            DashboardMetricCard(
                                title = when {
                                    isOverdue -> "Vaccine Overdue"
                                    isDueSoon -> "Due Soon"
                                    else -> "Next Vaccination"
                                },
                                primaryValue = upcomingVaccine?.vaccineName ?: "Up to Date",
                                secondaryText = if (upcomingVaccine != null) {
                                    "Due: ${PetoraFormatters.formatDate(dueMillis)}"
                                } else {
                                    "Tap to log vaccine"
                                },
                                icon = Icons.Outlined.Vaccines,
                                accentColor = when {
                                    isOverdue -> ext.danger
                                    isDueSoon -> ext.warning
                                    else -> ext.success
                                },
                                onClick = { viewModel.navigateToCareSubTab(CareSubTab.VACCINES) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                        ) {
                            DashboardMetricCard(
                                title = "Next Grooming",
                                primaryValue = nextGrooming?.activityType ?: "No Schedule",
                                secondaryText = if (nextGrooming != null) {
                                    "Due: ${PetoraFormatters.formatDate(nextGrooming.nextGroomingDateMillis)}"
                                } else {
                                    "Add grooming routine"
                                },
                                icon = Icons.Outlined.ContentCut,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                onClick = { viewModel.navigateToCareSubTab(CareSubTab.GROOMING) },
                                modifier = Modifier.weight(1f)
                            )

                            DashboardMetricCard(
                                title = "Monthly Expenses",
                                primaryValue = PetoraFormatters.formatCurrency(monthlyExpensesTotal, currency),
                                secondaryText = if (selectedPet != null) {
                                    "${selectedPet.name} • All Pets: ${PetoraFormatters.formatCurrency(allPetsMonthlyExpensesTotal, currency)}"
                                } else {
                                    "This month's total"
                                },
                                icon = Icons.Outlined.AccountBalanceWallet,
                                accentColor = ext.accentHoney,
                                onClick = { viewModel.navigateToCareSubTab(CareSubTab.EXPENSES) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 7. Recent Activities & Health Records
                item {
                    SectionHeader(
                        title = "Recent Activities & Health Logs",
                        actionLabel = "Open Care Hub",
                        onActionClick = { viewModel.navigateToSection(MainNavSection.CARE) }
                    )
                    PetoraCard(elevation = PetoraElevation.small) {
                        if (recentActivities.isEmpty() && recentHealth.isEmpty()) {
                            Text(
                                text = "No recent activities or health records yet. Use Quick Actions above to log walks, playtime, or wellness notes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            recentActivities.forEach { act ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Outlined.DirectionsWalk,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                        Column {
                                            Text(
                                                text = "${act.activityType} (${act.durationMinutes} min)",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${PetoraFormatters.formatDate(act.dateMillis)} • ${act.notes.ifBlank { act.startTimeFormatted }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (act.distanceKm != null) {
                                        StatusPill(
                                            text = "${act.distanceKm} km",
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }

                            if (recentActivities.isNotEmpty() && recentHealth.isNotEmpty()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            }

                            recentHealth.forEach { hr ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Outlined.MonitorHeart,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column {
                                            Text(
                                                text = hr.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${hr.recordType} • ${PetoraFormatters.formatDate(hr.dateMillis)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (hr.weightKg != null) {
                                        StatusPill(
                                            text = "${hr.weightKg} kg",
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 8. Care Library Carousel Preview
                item {
                    SectionHeader(
                        title = "Pet Care Knowledge Library",
                        subtitle = "Evidence-based offline care guides",
                        actionLabel = "All Guides",
                        onActionClick = { viewModel.navigateToCareSubTab(CareSubTab.GUIDES) }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(CareGuideCatalog.articles.take(5)) { article ->
                            PetoraCard(
                                elevation = PetoraElevation.small,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                onClick = { viewModel.markGuideRead(article) },
                                modifier = Modifier.width(248.dp)
                            ) {
                                StatusPill(
                                    text = article.category,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = article.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${article.readTimeMinutes} min read",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 9. Veterinary Disclaimer Notice
                item {
                    VeterinaryDisclaimerBanner()
                    Spacer(Modifier.height(PetoraSpacing.lg))
                }
            }
        }
    }
}

private data class QuickActionItem(
    val label: String,
    val icon: ImageVector,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
private fun DashboardMetricCard(
    title: String,
    primaryValue: String,
    secondaryText: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PetoraCard(
        elevation = PetoraElevation.small,
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 122.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = primaryValue,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = secondaryText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
