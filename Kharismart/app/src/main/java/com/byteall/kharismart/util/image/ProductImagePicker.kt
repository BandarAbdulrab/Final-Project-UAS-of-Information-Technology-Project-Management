package com.byteall.kharismart.util.image

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.byteall.kharismart.R
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisSurfaceVariant
import com.byteall.kharismart.ui.theme.KharisTextMuted
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProductImagePicker(
        photoFilename: String?,
        onPhotoChanged: (String?) -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    val imageFile =
            remember(photoFilename) {
                if (!photoFilename.isNullOrBlank()) {
                    ImageStorageManager.getImageFile(context, photoFilename)
                } else {
                    null
                }
            }

    val photoPickerLauncher =
            rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia()
            ) { uri: Uri? ->
                if (uri != null) {
                    coroutineScope.launch {
                        isLoading = true
                        val newFilename =
                                withContext(Dispatchers.IO) {
                                    val saved = ImageStorageManager.saveImageFromUri(context, uri)
                                    if (saved != null && !photoFilename.isNullOrBlank()) {
                                        ImageStorageManager.deleteImageFile(context, photoFilename)
                                    }
                                    saved
                                }
                        isLoading = false
                        if (newFilename != null) {
                            onPhotoChanged(newFilename)
                        }
                    }
                }
            }

    Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = KharisSurface,
            border = BorderStroke(1.dp, KharisBorder),
            shadowElevation = 1.dp
    ) {
        Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                    modifier =
                            Modifier.size(104.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(KharisSurfaceVariant)
                                    .border(
                                            BorderStroke(1.dp, KharisBorder),
                                            RoundedCornerShape(14.dp)
                                    )
                                    .testTag("product_image_preview_box"),
                    contentAlignment = Alignment.Center
            ) {
                if (imageFile != null && imageFile.exists()) {
                    AsyncImage(
                            model =
                                    ImageRequest.Builder(context)
                                            .data(imageFile)
                                            .crossfade(true)
                                            .build(),
                            contentDescription = stringResource(R.string.product_photo_description),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().testTag("product_async_image")
                    )
                } else {
                    Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(8.dp).testTag("product_image_placeholder")
                    ) {
                        Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription =
                                        stringResource(R.string.product_photo_placeholder),
                                tint = KharisTextMuted,
                                modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                                text = stringResource(R.string.product_photo_no_image),
                                style = MaterialTheme.typography.labelSmall,
                                color = KharisTextSecondary,
                                textAlign = TextAlign.Center
                        )
                    }
                }

                if (isLoading) {
                    Box(
                            modifier =
                                    Modifier.fillMaxSize()
                                            .background(KharisSurface.copy(alpha = 0.75f)),
                            contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                                color = KharisGreen,
                                modifier =
                                        Modifier.size(30.dp)
                                                .testTag("product_image_loading_indicator")
                        )
                    }
                }
            }

            Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                    PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                            )
                        },
                        enabled = enabled && !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = KharisGreen,
                                        contentColor = Color.White
                                ),
                        modifier = Modifier.fillMaxWidth().testTag("btn_pick_photo")
                ) {
                    Icon(
                            imageVector =
                                    if (photoFilename != null) Icons.Default.Edit
                                    else Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                            text =
                                    if (photoFilename != null) {
                                        stringResource(R.string.product_photo_change)
                                    } else {
                                        stringResource(R.string.product_photo_select)
                                    },
                            fontWeight = FontWeight.Bold
                    )
                }

                if (photoFilename != null) {
                    OutlinedButton(
                            onClick = {
                                coroutineScope.launch {
                                    isLoading = true
                                    withContext(Dispatchers.IO) {
                                        ImageStorageManager.deleteImageFile(context, photoFilename)
                                    }
                                    isLoading = false
                                    onPhotoChanged(null)
                                }
                            },
                            enabled = enabled && !isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = KharisRed),
                            border = BorderStroke(1.dp, KharisRed.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth().testTag("btn_delete_photo")
                    ) {
                        Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                                text = stringResource(R.string.product_photo_delete),
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                        text = stringResource(R.string.product_photo_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = KharisTextSecondary
                )
            }
        }
    }
}
