package com.suncitypolyclinicsa.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suncitypolyclinicsa.app.data.DeferredHisIntegration
import com.suncitypolyclinicsa.app.data.StaffData
import com.suncitypolyclinicsa.app.ui.AppViewModel
import com.suncitypolyclinicsa.app.ui.DemoBanner
import com.suncitypolyclinicsa.app.ui.theme.SuncityAmber
import com.suncitypolyclinicsa.app.ui.theme.SuncityBlue
import com.suncitypolyclinicsa.app.ui.theme.SuncityMuted

/**
 * v3.0 — HIS Integration status screen.
 *
 * The hospital runs its own data-management / HIS system and access has
 * NOT been granted yet, so the app honestly shows: NOT CONNECTED. No sync
 * is faked, no HIS name/vendor/API is invented. The integration layer
 * ([DeferredHisIntegration]) is ready; the real adapter plugs in once
 * the clinic gives access. Until then the app keeps running on clearly
 * labelled demo data.
 */
@Composable
fun HisIntegrationScreen(vm: AppViewModel) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if (vm.isDemoMode && !vm.hideSampleLabels) {
                DemoBanner("${vm.s("demo")} • ${vm.s("sample")}")
            }
        }
        item {
            Text(vm.s("hisIntegration"), fontWeight = FontWeight.ExtraBold, fontSize = 24.sp)
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7E6)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(vm.s("hisPending"), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SuncityAmber)
                    Spacer(Modifier.height(8.dp))
                    Text(vm.s("hisPendingBody"), fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${vm.s("hisStatus")}: ${if (DeferredHisIntegration.isConnected) vm.s("connected") else vm.s("notConnected")}",
                        fontWeight = FontWeight.Bold, color = SuncityBlue, fontSize = 13.sp
                    )
                }
            }
        }
        item {
            Text(vm.s("hisWillSync"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        itemsIndexed(StaffData.hisWillSync) { _, line ->
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("• $line", fontSize = 13.sp, modifier = Modifier.padding(14.dp))
                }
            }
        }
        item {
            Text(vm.s("hisOpenQ"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        itemsIndexed(StaffData.hisOpenQuestions) { index, q ->
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${index + 1}. $q", fontSize = 13.sp, modifier = Modifier.padding(14.dp))
                }
            }
        }
        item {
            Text(vm.s("hisAdapterNote"), color = SuncityMuted, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
        }
    }
}
