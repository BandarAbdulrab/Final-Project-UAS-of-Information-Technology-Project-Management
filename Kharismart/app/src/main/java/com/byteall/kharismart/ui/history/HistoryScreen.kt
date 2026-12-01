package com.byteall.kharismart.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.PaymentMethod
import com.byteall.kharismart.data.local.model.TransactionWithCashier
import com.byteall.kharismart.data.repository.ReceiptData
import com.byteall.kharismart.di.appViewModel
import com.byteall.kharismart.ui.common.KharisCard
import com.byteall.kharismart.ui.common.KharisFilterPill
import com.byteall.kharismart.ui.common.KharisGradientHeader
import com.byteall.kharismart.ui.common.KharisPrimaryButton
import com.byteall.kharismart.ui.common.KharisSearchBar
import com.byteall.kharismart.ui.common.KharisStatusPill
import com.byteall.kharismart.ui.receipt.ReceiptDialog
import com.byteall.kharismart.ui.theme.KharisAmberContainer
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisCyanDark
import com.byteall.kharismart.ui.theme.KharisCyanSoft
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
import com.byteall.kharismart.ui.theme.KharisGreenDark
import com.byteall.kharismart.ui.theme.KharisOnAmberContainer
import com.byteall.kharismart.ui.theme.KharisOnGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisSurfaceVariant
import com.byteall.kharismart.ui.theme.KharisTextMuted
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.format.toRupiah
import com.byteall.kharismart.util.time.WibClock

@Composable
fun HistoryScreen(
        viewModel: HistoryViewModel = appViewModel { container ->
            HistoryViewModel(saleRepository = container.saleRepository)
        }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
            containerColor = KharisBackground,
            topBar = {
                KharisGradientHeader(
                        title = stringResource(R.string.history_title).uppercase(),
                        subtitle = "Pantau riwayat penjualan harian dan cetak ulang struk",
                        bottomContent = {
                            KharisSearchBar(
                                    value = uiState.searchQuery,
                                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                                    placeholder = stringResource(R.string.history_search_hint),
                                    modifier = Modifier.testTag("history_search_input")
                            )
                        }
                )
            },
            modifier = Modifier.fillMaxSize().testTag("history_screen")
    ) { paddingValues ->
        LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding =
                        PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "period_filters") {
                if (uiState.isAdmin) {
                    Row(
                            modifier =
                                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KharisFilterPill(
                                label = stringResource(R.string.history_period_today),
                                selected = uiState.selectedPreset == HistoryPeriodPreset.TODAY,
                                onClick = { viewModel.onPresetSelected(HistoryPeriodPreset.TODAY) },
                                modifier = Modifier.testTag("history_chip_today")
                        )
                        KharisFilterPill(
                                label = stringResource(R.string.history_period_yesterday),
                                selected = uiState.selectedPreset == HistoryPeriodPreset.YESTERDAY,
                                onClick = {
                                    viewModel.onPresetSelected(HistoryPeriodPreset.YESTERDAY)
                                },
                                modifier = Modifier.testTag("history_chip_yesterday")
                        )
                        KharisFilterPill(
                                label = stringResource(R.string.history_period_this_week),
                                selected = uiState.selectedPreset == HistoryPeriodPreset.THIS_WEEK,
                                onClick = {
                                    viewModel.onPresetSelected(HistoryPeriodPreset.THIS_WEEK)
                                },
                                modifier = Modifier.testTag("history_chip_this_week")
                        )
                        KharisFilterPill(
                                label = stringResource(R.string.history_period_this_month),
                                selected = uiState.selectedPreset == HistoryPeriodPreset.THIS_MONTH,
                                onClick = {
                                    viewModel.onPresetSelected(HistoryPeriodPreset.THIS_MONTH)
                                },
                                modifier = Modifier.testTag("history_chip_this_month")
                        )
                    }
                } else {
                    Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = KharisCyanSoft,
                            border = BorderStroke(1.dp, KharisCyanDark.copy(alpha = 0.25f))
                    ) {
                        Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = KharisCyanDark
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                    text = stringResource(R.string.history_badge_cashier_locked),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KharisCyanDark
                            )
                        }
                    }
                }
            }

            item(key = "period_summary") {
                PeriodSummaryStrip(
                        salesCount = uiState.totalSalesCount,
                        revenue = uiState.totalRevenue,
                        grossProfit = uiState.totalGrossProfit,
                        isAdmin = uiState.isAdmin
                )
            }

            item(key = "list_header") {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                            text = "Daftar Transaksi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                    Surface(shape = CircleShape, color = KharisCyanSoft) {
                        Text(
                                text =
                                        stringResource(
                                                R.string.history_summary_sales_count,
                                                uiState.transactions.size
                                        ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = KharisCyanDark,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (uiState.transactions.isEmpty()) {
                item(key = "empty_history") { EmptyHistoryState() }
            } else {
                items(uiState.transactions, key = { it.transaction.transactionId }) { item ->
                    val isExpanded = uiState.expandedIds.contains(item.transaction.transactionId)
                    val receiptData = uiState.expandedReceipts[item.transaction.transactionId]

                    TransactionHistoryCard(
                            item = item,
                            isAdmin = uiState.isAdmin,
                            isExpanded = isExpanded,
                            receiptData = receiptData,
                            onToggleExpand = {
                                viewModel.toggleExpandTransaction(item.transaction.transactionId)
                            },
                            onReprint = { viewModel.reprintReceipt(item.transaction.transactionId) }
                    )
                }
            }
        }
    }

    uiState.activeReceiptDialog?.let { receipt ->
        ReceiptDialog(receipt = receipt, onDismiss = { viewModel.dismissReceiptDialog() })
    }
}

@Composable
private fun PeriodSummaryStrip(
        salesCount: Int,
        revenue: Long,
        grossProfit: Long,
        isAdmin: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HistoryKpiMiniCard(
                label = "Total Penjualan",
                value = stringResource(R.string.history_summary_sales_count, salesCount),
                valueColor = KharisTextPrimary,
                modifier = Modifier.weight(1f)
        )
        HistoryKpiMiniCard(
                label = "Total Omzet",
                value = revenue.toRupiah(),
                valueColor = KharisCyanDark,
                modifier = Modifier.weight(1f)
        )
        if (isAdmin) {
            HistoryKpiMiniCard(
                    label = "Laba Kotor",
                    value = grossProfit.toRupiah(),
                    valueColor = KharisGreen,
                    modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HistoryKpiMiniCard(
        label: String,
        value: String,
        valueColor: Color,
        modifier: Modifier = Modifier
) {
    KharisCard(modifier = modifier, cornerRadius = 14.dp, elevation = 2.dp) {
        Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = KharisTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
            )
            Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TransactionHistoryCard(
        item: TransactionWithCashier,
        isAdmin: Boolean,
        isExpanded: Boolean,
        receiptData: ReceiptData?,
        onToggleExpand: () -> Unit,
        onReprint: () -> Unit
) {
    val trx = item.transaction

    val (badgeText, badgeBg, badgeFg) =
            when (trx.method) {
                PaymentMethod.CASH ->
                        Triple(
                                stringResource(R.string.history_method_cash),
                                KharisGreenContainer,
                                KharisOnGreenContainer
                        )
                PaymentMethod.QRIS ->
                        Triple(
                                stringResource(R.string.history_method_qris),
                                KharisCyanSoft,
                                KharisCyanDark
                        )
                PaymentMethod.CREDIT ->
                        Triple(
                                stringResource(R.string.history_method_credit),
                                KharisRedContainer,
                                KharisOnRedContainer
                        )
                else -> Triple(trx.method.uppercase(), KharisSurfaceVariant, KharisTextSecondary)
            }

    KharisCard(
            modifier =
                    Modifier.fillMaxWidth()
                            .clickable { onToggleExpand() }
                            .testTag("history_card_${trx.receiptNo}"),
            cornerRadius = 16.dp,
            elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                            text = trx.receiptNo,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = KharisTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                            text =
                                    "${WibClock.displayDateTime(trx.date)} WIB • ${item.cashierName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = KharisTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                            text = trx.total.toRupiah(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = KharisTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KharisStatusPill(
                                text = badgeText,
                                containerColor = badgeBg,
                                contentColor = badgeFg
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                                imageVector =
                                        if (isExpanded) Icons.Default.ExpandLess
                                        else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = KharisTextSecondary,
                                modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(8.dp), color = KharisGreenContainer) {
                    Text(
                            text =
                                    stringResource(
                                            R.string.history_summary_profit,
                                            trx.grossProfit.toRupiah()
                                    ),
                            style = MaterialTheme.typography.labelMedium,
                            color = KharisOnGreenContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = KharisBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    if (receiptData == null) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                    color = KharisGreen,
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                            )
                        }
                    } else {
                        Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = KharisBackground,
                                border = BorderStroke(1.dp, KharisBorder),
                                modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                            text =
                                                    stringResource(R.string.history_items_header)
                                                            .uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = KharisTextSecondary
                                    )
                                    Text(
                                            text = "${receiptData.items.size} Jenis",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KharisTextSecondary
                                    )
                                }

                                receiptData.items.forEach { line ->
                                    Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = KharisSurface,
                                            border = BorderStroke(1.dp, KharisBorder)
                                    ) {
                                        Row(
                                                modifier =
                                                        Modifier.fillMaxWidth()
                                                                .padding(
                                                                        horizontal = 10.dp,
                                                                        vertical = 8.dp
                                                                ),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement =
                                                            Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = KharisCyanSoft,
                                                        modifier = Modifier.size(30.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                                imageVector =
                                                                        Icons.Default.ShoppingBag,
                                                                contentDescription = null,
                                                                tint = KharisCyanDark,
                                                                modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                            text =
                                                                    "${line.item.quantity} x ${line.productName}",
                                                            style =
                                                                    MaterialTheme.typography
                                                                            .bodySmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = KharisTextPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                            text =
                                                                    "@ ${line.item.price.toRupiah()}",
                                                            style =
                                                                    MaterialTheme.typography
                                                                            .labelSmall,
                                                            color = KharisTextSecondary
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                    text = line.item.subtotal.toRupiah(),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold,
                                                    color = KharisTextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (trx.method == PaymentMethod.CREDIT && receiptData.debt != null) {
                            val debt = receiptData.debt
                            val remaining = (debt.totalAmount - debt.paidAmount).coerceAtLeast(0L)
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = KharisAmberContainer,
                                    border =
                                            BorderStroke(
                                                    1.dp,
                                                    KharisOnAmberContainer.copy(alpha = 0.25f)
                                            ),
                                    modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .padding(
                                                                horizontal = 12.dp,
                                                                vertical = 10.dp
                                                        ),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = KharisOnAmberContainer,
                                                modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                                text = "Debitur: ${debt.customerName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = KharisOnAmberContainer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                            text = "Sisa: ${remaining.toRupiah()}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (remaining > 0L) KharisRed else KharisGreen
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        KharisPrimaryButton(
                                text = stringResource(R.string.history_btn_reprint),
                                onClick = onReprint,
                                containerColor = KharisGreenDark,
                                leadingIcon = {
                                    Icon(
                                            imageVector = Icons.Default.Print,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .height(44.dp)
                                                .testTag("history_btn_reprint_${trx.receiptNo}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryState() {
    Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
    ) {
        Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = KharisTextMuted
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
                text = stringResource(R.string.history_empty_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = KharisTextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
                text = stringResource(R.string.history_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = KharisTextSecondary
        )
    }
}
