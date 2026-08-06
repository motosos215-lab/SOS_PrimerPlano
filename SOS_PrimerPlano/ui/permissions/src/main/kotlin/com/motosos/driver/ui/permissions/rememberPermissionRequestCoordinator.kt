package com.motosos.driver.ui.permissions

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.motosos.driver.core.permissions.android.AndroidPermissionChecker

@Composable
fun rememberPermissionRequestCoordinator(): PermissionRequestCoordinator {
    val context = LocalContext.current
    val activity = remember(context) { context as? Activity }
    val checker = remember(context) { AndroidPermissionChecker(context.applicationContext) }
    val coordinator = remember(checker) {
        PermissionRequestCoordinator(
            checker = checker,
            rationaleResolver = { permission ->
                activity?.shouldShowRequestPermissionRationale(permission) ?: false
            },
        )
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = coordinator::onResult,
    )
    LaunchedEffect(launcher) {
        coordinator.attach(PermissionRequester(launcher::launch))
    }
    return coordinator
}
