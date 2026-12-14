package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HardwareCollector
import com.example.data.ShortcutsCatalog
import com.example.data.SystemCollector
import com.example.model.DeviceProbeUiState
import com.example.model.LiveSensorReading
import com.example.model.LiveTelemetry
import com.example.model.QuickSensorSnapshot
import com.example.model.SensorDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.sqrt

class DeviceProbeViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val _uiState = MutableStateFlow(DeviceProbeUiState())
    val uiState: StateFlow<DeviceProbeUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null
    private var activeSensorListener: SensorEventListener? = null
    private var quickSensorListener: SensorEventListener? = null

    private var lastAccel: FloatArray? = null
    private var lastMag: FloatArray? = null
    private var lastQuickUpdateMs = 0L
    private var lastOscUpdateMs = 0L

    init {
        refreshAllSpecs()
        startLiveTelemetryPolling()
        startQuickAmbientSensors()
    }

    fun refreshAllSpecs() {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val identity = SystemCollector.collectDeviceIdentity(appContext)
                val hardware = HardwareCollector.collectAllHardwareSections(appContext)
                val system = SystemCollector.collectAllSystemSections(appContext)
                val features = SystemCollector.collectSystemFeatures(appContext)
                val sensors = SystemCollector.collectAllSensors(appContext)
                val shortcuts = ShortcutsCatalog.buildCatalog(appContext)
                val ram = HardwareCollector.collectRamTelemetry(appContext)
                val storage = HardwareCollector.collectStorageTelemetry()
                val battery = HardwareCollector.collectBatteryTelemetry(appContext)
                val cores = HardwareCollector.collectCpuCores()
                val net = SystemCollector.collectActiveNetworkSummary(appContext)

                val cpuRatio = computeAverageCpuRatio(cores)
                val live = LiveTelemetry(
                    ram = ram,
                    storage = storage,
                    battery = battery,
                    cpuCores = cores,
                    uptimeFormatted = SystemCollector.formatUptime(),
                    activeNetworkSummary = net,
                    ramHistory = List(16) { ram.usedPercent },
                    cpuLoadHistory = List(16) { cpuRatio }
                )
                Tuple7(identity, hardware, system, features, sensors, shortcuts, live)
            }

            _uiState.update { current ->
                val defaultSensor = current.selectedSensorId
                    ?: result.sensors.firstOrNull { it.type == Sensor.TYPE_ACCELEROMETER }?.id
                    ?: result.sensors.firstOrNull()?.id

                current.copy(
                    isLoading = false,
                    identity = result.identity,
                    hardwareSections = result.hardware,
                    systemSections = result.system,
                    systemFeatures = result.features,
                    sensors = result.sensors,
                    shortcuts = result.shortcuts,
                    live = result.live,
                    selectedSensorId = defaultSensor
                )
            }

            // Auto-attach oscilloscope to default sensor once loaded
            _uiState.value.selectedSensorId?.let { id ->
                if (activeSensorListener == null) {
                    selectSensor(id)
                }
            }
        }
    }

    private fun startLiveTelemetryPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(1500L)
                val ram = HardwareCollector.collectRamTelemetry(appContext)
                val storage = HardwareCollector.collectStorageTelemetry()
                val battery = HardwareCollector.collectBatteryTelemetry(appContext)
                val cores = HardwareCollector.collectCpuCores()
                val net = SystemCollector.collectActiveNetworkSummary(appContext)
                val uptime = SystemCollector.formatUptime()
                val cpuRatio = computeAverageCpuRatio(cores)

                _uiState.update { state ->
                    val nextRamHist = (state.live.ramHistory + ram.usedPercent).takeLast(32)
                    val nextCpuHist = (state.live.cpuLoadHistory + cpuRatio).takeLast(32)
                    state.copy(
                        live = state.live.copy(
                            ram = ram,
                            storage = storage,
                            battery = battery,
                            cpuCores = cores,
                            uptimeFormatted = uptime,
                            activeNetworkSummary = net,
                            ramHistory = nextRamHist,
                            cpuLoadHistory = nextCpuHist
                        )
                    )
                }
            }
        }
    }

    private fun computeAverageCpuRatio(cores: List<com.example.model.CpuCoreInfo>): Float {
        val ratios = cores.mapNotNull { c ->
            if (c.currentMhz != null && c.maxMhz != null && c.maxMhz > 0) {
                (c.currentMhz.toFloat() / c.maxMhz.toFloat()).coerceIn(0.05f, 1f)
            } else null
        }
        return if (ratios.isNotEmpty()) ratios.average().toFloat() else 0.35f
    }

    fun selectSensor(sensorId: String) {
        unregisterActiveSensor()
        val descriptor = _uiState.value.sensors.firstOrNull { it.id == sensorId } ?: return
        _uiState.update {
            it.copy(
                selectedSensorId = sensorId,
                liveSensorReading = LiveSensorReading(sensorId = sensorId)
            )
        }

        val matchingSensor = sensorManager.getSensorList(descriptor.type)
            .firstOrNull { it.name == descriptor.name }
            ?: sensorManager.getDefaultSensor(descriptor.type)
            ?: return

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val now = System.currentTimeMillis()
                if (now - lastOscUpdateMs < 70L) return
                lastOscUpdateMs = now

                val vals = event.values.toList()
                val x = vals.getOrNull(0) ?: 0f
                val y = vals.getOrNull(1) ?: 0f
                val z = vals.getOrNull(2) ?: 0f

                _uiState.update { state ->
                    val prev = state.liveSensorReading?.takeIf { it.sensorId == sensorId }
                        ?: LiveSensorReading(sensorId)
                    state.copy(
                        liveSensorReading = prev.copy(
                            values = vals,
                            accuracy = event.accuracy,
                            historyX = (prev.historyX + x).takeLast(55),
                            historyY = if (vals.size >= 2) (prev.historyY + y).takeLast(55) else emptyList(),
                            historyZ = if (vals.size >= 3) (prev.historyZ + z).takeLast(55) else emptyList()
                        )
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        activeSensorListener = listener
        runCatching {
            sensorManager.registerListener(listener, matchingSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    private fun startQuickAmbientSensors() {
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val light = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        val pressure = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> lastAccel = event.values.clone()
                    Sensor.TYPE_MAGNETIC_FIELD -> lastMag = event.values.clone()
                }
                val now = System.currentTimeMillis()
                if (now - lastQuickUpdateMs < 200L) return
                lastQuickUpdateMs = now

                var az: Float? = null
                val a = lastAccel
                val m = lastMag
                if (a != null && m != null) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, a, m)) {
                        val orient = FloatArray(3)
                        SensorManager.getOrientation(r, orient)
                        val deg = Math.toDegrees(orient[0].toDouble()).toFloat()
                        az = (deg + 360f) % 360f
                    }
                } else if (m != null && m.size >= 2) {
                    az = ((Math.toDegrees(atan2(m[1].toDouble(), m[0].toDouble())).toFloat()) + 360f) % 360f
                }

                val gForce = a?.let {
                    sqrt(it[0] * it[0] + it[1] * it[1] + it[2] * it[2]) / SensorManager.GRAVITY_EARTH
                }

                _uiState.update { state ->
                    val prev = state.quickSensorSnapshot
                    state.copy(
                        quickSensorSnapshot = QuickSensorSnapshot(
                            azimuthDeg = az ?: prev.azimuthDeg,
                            accelMagnitudeG = gForce ?: prev.accelMagnitudeG,
                            lightLux = if (event.sensor.type == Sensor.TYPE_LIGHT) event.values.firstOrNull() else prev.lightLux,
                            pressureHpa = if (event.sensor.type == Sensor.TYPE_PRESSURE) event.values.firstOrNull() else prev.pressureHpa
                        )
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        quickSensorListener = listener
        listOfNotNull(accel, mag, light, pressure).forEach { s ->
            runCatching { sensorManager.registerListener(listener, s, SensorManager.SENSOR_DELAY_NORMAL) }
        }
    }

    private fun unregisterActiveSensor() {
        activeSensorListener?.let {
            runCatching { sensorManager.unregisterListener(it) }
        }
        activeSensorListener = null
    }

    fun toggleTheme() {
        _uiState.update { it.copy(darkTheme = !it.darkTheme) }
    }

    fun setSearchOpen(open: Boolean) {
        _uiState.update { it.copy(isSearchOpen = open, searchQuery = if (!open) "" else it.searchQuery) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setHardwareLabOpen(open: Boolean) {
        _uiState.update { it.copy(isHardwareLabOpen = open) }
    }

    fun buildFullMarkdownReport(): String {
        val state = _uiState.value
        val sb = StringBuilder()
        sb.appendLine("# 极客探针 · 全机硬件体检报告")
        sb.appendLine()
        sb.appendLine("- **设备型号**: ${state.identity.marketingName}")
        sb.appendLine("- **处理器平台**: ${state.identity.socLabel}")
        sb.appendLine("- **操作系统**: ${state.identity.androidVersion} (API ${state.identity.apiLevel}) · 安全补丁 ${state.identity.securityPatch}")
        sb.appendLine("- **屏幕规格**: ${state.identity.resolutionSummary} @ ${state.identity.refreshRateHz}Hz")
        sb.appendLine("- **开机时长**: ${state.live.uptimeFormatted}")
        sb.appendLine()

        (state.hardwareSections + state.systemSections).forEach { section ->
            sb.appendLine("## ${section.title}")
            section.items.forEach { item ->
                sb.append("- **${item.label}**: ${item.value}")
                if (!item.detail.isNullOrBlank()) sb.append(" (${item.detail})")
                sb.appendLine()
            }
            sb.appendLine()
        }

        sb.appendLine("## 传感器清单 (${state.sensors.size} 个)")
        state.sensors.forEach { s ->
            sb.appendLine("- ${s.typeName}: ${s.name} (${s.vendor}, ${String.format(Locale.US, "%.2f", s.powerMa)}mA)")
        }
        return sb.toString()
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
        unregisterActiveSensor()
        quickSensorListener?.let {
            runCatching { sensorManager.unregisterListener(it) }
        }
    }

    private data class Tuple7<A, B, C, D, E, F, G>(
        val identity: A,
        val hardware: B,
        val system: C,
        val features: D,
        val sensors: E,
        val shortcuts: F,
        val live: G
    )
}
