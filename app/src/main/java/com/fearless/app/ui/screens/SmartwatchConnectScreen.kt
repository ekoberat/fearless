package com.fearless.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fearless.app.data.model.HeartRateData
import com.fearless.app.data.model.SmartwatchConnectionState
import com.fearless.app.data.provider.DiscoveredBleDevice
import com.fearless.app.data.provider.HeartRateProvider
import com.fearless.app.data.provider.TecnoWatchBleProvider
import com.fearless.app.engine.FearlessAdaptiveDefaults
import com.fearless.app.ui.theme.AlertRed
import com.fearless.app.ui.theme.CyanPrimary
import com.fearless.app.ui.theme.EmeraldGreen
import com.fearless.app.ui.theme.NavyBorder
import com.fearless.app.ui.theme.NavyCard
import com.fearless.app.ui.theme.NavyDeep
import com.fearless.app.ui.theme.NavySurface
import com.fearless.app.ui.theme.TextDark
import com.fearless.app.ui.theme.TextMuted
import com.fearless.app.ui.theme.TextWhite
import com.fearless.app.ui.theme.WarningAmber
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun SmartwatchConnectScreen(
    heartRateData: HeartRateData,
    heartRateProvider: HeartRateProvider,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val tecnoProvider = heartRateProvider as? TecnoWatchBleProvider
    val isEmulator = tecnoProvider?.isRunningOnEmulator() ?: false

    val bondedDevices: List<DiscoveredBleDevice> by if (tecnoProvider != null) {
        tecnoProvider.bondedDevices.collectAsState()
    } else {
        remember { mutableStateOf(emptyList()) }
    }

    val discoveredDevices: List<DiscoveredBleDevice> by if (tecnoProvider != null) {
        tecnoProvider.discoveredDevices.collectAsState()
    } else {
        remember { mutableStateOf(emptyList()) }
    }

    val isScanning: Boolean by if (tecnoProvider != null) {
        tecnoProvider.isScanning.collectAsState()
    } else {
        remember { mutableStateOf(false) }
    }

    var hasRequestedPermissions by remember { mutableStateOf(false) }

    // Android Bluetooth İzin İsteyici
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms.values.all { it }
        if (granted) {
            tecnoProvider?.refreshBondedDevices()
            coroutineScope.launch { tecnoProvider?.connect() }
        }
    }

    fun requestBlePermissionsAndConnect() {
        hasRequestedPermissions = true
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Ekran açıldığında hemen cihazları yenile ve izin iste
    LaunchedEffect(Unit) {
        tecnoProvider?.refreshBondedDevices()
        requestBlePermissionsAndConnect()
    }

    val formattedTime = remember(heartRateData.lastUpdateTimestamp) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        sdf.format(Date(heartRateData.lastUpdateTimestamp))
    }

    val deltaBpm = abs(heartRateData.currentBpm - heartRateData.baselineBpm)
    val isStabilized = deltaBpm <= FearlessAdaptiveDefaults.HEART_RATE_STABILIZATION_DELTA_THRESHOLD_BPM

    // Sistemde bağlı (telefona bağlı) saat var mı?
    val systemConnectedDevice = bondedDevices.find { it.isSystemConnected }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(NavyCard, CircleShape)
                    .border(1.dp, NavyBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = TextWhite,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Akıllı Saat Bağlantısı",
                    color = TextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bluetooth LE & Nabız Yönetimi",
                    color = CyanPrimary,
                    fontSize = 12.sp
                )
            }

            IconButton(
                onClick = { tecnoProvider?.refreshBondedDevices() },
                modifier = Modifier
                    .size(38.dp)
                    .background(NavyCard, CircleShape)
                    .border(1.dp, NavyBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Yenile",
                    tint = CyanPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // EMULATOR UYARI KARTI
        if (isEmulator) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(16.dp))
                    .border(1.dp, WarningAmber, RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(22.dp))
                    Column {
                        Text("Emülatörde Çalışıyorsunuz", color = WarningAmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Bilgisayar Android emülatörleri fiziksel Bluetooth saatlere doğrudan erişemez. Fiziksel saati bağlamak için APK'yı gerçek telefonunuza yükleyiniz.",
                            color = TextWhite.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // TELEFONA BAĞLI CİHAZ YAKALANDIYSA ÖZEL VURGU KARTI
        if (systemConnectedDevice != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(18.dp))
                    .border(1.5.dp, EmeraldGreen, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(EmeraldGreen, CircleShape)
                            )
                            Text(
                                text = "Telefona Bağlı Saat Tespit Edildi!",
                                color = EmeraldGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = systemConnectedDevice.name,
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "MAC: ${systemConnectedDevice.address} (Telefonunuzun Bluetooth'u ile eşleşmiş ve aktif)",
                        color = TextMuted,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { tecnoProvider?.connectToDevice(systemConnectedDevice.device) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FearLess ile Eşle & Canlı Nabzı Aktar",
                            color = TextDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        val isConnected = heartRateData.connectionState == SmartwatchConnectionState.CONNECTED
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(22.dp))
                .border(1.5.dp, if (isConnected) EmeraldGreen else CyanPrimary, RoundedCornerShape(22.dp))
                .padding(22.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = if (isConnected) AlertRed else TextMuted,
                    modifier = Modifier.size(34.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (heartRateData.currentBpm > 0) "${heartRateData.currentBpm}" else "—",
                        color = TextWhite,
                        fontSize = 50.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "BPM",
                        color = CyanPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                if (isConnected && heartRateData.currentBpm > 0) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (isStabilized) EmeraldGreen.copy(alpha = 0.2f) else AlertRed.copy(alpha = 0.2f),
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                1.dp,
                                if (isStabilized) EmeraldGreen else AlertRed,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (isStabilized) "✓ Nabız Dengeli" else "⚡ Nabız Yüksek (+${deltaBpm} BPM)",
                            color = if (isStabilized) EmeraldGreen else AlertRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = if (isConnected) "CANLI SAAT BAĞLANTISI AKTİF" else "SAAT BAĞLI DEĞİL",
                    color = if (isConnected) EmeraldGreen else TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Cihaz: ${heartRateData.deviceName} • Son: $formattedTime",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // ANA BAĞLANTI BUTONLARI (İzin İste ve Tara)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { requestBlePermissionsAndConnect() },
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                if (isScanning) {
                    CircularProgressIndicator(color = TextDark, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Taranıyor...", color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(imageVector = Icons.AutoMirrored.Filled.BluetoothSearching, contentDescription = null, tint = TextDark)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Saat Tara & Bağlan", color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        tecnoProvider?.disconnect()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyCard),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Bağlantıyı Kes", color = TextMuted, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 1. EŞLEŞMİŞ (BONDED) CİHAZLAR LİSTESİ
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Telefonda Kayıtlı Bluetooth Cihazları (${bondedDevices.size}):",
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Yenile",
                color = CyanPrimary,
                fontSize = 12.sp,
                modifier = Modifier.clickable { tecnoProvider?.refreshBondedDevices() }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (bondedDevices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyCard, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Telefonda eşleştirilmiş cihaz bulunamadı veya Bluetooth izni henüz verilmedi. Lütfen yukarıdaki 'Saat Tara & Bağlan' butonuna basarak izinleri onaylayınız.",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bondedDevices.forEach { dev ->
                    val isConnected = dev.isSystemConnected
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NavyCard, RoundedCornerShape(12.dp))
                            .border(1.dp, if (isConnected) EmeraldGreen else NavyBorder, RoundedCornerShape(12.dp))
                            .clickable { tecnoProvider?.connectToDevice(dev.device) }
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(dev.name, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    if (isConnected) {
                                        Box(
                                            modifier = Modifier
                                                .background(EmeraldGreen.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("● Telefona Bağlı", color = EmeraldGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(dev.address, color = TextMuted, fontSize = 10.sp)
                            }

                            Button(
                                onClick = { tecnoProvider?.connectToDevice(dev.device) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isConnected) EmeraldGreen else CyanPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = if (isConnected) "Seç & Bağla" else "Bağlan",
                                    color = TextDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. YENİ BULUNAN BLUETOOTH CİHAZLAR LİSTESİ
        if (discoveredDevices.isNotEmpty()) {
            Text("Yakındaki Bulunan Cihazlar (Dokunup Bağlanın):", color = CyanPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                discoveredDevices.forEach { dev ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NavyCard, RoundedCornerShape(12.dp))
                            .border(1.dp, CyanPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable { tecnoProvider?.connectToDevice(dev.device) }
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(dev.name, color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("${dev.address} • Sinyal: ${dev.rssi} dBm", color = TextMuted, fontSize = 10.sp)
                            }
                            Button(
                                onClick = { tecnoProvider?.connectToDevice(dev.device) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("Eşle", color = TextDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Güvenlik & Yasal Uyarı
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyCard, RoundedCornerShape(14.dp))
                .border(1.dp, NavyBorder, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = CyanPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "FearLess profesyonel tıbbi veya klinik bir teşhis cihazı değildir. Akıllı saat nabız verileri yalnızca fobi maruziyet egzersizlerinde biofeedback desteği sağlamak içindir.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
