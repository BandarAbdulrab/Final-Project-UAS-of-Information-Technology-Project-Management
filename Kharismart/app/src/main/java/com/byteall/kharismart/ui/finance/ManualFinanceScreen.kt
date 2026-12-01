package com.byteall.kharismart.ui.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.FinanceType
import com.byteall.kharismart.data.local.entity.FinanceEntity
import com.byteall.kharismart.di.appViewModel
import com.byteall.kharismart.ui.common.KharisCard
import com.byteall.kharismart.ui.common.KharisFilterPill
import com.byteall.kharismart.ui.common.KharisGradientHeader
import com.byteall.kharismart.ui.common.KharisPrimaryButton
import com.byteall.kharismart.ui.common.KharisSearchBar
import com.byteall.kharismart.ui.common.KharisStatusPill
import com.byteall.kharismart.ui.common.kharisInputColors
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisBrown
import com.byteall.kharismart.ui.theme.KharisCyanDark
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGoldText
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisSurfaceVariant
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.format.digitsToLongOrNull
import com.byteall.kharismart.util.format.toRupiah
import com.byteall.kharismart.util.time.WibClock

@Composable
fun ManualFinanceScreen(
        viewModel: ManualFinanceViewModel = appViewModel { container ->
            ManualFinanceViewModel(container.financeRepository)
        }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ManualFinanceContent(
            state = state,
            onSelectPeriod = viewModel::setPeriod,
            onSelectTypeFilter = viewModel::setTypeFilter,
            onSelectSort = viewModel::setSortOption,
            onSearchQueryChange = viewModel::setSearchQuery,
            onOpenAddDialog = viewModel::openAddDialog,
            onDismissAddDialog = viewModel::dismissAddDialog,
            onClearFormError = viewModel::clearFormError,
            onSubmitRecord = viewModel::addRecord,
            onRequestDelete = viewModel::requestDelete,
            onConfirmDelete = viewModel::confirmDelete,
            onDismissDelete = viewModel::dismissDeleteDialog,
            onDismissBanner = viewModel::dismissBanner
    )
}

@Composable
fun ManualFinanceContent(
        state: ManualFinanceUiState,
        onSelectPeriod: (FinancePeriodFilter) -> Unit,
        onSelectTypeFilter: (FinanceTypeFilter) -> Unit,
        onSelectSort: (FinanceSortOption) -> Unit,
        onSearchQueryChange: (String) -> Unit,
        onOpenAddDialog: () -> Unit,
        onDismissAddDialog: () -> Unit,
        onClearFormError: () -> Unit,
        onSubmitRecord:
                (
                        type: String,
                        category: String,
                        amountText: String,
                        description: String,
                        customDateInput: String?,
                        onSuccessResetForm: () -> Unit) -> Unit,
        onRequestDelete: (FinanceEntity) -> Unit,
        onConfirmDelete: () -> Unit,
        onDismissDelete: () -> Unit,
        onDismissBanner: () -> Unit
) {
    val defaultCategories =
            listOf(
                    stringResource(R.string.finance_cat_electricity),
                    stringResource(R.string.finance_cat_packaging),
                    stringResource(R.string.finance_cat_rent),
                    stringResource(R.string.finance_cat_salaries),
                    stringResource(R.string.finance_cat_other)
            )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideTablet = maxWidth >= 900.dp
        val isCompactCards = maxWidth < 600.dp

        Scaffold(
                containerColor = KharisBackground,
                topBar = {
                    KharisGradientHeader(
                            title = stringResource(R.string.nav_finance),
                            subtitle = stringResource(R.string.finance_subtitle),
                            action =
                                    if (!isWideTablet) {
                                        {
                                            KharisPrimaryButton(
                                                    text =
                                                            stringResource(
                                                                    R.string.finance_add_button
                                                            ),
                                                    onClick = onOpenAddDialog,
                                                    contentPadding =
                                                            PaddingValues(
                                                                    horizontal = 12.dp,
                                                                    vertical = 8.dp
                                                            )
                                            )
                                        }
                                    } else {
                                        null
                                    }
                    )
                }
        ) { paddingValues ->
            if (isWideTablet) {
                Row(
                        modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    KharisCard(
                            modifier = Modifier.width(360.dp).fillMaxHeight(),
                            cornerRadius = 18.dp,
                            elevation = 2.dp
                    ) {
                        Column(
                                modifier =
                                        Modifier.fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                                .padding(16.dp)
                        ) {
                            Text(
                                    text = stringResource(R.string.finance_form_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            FinanceEntryForm(
                                    categories = defaultCategories,
                                    isSubmitting = state.isSubmitting,
                                    formErrorMessage = state.formErrorMessage,
                                    onClearFormError = onClearFormError,
                                    onSubmit = onSubmitRecord
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        FinanceRecordsPane(
                                state = state,
                                isCompactCards = false,
                                onSelectPeriod = onSelectPeriod,
                                onSelectTypeFilter = onSelectTypeFilter,
                                onSelectSort = onSelectSort,
                                onSearchQueryChange = onSearchQueryChange,
                                onRequestDelete = onRequestDelete,
                                onDismissBanner = onDismissBanner
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                    FinanceRecordsPane(
                            state = state,
                            isCompactCards = isCompactCards,
                            onSelectPeriod = onSelectPeriod,
                            onSelectTypeFilter = onSelectTypeFilter,
                            onSelectSort = onSelectSort,
                            onSearchQueryChange = onSearchQueryChange,
                            onRequestDelete = onRequestDelete,
                            onDismissBanner = onDismissBanner
                    )
                }
            }
        }
    }

    if (state.isAddDialogOpen) {
        Dialog(
                onDismissRequest = onDismissAddDialog,
                properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                    modifier =
                            Modifier.widthIn(min = 320.dp, max = 520.dp)
                                    .fillMaxWidth(0.92f)
                                    .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = KharisSurface,
                    border = BorderStroke(1.5.dp, KharisCyanStart),
                    shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(
                            text = stringResource(R.string.finance_form_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                            modifier =
                                    Modifier.weight(1f, fill = false)
                                            .verticalScroll(rememberScrollState())
                    ) {
                        FinanceEntryForm(
                                categories = defaultCategories,
                                isSubmitting = state.isSubmitting,
                                formErrorMessage = state.formErrorMessage,
                                onClearFormError = onClearFormError,
                                onSubmit = onSubmitRecord,
                                onCancel = onDismissAddDialog
                        )
                    }
                }
            }
        }
    }

    state.recordToDelete?.let { target ->
        val typeLabel =
                if (target.type == FinanceType.INCOME) {
                    stringResource(R.string.finance_type_income)
                } else {
                    stringResource(R.string.finance_type_expense)
                }
        AlertDialog(
                onDismissRequest = onDismissDelete,
                containerColor = KharisSurface,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                            text = stringResource(R.string.finance_delete_dialog_title),
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                },
                text = {
                    Text(
                            text =
                                    stringResource(
                                            R.string.finance_delete_dialog_message,
                                            typeLabel,
                                            target.category,
                                            target.amount.toRupiah()
                                    ),
                            color = KharisTextSecondary
                    )
                },
                confirmButton = {
                    Button(
                            onClick = onConfirmDelete,
                            enabled = !state.isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisRed,
                                            contentColor = Color.White
                                    )
                    ) {
                        Text(
                                stringResource(R.string.finance_delete_confirm),
                                fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    OutlinedButton(
                            onClick = onDismissDelete,
                            enabled = !state.isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KharisBorder)
                    ) {
                        Text(
                                text = stringResource(R.string.action_cancel),
                                color = KharisTextPrimary
                        )
                    }
                }
        )
    }
}

@Composable
private fun FinanceRecordsPane(
        state: ManualFinanceUiState,
        isCompactCards: Boolean,
        onSelectPeriod: (FinancePeriodFilter) -> Unit,
        onSelectTypeFilter: (FinanceTypeFilter) -> Unit,
        onSelectSort: (FinanceSortOption) -> Unit,
        onSearchQueryChange: (String) -> Unit,
        onRequestDelete: (FinanceEntity) -> Unit,
        onDismissBanner: () -> Unit
) {
    LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.bannerMessage?.let { message ->
            item(key = "banner") {
                val text =
                        when (message) {
                            is FinanceUiMessage.Plain -> message.text
                            is FinanceUiMessage.Resource -> stringResource(message.resId)
                        }
                FinanceFeedbackBanner(
                        message = text,
                        isError = state.isBannerError,
                        onDismiss = onDismissBanner
                )
            }
        }

        item(key = "period_chips") {
            Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FinancePeriodFilter.entries.forEach { period ->
                    KharisFilterPill(
                            label = stringResource(period.labelRes),
                            selected = state.period == period,
                            onClick = { onSelectPeriod(period) }
                    )
                }
            }
        }

        item(key = "summary_cards") {
            val isNetPositive = state.netAmount >= 0L
            val netColor = if (isNetPositive) KharisGreen else KharisRed
            val netBg = if (isNetPositive) KharisGreenContainer else KharisRedContainer

            if (isCompactCards) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FinanceKpiCard(
                                title = stringResource(R.string.finance_kpi_income),
                                amountText = state.totalIncome.toRupiah(),
                                icon = Icons.Default.ArrowDownward,
                                accentColor = KharisGreen,
                                iconBg = KharisGreenContainer,
                                modifier = Modifier.weight(1f)
                        )
                        FinanceKpiCard(
                                title = stringResource(R.string.finance_kpi_expense),
                                amountText = state.totalExpense.toRupiah(),
                                icon = Icons.Default.ArrowUpward,
                                accentColor = KharisRed,
                                iconBg = KharisRedContainer,
                                modifier = Modifier.weight(1f)
                        )
                    }

                    KharisCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            elevation = 2.dp
                    ) {
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = KharisSurfaceVariant,
                                        modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                                imageVector = Icons.Default.AccountBalanceWallet,
                                                contentDescription = null,
                                                tint = KharisTextPrimary,
                                                modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                        text = stringResource(R.string.finance_kpi_net),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = KharisTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(shape = RoundedCornerShape(10.dp), color = netBg) {
                                Text(
                                        text = state.netAmount.toRupiah(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = netColor,
                                        modifier =
                                                Modifier.padding(
                                                        horizontal = 12.dp,
                                                        vertical = 6.dp
                                                )
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FinanceKpiCard(
                            title = stringResource(R.string.finance_kpi_income),
                            amountText = state.totalIncome.toRupiah(),
                            icon = Icons.Default.ArrowDownward,
                            accentColor = KharisGreen,
                            iconBg = KharisGreenContainer,
                            modifier = Modifier.weight(1f)
                    )
                    FinanceKpiCard(
                            title = stringResource(R.string.finance_kpi_expense),
                            amountText = state.totalExpense.toRupiah(),
                            icon = Icons.Default.ArrowUpward,
                            accentColor = KharisRed,
                            iconBg = KharisRedContainer,
                            modifier = Modifier.weight(1f)
                    )
                    FinanceKpiCard(
                            title = stringResource(R.string.finance_kpi_net),
                            amountText = state.netAmount.toRupiah(),
                            icon = Icons.Default.AccountBalanceWallet,
                            accentColor = netColor,
                            iconBg = netBg,
                            modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item(key = "search_bar") {
            KharisSearchBar(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = stringResource(R.string.finance_search_placeholder)
            )
        }

        item(key = "filters_and_sort") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    FinanceTypeFilter.entries.forEach { tf ->
                        KharisFilterPill(
                                label = stringResource(tf.labelRes),
                                selected = state.typeFilter == tf,
                                onClick = { onSelectTypeFilter(tf) }
                        )
                    }
                }

                Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                            text = stringResource(R.string.finance_sort_label),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = KharisTextSecondary
                    )
                    FinanceSortOption.entries.forEach { sortOpt ->
                        KharisFilterPill(
                                label = stringResource(sortOpt.labelRes),
                                selected = state.sortOption == sortOpt,
                                onClick = { onSelectSort(sortOpt) }
                        )
                    }
                }
            }
        }

        item(key = "records_header") {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                        text = "DAFTAR CATATAN KAS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = KharisTextSecondary
                )
                Text(
                        text = "${state.records.size} Catatan",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = KharisCyanDark
                )
            }
        }

        if (state.records.isEmpty()) {
            item(key = "empty_state") {
                Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                ) {
                    Text(
                            text = stringResource(R.string.finance_empty_state),
                            style = MaterialTheme.typography.bodyLarge,
                            color = KharisTextSecondary
                    )
                }
            }
        } else {
            items(items = state.records, key = { it.financeId }) { item ->
                FinanceRecordRowCard(record = item, onDeleteClick = { onRequestDelete(item) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinanceEntryForm(
        categories: List<String>,
        isSubmitting: Boolean,
        formErrorMessage: FinanceUiMessage?,
        onClearFormError: () -> Unit,
        onSubmit:
                (
                        type: String,
                        category: String,
                        amountText: String,
                        description: String,
                        customDateInput: String?,
                        onSuccessResetForm: () -> Unit) -> Unit,
        onCancel: (() -> Unit)? = null
) {
    var selectedType by rememberSaveable { mutableStateOf(FinanceType.EXPENSE) }
    var selectedCategory by rememberSaveable { mutableStateOf(categories.firstOrNull().orEmpty()) }
    var categoryExpanded by rememberSaveable { mutableStateOf(false) }
    var amountText by rememberSaveable { mutableStateOf("") }
    var descriptionText by rememberSaveable { mutableStateOf("") }
    var customDateText by rememberSaveable { mutableStateOf(WibClock.todayString()) }

    formErrorMessage?.let { msg ->
        val errText =
                when (msg) {
                    is FinanceUiMessage.Plain -> msg.text
                    is FinanceUiMessage.Resource -> stringResource(msg.resId)
                }
        FinanceFeedbackBanner(message = errText, isError = true, onDismiss = onClearFormError)
        Spacer(modifier = Modifier.height(10.dp))
    }

    Text(
            text = stringResource(R.string.finance_field_type_label),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = KharisTextPrimary
    )
    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FinanceTypeToggleButton(
                label = stringResource(R.string.finance_type_expense),
                selected = selectedType == FinanceType.EXPENSE,
                onClick = {
                    selectedType = FinanceType.EXPENSE
                    onClearFormError()
                },
                modifier = Modifier.weight(1f)
        )
        FinanceTypeToggleButton(
                label = stringResource(R.string.finance_type_income),
                selected = selectedType == FinanceType.INCOME,
                onClick = {
                    selectedType = FinanceType.INCOME
                    onClearFormError()
                },
                modifier = Modifier.weight(1f)
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    ExposedDropdownMenuBox(
            expanded = categoryExpanded,
            onExpandedChange = { categoryExpanded = !categoryExpanded }
    ) {
        OutlinedTextField(
                value = selectedCategory,
                onValueChange = {
                    selectedCategory = it
                    onClearFormError()
                },
                label = { Text(stringResource(R.string.finance_field_category_label)) },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = kharisInputColors(),
                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryEditable)
        )
        ExposedDropdownMenu(
                expanded = categoryExpanded,
                onDismissRequest = { categoryExpanded = false }
        ) {
            categories.forEach { cat ->
                DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            selectedCategory = cat
                            categoryExpanded = false
                            onClearFormError()
                        }
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
            value = amountText,
            onValueChange = { input ->
                amountText = input.filter { it.isDigit() }
                onClearFormError()
            },
            label = { Text(stringResource(R.string.finance_field_amount_label)) },
            placeholder = { Text(stringResource(R.string.finance_field_amount_placeholder)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = kharisInputColors(),
            supportingText = {
                val parsed = amountText.digitsToLongOrNull()
                if (parsed != null && parsed > 0L) {
                    Text(
                            text = parsed.toRupiah(),
                            fontWeight = FontWeight.Bold,
                            color = KharisGreen
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(6.dp))

    OutlinedTextField(
            value = customDateText,
            onValueChange = {
                customDateText = it
                onClearFormError()
            },
            label = { Text(stringResource(R.string.finance_field_date_label)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = kharisInputColors(),
            trailingIcon = {
                TextButton(
                        onClick = {
                            customDateText = WibClock.todayString()
                            onClearFormError()
                        }
                ) {
                    Text(
                            text = stringResource(R.string.finance_period_today),
                            color = KharisCyanDark,
                            fontWeight = FontWeight.SemiBold
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedTextField(
            value = descriptionText,
            onValueChange = {
                descriptionText = it
                onClearFormError()
            },
            label = { Text(stringResource(R.string.finance_field_desc_label)) },
            placeholder = { Text(stringResource(R.string.finance_field_desc_placeholder)) },
            maxLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = kharisInputColors(),
            modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(16.dp))

    if (onCancel != null) {
        Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onCancel, enabled = !isSubmitting) {
                Text(
                        text = stringResource(R.string.action_close),
                        color = KharisGreen,
                        fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                    onClick = {
                        onSubmit(
                                selectedType,
                                selectedCategory,
                                amountText,
                                descriptionText,
                                customDateText
                        ) {
                            amountText = ""
                            descriptionText = ""
                            customDateText = WibClock.todayString()
                        }
                    },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    colors =
                            ButtonDefaults.buttonColors(
                                    containerColor = KharisGreen,
                                    contentColor = Color.White
                            )
            ) {
                Text(
                        text = stringResource(R.string.finance_submit_button),
                        fontWeight = FontWeight.Bold
                )
            }
        }
    } else {
        KharisPrimaryButton(
                text = stringResource(R.string.finance_submit_button),
                onClick = {
                    onSubmit(
                            selectedType,
                            selectedCategory,
                            amountText,
                            descriptionText,
                            customDateText
                    ) {
                        amountText = ""
                        descriptionText = ""
                        customDateText = WibClock.todayString()
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth().height(46.dp)
        )
    }
}

@Composable
private fun FinanceTypeToggleButton(
        label: String,
        selected: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
) {
    Surface(
            onClick = onClick,
            shape = RoundedCornerShape(10.dp),
            color = if (selected) KharisBrown else KharisSurface,
            border = if (selected) null else BorderStroke(1.dp, KharisBorder),
            shadowElevation = if (selected) 2.dp else 0.dp,
            modifier = modifier
    ) {
        Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) KharisGoldText else KharisTextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
        )
    }
}

@Composable
private fun FinanceKpiCard(
        title: String,
        amountText: String,
        icon: ImageVector,
        accentColor: Color,
        iconBg: Color,
        modifier: Modifier = Modifier
) {
    KharisCard(modifier = modifier, cornerRadius = 16.dp, elevation = 2.dp) {
        Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = CircleShape, color = iconBg, modifier = Modifier.size(28.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = KharisTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FinanceRecordRowCard(record: FinanceEntity, onDeleteClick: () -> Unit) {
    val isIncome = record.type == FinanceType.INCOME
    val accentColor = if (isIncome) KharisGreen else KharisRed
    val pillBg = if (isIncome) KharisGreenContainer else KharisRedContainer
    val pillFg = if (isIncome) KharisOnGreenContainer else KharisOnRedContainer
    val badgeText =
            if (isIncome) {
                stringResource(R.string.finance_type_income)
            } else {
                stringResource(R.string.finance_type_expense)
            }
    val signedPrefix = if (isIncome) "+" else "-"

    KharisCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, elevation = 2.dp) {
        Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
            ) {
                KharisStatusPill(
                        text = badgeText,
                        containerColor = pillBg,
                        contentColor = pillFg,
                        showDot = true
                )
                Text(
                        text = "$signedPrefix${record.amount.toRupiah()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor
                )
            }

            Text(
                    text = record.category,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = KharisTextPrimary
            )

            if (!record.description.isNullOrBlank()) {
                Text(
                        text = record.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharisTextSecondary
                )
            }

            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                        text = "${WibClock.displayDateTime(record.date)} WIB",
                        style = MaterialTheme.typography.bodySmall,
                        color = KharisTextSecondary
                )

                Surface(
                        onClick = onDeleteClick,
                        shape = RoundedCornerShape(10.dp),
                        color = KharisRedContainer.copy(alpha = 0.7f),
                        modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.finance_delete_cd),
                                tint = KharisRed,
                                modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinanceFeedbackBanner(message: String, isError: Boolean, onDismiss: () -> Unit) {
    val containerColor = if (isError) KharisRedContainer else KharisGreenContainer
    val contentColor = if (isError) KharisOnRedContainer else KharisOnGreenContainer

    Surface(
            modifier = Modifier.fillMaxWidth(),
            color = containerColor,
            contentColor = contentColor,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f))
    ) {
        Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close)
                )
            }
        }
    }
}
