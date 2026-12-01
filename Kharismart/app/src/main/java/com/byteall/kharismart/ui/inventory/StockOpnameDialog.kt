package com.byteall.kharismart.ui.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.entity.ProductEntity
import com.byteall.kharismart.ui.common.kharisInputColors
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisSurfaceVariant
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import kotlin.math.abs

@Composable
fun StockOpnameDialog(
        product: ProductEntity,
        onDismiss: () -> Unit,
        onConfirmAdjustment: (countedStock: Int, reason: String) -> Unit
) {
    var countedStockText by remember { mutableStateOf("") }
    var reasonText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val countedStock = countedStockText.toIntOrNull() ?: product.stock
    val delta = countedStock - product.stock

    Dialog(
            onDismissRequest = onDismiss,
            properties =
                    DialogProperties(
                            usePlatformDefaultWidth = false,
                            decorFitsSystemWindows = false
                    )
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(min = 340.dp, max = 520.dp)
                                .fillMaxWidth(0.92f)
                                .padding(vertical = 12.dp),
                shape = RoundedCornerShape(22.dp),
                color = KharisSurface,
                border = BorderStroke(1.5.dp, KharisCyanStart),
                shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                        text = stringResource(R.string.dialog_opname_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary
                )
                Text(
                        text = product.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharisGreen,
                        fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                        modifier =
                                Modifier.weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState())
                ) {
                    Surface(
                            color = KharisSurfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KharisBorder),
                            modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                    text =
                                            stringResource(
                                                    R.string.dialog_opname_system_stock,
                                                    product.stock
                                            ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = KharisTextSecondary,
                                    fontWeight = FontWeight.Medium
                            )
                            Text(
                                    text = "${product.stock} unit",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                            value = countedStockText,
                            onValueChange = {
                                countedStockText = it.filter { ch -> ch.isDigit() }
                                errorMessage = null
                            },
                            label = { Text(stringResource(R.string.dialog_opname_counted_stock)) },
                            placeholder = { Text(product.stock.toString()) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            modifier = Modifier.fillMaxWidth().testTag("input_counted_stock")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                            value = reasonText,
                            onValueChange = {
                                reasonText = it
                                errorMessage = null
                            },
                            label = { Text(stringResource(R.string.dialog_opname_reason)) },
                            placeholder = {
                                Text(stringResource(R.string.dialog_opname_reason_hint))
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            modifier = Modifier.fillMaxWidth().testTag("input_opname_reason")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val deltaBg =
                            when {
                                delta < 0 -> KharisRedContainer
                                delta > 0 -> KharisGreenContainer
                                else -> KharisSurfaceVariant
                            }
                    val deltaColor =
                            when {
                                delta < 0 -> KharisRed
                                delta > 0 -> KharisGreen
                                else -> KharisTextSecondary
                            }

                    Surface(
                            color = deltaBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, deltaColor.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                    text = stringResource(R.string.dialog_opname_delta),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KharisTextSecondary,
                                    fontWeight = FontWeight.Medium
                            )
                            val deltaText =
                                    when {
                                        delta < 0 ->
                                                stringResource(
                                                        R.string.dialog_opname_delta_negative,
                                                        abs(delta)
                                                )
                                        delta > 0 ->
                                                stringResource(
                                                        R.string.dialog_opname_delta_positive,
                                                        delta
                                                )
                                        else -> stringResource(R.string.dialog_opname_delta_zero)
                                    }
                            Text(
                                    text = deltaText,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = deltaColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = KharisTextSecondary,
                                modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                                text = stringResource(R.string.dialog_opname_notice),
                                style = MaterialTheme.typography.labelSmall,
                                color = KharisTextSecondary
                        )
                    }

                    errorMessage?.let { err ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                                text = err,
                                color = KharisRed,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = KharisBorder)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("btn_cancel_opname")
                    ) {
                        Text(
                                text = stringResource(R.string.dialog_btn_cancel),
                                color = KharisGreen,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                            onClick = {
                                if (reasonText.trim().isBlank()) {
                                    errorMessage = "Alasan penyesuaian stok fisik wajib diisi"
                                    return@Button
                                }
                                if (countedStock < 0) {
                                    errorMessage = "Jumlah stok tidak boleh negatif"
                                    return@Button
                                }
                                onConfirmAdjustment(countedStock, reasonText.trim())
                            },
                            enabled = reasonText.isNotBlank(),
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisGreen,
                                            contentColor = Color.White
                                    ),
                            modifier = Modifier.testTag("btn_confirm_opname")
                    ) {
                        Text(
                                text = stringResource(R.string.dialog_btn_opname_confirm),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
