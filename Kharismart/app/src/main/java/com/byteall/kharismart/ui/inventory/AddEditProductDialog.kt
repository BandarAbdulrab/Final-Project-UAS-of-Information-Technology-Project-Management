package com.byteall.kharismart.ui.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.entity.CategoryEntity
import com.byteall.kharismart.data.local.entity.ProductEntity
import com.byteall.kharismart.ui.common.KharisCard
import com.byteall.kharismart.ui.common.KharisHeaderGradient
import com.byteall.kharismart.ui.common.kharisInputColors
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisCyanDark
import com.byteall.kharismart.ui.theme.KharisCyanSoft
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.barcode.CameraBarcodeScannerDialog
import com.byteall.kharismart.util.format.digitsToLongOrNull
import com.byteall.kharismart.util.format.toRupiah
import com.byteall.kharismart.util.image.ProductImagePicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductDialog(
        initialProduct: ProductEntity?,
        categories: List<CategoryEntity>,
        defaultMinStock: Int,
        isAdmin: Boolean,
        onDismiss: () -> Unit,
        onSaveProduct: (ProductEntity) -> Unit,
        onAddNewCategory: () -> Unit
) {
    val isEditMode = initialProduct != null

    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var barcode by remember { mutableStateOf(initialProduct?.barcode ?: "") }
    var selectedCategoryId by remember {
        mutableLongStateOf(initialProduct?.categoryId ?: categories.firstOrNull()?.categoryId ?: 0L)
    }

    var sellingPriceText by remember {
        mutableStateOf(if (isEditMode) initialProduct!!.price.toString() else "")
    }
    var costPriceText by remember {
        mutableStateOf(if (isEditMode) initialProduct!!.costPrice.toString() else "")
    }
    var initialStockText by remember {
        mutableStateOf(if (isEditMode) initialProduct!!.stock.toString() else "")
    }
    var minStockText by remember { mutableStateOf(initialProduct?.minStock?.toString() ?: "") }
    var photoFilename by remember { mutableStateOf(initialProduct?.photo) }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var showCameraScanner by remember { mutableStateOf(false) }

    val sellingPriceLong = sellingPriceText.digitsToLongOrNull() ?: 0L
    val costPriceLong = costPriceText.digitsToLongOrNull() ?: 0L
    val isPriceBelowCost =
            sellingPriceLong > 0 && costPriceLong > 0 && sellingPriceLong < costPriceLong

    val selectedCategoryName = categories.find { it.categoryId == selectedCategoryId }?.name ?: ""

    Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(min = 340.dp, max = 640.dp)
                                .fillMaxWidth(0.94f)
                                .padding(vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                color = KharisBackground,
                shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Figma Cyan Curved Header
                Box(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .clip(
                                                RoundedCornerShape(
                                                        topStart = 24.dp,
                                                        topEnd = 24.dp,
                                                        bottomStart = 22.dp,
                                                        bottomEnd = 22.dp
                                                )
                                        )
                                        .background(KharisHeaderGradient)
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                                onClick = onDismiss,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription =
                                                stringResource(R.string.dialog_btn_cancel),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                    text =
                                            stringResource(
                                                            if (isEditMode)
                                                                    R.string
                                                                            .dialog_edit_product_title
                                                            else R.string.dialog_add_product_title
                                                    )
                                                    .uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                            )
                            Text(
                                    text =
                                            "Kelola informasi stok, harga jual, dan modal KharisMart",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                Column(
                        modifier =
                                Modifier.weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProductImagePicker(
                            photoFilename = photoFilename,
                            onPhotoChanged = { photoFilename = it }
                    )

                    // Name Card
                    KharisCard(cornerRadius = 16.dp, elevation = 1.dp) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                        text =
                                                stringResource(R.string.dialog_product_name)
                                                        .uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = KharisTextPrimary
                                )
                                Text(
                                        text = "*WAJIB DIISI",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = KharisRed
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                    value = name,
                                    onValueChange = {
                                        name = it
                                        localError = null
                                    },
                                    placeholder = {
                                        Text(stringResource(R.string.dialog_product_name_hint))
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = kharisInputColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("input_product_name")
                            )
                        }
                    }

                    // Category & Barcode Card
                    KharisCard(cornerRadius = 16.dp, elevation = 1.dp) {
                        Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ExposedDropdownMenuBox(
                                        expanded = categoryDropdownExpanded,
                                        onExpandedChange = {
                                            categoryDropdownExpanded = !categoryDropdownExpanded
                                        },
                                        modifier = Modifier.weight(1.3f)
                                ) {
                                    OutlinedTextField(
                                            value = selectedCategoryName,
                                            onValueChange = {},
                                            readOnly = true,
                                            singleLine = true,
                                            label = {
                                                Text(
                                                        stringResource(
                                                                R.string.dialog_product_category
                                                        )
                                                )
                                            },
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                        expanded = categoryDropdownExpanded
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = kharisInputColors(),
                                            modifier =
                                                    Modifier.fillMaxWidth()
                                                            .menuAnchor(
                                                                    MenuAnchorType
                                                                            .PrimaryNotEditable
                                                            )
                                                            .testTag("select_category_anchor")
                                    )

                                    ExposedDropdownMenu(
                                            expanded = categoryDropdownExpanded,
                                            onDismissRequest = { categoryDropdownExpanded = false }
                                    ) {
                                        categories.forEach { category ->
                                            DropdownMenuItem(
                                                    text = { Text(category.name) },
                                                    onClick = {
                                                        selectedCategoryId = category.categoryId
                                                        categoryDropdownExpanded = false
                                                        localError = null
                                                    }
                                            )
                                        }
                                    }
                                }

                                if (isAdmin) {
                                    Button(
                                            onClick = onAddNewCategory,
                                            shape = RoundedCornerShape(12.dp),
                                            colors =
                                                    ButtonDefaults.buttonColors(
                                                            containerColor = KharisGreen,
                                                            contentColor = Color.White
                                                    ),
                                            modifier =
                                                    Modifier.height(54.dp)
                                                            .testTag("btn_new_category")
                                    ) {
                                        Text(
                                                text = stringResource(R.string.dialog_add_category),
                                                fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                    value = barcode,
                                    onValueChange = {
                                        barcode = it
                                        localError = null
                                    },
                                    label = {
                                        Text(stringResource(R.string.dialog_product_barcode))
                                    },
                                    placeholder = {
                                        Text(stringResource(R.string.dialog_product_barcode_hint))
                                    },
                                    leadingIcon = {
                                        Icon(
                                                Icons.Default.QrCode,
                                                contentDescription = null,
                                                tint = KharisTextSecondary
                                        )
                                    },
                                    trailingIcon = {
                                        Surface(
                                                onClick = { showCameraScanner = true },
                                                shape = RoundedCornerShape(10.dp),
                                                color = KharisCyanSoft,
                                                modifier =
                                                        Modifier.padding(end = 6.dp)
                                                                .size(36.dp)
                                                                .testTag("btn_product_camera_scan")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                        imageVector = Icons.Default.QrCodeScanner,
                                                        contentDescription =
                                                                stringResource(
                                                                        R.string
                                                                                .scanner_open_camera_cd
                                                                ),
                                                        tint = KharisCyanDark,
                                                        modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = kharisInputColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("input_barcode")
                            )
                        }
                    }

                    // Stock Card
                    KharisCard(cornerRadius = 16.dp, elevation = 1.dp) {
                        Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                    text = "STOK & BATAS MINIMUM",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary
                            )
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                        value = initialStockText,
                                        onValueChange = {
                                            initialStockText = it.filter { ch -> ch.isDigit() }
                                            localError = null
                                        },
                                        label = {
                                            Text(
                                                    stringResource(
                                                            R.string.dialog_product_initial_stock
                                                    )
                                            )
                                        },
                                        placeholder = { Text("0") },
                                        supportingText = {
                                            if (isEditMode) {
                                                Text(
                                                        stringResource(
                                                                R.string
                                                                        .dialog_product_stock_locked_hint
                                                        )
                                                )
                                            }
                                        },
                                        enabled = !isEditMode,
                                        keyboardOptions =
                                                KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = kharisInputColors(),
                                        modifier =
                                                Modifier.weight(1f).testTag("input_initial_stock")
                                )

                                OutlinedTextField(
                                        value = minStockText,
                                        onValueChange = {
                                            minStockText = it.filter { ch -> ch.isDigit() }
                                            localError = null
                                        },
                                        label = {
                                            Text(stringResource(R.string.dialog_product_min_stock))
                                        },
                                        placeholder = {
                                            Text(
                                                    stringResource(
                                                            R.string.dialog_product_min_stock_hint,
                                                            defaultMinStock
                                                    )
                                            )
                                        },
                                        keyboardOptions =
                                                KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = kharisInputColors(),
                                        modifier = Modifier.weight(1f).testTag("input_min_stock")
                                )
                            }
                        }
                    }

                    // Financial Details Card (Figma Rincian Finansial)
                    KharisCard(cornerRadius = 16.dp, elevation = 1.dp) {
                        Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                    text = "RINCIAN FINANSIAL",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary
                            )
                            HorizontalDivider(color = KharisBorder)
                            Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                        value = sellingPriceText,
                                        onValueChange = {
                                            sellingPriceText = it.filter { ch -> ch.isDigit() }
                                            localError = null
                                        },
                                        label = {
                                            Text(
                                                    stringResource(
                                                            R.string.dialog_product_selling_price
                                                    )
                                            )
                                        },
                                        supportingText = {
                                            if (sellingPriceLong > 0) {
                                                Text(
                                                        text = sellingPriceLong.toRupiah(),
                                                        color = KharisGreen,
                                                        fontWeight = FontWeight.Bold
                                                )
                                            }
                                        },
                                        keyboardOptions =
                                                KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = kharisInputColors(),
                                        modifier =
                                                Modifier.weight(1f).testTag("input_selling_price")
                                )

                                if (isAdmin) {
                                    OutlinedTextField(
                                            value = costPriceText,
                                            onValueChange = {
                                                costPriceText = it.filter { ch -> ch.isDigit() }
                                                localError = null
                                            },
                                            label = {
                                                Text(
                                                        stringResource(
                                                                R.string.dialog_product_cost_price
                                                        )
                                                )
                                            },
                                            placeholder = { Text("0") },
                                            supportingText = {
                                                if (costPriceLong >= 0) {
                                                    Text(costPriceLong.toRupiah())
                                                }
                                            },
                                            keyboardOptions =
                                                    KeyboardOptions(
                                                            keyboardType = KeyboardType.Number
                                                    ),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = kharisInputColors(),
                                            modifier =
                                                    Modifier.weight(1f).testTag("input_cost_price")
                                    )
                                }
                            }

                            if (isAdmin && isPriceBelowCost) {
                                Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = KharisRedContainer,
                                        border = BorderStroke(1.dp, KharisRed.copy(alpha = 0.45f)),
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .testTag("price_below_cost_warning")
                                ) {
                                    Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = KharisRed,
                                                modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                                text =
                                                        stringResource(
                                                                R.string.dialog_price_warning,
                                                                sellingPriceLong.toRupiah(),
                                                                costPriceLong.toRupiah()
                                                        ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = KharisOnRedContainer,
                                                fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    localError?.let { err ->
                        Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = KharisRedContainer,
                                modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                    text = err,
                                    color = KharisOnRedContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = KharisBorder)

                Row(
                        modifier =
                                Modifier.fillMaxWidth()
                                        .background(KharisSurface)
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("btn_cancel_product")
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
                                if (name.trim().isBlank()) {
                                    localError = "Nama produk wajib diisi"
                                    return@Button
                                }
                                if (selectedCategoryId <= 0L) {
                                    localError = "Pilih kategori untuk produk"
                                    return@Button
                                }
                                if (sellingPriceLong <= 0) {
                                    localError = "Harga jual harus lebih besar dari 0"
                                    return@Button
                                }
                                if (costPriceLong < 0) {
                                    localError = "Harga modal tidak boleh negatif"
                                    return@Button
                                }
                                val initialStock = initialStockText.toIntOrNull() ?: 0
                                if (initialStock < 0) {
                                    localError = "Stok tidak boleh negatif"
                                    return@Button
                                }

                                val product =
                                        ProductEntity(
                                                productId = initialProduct?.productId ?: 0L,
                                                barcode = barcode.trim().ifBlank { null },
                                                name = name.trim(),
                                                categoryId = selectedCategoryId,
                                                price = sellingPriceLong,
                                                costPrice = costPriceLong,
                                                stock =
                                                        if (isEditMode) initialProduct!!.stock
                                                        else initialStock,
                                                minStock = minStockText.toIntOrNull(),
                                                photo = photoFilename,
                                                status = initialProduct?.status ?: 1
                                        )

                                onSaveProduct(product)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisGreen,
                                            contentColor = Color.White
                                    ),
                            modifier = Modifier.testTag("btn_save_product")
                    ) {
                        Text(
                                text = stringResource(R.string.dialog_btn_save),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showCameraScanner) {
        CameraBarcodeScannerDialog(
                onBarcodeScanned = { scannedCode ->
                    barcode = scannedCode
                    localError = null
                    showCameraScanner = false
                },
                onDismiss = { showCameraScanner = false }
        )
    }
}

@Composable
fun AddCategoryDialog(onDismiss: () -> Unit, onSaveCategory: (String) -> Unit) {
    var categoryName by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = KharisSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                        text = stringResource(R.string.dialog_new_category_title),
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                            value = categoryName,
                            onValueChange = {
                                categoryName = it
                                error = null
                            },
                            label = { Text(stringResource(R.string.dialog_new_category_name)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            modifier = Modifier.fillMaxWidth().testTag("input_category_name")
                    )
                    error?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(it, color = KharisRed, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                        onClick = {
                            if (categoryName.trim().isBlank()) {
                                error = "Nama kategori tidak boleh kosong"
                            } else {
                                onSaveCategory(categoryName.trim())
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = KharisGreen,
                                        contentColor = Color.White
                                ),
                        modifier = Modifier.testTag("btn_confirm_add_category")
                ) { Text(stringResource(R.string.dialog_btn_save), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(
                            text = stringResource(R.string.dialog_btn_cancel),
                            color = KharisGreen,
                            fontWeight = FontWeight.SemiBold
                    )
                }
            }
    )
}
