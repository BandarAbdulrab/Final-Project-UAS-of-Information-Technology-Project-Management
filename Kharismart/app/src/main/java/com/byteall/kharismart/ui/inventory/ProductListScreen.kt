package com.byteall.kharismart.ui.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.byteall.kharismart.R
import com.byteall.kharismart.data.repository.StockStatus
import com.byteall.kharismart.di.appViewModel
import com.byteall.kharismart.ui.common.KharisCard
import com.byteall.kharismart.ui.common.KharisFilterPill
import com.byteall.kharismart.ui.common.KharisGradientHeader
import com.byteall.kharismart.ui.common.KharisSearchBar
import com.byteall.kharismart.ui.common.KharisStatusPill
import com.byteall.kharismart.ui.theme.KharisAmberContainer
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisGoldBadgeBg
import com.byteall.kharismart.ui.theme.KharisGoldBadgeText
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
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
import com.byteall.kharismart.util.image.ImageStorageManager

@Composable
fun ProductListScreen(
        viewModel: InventoryViewModel = appViewModel { container ->
            InventoryViewModel(
                    inventoryRepository = container.inventoryRepository,
                    settingsRepository = container.settingsRepository
            )
        }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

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
                        title = stringResource(R.string.nav_inventory).uppercase(),
                        bottomContent = {
                            KharisSearchBar(
                                    value = uiState.searchQuery,
                                    onValueChange = { viewModel.setSearchQuery(it) },
                                    placeholder = stringResource(R.string.inventory_search_hint),
                                    modifier = Modifier.testTag("input_inventory_search")
                            )
                        }
                )
            },
            floatingActionButton = {
                if (uiState.isAdmin) {
                    FloatingActionButton(
                            onClick = { viewModel.openAddProductDialog() },
                            shape = RoundedCornerShape(16.dp),
                            containerColor = KharisGreen,
                            contentColor = Color.White,
                            modifier = Modifier.testTag("fab_add_product")
                    ) {
                        Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription =
                                        stringResource(R.string.inventory_btn_add_product),
                                modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
    ) { paddingValues ->
        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .padding(paddingValues)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                        onClick = { viewModel.toggleLowStockFilter() },
                        shape = RoundedCornerShape(10.dp),
                        color = if (uiState.lowStockFilter) KharisRed else KharisSurface,
                        border =
                                if (uiState.lowStockFilter) null
                                else BorderStroke(1.dp, KharisBorder),
                        shadowElevation = if (uiState.lowStockFilter) 2.dp else 1.dp,
                        modifier = Modifier.testTag("chip_low_stock_filter")
                ) {
                    Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                tint = if (uiState.lowStockFilter) Color.White else KharisRed,
                                modifier = Modifier.size(16.dp)
                        )
                        Text(
                                text = stringResource(R.string.inventory_filter_low_stock),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight =
                                        if (uiState.lowStockFilter) FontWeight.Bold
                                        else FontWeight.Medium,
                                color =
                                        if (uiState.lowStockFilter) Color.White
                                        else KharisTextPrimary,
                                maxLines = 1,
                                softWrap = false
                        )
                    }
                }

                KharisFilterPill(
                        label = stringResource(R.string.inventory_filter_all),
                        selected = uiState.selectedCategoryId == null,
                        onClick = { viewModel.selectCategory(null) },
                        modifier = Modifier.testTag("chip_cat_all")
                )

                uiState.categories.forEach { category ->
                    KharisFilterPill(
                            label = category.name,
                            selected = uiState.selectedCategoryId == category.categoryId,
                            onClick = { viewModel.selectCategory(category.categoryId) },
                            modifier = Modifier.testTag("chip_cat_${category.categoryId}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading && uiState.products.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = KharisGreen)
                }
            } else if (uiState.products.isEmpty()) {
                Box(
                        modifier = Modifier.fillMaxSize().testTag("inventory_empty_view"),
                        contentAlignment = Alignment.Center
                ) {
                    Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                                imageVector = Icons.Default.Inventory,
                                contentDescription = null,
                                tint = KharisTextMuted,
                                modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                                text = stringResource(R.string.inventory_empty_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                text = stringResource(R.string.inventory_empty_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = KharisTextSecondary
                        )
                        if (uiState.lowStockFilter ||
                                        uiState.searchQuery.isNotEmpty() ||
                                        uiState.selectedCategoryId != null
                        ) {
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                    onClick = {
                                        viewModel.setSearchQuery("")
                                        viewModel.selectCategory(null)
                                        if (uiState.lowStockFilter) viewModel.toggleLowStockFilter()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, KharisBorder)
                            ) {
                                Text(
                                        text = stringResource(R.string.inventory_btn_reset_filter),
                                        color = KharisTextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        contentPadding = PaddingValues(bottom = 84.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                ) {
                    items(items = uiState.products, key = { it.product.productId }) { item ->
                        ProductItemCard(
                                item = item,
                                isAdmin = uiState.isAdmin,
                                onEditClick = { viewModel.openEditProductDialog(item.product) },
                                onRestockClick = { viewModel.openRestockDialog(item.product) },
                                onOpnameClick = { viewModel.openStockOpnameDialog(item.product) }
                        )
                    }
                }
            }
        }
    }

    when (val dialog = uiState.dialogState) {
        is InventoryDialogState.AddProduct -> {
            AddEditProductDialog(
                    initialProduct = null,
                    categories = uiState.categories,
                    defaultMinStock = uiState.defaultMinStock,
                    isAdmin = uiState.isAdmin,
                    onDismiss = { viewModel.dismissDialog() },
                    onSaveProduct = { product -> viewModel.saveProduct(product) },
                    onAddNewCategory = { viewModel.openAddCategoryDialog() }
            )
        }
        is InventoryDialogState.EditProduct -> {
            AddEditProductDialog(
                    initialProduct = dialog.product,
                    categories = uiState.categories,
                    defaultMinStock = uiState.defaultMinStock,
                    isAdmin = uiState.isAdmin,
                    onDismiss = { viewModel.dismissDialog() },
                    onSaveProduct = { product -> viewModel.saveProduct(product) },
                    onAddNewCategory = { viewModel.openAddCategoryDialog() }
            )
        }
        is InventoryDialogState.Restock -> {
            RestockDialog(
                    product = dialog.product,
                    onDismiss = { viewModel.dismissDialog() },
                    onConfirmRestock = { qty, unitCost, updateCostPrice ->
                        viewModel.restockProduct(
                                dialog.product.productId,
                                qty,
                                unitCost,
                                updateCostPrice
                        )
                    }
            )
        }
        is InventoryDialogState.StockOpname -> {
            StockOpnameDialog(
                    product = dialog.product,
                    onDismiss = { viewModel.dismissDialog() },
                    onConfirmAdjustment = { countedStock, reason ->
                        viewModel.adjustStock(dialog.product.productId, countedStock, reason)
                    }
            )
        }
        is InventoryDialogState.AddCategory -> {
            AddCategoryDialog(
                    onDismiss = { viewModel.openAddProductDialog() },
                    onSaveCategory = { name -> viewModel.addCategory(name) }
            )
        }
        InventoryDialogState.None -> Unit
    }
}

@Composable
private fun ProductItemCard(
        item: ProductCardUiModel,
        isAdmin: Boolean,
        onEditClick: () -> Unit,
        onRestockClick: () -> Unit,
        onOpnameClick: () -> Unit
) {
    val context = LocalContext.current
    val product = item.product

    val imageFile =
            remember(product.photo) {
                if (!product.photo.isNullOrBlank()) {
                    ImageStorageManager.getImageFile(context, product.photo)
                } else {
                    null
                }
            }

    KharisCard(
            modifier = Modifier.fillMaxWidth().testTag("card_product_${product.productId}"),
            cornerRadius = 16.dp,
            elevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Square Product Thumbnail (Figma Style)
                Box(
                        modifier =
                                Modifier.size(76.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(KharisSurfaceVariant)
                                        .border(1.dp, KharisBorder, RoundedCornerShape(12.dp)),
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
                }

                Column(modifier = Modifier.weight(1f)) {
                    // Top Row: Gold Category Badge + Barcode on left, Status Pill on right
                    Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = KharisGoldBadgeBg) {
                                Text(
                                        text = item.categoryName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = KharisGoldBadgeText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier =
                                                Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }

                            product.barcode?.let { code ->
                                Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Icon(
                                            imageVector = Icons.Default.QrCode,
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp),
                                            tint = KharisTextSecondary
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                            text = code,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KharisTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))
                        StockStatusPill(status = item.stockStatus)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Middle Row: Product Name on left, Stok: X on right
                    Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                                text =
                                        stringResource(
                                                R.string.inventory_stock_count,
                                                product.stock
                                        ),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Price Row: Emerald Selling Price + Muted Modal (Admin only)
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                                text = product.price.toRupiah(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = KharisGreen
                        )

                        if (isAdmin) {
                            Text(
                                    text = "Modal: ${product.costPrice.toRupiah()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KharisTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                            onClick = onRestockClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, KharisBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier =
                                    Modifier.weight(1f)
                                            .height(36.dp)
                                            .testTag("btn_item_restock_${product.productId}")
                    ) {
                        Text(
                                text = "+ ${stringResource(R.string.inventory_btn_restock)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisGreen,
                                maxLines = 1,
                                softWrap = false
                        )
                    }

                    OutlinedButton(
                            onClick = onOpnameClick,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, KharisBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier =
                                    Modifier.weight(1f)
                                            .height(36.dp)
                                            .testTag("btn_item_opname_${product.productId}")
                    ) {
                        Text(
                                text = stringResource(R.string.inventory_btn_opname),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisGreen,
                                maxLines = 1,
                                softWrap = false
                        )
                    }

                    IconButton(
                            onClick = onEditClick,
                            modifier =
                                    Modifier.size(36.dp)
                                            .testTag("btn_item_edit_${product.productId}")
                    ) {
                        Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.inventory_btn_edit),
                                tint = KharisGreen,
                                modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StockStatusPill(status: StockStatus) {
    val (labelRes, containerColor, contentColor) =
            when (status) {
                StockStatus.SAFE ->
                        Triple(
                                R.string.inventory_status_safe,
                                KharisGreenContainer,
                                KharisOnGreenContainer
                        )
                StockStatus.LOW ->
                        Triple(
                                R.string.inventory_status_low,
                                KharisAmberContainer,
                                KharisOnAmberContainer
                        )
                StockStatus.OUT ->
                        Triple(
                                R.string.inventory_status_out,
                                KharisRedContainer,
                                KharisOnRedContainer
                        )
            }

    KharisStatusPill(
            text = stringResource(labelRes),
            containerColor = containerColor,
            contentColor = contentColor,
            showDot = true,
            borderColor = contentColor.copy(alpha = 0.25f),
            modifier = Modifier.testTag("stock_status_pill_${status.name}")
    )
}
