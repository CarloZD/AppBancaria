package com.example.micajero_virtual

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf

class CajeroState {
    var saldo by mutableStateOf(1000.00)
    val historial = mutableStateListOf<String>()
}
