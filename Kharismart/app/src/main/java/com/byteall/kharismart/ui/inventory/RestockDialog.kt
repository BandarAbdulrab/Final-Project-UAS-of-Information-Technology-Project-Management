package com.byteall.kharismart.ui.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnGreenContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.format.digitsToLongOrNull
import com.byteall.kharismart.util.format.toRupiah

@Composable
fun RestockDialog(
        product: ProductEntity,
        onDismiss: () -> Unit,
        onConfirmRestock: (quantity: Int, unitCost: Long, updateCostPrice: Boolean) -> Unit
) {
    var quantityText by remember { mutableStateOf("") }
    var unitCostText by remember { mutableStateOf(product.costPrice.toString()) }
    var updateCostPrice by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val quantity = quantityText.toIntOrNull() ?: 0
    val unitCost = unitCostText.digitsToLongOrNull() ?: 0L
    val totalCost = quantity.toLong() * unitCost
    val estimatedStockAfter = product.stock + quantity

    Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(min = 340.dp, max = 520.dp)
                                .fillMaxWidth(0.92f)
                                .padding(vertical = 8.dp),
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
                                text = stringResource(R.string.dialog_restock_title),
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
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = KharisGreenContainer) {
                        Text(
                                text = "${product.stock} unit",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = KharisOnGreenContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                        modifier =
                                Modifier.weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                            value = quantityText,
                            onValueChange = {
                                quantityText = it.filter { ch -> ch.isDigit() }
                                errorMessage = null
                            },
                            label = { Text(stringResource(R.string.dialog_restock_qty)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            modifier = Modifier.fillMaxWidth().testTag("input_restock_qty")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                            value = unitCostText,
                            onValueChange = {
                                unitCostText = it.filter { ch -> ch.isDigit() }
                                errorMessage = null
                            },
                            label = { Text(stringResource(R.string.dialog_restock_unit_cost)) },
                            supportingText = {
                                if (unitCost >= 0) {
                                    Text(unitCost.toRupiah(), fontWeight = FontWeight.SemiBold)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            modifier = Modifier.fillMaxWidth().testTag("input_restock_unit_cost")
                    )

                    Row(
                            modifier =
                                    Modifier.fillMaxWidth().testTag("checkbox_update_cost_price"),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                                checked = updateCostPrice,
                                onCheckedChange = { updateCostPrice = it },
                                colors = CheckboxDefaults.colors(checkedColor = KharisGreen)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                                text = stringResource(R.string.dialog_restock_update_cost_price),
                                style = MaterialTheme.typography.bodySmall,
                                color = KharisTextPrimary
                        )
                    }

                    errorMessage?.let { err ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                text = err,
                                color = KharisRed,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = KharisGreenContainer,
                        border = BorderStroke(1.dp, KharisGreen.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                    text = stringResource(R.string.dialog_restock_total_cost),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KharisTextSecondary
                            )
                            Text(
                                    text = totalCost.toRupiah(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = KharisGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                    text = stringResource(R.string.dialog_restock_stock_after),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KharisTextSecondary
                            )
                            Text(
                                    text = "$estimatedStockAfter unit",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("btn_cancel_restock")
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
                                if (quantity <= 0) {
                                    errorMessage = "Jumlah restock harus lebih besar dari 0"
                                    return@Button
                                }
                                if (unitCost < 0) {
                                    errorMessage = "Harga modal tidak boleh negatif"
                                    return@Button
                                }
                                onConfirmRestock(quantity, unitCost, updateCostPrice)
                            },
                            enabled = quantity > 0,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisGreen,
                                            contentColor = Color.White
                                    ),
                            modifier = Modifier.testTag("btn_confirm_restock")
                    ) {
                        Text(
                                text = stringResource(R.string.dialog_btn_restock_confirm),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
