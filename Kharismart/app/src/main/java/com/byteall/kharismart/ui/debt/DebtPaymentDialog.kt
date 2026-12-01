package com.byteall.kharismart.ui.debt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.PaymentMethod
import com.byteall.kharismart.data.local.model.DebtWithOrigin
import com.byteall.kharismart.ui.common.kharisInputColors
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisBrown
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGoldText
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.format.digitsToLongOrNull
import com.byteall.kharismart.util.format.toRupiah

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DebtPaymentDialog(
        debtWithOrigin: DebtWithOrigin,
        isSubmitting: Boolean,
        errorMessage: DebtUiMessage?,
        onDismiss: () -> Unit,
        onConfirmPayment: (debtId: Long, amount: Long, method: String, note: String?) -> Unit
) {
    val debt = debtWithOrigin.debt
    val remaining = (debt.totalAmount - debt.paidAmount).coerceAtLeast(0L)

    var amountInput by rememberSaveable(debt.debtId) { mutableStateOf("") }
    var selectedMethod by rememberSaveable(debt.debtId) { mutableStateOf(PaymentMethod.CASH) }
    var noteInput by rememberSaveable(debt.debtId) { mutableStateOf("") }
    var validationError by rememberSaveable(debt.debtId) { mutableStateOf<String?>(null) }

    val parsedAmount = amountInput.digitsToLongOrNull()
    val invalidAmountText = stringResource(R.string.debt_payment_err_invalid_amount)
    val exceedsRemainingText =
            stringResource(R.string.debt_payment_err_exceeds_remaining, remaining.toRupiah())

    val quickAmounts =
            buildList {
                        if (remaining > 0L) add(remaining)
                        if (remaining > 10_000L) add(10_000L)
                        if (remaining > 20_000L) add(20_000L)
                        if (remaining > 50_000L) add(50_000L)
                    }
                    .distinct()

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
                        text = stringResource(R.string.debt_payment_dialog_title),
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
                    // Figma Customer & Balance Card
                    Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = KharisSurface,
                            border = BorderStroke(1.dp, KharisBorder),
                            shadowElevation = 1.dp
                    ) {
                        Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                    text =
                                            stringResource(
                                                    R.string.debt_payment_customer,
                                                    debt.customerName
                                            ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary
                            )
                            Text(
                                    text =
                                            if (debt.transactionId != null) {
                                                stringResource(
                                                        R.string.debt_origin_pos,
                                                        debtWithOrigin.receiptNo ?: "-"
                                                )
                                            } else {
                                                stringResource(R.string.debt_origin_manual)
                                            },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KharisTextSecondary
                            )
                            HorizontalDivider(
                                    color = KharisBorder,
                                    modifier = Modifier.padding(vertical = 4.dp)
                            )
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                        text = stringResource(R.string.debt_label_total),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KharisTextSecondary
                                )
                                Text(
                                        text = debt.totalAmount.toRupiah(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = KharisTextPrimary
                                )
                            }
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                        text = stringResource(R.string.debt_label_paid),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KharisTextSecondary
                                )
                                Text(
                                        text = debt.paidAmount.toRupiah(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = KharisGreen
                                )
                            }
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                        text = stringResource(R.string.debt_label_remaining),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = KharisTextPrimary
                                )
                                Text(
                                        text = remaining.toRupiah(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = KharisRed
                                )
                            }
                        }
                    }

                    if (quickAmounts.isNotEmpty()) {
                        FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickAmounts.forEach { preset ->
                                val label =
                                        if (preset == remaining) {
                                            stringResource(
                                                    R.string.debt_payment_quick_full,
                                                    preset.toRupiah()
                                            )
                                        } else {
                                            preset.toRupiah()
                                        }
                                Surface(
                                        onClick = {
                                            amountInput = preset.toString()
                                            validationError = null
                                        },
                                        enabled = !isSubmitting,
                                        shape = RoundedCornerShape(10.dp),
                                        color = KharisSurface,
                                        border = BorderStroke(1.dp, KharisBorder),
                                        shadowElevation = 1.dp
                                ) {
                                    Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = KharisTextPrimary,
                                            modifier =
                                                    Modifier.padding(
                                                            horizontal = 12.dp,
                                                            vertical = 8.dp
                                                    )
                                    )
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
                            label = { Text(stringResource(R.string.debt_payment_amount_label)) },
                            placeholder = {
                                Text(stringResource(R.string.debt_payment_amount_placeholder))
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

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                                text = stringResource(R.string.debt_payment_method_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary
                        )
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DebtMethodCardButton(
                                    label = stringResource(R.string.debt_method_cash),
                                    icon = Icons.Default.Payments,
                                    selected = selectedMethod == PaymentMethod.CASH,
                                    enabled = !isSubmitting,
                                    onClick = { selectedMethod = PaymentMethod.CASH },
                                    modifier = Modifier.weight(1f)
                            )
                            DebtMethodCardButton(
                                    label = stringResource(R.string.debt_method_qris),
                                    icon = Icons.Default.QrCode2,
                                    selected = selectedMethod == PaymentMethod.QRIS,
                                    enabled = !isSubmitting,
                                    onClick = { selectedMethod = PaymentMethod.QRIS },
                                    modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    OutlinedTextField(
                            value = noteInput,
                            onValueChange = { noteInput = it },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !isSubmitting,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            label = { Text(stringResource(R.string.debt_payment_note_label)) },
                            placeholder = {
                                Text(stringResource(R.string.debt_payment_note_placeholder))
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
                                    amount == null || amount <= 0L ->
                                            validationError = invalidAmountText
                                    amount > remaining -> validationError = exceedsRemainingText
                                    else -> {
                                        validationError = null
                                        onConfirmPayment(
                                                debt.debtId,
                                                amount,
                                                selectedMethod,
                                                noteInput
                                        )
                                    }
                                }
                            },
                            enabled = !isSubmitting && parsedAmount != null && parsedAmount > 0L,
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
                                text = stringResource(R.string.debt_payment_submit),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtMethodCardButton(
        label: String,
        icon: ImageVector,
        selected: Boolean,
        enabled: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
) {
    Surface(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(10.dp),
            color = if (selected) KharisBrown else KharisSurface,
            border = if (selected) null else BorderStroke(1.dp, KharisBorder),
            shadowElevation = if (selected) 3.dp else 1.dp,
            modifier = modifier.height(48.dp)
    ) {
        Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) KharisGoldText else KharisGreen,
                    modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) KharisGoldText else KharisTextPrimary
            )
        }
    }
}
