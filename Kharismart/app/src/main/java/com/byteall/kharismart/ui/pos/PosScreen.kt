package com.byteall.kharismart.ui.pos

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.entity.ProductEntity
import com.byteall.kharismart.di.appViewModel
import com.byteall.kharismart.session.AppSession
import com.byteall.kharismart.ui.common.KharisCard
import com.byteall.kharismart.ui.common.KharisFilterPill
import com.byteall.kharismart.ui.common.KharisGradientHeader
import com.byteall.kharismart.ui.common.KharisPrimaryButton
import com.byteall.kharismart.ui.receipt.ReceiptDialog
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisCyanDark
import com.byteall.kharismart.ui.theme.KharisCyanSoft
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisSurfaceVariant
import com.byteall.kharismart.ui.theme.KharisTextMuted
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.barcode.CameraBarcodeScannerDialog
import com.byteall.kharismart.util.barcode.interceptBarcodeKeyEvents
import com.byteall.kharismart.util.format.toRupiah
import com.byteall.kharismart.util.image.ImageStorageManager
import kotlinx.coroutines.launch

@Composable
fun PosScreen(
        viewModel: PosViewModel = appViewModel { container ->
            PosViewModel(
                    inventoryRepository = container.inventoryRepository,
                    saleRepository = container.saleRepository,
                    debtRepository = container.debtRepository,
                    settingsRepository = container.settingsRepository
            )
        },
        onProceedToCheckout: (() -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()
    val debtorSuggestions by viewModel.debtorSuggestions.collectAsStateWithLifecycle()
    val completedReceipt by viewModel.completedReceipt.collectAsStateWithLifecycle()
    val currentUser by AppSession.currentUser.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val barcodeFocusRequester = remember { FocusRequester() }
    var barcodeInputText by remember { mutableStateOf("") }
    var showClearCartConfirmation by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var showCameraScanner by remember { mutableStateOf(false) }

    val handleBarcodeSubmit: (String) -> Unit = { code ->
        viewModel.onBarcodeScanned(code)
        barcodeInputText = ""
        focusManager.clearFocus()
    }

    val handleCheckoutClick: () -> Unit = {
        if (uiState.cartItems.isEmpty()) {
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.checkout_err_empty_cart))
            }
        } else if (onProceedToCheckout != null) {
            onProceedToCheckout()
        } else {
            showCheckoutDialog = true
        }
    }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUserMessage()
        }
    }
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearErrorMessage()
        }
    }

    Scaffold(
            containerColor = KharisBackground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                KharisGradientHeader(
                        title = stringResource(R.string.nav_pos).uppercase(),
                        action =
                                currentUser?.let { user ->
                                    {
                                        Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = Color.White.copy(alpha = 0.22f)
                                        ) {
                                            Row(
                                                    modifier =
                                                            Modifier.padding(
                                                                    horizontal = 10.dp,
                                                                    vertical = 6.dp
                                                            ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement =
                                                            Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                        imageVector = Icons.Default.Person,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                        text = user.name,
                                                        style =
                                                                MaterialTheme.typography
                                                                        .labelMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                },
                        bottomContent =
                                if (!isLandscape) {
                                    {
                                        PosSearchAndScanRow(
                                                barcodeInputText = barcodeInputText,
                                                onBarcodeInputChanged = { barcodeInputText = it },
                                                barcodeFocusRequester = barcodeFocusRequester,
                                                onBarcodeSubmit = handleBarcodeSubmit,
                                                onOpenCameraScanner = { showCameraScanner = true },
                                                searchQuery = uiState.searchQuery,
                                                onSearchChanged = {
                                                    viewModel.onSearchQueryChanged(it)
                                                }
                                        )
                                    }
                                } else {
                                    null
                                }
                )
            },
            modifier =
                    Modifier.interceptBarcodeKeyEvents { scannedCode ->
                        viewModel.onBarcodeScanned(scannedCode)
                    }
    ) { paddingValues ->
        if (isLandscape) {
            Row(
                    modifier = Modifier.fillMaxSize().padding(paddingValues).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(0.56f).fillMaxHeight()) {
                    PosSearchAndScanRow(
                            barcodeInputText = barcodeInputText,
                            onBarcodeInputChanged = { barcodeInputText = it },
                            barcodeFocusRequester = barcodeFocusRequester,
                            onBarcodeSubmit = handleBarcodeSubmit,
                            onOpenCameraScanner = { showCameraScanner = true },
                            searchQuery = uiState.searchQuery,
                            onSearchChanged = { viewModel.onSearchQueryChanged(it) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CatalogGridSection(
                            uiState = uiState,
                            onCategorySelected = { viewModel.onCategorySelected(it) },
                            onProductClick = { product -> viewModel.addToCart(product) }
                    )
                }

                KharisCard(
                        modifier = Modifier.weight(0.44f).fillMaxHeight(),
                        cornerRadius = 18.dp,
                        elevation = 3.dp
                ) {
                    CartSection(
                            uiState = uiState,
                            onUpdateQuantity = { id, delta -> viewModel.updateQuantity(id, delta) },
                            onRemoveItem = { id -> viewModel.removeItem(id) },
                            onClearCartClick = { showClearCartConfirmation = true },
                            onCheckoutClick = handleCheckoutClick
                    )
                }
            }
        } else {
            Column(
                    modifier =
                            Modifier.fillMaxSize()
                                    .padding(paddingValues)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Box(modifier = Modifier.weight(0.54f)) {
                    CatalogGridSection(
                            uiState = uiState,
                            onCategorySelected = { viewModel.onCategorySelected(it) },
                            onProductClick = { product -> viewModel.addToCart(product) }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                KharisCard(
                        modifier = Modifier.weight(0.46f).fillMaxWidth(),
                        cornerRadius = 20.dp,
                        elevation = 4.dp
                ) {
                    CartSection(
                            uiState = uiState,
                            onUpdateQuantity = { id, delta -> viewModel.updateQuantity(id, delta) },
                            onRemoveItem = { id -> viewModel.removeItem(id) },
                            onClearCartClick = { showClearCartConfirmation = true },
                            onCheckoutClick = handleCheckoutClick
                    )
                }
            }
        }
    }

    if (showCheckoutDialog) {
        CheckoutDialog(
                totalAmount = uiState.totalAmount,
                qrisBank = storeSettings?.qrisBank,
                qrisOwnerName = storeSettings?.qrisOwnerName,
                qrisImageFilename = storeSettings?.qrisImage,
                debtorSuggestions = debtorSuggestions,
                isSubmitting = uiState.isSubmitting,
                onDismissRequest = { showCheckoutDialog = false },
                onConfirmCheckout = { method, paidAmount, customerName, note ->
                    viewModel.completeCheckout(
                            method = method,
                            paidAmount = paidAmount,
                            customerName = customerName,
                            note = note,
                            onSuccess = { showCheckoutDialog = false }
                    )
                }
        )
    }

    completedReceipt?.let { receipt ->
        ReceiptDialog(receipt = receipt, onDismiss = { viewModel.dismissCompletedReceipt() })
    }

    if (showClearCartConfirmation) {
        AlertDialog(
                onDismissRequest = { showClearCartConfirmation = false },
                containerColor = KharisSurface,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                            text = stringResource(R.string.pos_cart_clear_confirm_title),
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                },
                text = {
                    Text(
                            text = stringResource(R.string.pos_cart_clear_confirm_desc),
                            color = KharisTextSecondary
                    )
                },
                confirmButton = {
                    Button(
                            onClick = {
                                viewModel.clearCart()
                                showClearCartConfirmation = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KharisRed)
                    ) {
                        Text(stringResource(R.string.pos_cart_clear), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearCartConfirmation = false }) {
                        Text(
                                text = stringResource(R.string.dialog_btn_cancel),
                                color = KharisTextSecondary,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                }
        )
    }

    if (showCameraScanner) {
        CameraBarcodeScannerDialog(
                onBarcodeScanned = { scannedCode ->
                    showCameraScanner = false
                    viewModel.onBarcodeScanned(scannedCode)
                },
                onDismiss = { showCameraScanner = false }
        )
    }
}

@Composable
private fun PosSearchAndScanRow(
        barcodeInputText: String,
        onBarcodeInputChanged: (String) -> Unit,
        barcodeFocusRequester: FocusRequester,
        onBarcodeSubmit: (String) -> Unit,
        onOpenCameraScanner: () -> Unit,
        searchQuery: String,
        onSearchChanged: (String) -> Unit
) {
    val fieldColors =
            OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = KharisSurface,
                    unfocusedContainerColor = KharisSurface,
                    focusedBorderColor = KharisCyanDark,
                    unfocusedBorderColor = KharisBorder,
                    focusedTextColor = KharisTextPrimary,
                    unfocusedTextColor = KharisTextPrimary
            )

    Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
                value = barcodeInputText,
                onValueChange = { input ->
                    if (input.endsWith("\n") || input.endsWith("\r")) {
                        val scanned = input.trim()
                        if (scanned.isNotEmpty()) {
                            onBarcodeSubmit(scanned)
                        }
                    } else {
                        onBarcodeInputChanged(input)
                    }
                },
                placeholder = {
                    Text(
                            text = stringResource(R.string.pos_barcode_input_hint),
                            color = KharisTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = null,
                            tint = KharisTextSecondary
                    )
                },
                trailingIcon = {
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 4.dp)
                    ) {
                        if (barcodeInputText.isNotBlank()) {
                            IconButton(
                                    onClick = { onBarcodeSubmit(barcodeInputText.trim()) },
                                    modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Tambah Barcode",
                                        tint = KharisGreen,
                                        modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Surface(
                                onClick = onOpenCameraScanner,
                                shape = RoundedCornerShape(10.dp),
                                color = KharisCyanSoft,
                                modifier = Modifier.size(34.dp).testTag("btn_pos_camera_scan")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription =
                                                stringResource(R.string.scanner_open_camera_cd),
                                        tint = KharisCyanDark,
                                        modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                },
                singleLine = true,
                keyboardOptions =
                        KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = ImeAction.Done
                        ),
                keyboardActions =
                        KeyboardActions(
                                onDone = {
                                    val code = barcodeInputText.trim()
                                    if (code.isNotEmpty()) {
                                        onBarcodeSubmit(code)
                                    }
                                }
                        ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier =
                        Modifier.weight(1f)
                                .focusRequester(barcodeFocusRequester)
                                .testTag("input_barcode_scanner")
        )

        OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChanged,
                placeholder = {
                    Text(
                            text = stringResource(R.string.pos_search_hint),
                            color = KharisTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = KharisTextSecondary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChanged("") }) {
                            Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = KharisTextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f).testTag("input_pos_search")
        )
    }
}

@Composable
private fun CatalogGridSection(
        uiState: PosUiState,
        onCategorySelected: (Long?) -> Unit,
        onProductClick: (ProductEntity) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
            KharisFilterPill(
                    label = stringResource(R.string.pos_tab_all),
                    selected = uiState.selectedCategoryId == null,
                    onClick = { onCategorySelected(null) },
                    modifier = Modifier.testTag("pos_chip_cat_all")
            )

            uiState.categories.forEach { category ->
                KharisFilterPill(
                        label = category.name,
                        selected = uiState.selectedCategoryId == category.categoryId,
                        onClick = { onCategorySelected(category.categoryId) },
                        modifier = Modifier.testTag("pos_chip_cat_${category.categoryId}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.catalogProducts.isEmpty()) {
            Box(
                    modifier = Modifier.fillMaxSize().testTag("pos_empty_catalog"),
                    contentAlignment = Alignment.Center
            ) {
                Text(
                        text = stringResource(R.string.pos_catalog_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharisTextSecondary
                )
            }
        } else {
            LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 148.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
            ) {
                items(items = uiState.catalogProducts, key = { it.productId }) { product ->
                    PosProductGridCard(product = product, onClick = { onProductClick(product) })
                }
            }
        }
    }
}

@Composable
private fun PosProductGridCard(product: ProductEntity, onClick: () -> Unit) {
    val context = LocalContext.current
    val isOutOfStock = product.stock <= 0

    val imageFile =
            remember(product.photo) {
                if (!product.photo.isNullOrBlank()) {
                    ImageStorageManager.getImageFile(context, product.photo)
                } else {
                    null
                }
            }

    KharisCard(
            modifier =
                    Modifier.fillMaxWidth()
                            .testTag("pos_card_${product.productId}")
                            .then(
                                    if (!isOutOfStock) {
                                        Modifier.clickable(onClick = onClick)
                                    } else {
                                        Modifier
                                    }
                            ),
            cornerRadius = 16.dp,
            containerColor = if (isOutOfStock) KharisSurface.copy(alpha = 0.78f) else KharisSurface,
            elevation = if (isOutOfStock) 1.dp else 2.dp
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                    modifier =
                            Modifier.fillMaxWidth()
                                    .height(80.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(KharisSurfaceVariant),
                    contentAlignment = Alignment.Center
            ) {
                if (imageFile != null && imageFile.exists()) {
                    AsyncImage(
                            model =
                                    ImageRequest.Builder(context)
                                            .data(imageFile)
                                            .crossfade(true)
                                            .build(),
                            contentDescription = product.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = KharisTextMuted,
                            modifier = Modifier.size(30.dp)
                    )
                }

                if (isOutOfStock) {
                    Surface(
                            color = KharisRed,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                    ) {
                        Text(
                                text = stringResource(R.string.pos_catalog_out_of_stock),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isOutOfStock) KharisTextMuted else KharisTextPrimary
            )

            Text(
                    text = stringResource(R.string.pos_item_stock_info, product.stock),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOutOfStock) KharisRed else KharisTextSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                        text = product.price.toRupiah(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isOutOfStock) KharisTextMuted else KharisGreen
                )

                Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isOutOfStock) KharisSurfaceVariant else KharisCyanSoft,
                        modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                                imageVector =
                                        if (isOutOfStock) Icons.Default.Block
                                        else Icons.Default.Add,
                                contentDescription = null,
                                tint = if (isOutOfStock) KharisTextMuted else KharisCyanDark,
                                modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartSection(
        uiState: PosUiState,
        onUpdateQuantity: (productId: Long, delta: Int) -> Unit,
        onRemoveItem: (productId: Long) -> Unit,
        onClearCartClick: () -> Unit,
        onCheckoutClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = KharisCyanSoft,
                        modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = null,
                                tint = KharisCyanDark,
                                modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                        text = stringResource(R.string.pos_cart_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                )
                if (uiState.totalItemCount > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(shape = CircleShape, color = KharisCyanSoft) {
                        Text(
                                text =
                                        stringResource(
                                                R.string.pos_cart_items_count,
                                                uiState.totalItemCount
                                        ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = KharisCyanDark,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (uiState.cartItems.isNotEmpty()) {
                TextButton(
                        onClick = onClearCartClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = KharisRed),
                        modifier = Modifier.height(32.dp).testTag("btn_clear_cart")
                ) {
                    Text(
                            text = stringResource(R.string.pos_cart_clear),
                            maxLines = 1,
                            softWrap = false,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        HorizontalDivider(color = KharisBorder, modifier = Modifier.padding(vertical = 8.dp))

        if (uiState.cartItems.isEmpty()) {
            Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("pos_empty_cart"),
                    contentAlignment = Alignment.Center
            ) {
                Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(8.dp)
                ) {
                    Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = KharisTextMuted,
                            modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                            text = stringResource(R.string.pos_cart_empty_title),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = KharisTextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().testTag("pos_cart_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = uiState.cartItems, key = { it.product.productId }) { item ->
                    CartItemRow(
                            item = item,
                            onUpdateQuantity = onUpdateQuantity,
                            onRemoveItem = onRemoveItem
                    )
                }
            }
        }

        HorizontalDivider(color = KharisBorder, modifier = Modifier.padding(vertical = 8.dp))

        Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                        text = stringResource(R.string.pos_cart_total).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = KharisTextSecondary
                )
                Text(
                        text = uiState.totalAmount.toRupiah(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = KharisTextPrimary,
                        modifier = Modifier.testTag("text_cart_total")
                )
            }

            KharisPrimaryButton(
                    text = stringResource(R.string.pos_btn_checkout),
                    onClick = onCheckoutClick,
                    enabled = uiState.cartItems.isNotEmpty(),
                    leadingIcon = {
                        Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                        )
                    },
                    modifier = Modifier.height(46.dp).testTag("btn_pos_checkout")
            )
        }
    }
}

@Composable
private fun CartItemRow(
        item: CartItemUiModel,
        onUpdateQuantity: (productId: Long, delta: Int) -> Unit,
        onRemoveItem: (productId: Long) -> Unit
) {
    Surface(
            modifier = Modifier.fillMaxWidth().testTag("cart_item_${item.product.productId}"),
            shape = RoundedCornerShape(12.dp),
            color = KharisBackground,
            border = BorderStroke(1.dp, KharisBorder)
    ) {
        Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                        text = item.product.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                )
                Text(
                        text = "${item.unitPrice.toRupiah()} = ${item.subtotal.toRupiah()}",
                        style = MaterialTheme.typography.labelMedium,
                        color = KharisGreen,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("subtotal_${item.product.productId}")
                )
            }

            Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = KharisSurface,
                        border = BorderStroke(1.dp, KharisBorder)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                                onClick = { onUpdateQuantity(item.product.productId, -1) },
                                modifier =
                                        Modifier.size(30.dp)
                                                .testTag("btn_decrement_${item.product.productId}")
                        ) {
                            Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Kurang",
                                    tint = KharisTextPrimary,
                                    modifier = Modifier.size(16.dp)
                            )
                        }

                        Text(
                                text = item.quantity.toString(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary,
                                modifier =
                                        Modifier.padding(horizontal = 6.dp)
                                                .testTag("qty_text_${item.product.productId}")
                        )

                        IconButton(
                                onClick = { onUpdateQuantity(item.product.productId, 1) },
                                enabled = item.quantity < item.maxAvailableStock,
                                modifier =
                                        Modifier.size(30.dp)
                                                .testTag("btn_increment_${item.product.productId}")
                        ) {
                            Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Tambah",
                                    tint =
                                            if (item.quantity < item.maxAvailableStock)
                                                    KharisCyanStart
                                            else KharisTextMuted,
                                    modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Surface(
                        onClick = { onRemoveItem(item.product.productId) },
                        shape = RoundedCornerShape(8.dp),
                        color = KharisRedContainer.copy(alpha = 0.7f),
                        modifier =
                                Modifier.size(30.dp).testTag("btn_remove_${item.product.productId}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Hapus",
                                tint = KharisRed,
                                modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
