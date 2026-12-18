package com.fearless.app.data.provider

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.ParcelUuid
import android.util.Log
import com.fearless.app.data.model.HeartRateData
import com.fearless.app.data.model.SmartwatchConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.ArrayDeque
import java.util.UUID

data class DiscoveredBleDevice(
    val device: BluetoothDevice,
    val name: String,
    val address: String,
    val rssi: Int = -50,
    val isBonded: Boolean = false,
    val isSystemConnected: Boolean = false
)

/**
 * Evrensel Akıllı Saat Bluetooth LE (BLE GATT) Sürücüsü.
 *
 * - Standart Heart Rate Service (0x180D / 0x2A37) destekleyen tüm akıllı saat ve bilekliklerle uyumludur.
 * - Aktif bağlantı (autoConnect = false), sıralı descriptor abonelik kuyruğu ve hem notify hem read desteği içerir.
 */
class TecnoWatchBleProvider(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) : HeartRateProvider {

    private val _heartRateData = MutableStateFlow(
        HeartRateData(
            currentBpm = 0,
            baselineBpm = 70,
            connectionState = SmartwatchConnectionState.DISCONNECTED,
            isSimulated = false,
            deviceName = "Akıllı Saat",
            batteryPercent = 0
        )
    )
    override val heartRateData: StateFlow<HeartRateData> = _heartRateData.asStateFlow()

    private val _bondedDevices = MutableStateFlow<List<DiscoveredBleDevice>>(emptyList())
    val bondedDevices: StateFlow<List<DiscoveredBleDevice>> = _bondedDevices.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<DiscoveredBleDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<DiscoveredBleDevice>> = _discoveredDevices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private var bluetoothGatt: BluetoothGatt? = null
    private var lastConnectedDevice: BluetoothDevice? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private var connectTimeoutRunnable: Runnable? = null

    private var lastLiveBpmTimestamp: Long = 0L
    private var isGattConnected: Boolean = false
    private var hrMeasurementChar: BluetoothGattCharacteristic? = null
    private val subscriptionQueue = ArrayDeque<BluetoothGattCharacteristic>()

    init {
        refreshBondedDevices()
    }

    override fun isSimulated(): Boolean = false

    override fun setStimulusIntensity(intensityMultiplier: Float) {}

    override fun setCalmingExerciseActive(isActive: Boolean) {}

    override fun simulateManualBpm(bpm: Int) {}

    override fun setConnectionState(state: SmartwatchConnectionState) {
        _heartRateData.value = _heartRateData.value.copy(connectionState = state)
    }

    fun isRunningOnEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.HARDWARE.contains("goldfish") ||
                Build.HARDWARE.contains("ranchu"))
    }

    @SuppressLint("MissingPermission")
    fun isDeviceConnected(device: BluetoothDevice): Boolean {
        return try {
            val gattConn = bluetoothManager?.getConnectionState(device, BluetoothProfile.GATT) == BluetoothProfile.STATE_CONNECTED
            val a2dpConn = bluetoothAdapter?.getProfileConnectionState(BluetoothProfile.A2DP) == BluetoothProfile.STATE_CONNECTED
            val headsetConn = bluetoothAdapter?.getProfileConnectionState(BluetoothProfile.HEADSET) == BluetoothProfile.STATE_CONNECTED
            gattConn || a2dpConn || headsetConn
        } catch (e: Exception) {
            false
        }
    }

    private fun isLikelyWatchName(name: String): Boolean {
        val keywords = listOf(
            "watch", "band", "fit", "mi ", "amazfit", "huawei", "honor",
            "galaxy", "garmin", "polar", "tecno", "haylou", "realme",
            "redmi", "bip", "gts", "gtr", "coros", "suunto", "smart", "wear", "hrm"
        )
        return keywords.any { name.contains(it, ignoreCase = true) }
    }

    @SuppressLint("MissingPermission")
    fun refreshBondedDevices(): List<DiscoveredBleDevice> {
        val adapter = bluetoothAdapter ?: return emptyList()
        val list = try {
            adapter.bondedDevices?.map { device ->
                val dName = try { device.name ?: "Bluetooth Cihazı" } catch (e: Exception) { "Bluetooth Cihazı" }
                val isConnected = isDeviceConnected(device)
                DiscoveredBleDevice(
                    device = device,
                    name = dName,
                    address = device.address,
                    rssi = -55,
                    isBonded = true,
                    isSystemConnected = isConnected
                )
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        _bondedDevices.value = list
        return list
    }

    fun getBondedDevices(): List<DiscoveredBleDevice> = refreshBondedDevices()

    @SuppressLint("MissingPermission")
    override suspend fun connect() {
        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _heartRateData.value = _heartRateData.value.copy(
                connectionState = SmartwatchConnectionState.DISCONNECTED,
                isSimulated = false,
                deviceName = "Bluetooth Kapalı"
            )
            return
        }

        val bonded = refreshBondedDevices()
        val connectedWatch = bonded.find { it.isSystemConnected && isLikelyWatchName(it.name) }
        val anyWatchBonded = bonded.find { isLikelyWatchName(it.name) }
        val target = connectedWatch ?: anyWatchBonded ?: bonded.find { it.isSystemConnected }

        if (target != null) {
            connectToDevice(target.device)
        } else {
            startBleScan()
        }
    }

    @SuppressLint("MissingPermission")
    fun startBleScan() {
        val scanner = bluetoothAdapter?.bluetoothLeScanner ?: return
        refreshBondedDevices()
        _discoveredDevices.value = emptyList()
        _isScanning.value = true
        if (!isGattConnected) {
            setConnectionState(SmartwatchConnectionState.CONNECTING)
        }

        mainHandler.postDelayed({
            stopBleScan()
            if (!isGattConnected && _heartRateData.value.connectionState == SmartwatchConnectionState.CONNECTING) {
                setConnectionState(SmartwatchConnectionState.DISCONNECTED)
            }
        }, 12000)

        try {
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            scanner.startScan(null, settings, scanCallback)
        } catch (e: Exception) {
            _isScanning.value = false
            setConnectionState(SmartwatchConnectionState.PERMISSION_REQUIRED)
        }
    }

    @SuppressLint("MissingPermission")
    fun stopBleScan() {
        if (_isScanning.value) {
            _isScanning.value = false
            try {
                bluetoothAdapter?.bluetoothLeScanner?.stopScan(scanCallback)
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            val device = result?.device ?: return
            val name = try {
                device.name ?: result.scanRecord?.deviceName ?: "BLE Cihazı (${device.address.takeLast(5)})"
            } catch (e: Exception) {
                result.scanRecord?.deviceName ?: "BLE Cihazı (${device.address.takeLast(5)})"
            }
            val rssi = result.rssi
            val hasHrUuid = result.scanRecord?.serviceUuids?.contains(ParcelUuid(HEART_RATE_SERVICE_UUID)) == true

            val current = _discoveredDevices.value.toMutableList()
            val existingIndex = current.indexOfFirst { it.address == device.address }
            val isSysConnected = isDeviceConnected(device)
            val item = DiscoveredBleDevice(device, name, device.address, rssi, isBonded = false, isSystemConnected = isSysConnected)
            if (existingIndex >= 0) {
                current[existingIndex] = item
            } else {
                // Saat veya HR servisi olanları listenin üstüne koy
                if (hasHrUuid || isLikelyWatchName(name)) {
                    current.add(0, item)
                } else {
                    current.add(item)
                }
            }
            _discoveredDevices.value = current

            // Eğer standart Kalp Atışı Servisi (0x180D) yayınlıyorsa otomatik bağlan
            if (hasHrUuid && !isGattConnected) {
                stopBleScan()
                connectToDevice(device)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            _isScanning.value = false
            if (!isGattConnected) {
                setConnectionState(SmartwatchConnectionState.DISCONNECTED)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(device: BluetoothDevice) {
        lastConnectedDevice = device
        stopBleScan()
        isGattConnected = false
        hrMeasurementChar = null
        subscriptionQueue.clear()

        connectTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }

        val deviceName = try { device.name ?: "Akıllı Saat" } catch (e: Exception) { "Akıllı Saat" }
        _heartRateData.value = _heartRateData.value.copy(
            deviceName = deviceName,
            connectionState = SmartwatchConnectionState.CONNECTING
        )

        try {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
        } catch (e: Exception) {
            // ignore
        }
        bluetoothGatt = null

        // Kritik Düzeltme: Doğrudan aktif bağlantı için autoConnect = false kullanılır!
        bluetoothGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } else {
            device.connectGatt(context, false, gattCallback)
        }

        // 12 saniye içinde gerçek GATT bağlantısı kurulmazsa kullanıcıyı bilgilendir
        val timeout = Runnable {
            if (!isGattConnected && _heartRateData.value.connectionState == SmartwatchConnectionState.CONNECTING) {
                Log.w("FearLessBLE", "GATT connection timeout for $deviceName")
                try {
                    bluetoothGatt?.close()
                } catch (_: Exception) { }
                bluetoothGatt = null
                setConnectionState(SmartwatchConnectionState.DISCONNECTED)
            }
        }
        connectTimeoutRunnable = timeout
        mainHandler.postDelayed(timeout, 12000L)
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @SuppressLint("MissingPermission")
        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            Log.d("FearLessBLE", "onConnectionStateChange: status=$status, newState=$newState")

            if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                isGattConnected = true
                connectTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }

                val dName = try { gatt?.device?.name ?: "Akıllı Saat" } catch (e: Exception) { "Akıllı Saat" }
                _heartRateData.value = _heartRateData.value.copy(
                    connectionState = SmartwatchConnectionState.CONNECTED,
                    isSimulated = false,
                    deviceName = dName
                )

                mainHandler.postDelayed({
                    try {
                        gatt?.discoverServices()
                    } catch (e: Exception) {
                        Log.e("FearLessBLE", "discoverServices failed", e)
                    }
                }, 600)
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                isGattConnected = false
                hrMeasurementChar = null
                subscriptionQueue.clear()
                connectTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }

                val dev = gatt?.device ?: lastConnectedDevice
                val hasRecentLiveBpm = (System.currentTimeMillis() - lastLiveBpmTimestamp) < (5 * 60 * 1000L)

                if (hasRecentLiveBpm) {
                    val dName = try { dev?.name ?: "Akıllı Saat" } catch (e: Exception) { "Akıllı Saat" }
                    _heartRateData.value = _heartRateData.value.copy(
                        connectionState = SmartwatchConnectionState.CONNECTED,
                        isSimulated = false,
                        deviceName = dName
                    )
                } else {
                    _heartRateData.value = _heartRateData.value.copy(
                        connectionState = SmartwatchConnectionState.DISCONNECTED
                    )
                }

                // Kopma sonrası 4 saniye sonra arka planda yeniden bağlanmayı dene
                if (dev != null) {
                    mainHandler.postDelayed({
                        try {
                            gatt?.connect()
                        } catch (_: Exception) { }
                    }, 4000)
                }
            } else if (status != BluetoothGatt.GATT_SUCCESS) {
                isGattConnected = false
                try { gatt?.close() } catch (_: Exception) { }
                bluetoothGatt = null
                setConnectionState(SmartwatchConnectionState.DISCONNECTED)
            }
        }

        @SuppressLint("MissingPermission")
        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS || gatt == null) return

            subscriptionQueue.clear()
            val hrService = gatt.getService(HEART_RATE_SERVICE_UUID)
            val stdHrChar = hrService?.getCharacteristic(HEART_RATE_MEASUREMENT_UUID)

            if (stdHrChar != null) {
                hrMeasurementChar = stdHrChar
                subscriptionQueue.add(stdHrChar)
                Log.d("FearLessBLE", "Found standard Heart Rate Measurement characteristic (0x2A37)")
            } else {
                // Standart 0x180D yoksa notify/indicate destekleyen karakteristikleri sıraya al
                for (service in gatt.services) {
                    for (characteristic in service.characteristics) {
                        val props = characteristic.properties
                        val canNotifyOrIndicate = (props and BluetoothGattCharacteristic.PROPERTY_NOTIFY) != 0 ||
                                (props and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0
                        if (canNotifyOrIndicate && characteristic.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG_UUID) != null) {
                            subscriptionQueue.add(characteristic)
                        }
                    }
                }
                Log.d("FearLessBLE", "Queued ${subscriptionQueue.size} notify/indicate characteristics")
            }

            subscribeNextCharacteristic(gatt)
        }

        @SuppressLint("MissingPermission")
        private fun subscribeNextCharacteristic(gatt: BluetoothGatt) {
            val nextChar = subscriptionQueue.poll()
            if (nextChar == null) {
                // Tüm abonelikler tamamlandı -> eğer READ destekleniyorsa ilk okumayı yap
                val target = hrMeasurementChar
                if (target != null && (target.properties and BluetoothGattCharacteristic.PROPERTY_READ) != 0) {
                    try {
                        gatt.readCharacteristic(target)
                    } catch (_: Exception) { }
                }
                return
            }

            try {
                gatt.setCharacteristicNotification(nextChar, true)
                val descriptor = nextChar.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG_UUID)
                if (descriptor != null) {
                    val isIndicate = (nextChar.properties and BluetoothGattCharacteristic.PROPERTY_INDICATE) != 0 &&
                            (nextChar.properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY) == 0
                    val value = if (isIndicate) {
                        BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
                    } else {
                        BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        gatt.writeDescriptor(descriptor, value)
                    } else {
                        @Suppress("DEPRECATION")
                        descriptor.value = value
                        @Suppress("DEPRECATION")
                        gatt.writeDescriptor(descriptor)
                    }
                } else {
                    subscribeNextCharacteristic(gatt)
                }
            } catch (e: Exception) {
                Log.w("FearLessBLE", "Failed to subscribe characteristic ${nextChar.uuid}", e)
                subscribeNextCharacteristic(gatt)
            }
        }

        override fun onDescriptorWrite(gatt: BluetoothGatt?, descriptor: BluetoothGattDescriptor?, status: Int) {
            if (gatt != null) {
                subscribeNextCharacteristic(gatt)
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicRead(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS && characteristic != null) {
                @Suppress("DEPRECATION")
                val value = characteristic.value ?: return
                parseHeartRateValue(value, isStandardHr = characteristic.uuid == HEART_RATE_MEASUREMENT_UUID)
            }
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                parseHeartRateValue(value, isStandardHr = characteristic.uuid == HEART_RATE_MEASUREMENT_UUID)
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt?,
            characteristic: BluetoothGattCharacteristic?
        ) {
            @Suppress("DEPRECATION")
            val value = characteristic?.value ?: return
            parseHeartRateValue(value, isStandardHr = characteristic.uuid == HEART_RATE_MEASUREMENT_UUID)
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            parseHeartRateValue(value, isStandardHr = characteristic.uuid == HEART_RATE_MEASUREMENT_UUID)
        }
    }

    private fun parseHeartRateValue(value: ByteArray, isStandardHr: Boolean) {
        if (value.isEmpty()) return

        val bpm: Int? = if (isStandardHr) {
            val flag = value[0].toInt()
            val format16 = (flag and 0x01) != 0
            if (format16) {
                if (value.size >= 3) (value[1].toInt() and 0xFF) or ((value[2].toInt() and 0xFF) shl 8) else null
            } else {
                if (value.size >= 2) value[1].toInt() and 0xFF else null
            }
        } else {
            // Özel karakteristikler için güvenli çıkarım (ör. [flags, bpm] veya tek byte bpm)
            when {
                value.size == 1 -> value[0].toInt() and 0xFF
                value.size in 2..4 -> value[1].toInt() and 0xFF
                else -> null
            }
        }

        if (bpm != null && bpm in 40..210) {
            lastLiveBpmTimestamp = System.currentTimeMillis()
            Log.d("FearLessBLE", "Live BPM parsed: $bpm")

            _heartRateData.value = _heartRateData.value.copy(
                currentBpm = bpm,
                isSimulated = false,
                connectionState = SmartwatchConnectionState.CONNECTED,
                lastUpdateTimestamp = System.currentTimeMillis()
            )
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun disconnect() {
        lastLiveBpmTimestamp = 0L
        isGattConnected = false
        hrMeasurementChar = null
        subscriptionQueue.clear()
        connectTimeoutRunnable?.let { mainHandler.removeCallbacks(it) }
        stopBleScan()
        try {
            bluetoothGatt?.disconnect()
            bluetoothGatt?.close()
        } catch (e: Exception) {
            // ignore
        }
        bluetoothGatt = null
        setConnectionState(SmartwatchConnectionState.DISCONNECTED)
    }

    @SuppressLint("MissingPermission")
    override suspend fun requestFreshHeartRate(timeoutMs: Long): Boolean {
        val gatt = bluetoothGatt
        if (gatt == null || !isGattConnected) {
            val dev = lastConnectedDevice
            if (dev != null) {
                mainHandler.post { connectToDevice(dev) }
            }
            delay(timeoutMs)
            return lastLiveBpmTimestamp > 0L
        }

        val timestampBefore = lastLiveBpmTimestamp

        try {
            val hrChar = hrMeasurementChar
                ?: gatt.getService(HEART_RATE_SERVICE_UUID)?.getCharacteristic(HEART_RATE_MEASUREMENT_UUID)
            if (hrChar != null) {
                gatt.setCharacteristicNotification(hrChar, true)
                val descriptor = hrChar.getDescriptor(CLIENT_CHARACTERISTIC_CONFIG_UUID)
                if (descriptor != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        gatt.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                    } else {
                        @Suppress("DEPRECATION")
                        descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                        @Suppress("DEPRECATION")
                        gatt.writeDescriptor(descriptor)
                    }
                }

                if ((hrChar.properties and BluetoothGattCharacteristic.PROPERTY_READ) != 0) {
                    delay(300)
                    gatt.readCharacteristic(hrChar)
                }
            }
        } catch (e: Exception) {
            Log.w("FearLessHR", "requestFreshHeartRate error", e)
        }

        val pollInterval = 200L
        var waited = 0L
        while (waited < timeoutMs) {
            delay(pollInterval)
            waited += pollInterval
            if (lastLiveBpmTimestamp > timestampBefore) {
                return true
            }
        }
        return false
    }

    companion object {
        val HEART_RATE_SERVICE_UUID: UUID = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb")
        val HEART_RATE_MEASUREMENT_UUID: UUID = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb")
        val CLIENT_CHARACTERISTIC_CONFIG_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
    }
}
