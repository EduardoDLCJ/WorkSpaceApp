package com.edu.workspace.viewmodels

import android.app.Application
import android.content.Context
import android.graphics.Color
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.edu.workspace.model.DeviceType
import com.edu.workspace.model.DeviceUI
import com.edu.workspace.network.ApiEndpoints
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

class SensoresViewModel(application: Application) : AndroidViewModel(application) {

    private val _selectedDevicesWithValues = MutableLiveData<MutableMap<String, String>>(mutableMapOf())
    val selectedDevicesWithValues: LiveData<MutableMap<String, String>> = _selectedDevicesWithValues

    private val _deviceColors = MutableLiveData<MutableMap<String, Int>>(mutableMapOf())
    val deviceColors: LiveData<MutableMap<String, Int>> get() = _deviceColors

    // LiveData para la UI
    private val _devicesUI = MutableLiveData<List<DeviceUI>>(emptyList())
    val devicesUI: LiveData<List<DeviceUI>> = _devicesUI

    // LiveData para manejo de errores y carga
    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadSensoresFromAPI()
    }

    private fun loadSensoresFromAPI() {
        val context = getApplication<Application>().applicationContext
        val sharedPreferences = context.getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        val userId = sharedPreferences.getString("userId", null)

        if (userId.isNullOrBlank()) {
            Log.e("SensoresViewModel", "UserID no encontrado")
            _error.value = "UserID no encontrado"
            return
        }

        _loading.value = true
        _error.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val url = ApiEndpoints.sensoresTotales(userId)
                val request = Request.Builder().url(url).get().build()
                val response = client.newCall(request).execute()

                if (!response.isSuccessful) {
                    Log.e("SensoresViewModel", "Error en respuesta: ${response.code}")
                    _error.postValue("Error al cargar sensores: ${response.code}")
                    _loading.postValue(false)
                    return@launch
                }

                val body = response.body?.string() ?: run {
                    _error.postValue("Respuesta vacía")
                    _loading.postValue(false)
                    return@launch
                }

                val jsonResponse = JSONObject(body)
                val sensoresArray = jsonResponse.getJSONArray("sensores")

                val devicesUIList = mutableListOf<DeviceUI>()
                val colorMap = mutableMapOf<String, Int>()

                for (i in 0 until sensoresArray.length()) {
                    val sensor = sensoresArray.getJSONObject(i)
                    val idSensor = sensor.optString("idSensor")
                    val nombreSensor = sensor.optString("nombreSensor")
                    
                    // Manejar error tipográfico: "tipoSesor" vs "tipoSensor"
                    val tipoSensor = sensor.optString("tipoSensor", "")
                        .ifEmpty { sensor.optString("tipoSesor", "") }
                        .uppercase()
                    
                    if (tipoSensor.isEmpty()) {
                        Log.w("SensoresViewModel", "Sensor sin tipo: $idSensor")
                        continue
                    }
                    
                    val valorSensor = sensor.optInt("valorSensor", 0)
                    val colorString = sensor.optString("color", "")

                    // Convertir tipo de sensor a DeviceType
                    val deviceType = try {
                        DeviceType.valueOf(tipoSensor)
                    } catch (e: Exception) {
                        Log.w("SensoresViewModel", "Tipo de sensor desconocido: $tipoSensor para sensor $idSensor")
                        continue
                    }

                    // Parsear color (solo para sensores de tipo LIGHT, otros usan WHITE por defecto)
                    val color = if (deviceType == DeviceType.LIGHT && colorString.isNotEmpty()) {
                        try {
                            Color.parseColor(colorString)
                        } catch (e: Exception) {
                            Color.WHITE
                        }
                    } else {
                        Color.WHITE
                    }

                    colorMap[idSensor] = color

                    devicesUIList.add(
                        DeviceUI(
                            deviceId = idSensor,
                            name = nombreSensor,
                            type = deviceType,
                            isSelected = false,
                            currentValue = "",
                            color = color
                        )
                    )
                }

                _deviceColors.postValue(colorMap)
                _devicesUI.postValue(devicesUIList)
                _loading.postValue(false)

            } catch (e: Exception) {
                Log.e("SensoresViewModel", "Error al cargar sensores", e)
                _error.postValue("Error: ${e.message}")
                _loading.postValue(false)
            }
        }
    }

    fun toggleDeviceSelection(deviceId: String, isSelected: Boolean) {
        val current = _selectedDevicesWithValues.value?.toMutableMap() ?: mutableMapOf()
        if (isSelected) {
            current[deviceId] = ""
        } else {
            current.remove(deviceId)
        }
        _selectedDevicesWithValues.value = current
        updateDevicesUI()
    }

    fun updateDeviceValue(deviceId: String, value: String) {
        val current = _selectedDevicesWithValues.value?.toMutableMap() ?: mutableMapOf()
        current[deviceId] = value
        _selectedDevicesWithValues.value = current
        updateDevicesUI()
    }

    fun updateDeviceColor(deviceId: String, color: Int) {
        val current = _deviceColors.value?.toMutableMap() ?: mutableMapOf()
        current[deviceId] = color
        _deviceColors.value = current
        updateDevicesUI()
    }

    private fun updateDevicesUI() {
        val currentDevices = _devicesUI.value ?: emptyList()
        val selected = _selectedDevicesWithValues.value ?: emptyMap()
        val colors = _deviceColors.value ?: emptyMap()

        val list = currentDevices.map { device ->
            device.copy(
                isSelected = selected.containsKey(device.deviceId),
                currentValue = selected[device.deviceId] ?: "",
                color = colors[device.deviceId] ?: device.color
            )
        }
        _devicesUI.value = list
    }

    fun refreshSensores() {
        loadSensoresFromAPI()
    }
}