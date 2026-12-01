package com.byteall.kharismart.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.byteall.kharismart.R
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisBrown
import com.byteall.kharismart.ui.theme.KharisCyanEnd
import com.byteall.kharismart.ui.theme.KharisCyanMid
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGold
import com.byteall.kharismart.ui.theme.KharisGoldText
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisInputBg
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisTextMuted
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary

/**
 * Provides a callback to open the portrait ModalNavigationDrawer from inside any screen's
 * KharisGradientHeader without changing screen composable signatures or breaking UI tests. Null on
 * tablet landscape (where NavigationRail is always visible) or in isolated tests.
 */
val LocalOpenDrawer = compositionLocalOf<(() -> Unit)?> { null }

val KharisHeaderGradient =
        Brush.verticalGradient(colors = listOf(KharisCyanStart, KharisCyanMid, KharisCyanEnd))

@Composable
fun KharisGradientHeader(
        title: String,
        modifier: Modifier = Modifier,
        subtitle: String? = null,
        action: (@Composable () -> Unit)? = null,
        bottomContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val openDrawer = LocalOpenDrawer.current

    Box(
            modifier =
                    modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                            .background(KharisHeaderGradient)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (openDrawer != null) {
                    Surface(
                            onClick = openDrawer,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription =
                                            stringResource(R.string.nav_open_drawer_cd),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (action != null) {
                    action()
                }
            }

            if (bottomContent != null) {
                Spacer(modifier = Modifier.height(12.dp))
                bottomContent()
            }
        }
    }
}

@Composable
fun KharisCard(
        modifier: Modifier = Modifier,
        cornerRadius: Dp = 16.dp,
        containerColor: Color = KharisSurface,
        borderColor: Color = KharisBorder,
        elevation: Dp = 2.dp,
        content: @Composable ColumnScope.() -> Unit
) {
    Card(
            modifier = modifier,
            shape = RoundedCornerShape(cornerRadius),
            colors = CardDefaults.cardColors(containerColor = containerColor),
            border = BorderStroke(1.dp, borderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            content = content
    )
}

@Composable
fun KharisSearchBar(
        value: String,
        onValueChange: (String) -> Unit,
        placeholder: String,
        modifier: Modifier = Modifier
) {
    OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                        text = placeholder,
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
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }) {
                        Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.debt_search_clear_cd),
                                tint = KharisTextSecondary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors =
                    OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = KharisSurface,
                            unfocusedContainerColor = KharisSurface,
                            focusedBorderColor = KharisCyanStart,
                            unfocusedBorderColor = KharisBorder,
                            focusedTextColor = KharisTextPrimary,
                            unfocusedTextColor = KharisTextPrimary
                    ),
            modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun KharisFilterPill(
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
            shadowElevation = if (selected) 3.dp else 1.dp,
            modifier = modifier
    ) {
        Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) KharisGoldText else KharisTextPrimary,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
fun KharisStatusPill(
        text: String,
        containerColor: Color,
        contentColor: Color,
        modifier: Modifier = Modifier,
        showDot: Boolean = false,
        borderColor: Color? = null
) {
    Surface(
            shape = RoundedCornerShape(8.dp),
            color = containerColor,
            border = borderColor?.let { BorderStroke(1.dp, it) },
            modifier = modifier
    ) {
        Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showDot) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(contentColor))
            }
            Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false
            )
        }
    }
}

@Composable
fun KharisPrimaryButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        containerColor: Color = KharisGreen,
        contentColor: Color = Color.White,
        contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        leadingIcon: (@Composable () -> Unit)? = null
) {
    Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors =
                    ButtonDefaults.buttonColors(
                            containerColor = containerColor,
                            contentColor = contentColor,
                            disabledContainerColor = KharisBorder,
                            disabledContentColor = KharisTextMuted
                    ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            contentPadding = contentPadding,
            modifier = modifier
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
        )
    }
}

@Composable
fun KharisGoldButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        leadingIcon: (@Composable () -> Unit)? = null
) {
    KharisPrimaryButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            containerColor = KharisGold,
            contentColor = Color.White,
            leadingIcon = leadingIcon
    )
}

@Composable
fun KharisDangerButton(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        leadingIcon: (@Composable () -> Unit)? = null
) {
    KharisPrimaryButton(
            text = text,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            containerColor = KharisRed,
            contentColor = Color.White,
            leadingIcon = leadingIcon
    )
}

@Composable
fun kharisInputColors() =
        OutlinedTextFieldDefaults.colors(
                focusedContainerColor = KharisInputBg,
                unfocusedContainerColor = KharisInputBg,
                disabledContainerColor = KharisInputBg.copy(alpha = 0.6f),
                focusedBorderColor = KharisCyanStart,
                unfocusedBorderColor = KharisBorder,
                disabledBorderColor = KharisBorder.copy(alpha = 0.6f),
                focusedTextColor = KharisTextPrimary,
                unfocusedTextColor = KharisTextPrimary,
                focusedLabelColor = KharisCyanStart,
                unfocusedLabelColor = KharisTextSecondary
        )
