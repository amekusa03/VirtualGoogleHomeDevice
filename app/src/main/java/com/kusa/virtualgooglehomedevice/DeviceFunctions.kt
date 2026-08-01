package com.kusa.virtualgooglehomedevice

import androidx.appfunctions.AppFunctionContext
import androidx.appfunctions.service.AppFunction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Functions to control the Ubuntu PC directly.
 */
class DeviceFunctions {

    /**
     * Turns the PC on using Wake-on-LAN.
     *
     * @param appFunctionContext The execution context.
     * @return True if the WOL packet was sent.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun turnOn(appFunctionContext: AppFunctionContext): Boolean {
        return withContext(Dispatchers.IO) {
            DeviceRepository.sendWakeOnLan(appFunctionContext.context)
            true
        }
    }

    /**
     * Turns the PC off using a TCP command.
     *
     * @param appFunctionContext The execution context.
     * @return True if the shutdown command was sent.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun turnOff(appFunctionContext: AppFunctionContext): Boolean {
        return withContext(Dispatchers.IO) {
            DeviceRepository.sendShutdownCommand(appFunctionContext.context)
            true
        }
    }

    /**
     * Checks if the PC is currently online (responding to Ping).
     *
     * @param appFunctionContext The execution context.
     * @return True if the PC is online.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getStatus(appFunctionContext: AppFunctionContext): Boolean {
        return withContext(Dispatchers.IO) {
            DeviceRepository.powerStatus.value
        }
    }
}
