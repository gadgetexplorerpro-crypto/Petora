package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.LocalPetoraColors
import com.example.ui.theme.PetoraCorners
import com.example.ui.theme.PetoraElevation
import com.example.ui.theme.PetoraSpacing
import com.example.util.PetoraFormatters
import com.example.util.PetoraStorageManager
import com.example.viewmodel.ActiveDialog
import com.example.viewmodel.PetoraUiState
import com.example.viewmodel.PetoraViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun ExpenseManagerTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    val cur = uiState.preferences.currencySymbol
    val now = System.currentTimeMillis()
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    val filteredExpenses = uiState.expenses.filter { petId == null || it.petId == null || it.petId == petId }
    val monthlyTotal = filteredExpenses
        .filter { PetoraFormatters.isSameMonth(it.dateMillis, now) }
        .sumOf { it.amount }

    val annualTotal = filteredExpenses
        .filter {
            val c = Calendar.getInstance().apply { timeInMillis = it.dateMillis }
            c.get(Calendar.YEAR) == currentYear
        }
        .sumOf { it.amount }

    val lifetimeOwnershipTotal = uiState.expenses.sumOf { it.amount }

    val categoryBreakdown: List<Pair<String, Double>> = filteredExpenses
        .groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(PetoraSpacing.md)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pet Expense Manager", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Real financial reports & category analytics (${uiState.preferences.currencyCode})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "Add Expense",
                    icon = Icons.Outlined.Add,
                    onClick = { viewModel.openDialog(ActiveDialog.AddExpense(petId, null)) },
                    modifier = Modifier.testTag("add_expense_btn")
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                ExpenseSummaryBox(
                    label = "This Month",
                    amount = PetoraFormatters.formatCurrency(monthlyTotal, cur),
                    modifier = Modifier.weight(1f)
                )
                ExpenseSummaryBox(
                    label = "$currentYear Annual",
                    amount = PetoraFormatters.formatCurrency(annualTotal, cur),
                    modifier = Modifier.weight(1f)
                )
                ExpenseSummaryBox(
                    label = "Total Ownership",
                    amount = PetoraFormatters.formatCurrency(lifetimeOwnershipTotal, cur),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (categoryBreakdown.isNotEmpty()) {
            item {
                PetoraCard(elevation = PetoraElevation.small) {
                    Text(
                        text = "Spending Breakdown by Category",
                        style = MaterialTheme.typography.titleMedium
                    )
                    val totalForBars = categoryBreakdown.sumOf { it.second }.coerceAtLeast(1.0)
                    val palette = listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary,
                        ext.accentHoney,
                        ext.info,
                        ext.success,
                        ext.warning
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(CircleShape)
                    ) {
                        var startX = 0f
                        categoryBreakdown.forEachIndexed { idx, (_, catSum) ->
                            val fraction = (catSum / totalForBars).toFloat()
                            val segWidth = size.width * fraction
                            drawRect(
                                color = palette[idx % palette.size],
                                topLeft = androidx.compose.ui.geometry.Offset(startX, 0f),
                                size = androidx.compose.ui.geometry.Size(segWidth, size.height)
                            )
                            startX += segWidth
                        }
                    }

                    categoryBreakdown.forEachIndexed { idx, (cat, catSum) ->
                        val pct = ((catSum / totalForBars) * 100).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(palette[idx % palette.size])
                                )
                                Text(cat, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                text = "${PetoraFormatters.formatCurrency(catSum, cur)} ($pct%)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        if (filteredExpenses.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.Payments,
                    title = "No Expenses Recorded",
                    message = "Track spending across Food, Vet Visits, Medication, Grooming, Toys, Insurance, and more.",
                    actionText = "Record Expense",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddExpense(petId, null)) }
                )
            }
        } else {
            items(filteredExpenses, key = { it.id }) { exp ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                                StatusPill(
                                    text = exp.category,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                StatusPill(
                                    text = exp.paymentMethod,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = exp.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${PetoraFormatters.formatDate(exp.dateMillis)} ${if (exp.notes.isNotBlank()) "• ${exp.notes}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = PetoraFormatters.formatCurrency(exp.amount, cur),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { viewModel.openDialog(ActiveDialog.AddExpense(exp.petId, exp)) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit expense")
                            }
                            IconButton(
                                onClick = { viewModel.deleteExpense(exp) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete expense", tint = ext.danger)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseSummaryBox(label: String, amount: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(PetoraCorners.card),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(amount, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DocumentVaultTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val context = LocalContext.current
    val petId = uiState.selectedPet?.id
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf(
        "All",
        "Vaccination certificates",
        "Medical reports",
        "Prescriptions",
        "Adoption documents",
        "Registration certificates",
        "Insurance documents",
        "Purchase records",
        "Other"
    )

    val docs = uiState.documents.filter { doc ->
        val matchesPet = petId == null || doc.petId == null || doc.petId == petId
        val matchesCat = selectedCategory == "All" || doc.category.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
            doc.title.contains(searchQuery, ignoreCase = true) ||
            doc.notes.contains(searchQuery, ignoreCase = true)
        matchesPet && matchesCat && matchesSearch
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pet Document Vault", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (uiState.preferences.isProSubscriber) {
                            "Private local storage • Unlimited Pro Vault"
                        } else {
                            "Private local storage • ${uiState.documents.size}/5 Free Vault items"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "Add File",
                    icon = Icons.Outlined.UploadFile,
                    onClick = { viewModel.openDialog(ActiveDialog.AddDocument(petId, null)) },
                    modifier = Modifier.testTag("add_document_btn")
                )
            }
        }

        item {
            PetoraSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search certificates, prescriptions, reports...",
                inputTestTag = "document_vault_search_input"
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        shape = CircleShape,
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (docs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.FolderSpecial,
                    title = "No Documents Found",
                    message = "Store vaccination certificates, medical reports, prescriptions, microchip papers, and insurance PDFs locally.",
                    actionText = "Upload Photo or PDF",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddDocument(petId, null)) }
                )
            }
        } else {
            items(docs, key = { it.id }) { doc ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (doc.mimeType.contains("pdf")) Icons.Outlined.PictureAsPdf else Icons.Outlined.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                StatusPill(
                                    text = doc.category,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = doc.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Added ${PetoraFormatters.formatDate(doc.addedDateMillis)} • ${doc.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    PetoraStorageManager.shareTextOrReport(
                                        context = context,
                                        title = doc.title,
                                        content = "Petora Vault Document: ${doc.title}\nCategory: ${doc.category}\nFile Location: ${doc.fileUri}\nNotes: ${doc.notes}"
                                    )
                                },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.IosShare, contentDescription = "Export Document")
                            }
                            IconButton(
                                onClick = { viewModel.openDialog(ActiveDialog.AddDocument(doc.petId, doc)) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit metadata")
                            }
                            IconButton(
                                onClick = { viewModel.deleteDocument(doc) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete document", tint = ext.danger)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShoppingListTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val snackbarHost = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    val petId = uiState.selectedPet?.id
    val cur = uiState.preferences.currencySymbol
    val itemsList = uiState.shoppingItems.filter { petId == null || it.petId == null || it.petId == petId }
    val activeItems = itemsList.filter { !it.isPurchased }
    val purchasedHistory = itemsList.filter { it.isPurchased }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pet Shopping Organizer", style = MaterialTheme.typography.titleLarge)
                    val estimatedTotal = activeItems.sumOf { it.estimatedPrice * it.quantity }
                    Text(
                        text = "${activeItems.size} items to buy • Est: ${PetoraFormatters.formatCurrency(estimatedTotal, cur)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PetoraPrimaryButton(
                    text = "Add Item",
                    icon = Icons.Outlined.AddShoppingCart,
                    onClick = { viewModel.openDialog(ActiveDialog.AddShoppingItem(petId, null)) },
                    modifier = Modifier.testTag("add_shopping_item_btn")
                )
            }
        }

        if (itemsList.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.ShoppingBag,
                    title = "Shopping List is Empty",
                    message = "Organize food, treats, toys, grooming supplies, bedding, and convert purchased items directly into Expense records.",
                    actionText = "Add Shopping Item",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddShoppingItem(petId, null)) }
                )
            }
        } else {
            items(activeItems, key = { it.id }) { item ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart) {
                            viewModel.deleteShoppingItem(item)
                            scope.launch {
                                val res = snackbarHost?.showSnackbar(
                                    message = "'${item.productName}' removed",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (res == SnackbarResult.ActionPerformed) {
                                    viewModel.saveShoppingItem(item.copy(id = 0))
                                }
                            }
                            true
                        } else false
                    }
                )
                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false,
                    backgroundContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(PetoraCorners.card))
                                .background(ext.dangerContainer)
                                .padding(horizontal = PetoraSpacing.lg),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete item", tint = ext.danger)
                        }
                    }
                ) {
                    ShoppingItemRowCard(item = item, currency = cur, viewModel = viewModel)
                }
            }

            if (purchasedHistory.isNotEmpty()) {
                item {
                    SectionHeader(title = "Purchase History (${purchasedHistory.size})")
                }
                items(purchasedHistory, key = { it.id }) { item ->
                    ShoppingItemRowCard(item = item, currency = cur, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun ShoppingItemRowCard(item: ShoppingItem, currency: String, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    PetoraCard(elevation = PetoraElevation.small) {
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
                    checked = item.isPurchased,
                    onCheckedChange = { viewModel.toggleShoppingItemPurchased(item) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                )
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill(
                            text = item.category,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        StatusPill(
                            text = "${item.priority} Priority",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${item.productName} (Qty: ${item.quantity})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Est: ${PetoraFormatters.formatCurrency(item.estimatedPrice * item.quantity, currency)} ${if (item.notes.isNotBlank()) "• ${item.notes}" else ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!item.movedToExpense) {
                    PetoraSecondaryButton(
                        text = "To Expense",
                        onClick = { viewModel.moveShoppingItemToExpense(item) },
                        modifier = Modifier.testTag("move_to_expense_btn_${item.id}")
                    )
                } else {
                    StatusPill(
                        text = "In Expenses",
                        containerColor = ext.successContainer,
                        contentColor = ext.success
                    )
                }
                IconButton(
                    onClick = { viewModel.deleteShoppingItem(item) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete item", tint = ext.danger)
                }
            }
        }
    }
}

@Composable
fun KnowledgeLibraryTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var filterMode by remember { mutableStateOf("ALL") }

    val articles = CareGuideCatalog.articles.filter { article ->
        val b = uiState.guideBookmarks[article.id]
        val matchesCategory = selectedCategory == "All" || article.category.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
            article.title.contains(searchQuery, ignoreCase = true) ||
            article.summary.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (filterMode) {
            "BOOKMARKS" -> b?.isBookmarked == true
            "FAVORITES" -> b?.isFavorite == true
            "HISTORY" -> b?.lastReadMillis != null
            else -> true
        }
        matchesCategory && matchesSearch && matchesFilter
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VeterinaryDisclaimerBanner()
        }

        item {
            Text("Pet Care Knowledge Library", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Locally bundled, reviewed educational guides across 12 pet care categories",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            PetoraSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search guides (e.g., Dog, Rabbit hay, Toxins, Travel)...",
                inputTestTag = "care_guide_search_input"
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                listOf(
                    "ALL" to "All Guides",
                    "BOOKMARKS" to "Bookmarked",
                    "FAVORITES" to "Favorites",
                    "HISTORY" to "Reading History"
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = filterMode == key,
                        onClick = { filterMode = key },
                        shape = CircleShape,
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)
            ) {
                CareGuideCatalog.categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        shape = CircleShape,
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (articles.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Outlined.MenuBook,
                    title = "No Matching Care Guides",
                    message = "Try clearing your search filter or switching categories.",
                    actionText = "Show All Guides",
                    onActionClick = {
                        searchQuery = ""
                        selectedCategory = "All"
                        filterMode = "ALL"
                    }
                )
            }
        } else {
            items(articles, key = { it.id }) { article ->
                val bookmark = uiState.guideBookmarks[article.id]
                PetoraCard(
                    elevation = PetoraElevation.small,
                    onClick = { viewModel.markGuideRead(article) },
                    modifier = Modifier.testTag("care_guide_card_${article.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                            StatusPill(
                                text = article.category,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            StatusPill(
                                text = "${article.readTimeMinutes} min read",
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { viewModel.toggleGuideBookmark(article.id) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = if (bookmark?.isBookmarked == true) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark guide",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleGuideFavorite(article.id) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = if (bookmark?.isFavorite == true) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite guide",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = article.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (bookmark?.lastReadMillis != null) {
                        Text(
                            text = "Last read: ${PetoraFormatters.formatDateTime(bookmark.lastReadMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PetJournalsTab(uiState: PetoraUiState, viewModel: PetoraViewModel) {
    val ext = LocalPetoraColors.current
    val petId = uiState.selectedPet?.id
    val journals = uiState.journals.filter { petId == null || it.petId == petId }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(PetoraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pet Journals, Memories & Milestones", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Photo albums, birthdays, adoption anniversaries & shareable cards",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(PetoraSpacing.sm)) {
                    if (uiState.selectedPet != null) {
                        PetoraSecondaryButton(
                            text = "Share Card",
                            icon = Icons.Outlined.Badge,
                            onClick = { viewModel.openDialog(ActiveDialog.ShareablePetCard(uiState.selectedPet)) }
                        )
                    }
                    PetoraPrimaryButton(
                        text = "Add Memory",
                        icon = Icons.Outlined.Add,
                        onClick = { viewModel.openDialog(ActiveDialog.AddJournalEntry(petId, null)) },
                        modifier = Modifier.testTag("add_journal_btn")
                    )
                }
            }
        }

        if (journals.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.AutoStories,
                    title = "No Memories Recorded Yet",
                    message = "Capture pet milestones, birthday records, adoption anniversaries, and favorite memories offline.",
                    actionText = "Write Journal Entry",
                    onActionClick = { viewModel.openDialog(ActiveDialog.AddJournalEntry(petId, null)) }
                )
            }
        } else {
            items(journals, key = { it.id }) { entry ->
                PetoraCard(elevation = PetoraElevation.small) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = entry.entryType,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = PetoraFormatters.formatDate(entry.dateMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(
                                onClick = { viewModel.toggleJournalFavorite(entry) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(
                                    imageVector = if (entry.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite memory",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.deleteJournalEntry(entry) },
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete memory", tint = ext.danger)
                            }
                        }
                    }
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = entry.content,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
