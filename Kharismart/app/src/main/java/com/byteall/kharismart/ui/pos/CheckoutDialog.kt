package com.byteall.kharismart.ui.pos

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.PaymentMethod
import com.byteall.kharismart.ui.common.KharisFilterPill
import com.byteall.kharismart.ui.common.kharisInputColors
import com.byteall.kharismart.ui.theme.KharisAmberContainer
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisBrown
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGoldText
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnAmberContainer
import com.byteall.kharismart.ui.theme.KharisOnGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisSurfaceVariant
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.format.toRupiah
import com.byteall.kharismart.util.image.ImageStorageManager

@Composable
fun CheckoutDialog(
        totalAmount: Long,
        qrisBank: String?,
        qrisOwnerName: String?,
        qrisImageFilename: String?,
        debtorSuggestions: List<String> = emptyList(),
        isSubmitting: Boolean = false,
        onDismissRequest: () -> Unit,
        onConfirmCheckout:
                (method: String, paidAmount: Long, customerName: String?, note: String?) -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var paidInputText by remember { mutableStateOf("") }
    var qrisConfirmed by remember { mutableStateOf(false) }
    var debtorNameInput by remember { mutableStateOf("") }
    var transactionNoteInput by remember { mutableStateOf("") }
    var showConfirmationModal by remember { mutableStateOf(false) }

    val parsedPaidAmount = paidInputText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    val isCashValid = selectedTabIndex == 0 && parsedPaidAmount >= totalAmount
    val isQrisValid = selectedTabIndex == 1 && qrisConfirmed
    val isCreditValid = selectedTabIndex == 2 && debtorNameInput.trim().isNotBlank()

    val canProceed =
            !isSubmitting &&
                    (when (selectedTabIndex) {
                        0 -> isCashValid
                        1 -> isQrisValid
                        2 -> isCreditValid
                        else -> false
                    })

    val currentMethod =
            when (selectedTabIndex) {
                0 -> PaymentMethod.CASH
                1 -> PaymentMethod.QRIS
                else -> PaymentMethod.CREDIT
            }

    val methodLabel =
            when (selectedTabIndex) {
                0 -> stringResource(R.string.checkout_tab_cash)
                1 -> stringResource(R.string.checkout_tab_qris)
                else -> stringResource(R.string.checkout_tab_credit)
            }

    Dialog(
            onDismissRequest = { if (!isSubmitting) onDismissRequest() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(max = 600.dp)
                                .fillMaxWidth(0.94f)
                                .padding(8.dp)
                                .testTag("checkout_dialog"),
                shape = RoundedCornerShape(22.dp),
                color = KharisSurface,
                border = BorderStroke(1.5.dp, KharisCyanStart),
                shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                                text = stringResource(R.string.checkout_dialog_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary
                        )
                        Text(
                                text = totalAmount.toRupiah(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = KharisGreen
                        )
                    }

                    IconButton(
                            onClick = onDismissRequest,
                            enabled = !isSubmitting,
                            modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.dialog_btn_cancel),
                                tint = KharisTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3-Way Method Selector (Figma Brown/Gold Active Tabs)
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CheckoutMethodTab(
                            label = stringResource(R.string.checkout_tab_cash),
                            selected = selectedTabIndex == 0,
                            onClick = { selectedTabIndex = 0 },
                            modifier = Modifier.weight(1f).testTag("checkout_tab_cash")
                    )
                    CheckoutMethodTab(
                            label = stringResource(R.string.checkout_tab_qris),
                            selected = selectedTabIndex == 1,
                            onClick = { selectedTabIndex = 1 },
                            modifier = Modifier.weight(1f).testTag("checkout_tab_qris")
                    )
                    CheckoutMethodTab(
                            label = stringResource(R.string.checkout_tab_credit),
                            selected = selectedTabIndex == 2,
                            onClick = { selectedTabIndex = 2 },
                            modifier = Modifier.weight(1f).testTag("checkout_tab_credit")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                        modifier =
                                Modifier.weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState())
                ) {
                    when (selectedTabIndex) {
                        0 ->
                                CashPaymentContent(
                                        totalAmount = totalAmount,
                                        paidInputText = paidInputText,
                                        onPaidInputChange = { paidInputText = it },
                                        parsedPaidAmount = parsedPaidAmount
                                )
                        1 ->
                                QrisPaymentContent(
                                        qrisBank = qrisBank,
                                        qrisOwnerName = qrisOwnerName,
                                        qrisImageFilename = qrisImageFilename,
                                        qrisConfirmed = qrisConfirmed,
                                        onQrisConfirmedChange = { qrisConfirmed = it }
                                )
                        2 ->
                                CreditPaymentContent(
                                        totalAmount = totalAmount,
                                        debtorNameInput = debtorNameInput,
                                        onDebtorNameChange = { debtorNameInput = it },
                                        debtorSuggestions = debtorSuggestions
                                )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                            value = transactionNoteInput,
                            onValueChange = { transactionNoteInput = it },
                            label = { Text(stringResource(R.string.checkout_note_label)) },
                            placeholder = { Text(stringResource(R.string.checkout_note_hint)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            modifier = Modifier.fillMaxWidth().testTag("checkout_input_note")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = KharisBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                            onClick = onDismissRequest,
                            enabled = !isSubmitting,
                            modifier = Modifier.testTag("checkout_btn_cancel")
                    ) {
                        Text(
                                text = stringResource(R.string.dialog_btn_cancel),
                                color = KharisGreen,
                                fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                            onClick = { showConfirmationModal = true },
                            enabled = canProceed,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisGreen,
                                            contentColor = Color.White
                                    ),
                            modifier = Modifier.testTag("checkout_btn_submit")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.checkout_btn_processing))
                        } else {
                            Text(
                                    text = stringResource(R.string.checkout_btn_confirm),
                                    fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showConfirmationModal) {
        AlertDialog(
                onDismissRequest = { if (!isSubmitting) showConfirmationModal = false },
                containerColor = KharisSurface,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                            text = stringResource(R.string.checkout_confirm_dialog_title),
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                },
                text = {
                    Text(
                            text =
                                    stringResource(
                                            R.string.checkout_confirm_dialog_message,
                                            totalAmount.toRupiah(),
                                            methodLabel
                                    ),
                            color = KharisTextSecondary
                    )
                },
                confirmButton = {
                    Button(
                            onClick = {
                                showConfirmationModal = false
                                val effectivePaid =
                                        when (currentMethod) {
                                            PaymentMethod.CASH -> parsedPaidAmount
                                            PaymentMethod.QRIS -> totalAmount
                                            PaymentMethod.CREDIT -> 0L
                                            else -> 0L
                                        }
                                onConfirmCheckout(
                                        currentMethod,
                                        effectivePaid,
                                        if (currentMethod == PaymentMethod.CREDIT)
                                                debtorNameInput.trim()
                                        else null,
                                        transactionNoteInput.trim().ifBlank { null }
                                )
                            },
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisGreen,
                                            contentColor = Color.White
                                    ),
                            modifier = Modifier.testTag("checkout_confirm_btn_proceed")
                    ) {
                        Text(stringResource(R.string.dialog_btn_save), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                            onClick = { showConfirmationModal = false },
                            enabled = !isSubmitting
                    ) {
                        Text(
                                text = stringResource(R.string.dialog_btn_cancel),
                                color = KharisTextSecondary,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                }
        )
    }
}

@Composable
private fun CheckoutMethodTab(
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun CashPaymentContent(
        totalAmount: Long,
        paidInputText: String,
        onPaidInputChange: (String) -> Unit,
        parsedPaidAmount: Long
) {
    val changeDue = parsedPaidAmount - totalAmount
    val isSufficient = parsedPaidAmount >= totalAmount

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
                value = paidInputText,
                onValueChange = { input -> onPaidInputChange(input.filter { it.isDigit() }) },
                label = { Text(stringResource(R.string.checkout_cash_paid_label)) },
                placeholder = { Text("0") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = kharisInputColors(),
                modifier = Modifier.fillMaxWidth().testTag("checkout_input_cash_paid")
        )

        if (paidInputText.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            if (isSufficient) {
                Surface(
                        modifier = Modifier.fillMaxWidth().testTag("checkout_change_amount"),
                        color = KharisGreenContainer,
                        border = BorderStroke(1.dp, KharisGreen.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                text = stringResource(R.string.checkout_cash_change_label),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = KharisOnGreenContainer
                        )
                        Text(
                                text = changeDue.toRupiah(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = KharisGreen
                        )
                    }
                }
            } else {
                Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = KharisRedContainer,
                        border = BorderStroke(1.dp, KharisRed.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                text = stringResource(R.string.checkout_cash_insufficient_label),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = KharisOnRedContainer
                        )
                        Text(
                                text = (totalAmount - parsedPaidAmount).toRupiah(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = KharisRed
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KharisFilterPill(
                    label = stringResource(R.string.checkout_cash_exact),
                    selected = parsedPaidAmount == totalAmount,
                    onClick = { onPaidInputChange(totalAmount.toString()) }
            )

            val quickAmounts =
                    listOf(
                                    calculateNextMultiple(totalAmount, 10_000L),
                                    calculateNextMultiple(totalAmount, 20_000L),
                                    calculateNextMultiple(totalAmount, 50_000L),
                                    calculateNextMultiple(totalAmount, 100_000L)
                            )
                            .filter { it > totalAmount }
                            .distinct()

            for (amt in quickAmounts) {
                KharisFilterPill(
                        label = amt.toRupiah(),
                        selected = parsedPaidAmount == amt,
                        onClick = { onPaidInputChange(amt.toString()) }
                )
            }

            KharisFilterPill(
                    label = "+10rb",
                    selected = false,
                    onClick = {
                        val current = parsedPaidAmount.coerceAtLeast(totalAmount)
                        onPaidInputChange((current + 10_000L).toString())
                    }
            )
            KharisFilterPill(
                    label = "+20rb",
                    selected = false,
                    onClick = {
                        val current = parsedPaidAmount.coerceAtLeast(totalAmount)
                        onPaidInputChange((current + 20_000L).toString())
                    }
            )
            KharisFilterPill(
                    label = "+50rb",
                    selected = false,
                    onClick = {
                        val current = parsedPaidAmount.coerceAtLeast(totalAmount)
                        onPaidInputChange((current + 50_000L).toString())
                    }
            )
        }
    }
}

@Composable
private fun QrisPaymentContent(
        qrisBank: String?,
        qrisOwnerName: String?,
        qrisImageFilename: String?,
        qrisConfirmed: Boolean,
        onQrisConfirmedChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val qrisFile =
            remember(qrisImageFilename) {
                if (!qrisImageFilename.isNullOrBlank()) {
                    ImageStorageManager.getImageFile(context, qrisImageFilename)
                } else {
                    null
                }
            }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
                modifier =
                        Modifier.fillMaxWidth().clickable { onQrisConfirmedChange(!qrisConfirmed) },
                color = if (qrisConfirmed) KharisGreenContainer else KharisSurfaceVariant,
                border = BorderStroke(1.dp, if (qrisConfirmed) KharisGreen else KharisBorder),
                shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                        checked = qrisConfirmed,
                        onCheckedChange = onQrisConfirmedChange,
                        colors = CheckboxDefaults.colors(checkedColor = KharisGreen),
                        modifier = Modifier.testTag("checkout_qris_checkbox")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                        text = stringResource(R.string.checkout_qris_confirm_checkbox),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (qrisConfirmed) KharisOnGreenContainer else KharisTextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                    text =
                            stringResource(
                                    R.string.checkout_qris_bank_label,
                                    qrisBank ?: "BCA / Bank Partner"
                            ),
                    style = MaterialTheme.typography.bodySmall,
                    color = KharisTextSecondary,
                    fontWeight = FontWeight.Medium
            )
            Text(
                    text =
                            stringResource(
                                    R.string.checkout_qris_owner_label,
                                    qrisOwnerName ?: "Toko Kharisma"
                            ),
                    style = MaterialTheme.typography.bodySmall,
                    color = KharisTextPrimary,
                    fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
                modifier =
                        Modifier.size(136.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, KharisBorder, RoundedCornerShape(14.dp))
                                .background(KharisSurfaceVariant),
                contentAlignment = Alignment.Center
        ) {
            if (qrisFile != null && qrisFile.exists()) {
                AsyncImage(
                        model =
                                ImageRequest.Builder(context)
                                        .data(qrisFile)
                                        .crossfade(true)
                                        .build(),
                        contentDescription = "QRIS Toko Kharisma",
                        modifier = Modifier.size(124.dp),
                        contentScale = ContentScale.Fit
                )
            } else {
                Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(8.dp)
                ) {
                    Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            modifier = Modifier.size(38.dp),
                            tint = KharisCyanStart
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                            text = stringResource(R.string.checkout_qris_no_image),
                            style = MaterialTheme.typography.labelSmall,
                            color = KharisTextSecondary,
                            textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun CreditPaymentContent(
        totalAmount: Long,
        debtorNameInput: String,
        onDebtorNameChange: (String) -> Unit,
        debtorSuggestions: List<String>
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
                value = debtorNameInput,
                onValueChange = onDebtorNameChange,
                label = { Text(stringResource(R.string.checkout_credit_customer_label)) },
                placeholder = { Text(stringResource(R.string.checkout_credit_customer_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = kharisInputColors(),
                modifier = Modifier.fillMaxWidth().testTag("checkout_input_customer_name")
        )

        val filteredSuggestions =
                debtorSuggestions
                        .filter {
                            debtorNameInput.isBlank() ||
                                    it.contains(debtorNameInput, ignoreCase = true)
                        }
                        .take(5)

        if (filteredSuggestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (name in filteredSuggestions) {
                    KharisFilterPill(
                            label = name,
                            selected = debtorNameInput.equals(name, ignoreCase = true),
                            onClick = { onDebtorNameChange(name) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
                modifier = Modifier.fillMaxWidth(),
                color = KharisAmberContainer,
                border = BorderStroke(1.dp, KharisOnAmberContainer.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                            text = stringResource(R.string.checkout_credit_paid_info),
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharisOnAmberContainer,
                            fontWeight = FontWeight.Medium
                    )
                    Text(
                            text = "Rp0",
                            style = MaterialTheme.typography.bodyLarge,
                            color = KharisOnAmberContainer,
                            fontWeight = FontWeight.Bold
                    )
                }

                HorizontalDivider(color = KharisOnAmberContainer.copy(alpha = 0.2f))

                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                            text = stringResource(R.string.checkout_credit_remaining_info, ""),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = KharisOnAmberContainer
                    )
                    Text(
                            text = totalAmount.toRupiah(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = KharisRed
                    )
                }
            }
        }
    }
}

private fun calculateNextMultiple(amount: Long, step: Long): Long {
    if (amount <= 0L) return step
    val remainder = amount % step
    return if (remainder == 0L) amount else amount + (step - remainder)
}
