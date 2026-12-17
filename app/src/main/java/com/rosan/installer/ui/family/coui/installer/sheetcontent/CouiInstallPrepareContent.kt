// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.sheetcontent

import android.content.ClipData
import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.core.device.model.Manufacturer
import com.rosan.installer.core.env.DeviceConfig
import com.rosan.installer.domain.device.provider.DeviceCapabilityProvider
import com.rosan.installer.domain.engine.model.install.sourcePath
import com.rosan.installer.domain.engine.model.packageinfo.AppEntity
import com.rosan.installer.domain.engine.model.packageinfo.InstalledAppInfo
import com.rosan.installer.domain.engine.model.packageinfo.sortedBest
import com.rosan.installer.domain.engine.model.source.DataType
import com.rosan.installer.domain.engine.usecase.AnalyzeInstallStateUseCase
import com.rosan.installer.domain.settings.model.config.Authorizer
import com.rosan.installer.ui.family.coui.installer.components.CouiAdaptiveInfoRow
import com.rosan.installer.ui.family.coui.installer.components.CouiAppInfoSlot
import com.rosan.installer.ui.family.coui.installer.components.CouiInstallerButtonBar
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiInfoChipGroup
import com.rosan.installer.ui.family.coui.widgets.CouiInstallerTipCard
import com.rosan.installer.ui.family.coui.widgets.CouiNavigationItemWidget
import com.rosan.installer.ui.family.coui.widgets.CouiToolbarActionButton
import com.rosan.installer.ui.family.coui.widgets.couiSheetCardColors
import com.rosan.installer.ui.feature.installer.InstallerViewAction
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.feature.installer.mapper.InstallNoticeResources
import com.rosan.installer.ui.feature.installer.mapper.InstallStateUiMapper
import com.rosan.installer.ui.family.miuix.installer.components.AppInfoState
import com.rosan.installer.ui.util.formatSize
import com.rosan.installer.ui.util.isGestureNavigation
import com.rosan.installer.util.toast
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.icon.extended.ChevronForward
import io.github.suqi8.coui.kmp.icon.extended.ExpandLess
import io.github.suqi8.coui.kmp.icon.extended.ExpandMore
import io.github.suqi8.coui.kmp.icon.extended.Settings
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
fun CouiInstallPrepareContent(
    viewModel: InstallerViewModel,
    appInfo: AppInfoState,
    onCancel: () -> Unit,
    onInstall: () -> Unit,
    onLongInstall: (() -> Unit)?,
    isDialog: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    onSettingsClick: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val config = uiState.config
    val currentPackageName = uiState.currentPackageName
    val currentPackage = uiState.analysisResults.find { it.packageName == currentPackageName }
    val settings = uiState.viewSettings

    var isExpanded by remember { mutableStateOf(false) }

    if (currentPackage == null) {
        CouiLoadingContent(statusText = stringResource(id = R.string.loading))
        return
    }

    val allEntities = currentPackage.appEntities
        .filter { it.selected }
        .map { it.app }

    val selectedEntities = allEntities
    val rawBaseEntity = currentPackage.appEntities
        .map { it.app }
        .filterIsInstance<AppEntity.BaseEntity>()
        .firstOrNull()
    val allAvailableApps = currentPackage.appEntities.map { it.app }
    val primaryEntity = selectedEntities.filterIsInstance<AppEntity.BaseEntity>().firstOrNull()
        ?: selectedEntities.filterIsInstance<AppEntity.ModuleEntity>().firstOrNull()
        ?: selectedEntities.filterIsInstance<AppEntity.SplitEntity>().firstOrNull()
        ?: selectedEntities.firstOrNull()
        ?: allAvailableApps.sortedBest().firstOrNull()
    if (primaryEntity == null) {
        CouiLoadingContent(statusText = "No main app entity found")
        return
    }

    val entityToInstall = allEntities.filterIsInstance<AppEntity.BaseEntity>().firstOrNull()
    val containerType = primaryEntity.sourceType
    val totalSelectedSize = allEntities.sumOf { it.size }

    val isModuleSelected = selectedEntities.any { it is AppEntity.ModuleEntity }
    val isPureSplit = primaryEntity is AppEntity.SplitEntity
    val isBundleSplitUpdate = primaryEntity is AppEntity.BaseEntity &&
        entityToInstall == null &&
        selectedEntities.isNotEmpty() &&
        !isModuleSelected
    val isSplitUpdateMode = (isBundleSplitUpdate || isPureSplit) && currentPackage.installedAppInfo != null

    val primaryColor = COUITheme.colorScheme.primary
    val errorColor = COUITheme.colorScheme.error

    val tagDowngrade = stringResource(R.string.tag_downgrade)
    val downgradeWarning = stringResource(R.string.installer_prepare_type_downgrade)
    val tagSignature = stringResource(R.string.tag_signature)
    val tagSignatureMatch = stringResource(R.string.tag_signature_match)
    val tagSignatureRotation = stringResource(R.string.tag_signature_rotation)
    val tagSignatureRotationUnconfirmed = stringResource(R.string.tag_signature_rotation_unconfirmed)
    val tagAospSignature = stringResource(R.string.tag_aosp_signature)
    val textAospSignature = stringResource(R.string.installer_prepare_aosp_signature)
    val sigNewInstall = stringResource(R.string.installer_prepare_signature_new_install)
    val sigMatch = stringResource(R.string.installer_prepare_signature_match)
    val sigRotationCompatible = stringResource(R.string.installer_prepare_signature_rotation_compatible)
    val sigCandidateRotationUnconfirmed =
        stringResource(R.string.installer_prepare_signature_candidate_rotation_unconfirmed)
    val sigMismatchWarning = stringResource(R.string.installer_prepare_signature_mismatch)
    val sigUnknownWarning = stringResource(R.string.installer_prepare_signature_unknown)
    val sigAnalysisIssue = stringResource(R.string.installer_prepare_signature_analysis_issue)
    val sigSigningBlockNotInstalled =
        stringResource(R.string.installer_prepare_signature_signing_block_not_installed)
    val sigSigningBlockMatch = stringResource(R.string.installer_prepare_signature_signing_block_match)
    val sigSigningBlockUnknown = stringResource(R.string.installer_prepare_signature_signing_block_unknown)
    val labelPendingSignature = stringResource(R.string.installer_signature_pending_package)
    val labelInstalledSignature = stringResource(R.string.installer_signature_installed_package)
    val labelSignatureAnalysisIssues = stringResource(R.string.installer_signature_analysis_issues)
    val labelSignatureVerificationFailedFiles = stringResource(R.string.installer_signature_verification_failed_files)
    val labelSignatureSplitMismatchFiles = stringResource(R.string.installer_signature_split_mismatch_files)
    val labelSignatureDuplicateSplitNames = stringResource(R.string.installer_signature_duplicate_split_names)
    val labelSignatureSchemes = stringResource(R.string.installer_signature_schemes)
    val labelSignatureDeclaredSchemes = stringResource(R.string.installer_signature_declared_schemes)
    val labelSignatureCertificate = stringResource(R.string.installer_signature_certificate)
    val labelSignatureCurrentCertificate = stringResource(R.string.installer_signature_current_certificate)
    val labelSignatureCertificateLineage = stringResource(R.string.installer_signature_certificate_lineage)
    val labelSignatureLineageCertificate = stringResource(R.string.installer_signature_lineage_certificate)
    val labelSignatureCurrentMarker = stringResource(R.string.installer_signature_current_marker)
    val labelSignatureSha256 = stringResource(R.string.installer_signature_sha256)
    val labelSignatureSourceStampSha256 = stringResource(R.string.installer_signature_source_stamp_sha256)
    val labelSignatureSourceStamp = stringResource(R.string.installer_signature_source_stamp)
    val labelSignatureSourceStampStatus = stringResource(R.string.installer_signature_source_stamp_status)
    val textSourceStampUnverified = stringResource(R.string.installer_signature_source_stamp_unverified)
    val textSourceStampVerified = stringResource(R.string.installer_signature_source_stamp_verified)
    val textSourceStampFailed = stringResource(R.string.installer_signature_source_stamp_failed)
    val textSourceStampCertificateMismatch = stringResource(R.string.installer_signature_source_stamp_certificate_mismatch)
    val textSourceStampVerificationError = stringResource(R.string.installer_signature_source_stamp_verification_error)
    val labelSignatureSourceStampTimestamp = stringResource(R.string.installer_signature_source_stamp_timestamp)
    val labelSignatureSourceStampCertificate = stringResource(R.string.installer_signature_source_stamp_certificate)
    val labelSignatureSourceStampLineage = stringResource(R.string.installer_signature_source_stamp_lineage)
    val labelSignatureInformation = stringResource(R.string.installer_signature_information)
    val labelSignatureSha1 = stringResource(R.string.installer_signature_sha1)
    val labelSignatureSubject = stringResource(R.string.installer_signature_subject)
    val labelSignatureIssuer = stringResource(R.string.installer_signature_issuer)
    val labelSignatureValidFrom = stringResource(R.string.installer_signature_valid_from)
    val labelSignatureValidUntil = stringResource(R.string.installer_signature_valid_until)
    val labelSignaturePublicKeyAlgorithm = stringResource(R.string.installer_signature_public_key_algorithm)
    val labelSignatureAlgorithm = stringResource(R.string.installer_signature_algorithm)
    val labelSignatureWarnings = stringResource(R.string.installer_signature_warnings)
    val labelSignatureErrors = stringResource(R.string.installer_signature_errors)
    val labelSignatureNoCertificates = stringResource(R.string.installer_signature_no_certificates)
    val tagSdk = stringResource(R.string.tag_sdk)
    val sdkIncompatibleWarning = stringResource(R.string.installer_prepare_sdk_incompatible)
    val tagOplusOsdk = stringResource(R.string.tag_oplus_osdk)
    val oplusOsdkIncompatibleWarning = stringResource(R.string.installer_prepare_oplus_osdk_incompatible)
    val tagArch32 = stringResource(R.string.tag_arch_32)
    val textArch32 = stringResource(R.string.installer_prepare_arch_32_notice)
    val tagEmulated = stringResource(R.string.tag_arch_emulated)
    val textArchMismatch = stringResource(R.string.installer_prepare_arch_mismatch_notice)
    val tagIdentical = stringResource(R.string.tag_identical)
    val textIdentical = stringResource(R.string.installer_prepare_identical_notice)
    val tagXposed = stringResource(R.string.tag_xposed)
    val labelXposedMinApi = stringResource(R.string.installer_xposed_min_api)
    val labelXposedTargetApi = stringResource(R.string.installer_xposed_target_api)
    val labelSignatureHybridClassical = stringResource(R.string.installer_signature_hybrid_classical)
    val labelSignatureHybridPqc = stringResource(R.string.installer_signature_hybrid_pqc)

    val installResources = remember(errorColor, primaryColor, tagAospSignature, textAospSignature) {
        InstallNoticeResources(
            tagDowngrade = tagDowngrade,
            textDowngrade = downgradeWarning,
            tagSignature = tagSignature,
            tagSignatureMatch = tagSignatureMatch,
            tagSignatureRotation = tagSignatureRotation,
            tagSignatureRotationUnconfirmed = tagSignatureRotationUnconfirmed,
            tagAospSignature = tagAospSignature,
            textAospSignature = textAospSignature,
            textSigNewInstall = sigNewInstall,
            textSigMatch = sigMatch,
            textSigRotationCompatible = sigRotationCompatible,
            textSigCandidateRotationUnconfirmed = sigCandidateRotationUnconfirmed,
            textSigMismatch = sigMismatchWarning,
            textSigUnknown = sigUnknownWarning,
            textSigAnalysisIssue = sigAnalysisIssue,
            textSigSigningBlockNotInstalled = sigSigningBlockNotInstalled,
            textSigSigningBlockMatch = sigSigningBlockMatch,
            textSigSigningBlockUnknown = sigSigningBlockUnknown,
            labelPendingSignature = labelPendingSignature,
            labelInstalledSignature = labelInstalledSignature,
            labelSignatureAnalysisIssues = labelSignatureAnalysisIssues,
            labelSignatureVerificationFailedFiles = labelSignatureVerificationFailedFiles,
            labelSignatureSplitMismatchFiles = labelSignatureSplitMismatchFiles,
            labelSignatureDuplicateSplitNames = labelSignatureDuplicateSplitNames,
            labelSignatureSchemes = labelSignatureSchemes,
            labelSignatureDeclaredSchemes = labelSignatureDeclaredSchemes,
            labelSignatureCertificate = labelSignatureCertificate,
            labelSignatureCurrentCertificate = labelSignatureCurrentCertificate,
            labelSignatureCertificateLineage = labelSignatureCertificateLineage,
            labelSignatureLineageCertificate = labelSignatureLineageCertificate,
            labelSignatureCurrentMarker = labelSignatureCurrentMarker,
            labelSignatureHybridClassical = labelSignatureHybridClassical,
            labelSignatureHybridPqc = labelSignatureHybridPqc,
            labelSignatureSha256 = labelSignatureSha256,
            labelSignatureSourceStampSha256 = labelSignatureSourceStampSha256,
            labelSignatureSourceStamp = labelSignatureSourceStamp,
            labelSignatureSourceStampStatus = labelSignatureSourceStampStatus,
            textSourceStampUnverified = textSourceStampUnverified,
            textSourceStampVerified = textSourceStampVerified,
            textSourceStampFailed = textSourceStampFailed,
            textSourceStampCertificateMismatch = textSourceStampCertificateMismatch,
            textSourceStampVerificationError = textSourceStampVerificationError,
            labelSignatureSourceStampTimestamp = labelSignatureSourceStampTimestamp,
            labelSignatureSourceStampCertificate = labelSignatureSourceStampCertificate,
            labelSignatureSourceStampLineage = labelSignatureSourceStampLineage,
            labelSignatureInformation = labelSignatureInformation,
            labelSignatureSha1 = labelSignatureSha1,
            labelSignatureSubject = labelSignatureSubject,
            labelSignatureIssuer = labelSignatureIssuer,
            labelSignatureValidFrom = labelSignatureValidFrom,
            labelSignatureValidUntil = labelSignatureValidUntil,
            labelSignaturePublicKeyAlgorithm = labelSignaturePublicKeyAlgorithm,
            labelSignatureAlgorithm = labelSignatureAlgorithm,
            labelSignatureWarnings = labelSignatureWarnings,
            labelSignatureErrors = labelSignatureErrors,
            labelSignatureNoCertificates = labelSignatureNoCertificates,
            tagSdk = tagSdk,
            textSdkIncompatible = sdkIncompatibleWarning,
            tagOplusOsdk = tagOplusOsdk,
            textOplusOsdkIncompatible = oplusOsdkIncompatibleWarning,
            tagArch32 = tagArch32,
            textArch32 = textArch32,
            tagEmulated = tagEmulated,
            textArchMismatchFormat = textArchMismatch,
            tagIdentical = tagIdentical,
            textIdentical = textIdentical,
            tagXposed = tagXposed,
            labelXposedMinApi = labelXposedMinApi,
            labelXposedTargetApi = labelXposedTargetApi,
            errorColor = errorColor,
            tertiaryColor = primaryColor,
            primaryColor = primaryColor,
        )
    }

    val analyzeInstallStateUseCase = koinInject<AnalyzeInstallStateUseCase>()
    val deviceCapabilityProvider = koinInject<DeviceCapabilityProvider>()
    val checkOplusOsdk = settings.showOPPOSpecial &&
        (DeviceConfig.currentManufacturer == Manufacturer.OPPO || DeviceConfig.currentManufacturer == Manufacturer.ONEPLUS)
    val deviceOplusOsdkVersion = if (checkOplusOsdk) deviceCapabilityProvider.oplusOSdkVersion else null

    val installStateUiMapper = remember(installResources) {
        InstallStateUiMapper(installResources)
    }

    val installStateResult = remember(
        currentPackage,
        entityToInstall,
        isSplitUpdateMode,
        containerType,
        settings.checkAppSignature,
        settings.showSignatureInfoOnMatch,
        settings.showSignatureDetails,
        settings.detectXposedModule,
        checkOplusOsdk,
        deviceOplusOsdkVersion,
        installStateUiMapper,
    ) {
        val domainState = analyzeInstallStateUseCase(
            currentPackage = currentPackage,
            entityToInstall = entityToInstall,
            primaryEntity = primaryEntity,
            isSplitUpdateMode = isSplitUpdateMode,
            containerType = containerType,
            systemArch = DeviceConfig.currentArchitecture,
            systemSdkInt = Build.VERSION.SDK_INT,
            checkOplusOsdk = checkOplusOsdk,
            deviceOplusOsdkVersion = deviceOplusOsdkVersion,
            checkAppSignature = settings.checkAppSignature,
            showSignatureInfoOnMatch = settings.showSignatureInfoOnMatch,
            showSignatureDetails = settings.showSignatureDetails,
            detectXposedModule = settings.detectXposedModule,
        )
        installStateUiMapper.mapToUiState(domainState)
    }
    val notices = installStateResult.notices
    val buttonTextId = installStateResult.buttonTextId

    val isInvalidSplitInstall = currentPackage.installedAppInfo == null &&
        entityToInstall == null &&
        selectedEntities.any { it is AppEntity.SplitEntity }

    val canInstallBaseEntity = (primaryEntity as? AppEntity.BaseEntity)?.let { base ->
        if (entityToInstall != null) {
            base.minSdk?.toIntOrNull()?.let { sdk -> sdk <= Build.VERSION.SDK_INT } ?: true
        } else {
            isSplitUpdateMode
        }
    } ?: false

    val canInstallModuleEntity = (primaryEntity as? AppEntity.ModuleEntity)?.let {
        settings.enableModuleInstall
    } ?: false

    val canInstallSplitEntity = (primaryEntity as? AppEntity.SplitEntity)?.let {
        currentPackage.installedAppInfo != null
    } ?: false

    val canInstall = !installStateResult.isOplusOsdkIncompatible &&
        (canInstallBaseEntity || canInstallModuleEntity || canInstallSplitEntity)

    val hasPermissionsAction = rawBaseEntity?.permissions?.isNotEmpty() == true
    val hasInstallOptionsAction = config.authorizer != Authorizer.Dhizuku && config.authorizer != Authorizer.None
    val hasSelectSplitsAction = currentPackage.appEntities.size > 1
    val showExpandButton = rawBaseEntity != null && settings.showExtendedMenu &&
        (hasPermissionsAction || hasInstallOptionsAction || hasSelectSplitsAction)

    val onIconClick = if (settings.labTapIconToShare) {
        { viewModel.dispatch(InstallerViewAction.ShareApp(primaryEntity)) }
    } else {
        null
    }

    if (isDialog) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 20.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CouiAppInfoSlot(
                        appInfo = appInfo,
                        iconSize = 56.dp,
                        onIconClick = onIconClick,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CouiInfoChipGroup(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        notices = notices,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        cornerRadius = CardDefaults.GroupCornerRadius,
                        weight = CardDefaults.GroupWeight,
                        colors = couiSheetCardColors(),
                    ) {
                        CouiPrepareInfoCardRows(
                            primaryEntity = primaryEntity,
                            installedAppInfo = currentPackage.installedAppInfo,
                            installedModuleInfo = currentPackage.installedModuleInfo,
                            totalSelectedSize = totalSelectedSize,
                            isSplitUpdateMode = isSplitUpdateMode,
                            displaySdk = config.displaySdk,
                            displaySize = config.displaySize,
                            hideIdenticalComparisons = settings.hideIdenticalComparisons,
                            showOppoSpecial = settings.showOPPOSpecial,
                        )

                        if (showExpandButton) {
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = COUITheme.colorScheme.dividerLine,
                                    )
                                    CouiPrepareExtendedActionItems(
                                        hasPermissionsAction = hasPermissionsAction,
                                        hasInstallOptionsAction = hasInstallOptionsAction,
                                        hasSelectSplitsAction = hasSelectSplitsAction,
                                        viewModel = viewModel,
                                    )
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = COUITheme.colorScheme.dividerLine,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isExpanded = !isExpanded }
                                    .padding(horizontal = 16.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(if (isExpanded) R.string.collapse else R.string.more),
                                    style = COUITheme.textStyles.footnote1,
                                    fontWeight = FontWeight.SemiBold,
                                    color = COUITheme.colorScheme.primary,
                                )
                                Icon(
                                    imageVector = if (isExpanded) COUIIcons.ExpandLess else COUIIcons.ExpandMore,
                                    contentDescription = null,
                                    tint = COUITheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    CouiPrepareTipsAndLabSection(
                        isInvalidSplitInstall = isInvalidSplitInstall,
                        isSplitUpdateMode = isSplitUpdateMode,
                        primaryEntity = primaryEntity,
                        displaySdk = config.displaySdk,
                        showLabSection = !isExpanded && (settings.labShowFilePath || settings.labShowInstallInitiator),
                        showFilePath = settings.labShowFilePath,
                        showInstallInitiator = settings.labShowInstallInitiator,
                        selectedEntitiesCount = selectedEntities.size,
                        initiatorAppLabel = uiState.initiatorAppLabel,
                    )
                }

                if (onBackClick != null) {
                    CouiBackButton(
                        icon = COUIIcons.Back,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBackClick,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 16.dp, start = 16.dp),
                    )
                }
                if (onSettingsClick != null) {
                    CouiToolbarActionButton(
                        icon = COUIIcons.Settings,
                        contentDescription = stringResource(R.string.installer_settings),
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 16.dp, end = 16.dp),
                    )
                }
            }

            CouiInstallerButtonBar(
                negativeText = stringResource(R.string.cancel),
                onNegativeClick = onCancel,
                positiveText = stringResource(buttonTextId),
                onPositiveClick = onInstall,
                positiveEnabled = canInstall,
                onPositiveLongClick = onLongInstall,
            )
        }
        return
    }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            CouiAppInfoSlot(
                appInfo = appInfo,
                onIconClick = onIconClick,
            )
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
        item {
            CouiInfoChipGroup(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                notices = notices,
            )
        }
        item { Spacer(modifier = Modifier.height(6.dp)) }
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                cornerRadius = CardDefaults.GroupCornerRadius,
                weight = CardDefaults.GroupWeight,
                colors = couiSheetCardColors(),
            ) {
                CouiPrepareInfoCardRows(
                    primaryEntity = primaryEntity,
                    installedAppInfo = currentPackage.installedAppInfo,
                    installedModuleInfo = currentPackage.installedModuleInfo,
                    totalSelectedSize = totalSelectedSize,
                    isSplitUpdateMode = isSplitUpdateMode,
                    displaySdk = config.displaySdk,
                    displaySize = config.displaySize,
                    hideIdenticalComparisons = settings.hideIdenticalComparisons,
                    showOppoSpecial = settings.showOPPOSpecial,
                )
            }
        }

        item {
            AnimatedVisibility(
                visible = (rawBaseEntity != null) && isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    cornerRadius = CardDefaults.GroupCornerRadius,
                    weight = CardDefaults.GroupWeight,
                    colors = couiSheetCardColors(),
                ) {
                    CouiPrepareExtendedActionItems(
                        hasPermissionsAction = hasPermissionsAction,
                        hasInstallOptionsAction = hasInstallOptionsAction,
                        hasSelectSplitsAction = hasSelectSplitsAction,
                        viewModel = viewModel,
                    )
                }
            }
        }

        item {
            CouiPrepareTipsAndLabSection(
                isInvalidSplitInstall = isInvalidSplitInstall,
                isSplitUpdateMode = isSplitUpdateMode,
                primaryEntity = primaryEntity,
                displaySdk = config.displaySdk,
                showLabSection = !isExpanded && (settings.labShowFilePath || settings.labShowInstallInitiator),
                showFilePath = settings.labShowFilePath,
                showInstallInitiator = settings.labShowInstallInitiator,
                selectedEntitiesCount = selectedEntities.size,
                initiatorAppLabel = uiState.initiatorAppLabel,
            )
        }

        item {
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            var hasLongPressed by remember { mutableStateOf(false) }
            val viewConfiguration = LocalViewConfiguration.current
            val hapticFeedback = LocalHapticFeedback.current

            LaunchedEffect(isPressed) {
                if (isPressed) {
                    hasLongPressed = false
                    delay(viewConfiguration.longPressTimeoutMillis.milliseconds)
                    onLongInstall?.let { action ->
                        hasLongPressed = true
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        action()
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 18.dp, bottom = if (isGestureNavigation()) 20.dp else 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showExpandButton) {
                    TextButton(
                        onClick = { isExpanded = !isExpanded },
                        text = if (isExpanded) stringResource(R.string.collapse) else stringResource(R.string.more),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    TextButton(
                        onClick = onCancel,
                        text = stringResource(R.string.cancel),
                        modifier = Modifier.weight(1f),
                    )
                }
                TextButton(
                    onClick = {
                        if (!hasLongPressed) onInstall()
                        hasLongPressed = false
                    },
                    enabled = canInstall,
                    text = stringResource(buttonTextId),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    modifier = Modifier.weight(1f),
                    interactionSource = interactionSource,
                )
            }
        }
    }
}

@Composable
private fun CouiPrepareInfoCardRows(
    primaryEntity: AppEntity,
    installedAppInfo: InstalledAppInfo?,
    installedModuleInfo: com.rosan.installer.domain.engine.model.packageinfo.InstalledModuleInfo?,
    totalSelectedSize: Long,
    isSplitUpdateMode: Boolean,
    displaySdk: Boolean,
    displaySize: Boolean,
    hideIdenticalComparisons: Boolean,
    showOppoSpecial: Boolean,
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when (primaryEntity) {
            is AppEntity.BaseEntity -> {
                CouiAdaptiveInfoRow(
                    labelResId = R.string.installer_version_name_label,
                    newValue = primaryEntity.versionName,
                    oldValue = installedAppInfo?.versionName,
                    isUninstalled = installedAppInfo?.isUninstalled ?: false,
                    isArchived = installedAppInfo?.isArchived ?: false,
                    hideIdenticalComparison = hideIdenticalComparisons,
                )
                HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                CouiAdaptiveInfoRow(
                    labelResId = R.string.installer_version_code_label,
                    newValue = primaryEntity.versionCode.toString(),
                    oldValue = installedAppInfo?.versionCode?.toString(),
                    isUninstalled = installedAppInfo?.isUninstalled ?: false,
                    isArchived = installedAppInfo?.isArchived ?: false,
                    hideIdenticalComparison = hideIdenticalComparisons,
                )
                CouiSdkComparison(
                    entityToInstall = primaryEntity,
                    preInstallAppInfo = installedAppInfo,
                    displaySDK = displaySdk,
                    hideIdenticalComparison = hideIdenticalComparisons,
                )

                AnimatedVisibility(visible = displaySize && primaryEntity.size > 0) {
                    val oldSize = installedAppInfo?.packageSize ?: 0L
                    val oldSizeStr = if (oldSize > 0 && !isSplitUpdateMode) oldSize.formatSize() else null
                    val newSizeStr = totalSelectedSize.formatSize()

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                        CouiAdaptiveInfoRow(
                            labelResId = R.string.installer_package_size_label,
                            newValue = newSizeStr,
                            oldValue = oldSizeStr,
                            hideIdenticalComparison = hideIdenticalComparisons,
                        )
                    }
                }

                val isOppoOrOnePlus = DeviceConfig.currentManufacturer == Manufacturer.OPPO ||
                    DeviceConfig.currentManufacturer == Manufacturer.ONEPLUS
                val shouldShowOppoRow = isOppoOrOnePlus &&
                    showOppoSpecial &&
                    primaryEntity.sourceType == DataType.APK &&
                    primaryEntity.minOsdkVersion != null

                AnimatedVisibility(visible = shouldShowOppoRow) {
                    primaryEntity.minOsdkVersion?.let { version ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                            CouiAdaptiveInfoRow(
                                labelResId = R.string.installer_package_minOsdkVersion_label,
                                newValue = version,
                                oldValue = null,
                            )
                        }
                    }
                }
            }

            is AppEntity.ModuleEntity -> {
                CouiAdaptiveInfoRow(
                    labelResId = R.string.installer_version_name_label,
                    newValue = primaryEntity.version,
                    oldValue = installedModuleInfo?.version,
                    hideIdenticalComparison = hideIdenticalComparisons,
                )
                HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                CouiAdaptiveInfoRow(
                    labelResId = R.string.installer_version_code_label,
                    newValue = primaryEntity.versionCode.toString(),
                    oldValue = installedModuleInfo?.versionCode?.toString(),
                    hideIdenticalComparison = hideIdenticalComparisons,
                )
                AnimatedVisibility(visible = displaySdk) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                        CouiAdaptiveInfoRow(
                            labelResId = R.string.installer_module_author_label,
                            newValue = primaryEntity.author,
                            oldValue = null,
                        )
                    }
                }
                AnimatedVisibility(visible = displaySize) {
                    val newSizeStr = totalSelectedSize.formatSize()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                        CouiAdaptiveInfoRow(
                            labelResId = R.string.installer_package_size_label,
                            newValue = newSizeStr,
                            oldValue = null,
                        )
                    }
                }
            }

            is AppEntity.SplitEntity -> {
                CouiAdaptiveInfoRow(
                    labelResId = R.string.installer_split_name_label,
                    newValue = primaryEntity.splitName,
                    oldValue = null,
                )
                CouiSdkComparison(
                    entityToInstall = primaryEntity,
                    preInstallAppInfo = installedAppInfo,
                    displaySDK = displaySdk,
                    hideIdenticalComparison = hideIdenticalComparisons,
                )
                AnimatedVisibility(visible = displaySize) {
                    val newSizeStr = totalSelectedSize.formatSize()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                        CouiAdaptiveInfoRow(
                            labelResId = R.string.installer_package_size_label,
                            newValue = newSizeStr,
                            oldValue = null,
                        )
                    }
                }
            }

            else -> {}
        }
    }
}

@Composable
private fun CouiPrepareExtendedActionItems(
    hasPermissionsAction: Boolean,
    hasInstallOptionsAction: Boolean,
    hasSelectSplitsAction: Boolean,
    viewModel: InstallerViewModel,
) {
    if (hasPermissionsAction) {
        CouiNavigationItemWidget(
            title = stringResource(R.string.permission_list),
            description = stringResource(R.string.permission_list_desc),
            onClick = { viewModel.dispatch(InstallerViewAction.ShowMiuixPermissionList) },
        )
    }

    if (hasInstallOptionsAction) {
        CouiNavigationItemWidget(
            title = stringResource(R.string.config_label_install_options),
            description = stringResource(R.string.config_label_install_options_desc),
            onClick = { viewModel.dispatch(InstallerViewAction.InstallExtendedMenu) },
        )
    }

    if (hasSelectSplitsAction) {
        CouiNavigationItemWidget(
            title = stringResource(R.string.installer_select_split),
            description = stringResource(R.string.installer_select_split_desc),
            onClick = { viewModel.dispatch(InstallerViewAction.InstallChoice) },
        )
    }
}

@Composable
private fun CouiPrepareTipsAndLabSection(
    isInvalidSplitInstall: Boolean,
    isSplitUpdateMode: Boolean,
    primaryEntity: AppEntity,
    displaySdk: Boolean,
    showLabSection: Boolean,
    showFilePath: Boolean,
    showInstallInitiator: Boolean,
    selectedEntitiesCount: Int,
    initiatorAppLabel: String?,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    AnimatedVisibility(
        visible = isInvalidSplitInstall,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        CouiInstallerTipCard(text = stringResource(R.string.installer_splits_invalid_tip))
    }

    AnimatedVisibility(
        visible = isSplitUpdateMode,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        CouiInstallerTipCard(text = stringResource(R.string.installer_splits_only_tip))
    }

    AnimatedVisibility(
        visible = (primaryEntity is AppEntity.ModuleEntity) &&
            primaryEntity.description.isNotBlank() &&
            displaySdk,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        CouiInstallerTipCard((primaryEntity as AppEntity.ModuleEntity).description)
    }

    AnimatedVisibility(
        visible = showLabSection,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            cornerRadius = CardDefaults.GroupCornerRadius,
            weight = CardDefaults.GroupWeight,
            colors = couiSheetCardColors(),
        ) {
            if (showFilePath) {
                val path = runCatching {
                    val rawPath = primaryEntity.data.sourcePath()
                    if (selectedEntitiesCount > 1 && rawPath != null) {
                        rawPath.substringBeforeLast("/") + " (Multi-part)"
                    } else {
                        rawPath
                    }
                }.getOrNull() ?: stringResource(R.string.installer_label_unknown)

                BasicComponent(
                    title = stringResource(R.string.lab_show_apk_path_label),
                    summary = path,
                    onClick = {
                        scope.launch {
                            val clipData = ClipData.newPlainText("APK Path", path)
                            clipboard.setClipEntry(clipData.toClipEntry())
                            context.toast(R.string.copied_format, path)
                        }
                    },
                )
            }

            if (showInstallInitiator) {
                val initiator = initiatorAppLabel ?: stringResource(R.string.installer_label_unknown)

                BasicComponent(
                    title = stringResource(R.string.lab_show_install_initiator_label),
                    summary = initiator,
                    onClick = {
                        scope.launch {
                            val clipData = ClipData.newPlainText("Install Initiator", initiator)
                            clipboard.setClipEntry(clipData.toClipEntry())
                            context.toast(R.string.copied_format, initiator)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun CouiSdkComparison(
    entityToInstall: AppEntity,
    preInstallAppInfo: InstalledAppInfo?,
    displaySDK: Boolean,
    hideIdenticalComparison: Boolean,
) {
    AnimatedVisibility(visible = displaySDK) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            entityToInstall.targetSdk?.let { newTargetSdk ->
                HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                CouiSdkInfoRow(
                    labelResId = R.string.installer_package_target_sdk_label,
                    newSdk = newTargetSdk,
                    oldSdk = preInstallAppInfo?.targetSdk?.toString(),
                    isArchived = preInstallAppInfo?.isArchived ?: false,
                    hideIdenticalComparison = hideIdenticalComparison,
                    type = "target",
                )
            }
            entityToInstall.minSdk?.let { newMinSdk ->
                HorizontalDivider(color = COUITheme.colorScheme.dividerLine)
                CouiSdkInfoRow(
                    labelResId = R.string.installer_package_min_sdk_label,
                    newSdk = newMinSdk,
                    oldSdk = preInstallAppInfo?.minSdk?.toString(),
                    isUninstalled = preInstallAppInfo?.isUninstalled ?: false,
                    isArchived = preInstallAppInfo?.isArchived ?: false,
                    hideIdenticalComparison = hideIdenticalComparison,
                    type = "min",
                )
            }
        }
    }
}

@Composable
private fun CouiSdkInfoRow(
    @StringRes labelResId: Int,
    newSdk: String,
    oldSdk: String?,
    isUninstalled: Boolean = false,
    isArchived: Boolean = false,
    hideIdenticalComparison: Boolean,
    type: String,
) {
    val newSdkInt = newSdk.toIntOrNull()
    val oldSdkInt = oldSdk?.toIntOrNull()
    val showComparison = oldSdkInt != null && newSdkInt != null &&
        (!hideIdenticalComparison || newSdkInt != oldSdkInt)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(labelResId),
            style = COUITheme.textStyles.body2,
            color = COUITheme.colorScheme.onSurfaceVariantSummary,
            fontWeight = FontWeight.Medium,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showComparison) {
                val oldText = when {
                    isUninstalled -> stringResource(R.string.old_version_uninstalled)
                    isArchived -> stringResource(R.string.old_version_archived)
                    else -> oldSdk
                }

                Text(
                    text = oldText,
                    style = COUITheme.textStyles.body2,
                    color = COUITheme.colorScheme.onSurfaceSecondary,
                )

                Icon(
                    imageVector = COUIIcons.ChevronForward,
                    contentDescription = "to",
                    tint = COUITheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(16.dp),
                )

                Text(
                    text = newSdk,
                    style = COUITheme.textStyles.body2,
                    color = COUITheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                )
            } else {
                val isIncompatible = type == "min" && newSdkInt != null && newSdkInt > Build.VERSION.SDK_INT
                val color = if (isIncompatible) COUITheme.colorScheme.error else COUITheme.colorScheme.onSurface

                Text(
                    text = newSdk,
                    color = color,
                    style = COUITheme.textStyles.body2,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}
