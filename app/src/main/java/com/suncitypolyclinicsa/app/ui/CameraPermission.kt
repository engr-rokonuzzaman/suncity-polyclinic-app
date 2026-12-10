package com.suncitypolyclinicsa.app.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted

/** v2.2: proper camera-permission flow for QR scanning and prescription
 *  photos. The user is always told WHY the camera is needed; a denial
 *  never crashes or hangs — it shows a rationale card with "try again"
 *  or "open settings" (for a permanent denial). */
@Composable
fun CameraPermissionGate(vm: AppViewModel, content: @Composable () -> Unit) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    // null = not asked yet in this session; true = denied (can ask again);
    // false = permanently denied ("don't ask again" or system policy).
    var canAskAgain by remember { mutableStateOf<Boolean?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok ->
        granted = ok
        if (!ok) {
            val activity = context as? Activity
            canAskAgain = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(
                    it, Manifest.permission.CAMERA
                )
            } ?: false
        }
    }

    if (granted) {
        content()
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    vm.s("cameraPermissionTitle"),
                    fontWeight = FontWeight.Bold, fontSize = 17.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (canAskAgain == false) vm.s("cameraPermissionDenied")
                    else vm.s("cameraPermissionBody"),
                    color = SuncityMuted, fontSize = 14.sp
                )
                Spacer(Modifier.height(12.dp))
                if (canAskAgain == false) {
                    PrimaryButton(vm.s("openSettings"), onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                        context.startActivity(intent)
                    })
                } else {
                    PrimaryButton(vm.s("allowCamera"), onClick = { launcher.launch(Manifest.permission.CAMERA) })
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    vm.s("cameraPermissionNote"),
                    color = SuncityBlue, fontSize = 13.sp
                )
            }
        }
    }
}
