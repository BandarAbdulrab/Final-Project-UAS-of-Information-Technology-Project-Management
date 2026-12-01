package com.byteall.kharismart.ui.debt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.DebtStatus
import com.byteall.kharismart.data.local.PaymentMethod
import com.byteall.kharismart.data.local.entity.DebtPaymentEntity
import com.byteall.kharismart.data.local.model.DebtWithOrigin
import com.byteall.kharismart.data.repository.ReceiptData
import com.byteall.kharismart.di.appViewModel
import com.byteall.kharismart.session.AppSession
import com.byteall.kharismart.session.UserRole
import com.byteall.kharismart.ui.common.KharisCard
import com.byteall.kharismart.ui.common.KharisFilterPill
import com.byteall.kharismart.ui.common.KharisGoldButton
import com.byteall.kharismart.ui.common.KharisGradientHeader
import com.byteall.kharismart.ui.common.KharisPrimaryButton
import com.byteall.kharismart.ui.common.KharisSearchBar
import com.byteall.kharismart.ui.common.kharisInputColors
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisCyanDark
import com.byteall.kharismart.ui.theme.KharisCyanSoft
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGoldBadgeBg
import com.byteall.kharismart.ui.theme.KharisGoldBadgeText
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
fun DebtListScreen(
        onViewReceipt: ((transactionId: Long) -> Unit)? = null,
        viewModel: DebtViewModel = appViewModel { container ->
            DebtViewModel(
                    debtRepository = container.debtRepository,
                    saleRepository = container.saleRepository
            )
        }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUser by AppSession.currentUser.collectAsStateWithLifecycle()
    val isAdmin = currentUser?.role == UserRole.ADMIN

    DebtListContent(
            uiState = uiState,
            isAdmin = isAdmin,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onFilterSelected = viewModel::onFilterSelected,
            onOpenAddManualDebt = viewModel::openAddManualDebtDialog,
            onOpenPaymentDialog = viewModel::openPaymentDialog,
            onOpenPaymentHistory = viewModel::openPaymentHistory,
            onRequestDeleteDebt = viewModel::requestDeleteDebt,
            onViewReceiptClick = { transactionId ->
                if (onViewReceipt != null) {
                    onViewReceipt(transactionId)
                } else {
                    viewModel.openReceiptPreview(transactionId)
                }
            },
            onDismissBanner = viewModel::dismissBanner
    )

    uiState.selectedDebtForPayment?.let { selectedDebt ->
        DebtPaymentDialog(
                debtWithOrigin = selectedDebt,
                isSubmitting = uiState.isSubmitting,
                errorMessage = uiState.dialogErrorMessage,
                onDismiss = viewModel::dismissPaymentDialog,
                onConfirmPayment = viewModel::recordPayment
        )
    }

    if (uiState.isAddManualDebtDialogOpen) {
        AddManualDebtDialog(
                customerSuggestions = uiState.customerSuggestions,
                isSubmitting = uiState.isSubmitting,
                errorMessage = uiState.dialogErrorMessage,
                onDismiss = viewModel::dismissAddManualDebtDialog,
                onConfirmAdd = viewModel::addManualDebt
        )
    }

    uiState.debtToDelete?.let { debtItem ->
        DeleteDebtConfirmationDialog(
                debtWithOrigin = debtItem,
                isSubmitting = uiState.isSubmitting,
                onDismiss = viewModel::dismissDeleteDebtDialog,
                onConfirmDelete = viewModel::confirmDeleteDebt
        )
    }

    uiState.selectedDebtForHistory?.let { debtItem ->
        DebtPaymentHistoryDialog(
                debtWithOrigin = debtItem,
                payments = uiState.paymentHistory,
                onDismiss = viewModel::dismissPaymentHistory
        )
    }

    uiState.receiptPreview?.let { receiptData ->
        DebtReceiptPreviewDialog(
                receiptData = receiptData,
                onDismiss = viewModel::dismissReceiptPreview
        )
    }
}

@Composable
private fun DebtListContent(
        uiState: DebtUiState,
        isAdmin: Boolean,
        onSearchQueryChange: (String) -> Unit,
        onFilterSelected: (DebtFilter) -> Unit,
        onOpenAddManualDebt: () -> Unit,
        onOpenPaymentDialog: (DebtWithOrigin) -> Unit,
        onOpenPaymentHistory: (DebtWithOrigin) -> Unit,
        onRequestDeleteDebt: (DebtWithOrigin) -> Unit,
        onViewReceiptClick: (Long) -> Unit,
        onDismissBanner: () -> Unit
) {
    Scaffold(
            containerColor = KharisBackground,
            topBar = {
                KharisGradientHeader(
                        title = stringResource(R.string.debt_title).uppercase(),
                        subtitle = stringResource(R.string.debt_subtitle),
                        action = {
                            KharisPrimaryButton(
                                    text = stringResource(R.string.debt_add_manual_button),
                                    onClick = onOpenAddManualDebt,
                                    contentPadding =
                                            PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                )
            }
    ) { paddingValues ->
        LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding =
                        PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Figma Red Outstanding Banner + Stacked Status Pills
            item(key = "outstanding_banner") {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                            modifier = Modifier.weight(1.65f),
                            shape = RoundedCornerShape(16.dp),
                            color = KharisRed,
                            shadowElevation = 3.dp
                    ) {
                        Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                    text = stringResource(R.string.debt_outstanding_label),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.92f)
                            )
                            Text(
                                    text = uiState.totalOutstanding.toRupiah(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = KharisRed,
                                shadowElevation = 2.dp
                        ) {
                            Text(
                                    text =
                                            stringResource(
                                                    R.string.debt_summary_unpaid,
                                                    uiState.unpaidCount
                                            ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = KharisGreen,
                                shadowElevation = 2.dp
                        ) {
                            Text(
                                    text =
                                            stringResource(
                                                    R.string.debt_summary_paid,
                                                    uiState.paidCount
                                            ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            uiState.bannerMessage?.let { message ->
                item(key = "feedback_banner") {
                    DebtFeedbackBanner(
                            text = message.resolveDebtMessage(),
                            isError = uiState.isBannerError,
                            onDismiss = onDismissBanner
                    )
                }
            }

            item(key = "search_and_filters") {
                Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KharisSearchBar(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = stringResource(R.string.debt_search_placeholder)
                    )

                    Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KharisFilterPill(
                                label = stringResource(R.string.debt_filter_all),
                                selected = uiState.selectedFilter == DebtFilter.ALL,
                                onClick = { onFilterSelected(DebtFilter.ALL) }
                        )
                        KharisFilterPill(
                                label = stringResource(R.string.debt_filter_unpaid),
                                selected = uiState.selectedFilter == DebtFilter.UNPAID,
                                onClick = { onFilterSelected(DebtFilter.UNPAID) }
                        )
                        KharisFilterPill(
                                label = stringResource(R.string.debt_filter_paid),
                                selected = uiState.selectedFilter == DebtFilter.PAID,
                                onClick = { onFilterSelected(DebtFilter.PAID) }
                        )
                    }
                }
            }

            if (uiState.filteredDebts.isEmpty()) {
                item(key = "empty_state") {
                    Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                    ) {
                        Text(
                                text =
                                        if (uiState.allDebts.isEmpty()) {
                                            stringResource(R.string.debt_empty_state)
                                        } else {
                                            stringResource(R.string.debt_empty_filtered)
                                        },
                                style = MaterialTheme.typography.bodyLarge,
                                color = KharisTextSecondary
                        )
                    }
                }
            } else {
                items(items = uiState.filteredDebts, key = { it.debt.debtId }) { item ->
                    DebtCard(
                            item = item,
                            isAdmin = isAdmin,
                            onRecordPayment = { onOpenPaymentDialog(item) },
                            onViewReceipt = {
                                item.debt.transactionId?.let { txId -> onViewReceiptClick(txId) }
                            },
                            onViewHistory = { onOpenPaymentHistory(item) },
                            onDelete = { onRequestDeleteDebt(item) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DebtCard(
        item: DebtWithOrigin,
        isAdmin: Boolean,
        onRecordPayment: () -> Unit,
        onViewReceipt: () -> Unit,
        onViewHistory: () -> Unit,
        onDelete: () -> Unit
) {
    val debt = item.debt
    val remaining = (debt.totalAmount - debt.paidAmount).coerceAtLeast(0L)
    val isPaid = debt.status == DebtStatus.PAID || remaining == 0L
    val isPosOrigin = debt.transactionId != null
    val canDelete = isAdmin && !isPosOrigin && debt.paidAmount == 0L

    KharisCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, elevation = 2.dp) {
        Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                            shape = CircleShape,
                            color = KharisSurfaceVariant,
                            modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = KharisTextSecondary,
                                    modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                                text = debt.customerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                        )
                        Text(
                                text = WibClock.displayDateTime(debt.date),
                                style = MaterialTheme.typography.bodySmall,
                                color = KharisTextSecondary
                        )
                    }
                }

                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DebtStatusPill(isPaid = isPaid)
                    if (canDelete) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                            Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription =
                                            stringResource(R.string.debt_action_delete_cd),
                                    tint = KharisRed,
                                    modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Origin Badge (Figma Neutral / Gold Box)
            Surface(
                    shape = RoundedCornerShape(10.dp),
                    color =
                            if (isPosOrigin) KharisGoldBadgeBg.copy(alpha = 0.45f)
                            else KharisBackground,
                    border =
                            BorderStroke(
                                    1.dp,
                                    if (isPosOrigin) KharisGoldBadgeBg else KharisBorder
                            ),
                    modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (isPosOrigin) KharisGoldBadgeText else KharisTextSecondary
                    )
                    Text(
                            text =
                                    if (isPosOrigin) {
                                        stringResource(
                                                R.string.debt_origin_pos,
                                                item.receiptNo ?: "-"
                                        )
                                    } else {
                                        stringResource(R.string.debt_origin_manual)
                                    },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPosOrigin) KharisGoldBadgeText else KharisTextSecondary
                    )
                }
            }

            if (!debt.note.isNullOrBlank()) {
                Text(
                        text = stringResource(R.string.debt_note_prefix, debt.note),
                        style = MaterialTheme.typography.bodySmall,
                        color = KharisTextSecondary
                )
            }

            HorizontalDivider(color = KharisBorder)

            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                            text = stringResource(R.string.debt_label_total),
                            style = MaterialTheme.typography.labelSmall,
                            color = KharisTextSecondary
                    )
                    Text(
                            text = debt.totalAmount.toRupiah(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                            text = stringResource(R.string.debt_label_paid),
                            style = MaterialTheme.typography.labelSmall,
                            color = KharisTextSecondary
                    )
                    Text(
                            text = debt.paidAmount.toRupiah(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = KharisGreen
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                            text = stringResource(R.string.debt_label_remaining),
                            style = MaterialTheme.typography.labelSmall,
                            color = KharisTextSecondary
                    )
                    Text(
                            text = remaining.toRupiah(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (remaining > 0L) KharisRed else KharisGreen
                    )
                }
            }

            FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isPaid) {
                    KharisPrimaryButton(
                            text = stringResource(R.string.debt_action_record_payment),
                            onClick = onRecordPayment,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                            leadingIcon = {
                                Icon(
                                        imageVector = Icons.Default.Payments,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                )
                            }
                    )
                }

                if (debt.paidAmount > 0L) {
                    KharisGoldButton(
                            text = stringResource(R.string.debt_action_history),
                            onClick = onViewHistory,
                            leadingIcon = {
                                Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                )
                            }
                    )
                }

                if (isPosOrigin) {
                    KharisGoldButton(
                            text = stringResource(R.string.debt_action_view_receipt),
                            onClick = onViewReceipt,
                            leadingIcon = {
                                Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                )
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun DebtStatusPill(isPaid: Boolean) {
    Surface(shape = RoundedCornerShape(8.dp), color = if (isPaid) KharisGreen else KharisRed) {
        Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isPaid) {
                Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = Color.White
                )
            }
            Text(
                    text =
                            stringResource(
                                    if (isPaid) R.string.debt_status_paid
                                    else R.string.debt_status_unpaid
                            ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
            )
        }
    }
}

@Composable
private fun DebtFeedbackBanner(text: String, isError: Boolean, onDismiss: () -> Unit) {
    val containerColor = if (isError) KharisRedContainer else KharisGreenContainer
    val contentColor = if (isError) KharisOnRedContainer else KharisOnGreenContainer

    Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = containerColor,
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f))
    ) {
        Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = contentColor,
                    modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onDismiss) {
                Text(
                        text = stringResource(R.string.action_close),
                        color = contentColor,
                        fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddManualDebtDialog(
        customerSuggestions: List<String>,
        isSubmitting: Boolean,
        errorMessage: DebtUiMessage?,
        onDismiss: () -> Unit,
        onConfirmAdd: (customerName: String, amount: Long, note: String?) -> Unit
) {
    var customerName by rememberSaveable { mutableStateOf("") }
    var amountInput by rememberSaveable { mutableStateOf("") }
    var noteInput by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    val parsedAmount = amountInput.digitsToLongOrNull()
    val errCustomerRequired = stringResource(R.string.debt_add_err_customer_required)
    val errInvalidAmount = stringResource(R.string.debt_add_err_invalid_amount)

    Dialog(
            onDismissRequest = { if (!isSubmitting) onDismiss() },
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
            Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                        text = stringResource(R.string.debt_add_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                )

                Column(
                        modifier =
                                Modifier.weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                            value = customerName,
                            onValueChange = {
                                customerName = it
                                validationError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSubmitting,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            label = { Text(stringResource(R.string.debt_add_customer_label)) },
                            placeholder = {
                                Text(stringResource(R.string.debt_add_customer_placeholder))
                            }
                    )

                    if (customerSuggestions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                    text = stringResource(R.string.debt_add_suggestions_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = KharisTextSecondary
                            )
                            FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                customerSuggestions.take(6).forEach { suggestion ->
                                    Surface(
                                            onClick = {
                                                customerName = suggestion
                                                validationError = null
                                            },
                                            enabled = !isSubmitting,
                                            shape = RoundedCornerShape(10.dp),
                                            color =
                                                    if (customerName.equals(
                                                                    suggestion,
                                                                    ignoreCase = true
                                                            )
                                                    ) {
                                                        KharisCyanSoft
                                                    } else {
                                                        KharisSurface
                                                    },
                                            border =
                                                    BorderStroke(
                                                            1.dp,
                                                            if (customerName.equals(
                                                                            suggestion,
                                                                            ignoreCase = true
                                                                    )
                                                            ) {
                                                                KharisCyanStart
                                                            } else {
                                                                KharisBorder
                                                            }
                                                    )
                                    ) {
                                        Text(
                                                text = suggestion,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = KharisTextPrimary,
                                                modifier =
                                                        Modifier.padding(
                                                                horizontal = 12.dp,
                                                                vertical = 7.dp
                                                        )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                            value = amountInput,
                            onValueChange = { raw ->
                                amountInput = raw.filter { it.isDigit() }
                                validationError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSubmitting,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            label = { Text(stringResource(R.string.debt_add_amount_label)) },
                            placeholder = {
                                Text(stringResource(R.string.debt_add_amount_placeholder))
                            },
                            supportingText =
                                    if (parsedAmount != null && parsedAmount > 0L) {
                                        {
                                            Text(
                                                    text = parsedAmount.toRupiah(),
                                                    fontWeight = FontWeight.Bold,
                                                    color = KharisGreen
                                            )
                                        }
                                    } else {
                                        null
                                    },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSubmitting,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            label = { Text(stringResource(R.string.debt_add_note_label)) },
                            placeholder = {
                                Text(stringResource(R.string.debt_add_note_placeholder))
                            }
                    )

                    val activeErrorText = validationError ?: errorMessage?.resolveDebtMessage()
                    if (activeErrorText != null) {
                        Surface(shape = RoundedCornerShape(10.dp), color = KharisRedContainer) {
                            Text(
                                    text = activeErrorText,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KharisOnRedContainer,
                                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                            )
                        }
                    }
                }

                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                        Text(
                                text = stringResource(R.string.action_cancel),
                                color = KharisGreen,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                            onClick = {
                                val amount = amountInput.digitsToLongOrNull()
                                when {
                                    customerName.trim().isEmpty() ->
                                            validationError = errCustomerRequired
                                    amount == null || amount <= 0L ->
                                            validationError = errInvalidAmount
                                    else -> {
                                        validationError = null
                                        onConfirmAdd(customerName, amount, noteInput)
                                    }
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
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                                text = stringResource(R.string.debt_add_submit),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteDebtConfirmationDialog(
        debtWithOrigin: DebtWithOrigin,
        isSubmitting: Boolean,
        onDismiss: () -> Unit,
        onConfirmDelete: () -> Unit
) {
    AlertDialog(
            onDismissRequest = { if (!isSubmitting) onDismiss() },
            containerColor = KharisSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                        text = stringResource(R.string.debt_delete_dialog_title),
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary
                )
            },
            text = {
                Text(
                        text =
                                stringResource(
                                        R.string.debt_delete_dialog_message,
                                        debtWithOrigin.debt.customerName,
                                        debtWithOrigin.debt.totalAmount.toRupiah()
                                ),
                        color = KharisTextSecondary
                )
            },
            confirmButton = {
                Button(
                        onClick = onConfirmDelete,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = KharisRed,
                                        contentColor = Color.White
                                )
                ) {
                    Text(stringResource(R.string.debt_delete_confirm), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                    Text(
                            text = stringResource(R.string.action_cancel),
                            color = KharisTextSecondary,
                            fontWeight = FontWeight.SemiBold
                    )
                }
            }
    )
}

@Composable
private fun DebtPaymentHistoryDialog(
        debtWithOrigin: DebtWithOrigin,
        payments: List<DebtPaymentEntity>,
        onDismiss: () -> Unit
) {
    Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(min = 320.dp, max = 480.dp)
                                .fillMaxWidth(0.92f)
                                .padding(vertical = 12.dp),
                shape = RoundedCornerShape(22.dp),
                color = KharisSurface,
                border = BorderStroke(1.5.dp, KharisCyanStart),
                shadowElevation = 8.dp
        ) {
            Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(
                            text = stringResource(R.string.debt_history_dialog_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                    Text(
                            text = debtWithOrigin.debt.customerName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharisTextSecondary
                    )
                }

                if (payments.isEmpty()) {
                    Text(
                            text = stringResource(R.string.debt_history_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharisTextSecondary
                    )
                } else {
                    Column(
                            modifier =
                                    Modifier.weight(1f, fill = false)
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        payments.forEach { payment ->
                            val methodLabel =
                                    if (payment.method == PaymentMethod.QRIS) {
                                        stringResource(R.string.debt_method_qris)
                                    } else {
                                        stringResource(R.string.debt_method_cash)
                                    }
                            Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = KharisBackground,
                                    border = BorderStroke(1.dp, KharisBorder)
                            ) {
                                Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                                text = payment.amount.toRupiah(),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = KharisGreen
                                        )
                                        Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = KharisCyanSoft
                                        ) {
                                            Text(
                                                    text = methodLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = KharisCyanDark,
                                                    modifier =
                                                            Modifier.padding(
                                                                    horizontal = 8.dp,
                                                                    vertical = 3.dp
                                                            )
                                            )
                                        }
                                    }
                                    Text(
                                            text = WibClock.displayDateTime(payment.date),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = KharisTextSecondary
                                    )
                                    if (!payment.note.isNullOrBlank()) {
                                        Text(
                                                text = payment.note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = KharisTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(
                                text = stringResource(R.string.action_close),
                                color = KharisGreen,
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtReceiptPreviewDialog(receiptData: ReceiptData, onDismiss: () -> Unit) {
    val tx = receiptData.transaction
    val debt = receiptData.debt
    val remaining =
            if (debt != null) {
                (debt.totalAmount - debt.paidAmount).coerceAtLeast(0L)
            } else {
                0L
            }

    Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(min = 320.dp, max = 460.dp)
                                .fillMaxWidth(0.92f)
                                .padding(vertical = 12.dp),
                shape = RoundedCornerShape(22.dp),
                color = KharisSurface,
                border = BorderStroke(1.5.dp, KharisCyanStart),
                shadowElevation = 8.dp
        ) {
            Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                        text = stringResource(R.string.debt_receipt_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary
                )

                Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = KharisBackground,
                        border = BorderStroke(1.dp, KharisBorder),
                        modifier = Modifier.weight(1f, fill = false)
                ) {
                    Column(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .verticalScroll(rememberScrollState())
                                            .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                                text = receiptData.settings.storeName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )
                        receiptData.settings.storeAddress?.takeIf { it.isNotBlank() }?.let { address
                            ->
                            Text(
                                    text = address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KharisTextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                            )
                        }

                        HorizontalDivider(
                                color = KharisBorder,
                                modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Text(
                                text = stringResource(R.string.debt_receipt_no_label, tx.receiptNo),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = KharisTextPrimary
                        )
                        Text(
                                text =
                                        stringResource(
                                                R.string.debt_receipt_date_label,
                                                WibClock.displayDateTime(tx.date)
                                        ),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = KharisTextSecondary
                        )
                        Text(
                                text =
                                        stringResource(
                                                R.string.debt_receipt_cashier_label,
                                                receiptData.cashierName
                                        ),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = KharisTextSecondary
                        )

                        HorizontalDivider(
                                color = KharisBorder,
                                modifier = Modifier.padding(vertical = 4.dp)
                        )

                        receiptData.items.forEach { line ->
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                        text = "${line.item.quantity}x ${line.productName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = KharisTextPrimary,
                                        modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                        text = line.item.subtotal.toRupiah(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.SemiBold,
                                        color = KharisTextPrimary
                                )
                            }
                        }

                        HorizontalDivider(
                                color = KharisBorder,
                                modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                    text = stringResource(R.string.debt_receipt_total_label),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary
                            )
                            Text(
                                    text = tx.total.toRupiah(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = KharisGreen
                            )
                        }

                        Text(
                                text = stringResource(R.string.debt_receipt_method_credit),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = KharisTextSecondary
                        )

                        if (debt != null) {
                            Text(
                                    text =
                                            stringResource(
                                                    R.string.debt_payment_customer,
                                                    debt.customerName
                                            ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KharisTextPrimary
                            )
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                        text = stringResource(R.string.debt_receipt_paid_label),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KharisTextSecondary
                                )
                                Text(
                                        text = tx.paid.toRupiah(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KharisTextPrimary
                                )
                            }
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                        text =
                                                stringResource(
                                                        R.string.debt_receipt_remaining_label
                                                ),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = KharisTextPrimary
                                )
                                Text(
                                        text = remaining.toRupiah(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (remaining > 0L) KharisRed else KharisGreen
                                )
                            }
                        }

                        receiptData.settings.receiptFooter?.takeIf { it.isNotBlank() }?.let { footer
                            ->
                            HorizontalDivider(
                                    color = KharisBorder,
                                    modifier = Modifier.padding(vertical = 4.dp)
                            )
                            Text(
                                    text = footer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KharisTextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(
                                text = stringResource(R.string.action_close),
                                color = KharisGreen,
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DebtUiMessage.resolveDebtMessage(): String {
    return when (this) {
        is DebtUiMessage.Plain -> text
        is DebtUiMessage.Resource -> {
            if (args.isEmpty()) {
                stringResource(resId)
            } else {
                stringResource(resId, *args.toTypedArray())
            }
        }
    }
}
