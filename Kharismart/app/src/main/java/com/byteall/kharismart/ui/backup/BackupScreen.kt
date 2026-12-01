package com.byteall.kharismart.ui.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.byteall.kharismart.R
import com.byteall.kharismart.data.backup.BackupManager
import com.byteall.kharismart.di.appViewModel
import com.byteall.kharismart.ui.common.KharisCard
import com.byteall.kharismart.ui.common.KharisGradientHeader
import com.byteall.kharismart.ui.common.KharisPrimaryButton
import com.byteall.kharismart.ui.theme.KharisBackground
import com.byteall.kharismart.ui.theme.KharisBorder
import com.byteall.kharismart.ui.theme.KharisCyanDark
import com.byteall.kharismart.ui.theme.KharisCyanSoft
import com.byteall.kharismart.ui.theme.KharisGreen
import com.byteall.kharismart.ui.theme.KharisGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnGreenContainer
import com.byteall.kharismart.ui.theme.KharisOnRedContainer
import com.byteall.kharismart.ui.theme.KharisRed
import com.byteall.kharismart.ui.theme.KharisRedContainer
import com.byteall.kharismart.ui.theme.KharisSurface
import com.byteall.kharismart.ui.theme.KharisTextPrimary
import com.byteall.kharismart.ui.theme.KharisTextSecondary
import com.byteall.kharismart.util.time.WibClock

@Composable
fun BackupScreen(
        viewModel: BackupViewModel = appViewModel { container ->
            BackupViewModel(
                    database = container.database,
                    settingsRepository = container.settingsRepository
            )
        }
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val createSuccessTemplate = stringResource(R.string.backup_msg_create_success)
    val restoreSuccessMsg = stringResource(R.string.backup_msg_restore_success)

    val createBackupLauncher =
            rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/zip")
            ) { uri ->
                if (uri != null) {
                    viewModel.createBackup(context, uri, createSuccessTemplate)
                }
            }

    val openBackupLauncher =
            rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) {
                    uri ->
                if (uri != null) {
                    viewModel.requestRestoreConfirmation(uri)
                }
            }

    BackupContent(
            state = state,
            onBackupNowClick = {
                createBackupLauncher.launch(BackupManager.suggestedBackupFilename())
            },
            onRestoreFileClick = {
                openBackupLauncher.launch(
                        arrayOf(
                                "application/zip",
                                "application/octet-stream",
                                "application/x-zip-compressed"
                        )
                )
            },
            onConfirmRestore = { viewModel.confirmRestore(context, restoreSuccessMsg) },
            onDismissRestoreConfirm = viewModel::dismissRestoreConfirmation,
            onRestartApp = { BackupManager.restartApp(context) }
    )
}

@Composable
fun BackupContent(
        state: BackupUiState,
        onBackupNowClick: () -> Unit,
        onRestoreFileClick: () -> Unit,
        onConfirmRestore: () -> Unit,
        onDismissRestoreConfirm: () -> Unit,
        onRestartApp: () -> Unit
) {
    Scaffold(
            containerColor = KharisBackground,
            topBar = {
                KharisGradientHeader(
                        title = stringResource(R.string.nav_backup),
                        subtitle = stringResource(R.string.backup_screen_subtitle)
                )
            }
    ) { paddingValues ->
        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .padding(paddingValues)
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .verticalScroll(rememberScrollState())
                                .testTag("backup_screen"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (state.isWorking) {
                Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = KharisCyanSoft,
                        border = BorderStroke(1.dp, KharisCyanDark.copy(alpha = 0.25f))
                ) {
                    Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                                color = KharisCyanDark,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                        )
                        Text(
                                text = stringResource(R.string.backup_progress_working),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = KharisCyanDark
                        )
                    }
                }
            }

            state.statusMessage?.let { msg ->
                val bg = if (state.isError) KharisRedContainer else KharisGreenContainer
                val fg = if (state.isError) KharisOnRedContainer else KharisOnGreenContainer
                Surface(
                        modifier = Modifier.fillMaxWidth().testTag("backup_status_banner"),
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
                ) {
                    Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                                imageVector =
                                        if (state.isError) Icons.Default.ErrorOutline
                                        else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = fg
                        )
                        Text(
                                text = msg,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = fg
                        )
                    }
                }
            }

            // 1. Last Backup Status Card
            KharisCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, elevation = 2.dp) {
                Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = KharisGreen,
                                modifier = Modifier.size(20.dp)
                        )
                        Text(
                                text =
                                        stringResource(R.string.backup_status_card_title)
                                                .uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary
                        )
                    }

                    HorizontalDivider(color = KharisBorder)

                    Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                                text = stringResource(R.string.backup_last_time_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = KharisTextSecondary
                        )
                        val formattedTime =
                                state.lastBackupAt?.let { "${WibClock.displayDateTime(it)} WIB" }
                                        ?: stringResource(R.string.backup_never_backed_up)

                        Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary,
                                modifier = Modifier.testTag("text_last_backup_at")
                        )
                    }

                    Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                                text = stringResource(R.string.backup_last_folder_label),
                                style = MaterialTheme.typography.bodySmall,
                                color = KharisTextSecondary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                                text = state.backupFolder
                                                ?: stringResource(
                                                        R.string.backup_no_folder_recorded
                                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = KharisTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 2. Create Backup Card
            KharisCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, elevation = 2.dp) {
                Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                                imageVector = Icons.Default.Backup,
                                contentDescription = null,
                                tint = KharisGreen,
                                modifier = Modifier.size(20.dp)
                        )
                        Text(
                                text =
                                        stringResource(R.string.backup_create_card_title)
                                                .uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary
                        )
                    }

                    Text(
                            text = stringResource(R.string.backup_create_card_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharisTextSecondary
                    )

                    KharisPrimaryButton(
                            text = stringResource(R.string.backup_btn_create_now),
                            onClick = onBackupNowClick,
                            enabled = !state.isWorking,
                            leadingIcon = {
                                Icon(
                                        Icons.Default.Backup,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier =
                                    Modifier.fillMaxWidth().height(48.dp).testTag("btn_backup_now")
                    )
                }
            }

            // 3. Restore Backup Card
            KharisCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, elevation = 2.dp) {
                Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                                imageVector = Icons.Default.Restore,
                                contentDescription = null,
                                tint = KharisRed,
                                modifier = Modifier.size(20.dp)
                        )
                        Text(
                                text =
                                        stringResource(R.string.backup_restore_card_title)
                                                .uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = KharisTextPrimary
                        )
                    }

                    Text(
                            text = stringResource(R.string.backup_restore_card_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharisTextSecondary
                    )

                    OutlinedButton(
                            onClick = onRestoreFileClick,
                            enabled = !state.isWorking,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, KharisRed.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = KharisRed),
                            modifier =
                                    Modifier.fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("btn_restore_from_file")
                    ) {
                        Icon(
                                Icons.Default.Restore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                                text = stringResource(R.string.backup_btn_restore_file),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (state.pendingRestoreUri != null) {
        AlertDialog(
                onDismissRequest = onDismissRestoreConfirm,
                containerColor = KharisSurface,
                shape = RoundedCornerShape(20.dp),
                icon = {
                    Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = KharisRed
                    )
                },
                title = {
                    Text(
                            text = stringResource(R.string.backup_confirm_restore_title),
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                },
                text = {
                    Text(
                            text = stringResource(R.string.backup_confirm_restore_message),
                            color = KharisTextSecondary
                    )
                },
                confirmButton = {
                    Button(
                            onClick = onConfirmRestore,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisRed,
                                            contentColor = Color.White
                                    ),
                            modifier = Modifier.testTag("btn_confirm_restore_dialog")
                    ) {
                        Text(
                                text = stringResource(R.string.backup_btn_confirm_restore),
                                fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                            onClick = onDismissRestoreConfirm,
                            modifier = Modifier.testTag("btn_cancel_restore_dialog")
                    ) {
                        Text(
                                text = stringResource(R.string.backup_btn_cancel_restore),
                                color = KharisTextSecondary,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                }
        )
    }

    if (state.restoreSucceeded) {
        AlertDialog(
                onDismissRequest = {},
                containerColor = KharisSurface,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                            text = stringResource(R.string.backup_restart_dialog_title),
                            fontWeight = FontWeight.Bold,
                            color = KharisTextPrimary
                    )
                },
                text = {
                    Text(
                            text = stringResource(R.string.backup_restart_dialog_message),
                            color = KharisTextSecondary
                    )
                },
                confirmButton = {
                    Button(
                            onClick = onRestartApp,
                            shape = RoundedCornerShape(12.dp),
                            colors =
                                    ButtonDefaults.buttonColors(
                                            containerColor = KharisGreen,
                                            contentColor = Color.White
                                    ),
                            modifier = Modifier.testTag("btn_restart_after_restore")
                    ) {
                        Text(
                                text = stringResource(R.string.backup_btn_restart_now),
                                fontWeight = FontWeight.Bold
                        )
                    }
                }
        )
    }
}
