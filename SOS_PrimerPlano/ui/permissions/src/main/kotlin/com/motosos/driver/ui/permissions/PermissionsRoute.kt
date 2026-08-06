package com.motosos.driver.ui.permissions

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motosos.driver.core.permissions.PermissionRequirement

@Composable
fun PermissionsRoute(
    permissions: List<PermissionRequirement>,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val coordinator = rememberPermissionRequestCoordinator()
    val statuses by coordinator.statuses.collectAsStateWithLifecycle()

    LaunchedEffect(permissions) {
        coordinator.refresh(permissions.map { it.permission })
    }

    PermissionsScreen(
        permissions = permissions,
        statuses = statuses,
        onRequest = { coordinator.request(permissions.map { it.permission }) },
        onOpenSettings = {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                ),
            )
        },
        onBack = onBack,
    )
}
