package com.byteall.kharismart.ui.lock

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.byteall.kharismart.R
import com.byteall.kharismart.data.local.Role
import com.byteall.kharismart.data.local.entity.UserEntity
import com.byteall.kharismart.di.appViewModel
import com.byteall.kharismart.ui.common.kharisInputColors
import com.byteall.kharismart.ui.theme.KharisCyanDark
import com.byteall.kharismart.ui.theme.KharisCyanEnd
import com.byteall.kharismart.ui.theme.KharisCyanMid
import com.byteall.kharismart.ui.theme.KharisCyanSoft
import com.byteall.kharismart.ui.theme.KharisCyanStart
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary

private val LockScreenBackgroundGradient =
        Brush.verticalGradient(
                colors =
                        listOf(
                                KharisCyanStart,
                                KharisCyanMid,
                                KharisCyanEnd,
                                Color(0xFFD9F3FC),
                                Color(0xFFF6FCFF)
                        )
        )

@Composable
fun LockScreen(
        modifier: Modifier = Modifier,
        viewModel: LockViewModel = appViewModel { container ->
            LockViewModel(container.userRepository)
        }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LockScreenContent(
            uiState = uiState,
            onSelectUser = viewModel::selectUser,
            onDigitPressed = viewModel::onDigitPressed,
            onBackspacePressed = viewModel::onBackspacePressed,
            onClearPin = viewModel::onClearPin,
            onSubmitPin = viewModel::submitPin,
            onOpenRecoveryDialog = viewModel::openRecoveryDialog,
            modifier = modifier
    )

    if (uiState.showRecoveryDialog) {
        AdminRecoveryDialog(
                admins = uiState.activeAdmins,
                selectedAdminId = uiState.recoveryAdminUserId,
                recoveryCode = uiState.recoveryCodeInput,
                newPin = uiState.newPinInput,
                confirmNewPin = uiState.confirmNewPinInput,
                isSubmitting = uiState.isResettingPin,
                errorMessage = uiState.recoveryErrorMessage,
                onSelectAdmin = viewModel::selectRecoveryAdmin,
                onRecoveryCodeChanged = viewModel::onRecoveryCodeChanged,
                onNewPinChanged = viewModel::onNewPinChanged,
                onConfirmNewPinChanged = viewModel::onConfirmNewPinChanged,
                onConfirm = viewModel::submitAdminRecovery,
                onDismiss = viewModel::dismissRecoveryDialog
        )
    }

    val newRecoveryCode = uiState.generatedNewRecoveryCode
    if (newRecoveryCode != null) {
        NewRecoveryCodeDialog(
                newRecoveryCode = newRecoveryCode,
                onDismiss = viewModel::dismissNewRecoveryCodeDialog
        )
    }
}

@Composable
fun LockScreenContent(
        uiState: LockUiState,
        onSelectUser: (Long) -> Unit,
        onDigitPressed: (Char) -> Unit,
        onBackspacePressed: () -> Unit,
        onClearPin: () -> Unit,
        onSubmitPin: () -> Unit,
        onOpenRecoveryDialog: () -> Unit,
        modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(LockScreenBackgroundGradient)) {
        BoxWithConstraints(
                modifier =
                        Modifier.fillMaxSize()
                                .safeDrawingPadding()
                                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            val isTabletLandscape = maxWidth >= 720.dp

            if (isTabletLandscape) {
                Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                            modifier =
                                    Modifier.weight(1f)
                                            .fillMaxHeight()
                                            .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        StoreBrandHeader()
                        Spacer(modifier = Modifier.height(24.dp))
                        StaffSelectorSection(
                                users = uiState.activeUsers,
                                selectedUserId = uiState.selectedUserId,
                                enabled = !uiState.isLockedOut && !uiState.isVerifying,
                                onSelectUser = onSelectUser,
                                modifier = Modifier.widthIn(max = 420.dp)
                        )
                        if (uiState.activeAdmins.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            ForgotPinButton(
                                    enabled = !uiState.isVerifying,
                                    onClick = onOpenRecoveryDialog
                            )
                        }
                    }

                    Box(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            contentAlignment = Alignment.Center
                    ) {
                        PinPadSection(
                                uiState = uiState,
                                onDigitPressed = onDigitPressed,
                                onBackspacePressed = onBackspacePressed,
                                onClearPin = onClearPin,
                                onSubmitPin = onSubmitPin,
                                modifier = Modifier.widthIn(max = 380.dp)
                        )
                    }
                }
            } else {
                Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    StoreBrandHeader(modifier = Modifier.widthIn(max = 440.dp))
                    StaffSelectorSection(
                            users = uiState.activeUsers,
                            selectedUserId = uiState.selectedUserId,
                            enabled = !uiState.isLockedOut && !uiState.isVerifying,
                            onSelectUser = onSelectUser,
                            modifier = Modifier.widthIn(max = 420.dp)
                    )
                    PinPadSection(
                            uiState = uiState,
                            onDigitPressed = onDigitPressed,
                            onBackspacePressed = onBackspacePressed,
                            onClearPin = onClearPin,
                            onSubmitPin = onSubmitPin,
                            modifier = Modifier.widthIn(max = 360.dp)
                    )
                    if (uiState.activeAdmins.isNotEmpty()) {
                        ForgotPinButton(
                                enabled = !uiState.isVerifying,
                                onClick = onOpenRecoveryDialog
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun StoreBrandHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
                text = stringResource(R.string.app_name).uppercase(),
                style =
                        MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 30.sp,
                                letterSpacing = 1.5.sp
                        ),
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
                text = stringResource(R.string.lock_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StaffSelectorSection(
        users: List<UserEntity>,
        selectedUserId: Long?,
        enabled: Boolean,
        onSelectUser: (Long) -> Unit,
        modifier: Modifier = Modifier
) {
    Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
                text = stringResource(R.string.lock_select_staff_label),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.95f)
        )

        if (users.isEmpty()) {
            Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.85f)
            ) {
                Text(
                        text = stringResource(R.string.lock_no_active_users),
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharisTextSecondary,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                )
            }
        } else {
            users.forEach { user ->
                StaffProfileCard(
                        user = user,
                        selected = user.userId == selectedUserId,
                        enabled = enabled,
                        onClick = { onSelectUser(user.userId) }
                )
            }
        }
    }
}

@Composable
private fun StaffProfileCard(
        user: UserEntity,
        selected: Boolean,
        enabled: Boolean,
        onClick: () -> Unit
) {
    val isAdmin = user.role == Role.ADMIN
    val containerColor =
            if (selected) {
                Color.White
            } else {
                Color.White.copy(alpha = 0.42f)
            }
    val border =
            if (selected) {
                BorderStroke(2.dp, KharisCyanDark)
            } else {
                BorderStroke(1.dp, Color.White.copy(alpha = 0.75f))
            }

    Surface(
            modifier =
                    Modifier.fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = enabled, onClick = onClick),
            shape = RoundedCornerShape(16.dp),
            color = containerColor,
            border = border,
            shadowElevation = if (selected) 4.dp else 0.dp
    ) {
        Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = if (selected) KharisCyanStart else Color.White.copy(alpha = 0.75f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                            imageVector =
                                    if (isAdmin) {
                                        Icons.Filled.AdminPanelSettings
                                    } else {
                                        Icons.Filled.Person
                                    },
                            contentDescription = null,
                            tint = if (selected) Color.White else KharisCyanDark,
                            modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                )
                Text(
                        text = "@${user.username}",
                        style = MaterialTheme.typography.bodySmall,
                        color =
                                if (selected) KharisTextSecondary
                                else KharisTextPrimary.copy(alpha = 0.72f)
                )
            }

            Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isAdmin) KharisGreen else KharisCyanSoft
            ) {
                Text(
                        text =
                                stringResource(
                                        if (isAdmin) R.string.role_admin else R.string.role_cashier
                                ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isAdmin) Color.White else KharisCyanDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PinPadSection(
        uiState: LockUiState,
        onDigitPressed: (Char) -> Unit,
        onBackspacePressed: () -> Unit,
        onClearPin: () -> Unit,
        onSubmitPin: () -> Unit,
        modifier: Modifier = Modifier
) {
    Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
                text =
                        uiState.selectedUser?.let {
                            stringResource(R.string.lock_enter_pin_for, it.name)
                        }
                                ?: stringResource(R.string.lock_select_staff_label),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = KharisTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
        )

        PinDotsIndicator(
                enteredLength = uiState.pinInput.length,
                maxDigits = LockViewModel.MAX_PIN_LENGTH
        )

        if (uiState.isLockedOut) {
            LockStatusBanner(
                    text =
                            stringResource(
                                    R.string.lock_lockout_message,
                                    uiState.lockoutSecondsRemaining
                            ),
                    isError = true
            )
        } else if (uiState.errorMessage != null) {
            LockStatusBanner(text = resolveLockMessage(uiState.errorMessage), isError = true)
        } else {
            Text(
                    text = stringResource(R.string.lock_pin_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = KharisTextPrimary.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        NumericKeypad(
                enabled =
                        !uiState.isLockedOut &&
                                !uiState.isVerifying &&
                                uiState.selectedUser != null,
                canBackspace = uiState.pinInput.isNotEmpty(),
                canSubmit = uiState.canSubmitPin,
                isVerifying = uiState.isVerifying,
                onDigitPressed = onDigitPressed,
                onBackspacePressed = onBackspacePressed,
                onSubmitPin = onSubmitPin
        )

        if (uiState.pinInput.isNotEmpty() && !uiState.isLockedOut && !uiState.isVerifying) {
            TextButton(onClick = onClearPin) {
                Text(
                        text = stringResource(R.string.lock_clear_pin),
                        color = KharisCyanDark,
                        fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PinDotsIndicator(enteredLength: Int, maxDigits: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.lock_pin_dots_cd, enteredLength, maxDigits)
    Row(
            modifier =
                    modifier.padding(vertical = 4.dp).semantics {
                        contentDescription = description
                    },
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(maxDigits) { index ->
            val filled = index < enteredLength
            Box(
                    modifier =
                            Modifier.size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                            if (filled) KharisCyanStart
                                            else Color.White.copy(alpha = 0.55f)
                                    )
                                    .border(
                                            width = 1.5.dp,
                                            color = if (filled) KharisCyanDark else Color.White,
                                            shape = CircleShape
                                    )
            )
        }
    }
}

@Composable
private fun LockStatusBanner(text: String, isError: Boolean) {
    Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = if (isError) KharisRedContainer else KharisGreenContainer,
            border =
                    BorderStroke(
                            1.dp,
                            if (isError) KharisOnRedContainer.copy(alpha = 0.25f)
                            else KharisOnGreenContainer.copy(alpha = 0.25f)
                    )
    ) {
        Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (isError) KharisOnRedContainer else KharisOnGreenContainer,
                    modifier = Modifier.size(18.dp)
            )
            Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isError) KharisOnRedContainer else KharisOnGreenContainer
            )
        }
    }
}

@Composable
private fun NumericKeypad(
        enabled: Boolean,
        canBackspace: Boolean,
        canSubmit: Boolean,
        isVerifying: Boolean,
        onDigitPressed: (Char) -> Unit,
        onBackspacePressed: () -> Unit,
        onSubmitPin: () -> Unit
) {
    val digitRows = listOf(listOf('1', '2', '3'), listOf('4', '5', '6'), listOf('7', '8', '9'))

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        digitRows.forEach { rowDigits ->
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowDigits.forEach { digit ->
                    KeypadDigitButton(
                            digit = digit,
                            enabled = enabled,
                            onClick = { onDigitPressed(digit) },
                            modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                    onClick = onBackspacePressed,
                    enabled = enabled && canBackspace,
                    shape = RoundedCornerShape(50),
                    color =
                            Color(0xFF8FD3EA)
                                    .copy(alpha = if (enabled && canBackspace) 0.52f else 0.25f),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.9f)),
                    shadowElevation = if (enabled && canBackspace) 2.dp else 0.dp,
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = stringResource(R.string.lock_backspace_cd),
                            tint =
                                    if (enabled && canBackspace) Color.White
                                    else Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.size(24.dp)
                    )
                }
            }

            KeypadDigitButton(
                    digit = '0',
                    enabled = enabled,
                    onClick = { onDigitPressed('0') },
                    modifier = Modifier.weight(1f)
            )

            Button(
                    onClick = onSubmitPin,
                    enabled = canSubmit,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(0.dp),
                    colors =
                            ButtonDefaults.buttonColors(
                                    containerColor = KharisCyanStart,
                                    contentColor = Color.White,
                                    disabledContainerColor = KharisCyanStart.copy(alpha = 0.42f),
                                    disabledContentColor = Color.White.copy(alpha = 0.7f)
                            ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp)
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White
                    )
                } else {
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                        )
                        Text(
                                text = stringResource(R.string.lock_ok),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
        digit: Char,
        enabled: Boolean,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
) {
    Surface(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(50),
            color = Color(0xFF8FD3EA).copy(alpha = if (enabled) 0.58f else 0.25f),
            border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.92f)),
            shadowElevation = if (enabled) 2.dp else 0.dp,
            modifier = modifier.heightIn(min = 56.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                    text = digit.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) Color.White else Color.White.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
private fun ForgotPinButton(enabled: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled) {
        Icon(
                imageVector = Icons.Filled.Key,
                contentDescription = null,
                tint = KharisCyanDark,
                modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
                text = stringResource(R.string.lock_forgot_admin_pin),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = KharisCyanDark
        )
    }
}

@Composable
private fun AdminRecoveryDialog(
        admins: List<UserEntity>,
        selectedAdminId: Long?,
        recoveryCode: String,
        newPin: String,
        confirmNewPin: String,
        isSubmitting: Boolean,
        errorMessage: LockMessage?,
        onSelectAdmin: (Long) -> Unit,
        onRecoveryCodeChanged: (String) -> Unit,
        onNewPinChanged: (String) -> Unit,
        onConfirmNewPinChanged: (String) -> Unit,
        onConfirm: () -> Unit,
        onDismiss: () -> Unit
) {
    var pinVisible by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = KharisSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                        text = stringResource(R.string.lock_recovery_title),
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary
                )
            },
            text = {
                Column(
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                            text = stringResource(R.string.lock_recovery_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = KharisTextSecondary
                    )

                    if (admins.size > 1) {
                        Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                        ) {
                            admins.forEach { admin ->
                                FilterChip(
                                        selected = admin.userId == selectedAdminId,
                                        onClick = { onSelectAdmin(admin.userId) },
                                        enabled = !isSubmitting,
                                        label = { Text(text = admin.name) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                            value = recoveryCode,
                            onValueChange = onRecoveryCodeChanged,
                            enabled = !isSubmitting,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            label = {
                                Text(text = stringResource(R.string.lock_recovery_code_label))
                            },
                            placeholder = {
                                Text(text = stringResource(R.string.lock_recovery_code_placeholder))
                            },
                            keyboardOptions =
                                    KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Characters,
                                            autoCorrectEnabled = false,
                                            imeAction = ImeAction.Next
                                    ),
                            modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                            value = newPin,
                            onValueChange = onNewPinChanged,
                            enabled = !isSubmitting,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            label = {
                                Text(text = stringResource(R.string.lock_recovery_new_pin_label))
                            },
                            visualTransformation =
                                    if (pinVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                            trailingIcon = {
                                IconButton(onClick = { pinVisible = !pinVisible }) {
                                    Icon(
                                            imageVector =
                                                    if (pinVisible) {
                                                        Icons.Filled.VisibilityOff
                                                    } else {
                                                        Icons.Filled.Visibility
                                                    },
                                            contentDescription =
                                                    stringResource(
                                                            if (pinVisible)
                                                                    R.string.lock_hide_pin_cd
                                                            else R.string.lock_show_pin_cd
                                                    )
                                    )
                                }
                            },
                            keyboardOptions =
                                    KeyboardOptions(
                                            keyboardType = KeyboardType.NumberPassword,
                                            imeAction = ImeAction.Next
                                    ),
                            modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                            value = confirmNewPin,
                            onValueChange = onConfirmNewPinChanged,
                            enabled = !isSubmitting,
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = kharisInputColors(),
                            label = {
                                Text(
                                        text =
                                                stringResource(
                                                        R.string.lock_recovery_confirm_pin_label
                                                )
                                )
                            },
                            visualTransformation =
                                    if (pinVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                            keyboardOptions =
                                    KeyboardOptions(
                                            keyboardType = KeyboardType.NumberPassword,
                                            imeAction = ImeAction.Done
                                    ),
                            modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage != null) {
                        LockStatusBanner(text = resolveLockMessage(errorMessage), isError = true)
                    }
                }
            },
            confirmButton = {
                Button(
                        onClick = onConfirm,
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = KharisGreen,
                                        contentColor = Color.White
                                )
                ) {
                    Text(
                            text = stringResource(R.string.lock_recovery_submit),
                            fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss, enabled = !isSubmitting) {
                    Text(
                            text = stringResource(R.string.action_cancel),
                            color = KharisGreen,
                            fontWeight = FontWeight.SemiBold
                    )
                }
            }
    )
}

@Composable
private fun NewRecoveryCodeDialog(newRecoveryCode: String, onDismiss: () -> Unit) {
    AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = KharisSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                        text = stringResource(R.string.lock_new_recovery_title),
                        fontWeight = FontWeight.Bold,
                        color = KharisTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                            text = stringResource(R.string.lock_new_recovery_warning),
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharisTextSecondary
                    )
                    Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = KharisCyanSoft,
                            border = BorderStroke(1.dp, KharisCyanStart)
                    ) {
                        Text(
                                text = newRecoveryCode,
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = KharisCyanDark,
                                modifier = Modifier.fillMaxWidth().padding(16.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        colors =
                                ButtonDefaults.buttonColors(
                                        containerColor = KharisGreen,
                                        contentColor = Color.White
                                )
                ) {
                    Text(
                            text = stringResource(R.string.lock_new_recovery_acknowledge),
                            fontWeight = FontWeight.Bold
                    )
                }
            }
    )
}

@Composable
private fun resolveLockMessage(message: LockMessage): String {
    return when (message) {
        is LockMessage.Resource -> {
            if (message.args.isEmpty()) {
                stringResource(message.resId)
            } else {
                stringResource(message.resId, *message.args.toTypedArray())
            }
        }
        is LockMessage.Plain -> message.text
    }
}
