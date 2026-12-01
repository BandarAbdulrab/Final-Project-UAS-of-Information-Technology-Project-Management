package com.byteall.kharismart.ui.users

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.Role
import com.byteall.kharismart.data.local.entity.UserEntity
import com.byteall.kharismart.di.appViewModel
import com.byteall.kharismart.ui.common.KharisCard
import com.byteall.kharismart.ui.common.KharisFilterPill
import com.byteall.kharismart.ui.common.KharisGradientHeader
import com.byteall.kharismart.ui.common.KharisPrimaryButton
import com.byteall.kharismart.ui.common.kharisInputColors
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisBrown
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGoldText
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
import com.byteall.kharismart.ui.theme.KharisGreenDark
import com.byteall.kharismart.ui.theme.KharisOnGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisSurfaceVariant
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary

@Composable
fun UserManagementScreen(
        viewModel: UserManagementViewModel = appViewModel { container ->
            UserManagementViewModel(container.userRepository)
        }
) {
    val users by viewModel.users.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UserManagementContent(
            users = users,
            uiState = uiState,
            onOpenAddDialog = viewModel::openAddDialog,
            onCloseAddDialog = viewModel::closeAddDialog,
            onAddNameChange = viewModel::updateAddName,
            onAddUsernameChange = viewModel::updateAddUsername,
            onAddPinChange = viewModel::updateAddPin,
            onAddConfirmPinChange = viewModel::updateAddConfirmPin,
            onAddRoleChange = viewModel::updateAddRole,
            onSubmitAddUser = viewModel::submitAddUser,
            onOpenResetPinDialog = viewModel::openResetPinDialog,
            onCloseResetPinDialog = viewModel::closeResetPinDialog,
            onResetNewPinChange = viewModel::updateResetNewPin,
            onResetConfirmPinChange = viewModel::updateResetConfirmPin,
            onSubmitResetPin = viewModel::submitResetPin,
            onRequestToggleStatus = viewModel::requestToggleUserStatus,
            onConfirmToggleStatus = viewModel::confirmToggleUserStatus,
            onCancelToggleStatus = viewModel::cancelToggleUserStatus,
            onDismissBanner = viewModel::dismissBanner
    )
}

@Composable
fun UserManagementContent(
        users: List<UserEntity>,
        uiState: UserManagementUiState,
        onOpenAddDialog: () -> Unit,
        onCloseAddDialog: () -> Unit,
        onAddNameChange: (String) -> Unit,
        onAddUsernameChange: (String) -> Unit,
        onAddPinChange: (String) -> Unit,
        onAddConfirmPinChange: (String) -> Unit,
        onAddRoleChange: (String) -> Unit,
        onSubmitAddUser: () -> Unit,
        onOpenResetPinDialog: (UserEntity) -> Unit,
        onCloseResetPinDialog: () -> Unit,
        onResetNewPinChange: (String) -> Unit,
        onResetConfirmPinChange: (String) -> Unit,
        onSubmitResetPin: () -> Unit,
        onRequestToggleStatus: (UserEntity) -> Unit,
        onConfirmToggleStatus: () -> Unit,
        onCancelToggleStatus: () -> Unit,
        onDismissBanner: () -> Unit
) {
    val activeCount = users.count { it.status == 1 }
    val activeAdminCount = users.count { it.status == 1 && it.role == Role.ADMIN }

    Scaffold(
            containerColor = KharisBackground,
            topBar = {
                KharisGradientHeader(
                        title = stringResource(R.string.users_title),
                        subtitle = stringResource(R.string.users_subtitle),
                        action = {
                            KharisPrimaryButton(
                                    text = stringResource(R.string.users_add_button),
                                    onClick = onOpenAddDialog,
                                    contentPadding =
                                            PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                )
            }
    ) { paddingValues ->
        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .padding(paddingValues)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Figma Brown Summary Badges Row
            Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryBadge(text = stringResource(R.string.users_summary_total, users.size))
                SummaryBadge(text = stringResource(R.string.users_summary_active, activeCount))
                SummaryBadge(text = stringResource(R.string.users_summary_admins, activeAdminCount))
            }

            uiState.bannerMessage?.let { message ->
                UserStatusBanner(
                        message = resolveUserMessage(message),
                        isError =
                                when (message) {
                                    is UserUiMessage.Plain -> message.isError
                                    is UserUiMessage.Resource -> message.isError
                                },
                        onDismiss = onDismissBanner
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
                val isWideTable = maxWidth >= 600.dp

                if (users.isEmpty()) {
                    Box(
                            modifier = Modifier.fillMaxSize().padding(32.dp),
                            contentAlignment = Alignment.Center
                    ) {
                        Text(
                                text = stringResource(R.string.users_empty_state),
                                style = MaterialTheme.typography.bodyLarge,
                                color = KharisTextSecondary
                        )
                    }
                } else if (isWideTable) {
                    KharisCard(
                            modifier = Modifier.fillMaxSize(),
                            cornerRadius = 16.dp,
                            elevation = 2.dp
                    ) {
                        Row(
                                modifier =
                                        Modifier.fillMaxWidth()
                                                .background(KharisSurfaceVariant)
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                    text = stringResource(R.string.users_col_name),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary,
                                    modifier = Modifier.weight(2.2f)
                            )
                            Text(
                                    text = stringResource(R.string.users_col_role),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary,
                                    modifier = Modifier.weight(1.2f)
                            )
                            Text(
                                    text = stringResource(R.string.users_col_status),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary,
                                    modifier = Modifier.weight(1.4f)
                            )
                            Text(
                                    text = stringResource(R.string.users_col_actions),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = KharisTextPrimary,
                                    modifier = Modifier.weight(1.5f)
                            )
                        }
                        HorizontalDivider(color = KharisBorder)
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(items = users, key = { it.userId }) { user ->
                                StaffTableRowWide(
                                        user = user,
                                        isSubmitting = uiState.isSubmitting,
                                        onResetPinClick = { onOpenResetPinDialog(user) },
                                        onToggleStatusClick = { onRequestToggleStatus(user) }
                                )
                                HorizontalDivider(color = KharisBorder)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(items = users, key = { it.userId }) { user ->
                            StaffCardCompact(
                                    user = user,
                                    isSubmitting = uiState.isSubmitting,
                                    onResetPinClick = { onOpenResetPinDialog(user) },
                                    onToggleStatusClick = { onRequestToggleStatus(user) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.isAddDialogOpen) {
        AddStaffDialog(
                name = uiState.addName,
                username = uiState.addUsername,
                pin = uiState.addPin,
                confirmPin = uiState.addConfirmPin,
                selectedRole = uiState.addRole,
                errorMessage = uiState.addDialogError?.let { resolveUserMessage(it) },
                isSubmitting = uiState.isSubmitting,
                onNameChange = onAddNameChange,
                onUsernameChange = onAddUsernameChange,
                onPinChange = onAddPinChange,
                onConfirmPinChange = onAddConfirmPinChange,
                onRoleChange = onAddRoleChange,
                onDismiss = onCloseAddDialog,
                onSubmit = onSubmitAddUser
        )
    }

    uiState.resetTargetUser?.let { targetUser ->
        ResetPinDialog(
                user = targetUser,
                newPin = uiState.resetNewPin,
                confirmPin = uiState.resetConfirmPin,
                errorMessage = uiState.resetDialogError?.let { resolveUserMessage(it) },
                isSubmitting = uiState.isSubmitting,
                onNewPinChange = onResetNewPinChange,
                onConfirmPinChange = onResetConfirmPinChange,
                onDismiss = onCloseResetPinDialog,
                onSubmit = onSubmitResetPin
        )
    }

    uiState.statusConfirmTargetUser?.let { targetUser ->
        val isCurrentlyActive = targetUser.status == 1
        AlertDialog(
                onDismissRequest = onCancelToggleStatus,
                containerColor = KharisSurface,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                            text =
                                    stringResource(
                                            if (isCurrentlyActive)
                                                    R.string.users_confirm_deactivate_title
                                            else R.string.users_confirm_activate_title
                                    ),
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                },
                text = {
                    Text(
                            text =
                                    stringResource(
                                            if (isCurrentlyActive)
                                                    R.string.users_confirm_deactivate_message
                                            else R.string.users_confirm_activate_message,
                                            targetUser.name,
                                            targetUser.username
                                    ),
                            color = KharisTextSecondary
                    )
                },
                confirmButton = {
                    Button(
                            onClick = onConfirmToggleStatus,
                            enabled = !uiState.isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor =
                                                    if (isCurrentlyActive) KharisRed
                                                    else KharisGreen,
                                            contentColor = Color.White
                                    )
                    ) {
                        Text(
                                text =
                                        stringResource(
                                                if (isCurrentlyActive)
                                                        R.string.users_confirm_deactivate_yes
                                                else R.string.users_confirm_activate_yes
                                        ),
                                fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = onCancelToggleStatus, enabled = !uiState.isSubmitting) {
                        Text(
                                text = stringResource(R.string.action_cancel),
                                color = KharisTextSecondary,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                }
        )
    }
}

@Composable
private fun StaffTableRowWide(
        user: UserEntity,
        isSubmitting: Boolean,
        onResetPinClick: () -> Unit,
        onToggleStatusClick: () -> Unit
) {
    val isActive = user.status == 1
    val isAdmin = user.role == Role.ADMIN

    Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(2.2f)) {
            Text(
                    text = user.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) KharisTextPrimary else KharisTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
            )
            Text(
                    text = stringResource(R.string.users_username_prefix, user.username),
                    style = MaterialTheme.typography.bodySmall,
                    color = KharisTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
            )
        }

        Box(modifier = Modifier.weight(1.2f)) { RoleBadge(isAdmin = isAdmin) }

        Row(
                modifier = Modifier.weight(1.4f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KharisStaffSwitch(
                    checked = isActive,
                    enabled = !isSubmitting,
                    onCheckedChange = { onToggleStatusClick() }
            )
            Text(
                    text =
                            stringResource(
                                    if (isActive) R.string.users_status_active
                                    else R.string.users_status_inactive
                            ),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    color = if (isActive) KharisGreen else KharisTextSecondary
            )
        }

        Box(modifier = Modifier.weight(1.5f)) {
            ResetPinPillButton(enabled = !isSubmitting, onClick = onResetPinClick)
        }
    }
}

@Composable
private fun StaffCardCompact(
        user: UserEntity,
        isSubmitting: Boolean,
        onResetPinClick: () -> Unit,
        onToggleStatusClick: () -> Unit
) {
    val isActive = user.status == 1
    val isAdmin = user.role == Role.ADMIN

    KharisCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, elevation = 2.dp) {
        Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column {
                    Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) KharisTextPrimary else KharisTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                    Text(
                            text = stringResource(R.string.users_username_prefix, user.username),
                            style = MaterialTheme.typography.bodySmall,
                            color = KharisTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KharisStaffSwitch(
                            checked = isActive,
                            enabled = !isSubmitting,
                            onCheckedChange = { onToggleStatusClick() }
                    )
                    Text(
                            text =
                                    stringResource(
                                            if (isActive) R.string.users_status_active
                                            else R.string.users_status_inactive
                                    ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isActive) KharisGreen else KharisTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoleBadge(isAdmin = isAdmin)
                ResetPinPillButton(enabled = !isSubmitting, onClick = onResetPinClick)
            }
        }
    }
}

@Composable
private fun KharisStaffSwitch(
        checked: Boolean,
        enabled: Boolean,
        onCheckedChange: (Boolean) -> Unit
) {
    Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors =
                    SwitchDefaults.colors(
                            checkedThumbColor = KharisGreenDark,
                            checkedTrackColor = KharisGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = KharisBorder
                    )
    )
}

@Composable
private fun ResetPinPillButton(enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, KharisBorder),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Icon(
                imageVector = Icons.Default.Key,
                contentDescription = null,
                tint = KharisGreen,
                modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
                text = stringResource(R.string.users_reset_pin_button),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = KharisTextPrimary,
                maxLines = 1,
                softWrap = false
        )
    }
}

@Composable
private fun RoleBadge(isAdmin: Boolean) {
    Surface(
            color = KharisGreen,
            contentColor = Color.White,
            shape = RoundedCornerShape(50),
            shadowElevation = 2.dp
    ) {
        Text(
                text = stringResource(if (isAdmin) R.string.role_admin else R.string.role_cashier),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun SummaryBadge(text: String) {
    Surface(
            color = KharisBrown,
            contentColor = KharisGoldText,
            shape = RoundedCornerShape(8.dp),
            shadowElevation = 2.dp
    ) {
        Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun UserStatusBanner(message: String, isError: Boolean, onDismiss: () -> Unit) {
    val containerColor = if (isError) KharisRedContainer else KharisGreenContainer
    val contentColor = if (isError) KharisOnRedContainer else KharisOnGreenContainer

    Surface(
            modifier = Modifier.fillMaxWidth(),
            color = containerColor,
            contentColor = contentColor,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, contentColor.copy(alpha = 0.25f))
    ) {
        Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close)
                )
            }
        }
    }
}

@Composable
private fun AddStaffDialog(
        name: String,
        username: String,
        pin: String,
        confirmPin: String,
        selectedRole: String,
        errorMessage: String?,
        isSubmitting: Boolean,
        onNameChange: (String) -> Unit,
        onUsernameChange: (String) -> Unit,
        onPinChange: (String) -> Unit,
        onConfirmPinChange: (String) -> Unit,
        onRoleChange: (String) -> Unit,
        onDismiss: () -> Unit,
        onSubmit: () -> Unit
) {
    var pinVisible by rememberSaveable { mutableStateOf(false) }

    Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(min = 320.dp, max = 480.dp)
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
                        text = stringResource(R.string.users_add_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary
                )

                Column(
                        modifier =
                                Modifier.weight(1f, fill = false)
                                        .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                            value = name,
                            onValueChange = onNameChange,
                            label = { Text(stringResource(R.string.users_field_name_label)) },
                            placeholder = {
                                Text(stringResource(R.string.users_field_name_placeholder))
                            },
                            singleLine = true,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                            value = username,
                            onValueChange = onUsernameChange,
                            label = { Text(stringResource(R.string.users_field_username_label)) },
                            placeholder = {
                                Text(stringResource(R.string.users_field_username_placeholder))
                            },
                            singleLine = true,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                            value = pin,
                            onValueChange = onPinChange,
                            label = { Text(stringResource(R.string.users_field_pin_label)) },
                            singleLine = true,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            visualTransformation =
                                    if (pinVisible) VisualTransformation.None
                                    else PasswordVisualTransformation(),
                            keyboardOptions =
                                    KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            trailingIcon = {
                                IconButton(onClick = { pinVisible = !pinVisible }) {
                                    Icon(
                                            imageVector =
                                                    if (pinVisible) Icons.Default.VisibilityOff
                                                    else Icons.Default.Visibility,
                                            contentDescription =
                                                    stringResource(
                                                            if (pinVisible)
                                                                    R.string.lock_hide_pin_cd
                                                            else R.string.lock_show_pin_cd
                                                    )
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                            value = confirmPin,
                            onValueChange = onConfirmPinChange,
                            label = {
                                Text(stringResource(R.string.users_field_confirm_pin_label))
                            },
                            singleLine = true,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            visualTransformation =
                                    if (pinVisible) VisualTransformation.None
                                    else PasswordVisualTransformation(),
                            keyboardOptions =
                                    KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                                text = stringResource(R.string.users_field_role_label),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KharisFilterPill(
                                    label = stringResource(R.string.role_cashier),
                                    selected = selectedRole == Role.CASHIER,
                                    onClick = { if (!isSubmitting) onRoleChange(Role.CASHIER) }
                            )
                            KharisFilterPill(
                                    label = stringResource(R.string.role_admin),
                                    selected = selectedRole == Role.ADMIN,
                                    onClick = { if (!isSubmitting) onRoleChange(Role.ADMIN) }
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Text(
                                text = errorMessage,
                                color = KharisRed,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                        Text(
                                text = stringResource(R.string.action_cancel),
                                color = KharisGreen,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                            onClick = onSubmit,
                            enabled =
                                    !isSubmitting &&
                                            name.isNotBlank() &&
                                            username.isNotBlank() &&
                                            pin.length in 4..6 &&
                                            confirmPin.length in 4..6,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisGreen,
                                            contentColor = Color.White
                                    )
                    ) {
                        Text(
                                text = stringResource(R.string.users_add_submit),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResetPinDialog(
        user: UserEntity,
        newPin: String,
        confirmPin: String,
        errorMessage: String?,
        isSubmitting: Boolean,
        onNewPinChange: (String) -> Unit,
        onConfirmPinChange: (String) -> Unit,
        onDismiss: () -> Unit,
        onSubmit: () -> Unit
) {
    var pinVisible by rememberSaveable { mutableStateOf(false) }

    Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
                modifier =
                        Modifier.widthIn(min = 320.dp, max = 460.dp)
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
                Column {
                    Text(
                            text = stringResource(R.string.users_reset_dialog_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                    Text(
                            text =
                                    stringResource(
                                            R.string.users_reset_dialog_target,
                                            user.name,
                                            user.username
                                    ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharisTextSecondary
                    )
                }

                OutlinedTextField(
                        value = newPin,
                        onValueChange = onNewPinChange,
                        label = { Text(stringResource(R.string.users_field_new_pin_label)) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        colors = kharisInputColors(),
                        visualTransformation =
                                if (pinVisible) VisualTransformation.None
                                else PasswordVisualTransformation(),
                        keyboardOptions =
                                KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        trailingIcon = {
                            IconButton(onClick = { pinVisible = !pinVisible }) {
                                Icon(
                                        imageVector =
                                                if (pinVisible) Icons.Default.VisibilityOff
                                                else Icons.Default.Visibility,
                                        contentDescription =
                                                stringResource(
                                                        if (pinVisible) R.string.lock_hide_pin_cd
                                                        else R.string.lock_show_pin_cd
                                                )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                        value = confirmPin,
                        onValueChange = onConfirmPinChange,
                        label = { Text(stringResource(R.string.users_field_confirm_pin_label)) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        colors = kharisInputColors(),
                        visualTransformation =
                                if (pinVisible) VisualTransformation.None
                                else PasswordVisualTransformation(),
                        keyboardOptions =
                                KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                            text = errorMessage,
                            color = KharisRed,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                        Text(
                                text = stringResource(R.string.action_cancel),
                                color = KharisGreen,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                            onClick = onSubmit,
                            enabled =
                                    !isSubmitting &&
                                            newPin.length in 4..6 &&
                                            confirmPin.length in 4..6,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisGreen,
                                            contentColor = Color.White
                                    )
                    ) {
                        Text(
                                text = stringResource(R.string.users_reset_submit),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun resolveUserMessage(message: UserUiMessage): String {
    return when (message) {
        is UserUiMessage.Plain -> message.text
        is UserUiMessage.Resource -> stringResource(message.resId)
    }
}
