package com.kusa.virtualgooglehomedevice

import android.content.Context
import android.util.Log
import androidx.preference.PreferenceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.Socket

object DeviceRepository {
    private val _powerStatus = MutableStateFlow(false)
    val powerStatus: StateFlow<Boolean> = _powerStatus.asStateFlow()

    suspend fun startMonitoring(context: Context) {
        while (true) {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val ip = prefs.getString("pc_ip", "192.168.1.100") ?: "192.168.1.100"
            val isAlive = checkPing(ip)
            _powerStatus.value = isAlive
            delay(2000)
        }
    }

    private suspend fun checkPing(ip: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val address = InetAddress.getByName(ip)
            address.isReachable(1000)
        } catch (e: Exception) {
            false
        }
    }

    suspend fun sendWakeOnLan(context: Context) = withContext(Dispatchers.IO) {
        try {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val mac = prefs.getString("pc_mac", "AA:BB:CC:DD:EE:FF") ?: "AA:BB:CC:DD:EE:FF"
            
            val macBytes = getMacBytes(mac)
            val bytes = ByteArray(6 + 16 * macBytes.size)
            for (i in 0..5) bytes[i] = 0xff.toByte()
            for (i in 1..16) {
                System.arraycopy(macBytes, 0, bytes, i * 6, 6)
            }

            val address = InetAddress.getByName("255.255.255.255")
            val packet = DatagramPacket(bytes, bytes.size, address, 9)
            val socket = DatagramSocket()
            socket.broadcast = true
            socket.send(packet)
            socket.close()
            Log.d("DeviceRepository", "WOL Packet Sent to $mac")
        } catch (e: Exception) {
            Log.e("DeviceRepository", "Failed to send WOL", e)
        }
    }

    suspend fun sendShutdownCommand(context: Context) = withContext(Dispatchers.IO) {
        try {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val ip = prefs.getString("pc_ip", "192.168.1.100") ?: "192.168.1.100"
            val port = prefs.getString("pc_shutdown_port", "8888")?.toIntOrNull() ?: 8888
            val token = prefs.getString("pc_shutdown_token", "secure_pc_shutdown_token_12345") ?: "secure_pc_shutdown_token_12345"

            Socket(ip, port).use { socket ->
                socket.getOutputStream().write(token.toByteArray())
                socket.getOutputStream().flush()
                Log.d("DeviceRepository", "Shutdown Command Sent to $ip:$port")
            }
        } catch (e: Exception) {
            Log.e("DeviceRepository", "Failed to send Shutdown", e)
        }
    }

    private fun getMacBytes(macStr: String): ByteArray {
        val bytes = ByteArray(6)
        val hex = macStr.split(":")
        for (i in 0..5) {
            bytes[i] = hex[i].toInt(16).toByte()
        }
        return bytes
    }
}
