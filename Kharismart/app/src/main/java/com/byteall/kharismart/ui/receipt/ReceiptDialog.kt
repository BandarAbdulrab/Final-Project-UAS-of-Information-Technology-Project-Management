package com.byteall.kharismart.ui.receipt

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.PaymentMethod
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.format.toRupiah
import com.byteall.kharismart.util.printer.ReceiptPrinter
import com.byteall.kharismart.util.printer.ReceiptUiModel

@Composable
fun ReceiptDialog(receipt: ReceiptUiModel, onDismiss: () -> Unit) {
    val context = LocalContext.current

    Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(max = 440.dp)
                                .fillMaxWidth(0.92f)
                                .padding(14.dp)
                                .testTag("receipt_dialog"),
                shape = RoundedCornerShape(22.dp),
                color = KharisSurface,
                border = BorderStroke(1.5.dp, KharisCyanStart),
                shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Card(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .weight(1f, fill = false)
                                        .border(
                                                width = 1.dp,
                                                color = KharisBorder,
                                                shape = RoundedCornerShape(14.dp)
                                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .padding(16.dp)
                                            .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (receipt.isReprint) {
                            Box(
                                    modifier =
                                            Modifier.fillMaxWidth()
                                                    .padding(bottom = 8.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(KharisRedContainer)
                                                    .padding(vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                            ) {
                                Text(
                                        text = stringResource(R.string.receipt_badge_reprint),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = KharisOnRedContainer
                                )
                            }
                        }

                        Text(
                                text = receipt.storeName.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = KharisTextPrimary,
                                textAlign = TextAlign.Center
                        )
                        receipt.storeAddress?.let { addr ->
                            if (addr.isNotBlank()) {
                                Text(
                                        text = addr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = KharisTextSecondary,
                                        textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        DashedDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        ReceiptMetaRow(label = "No. Nota", value = receipt.receiptNo, isBold = true)
                        ReceiptMetaRow(label = "Waktu", value = "${receipt.dateFormatted} WIB")
                        ReceiptMetaRow(label = "Kasir", value = receipt.cashierName)

                        Spacer(modifier = Modifier.height(8.dp))
                        DashedDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (item in receipt.items) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = KharisTextPrimary
                                    )
                                    Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                                text =
                                                        "  ${item.quantity} x ${item.price.toRupiah()}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = FontFamily.Monospace,
                                                color = KharisTextSecondary
                                        )
                                        Text(
                                                text = item.subtotal.toRupiah(),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.SemiBold,
                                                color = KharisTextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        DashedDivider()
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                    text = stringResource(R.string.receipt_total_label),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary
                            )
                            Text(
                                    text = receipt.total.toRupiah(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = KharisGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        when (receipt.paymentMethod) {
                            PaymentMethod.CASH -> {
                                ReceiptMetaRow("Metode Bayar", "Tunai (Cash)")
                                ReceiptMetaRow("Uang Diterima", receipt.paid.toRupiah())
                                ReceiptMetaRow(
                                        "Kembalian",
                                        receipt.changeDue.toRupiah(),
                                        isBold = true
                                )
                            }
                            PaymentMethod.QRIS -> {
                                ReceiptMetaRow("Metode Bayar", "QRIS")
                                ReceiptMetaRow(
                                        "Status Bayar",
                                        "LUNAS",
                                        isBold = true,
                                        highlightColor = KharisGreen
                                )
                            }
                            PaymentMethod.CREDIT -> {
                                ReceiptMetaRow("Metode Bayar", "Utang (Kredit)")
                                receipt.customerName?.let {
                                    ReceiptMetaRow("Pelanggan", it, isBold = true)
                                }
                                ReceiptMetaRow("Dibayar", "Rp0")
                                ReceiptMetaRow(
                                        "Sisa Utang",
                                        (receipt.remainingDebt ?: receipt.total).toRupiah(),
                                        isBold = true,
                                        highlightColor = KharisRed
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        DashedDivider()
                        Spacer(modifier = Modifier.height(10.dp))

                        val footerMsg =
                                receipt.footer?.ifBlank { null }
                                        ?: stringResource(R.string.receipt_footer_default)
                        Text(
                                text = footerMsg,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = KharisTextPrimary,
                                textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                                text = "Barang yang sudah dibeli tidak dapat ditukar/dikembalikan",
                                style = MaterialTheme.typography.labelSmall,
                                color = KharisTextSecondary,
                                textAlign = TextAlign.Center,
                                fontSize = 9.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                            onClick = { ReceiptPrinter.shareReceipt(context, receipt) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KharisBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f).testTag("receipt_btn_share")
                    ) {
                        Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = KharisTextPrimary,
                                modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                                text = stringResource(R.string.receipt_btn_share),
                                color = KharisTextPrimary,
                                maxLines = 1,
                                softWrap = false
                        )
                    }

                    Button(
                            onClick = { ReceiptPrinter.printReceipt(context, receipt) },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisCyanStart,
                                            contentColor = Color.White
                                    ),
                            modifier = Modifier.weight(1f).testTag("receipt_btn_print")
                    ) {
                        Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                                text = stringResource(R.string.receipt_btn_print),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = KharisGreen,
                                        contentColor = Color.White
                                ),
                        modifier = Modifier.fillMaxWidth().testTag("receipt_btn_done")
                ) {
                    Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                            text = stringResource(R.string.receipt_btn_done),
                            fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiptMetaRow(
        label: String,
        value: String,
        isBold: Boolean = false,
        highlightColor: Color? = null
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = KharisTextSecondary)
        Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                fontFamily = FontFamily.Monospace,
                color = highlightColor ?: KharisTextPrimary
        )
    }
}

@Composable
private fun DashedDivider() {
    HorizontalDivider(modifier = Modifier.fillMaxWidth(), thickness = 1.dp, color = KharisBorder)
}
