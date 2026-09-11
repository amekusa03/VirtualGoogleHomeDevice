package com.kusa.virtualgooglehomedevice

import android.app.PendingIntent
import android.content.Intent
import android.service.controls.Control
import android.service.controls.ControlsProviderService
import android.service.controls.DeviceTypes
import android.service.controls.actions.BooleanAction
import android.service.controls.actions.ControlAction
import android.service.controls.templates.ControlButton
import android.service.controls.templates.ToggleTemplate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.Flow
import java.util.concurrent.SubmissionPublisher

class PCControlService : ControlsProviderService() {

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Main + job)
    private var updatePublisher: SubmissionPublisher<Control>? = null

    override fun createPublisherForAllAvailable(): Flow.Publisher<Control> {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val control = Control.StatelessBuilder("ubuntu_pc", pendingIntent)
            .setTitle(getString(R.string.control_title))
            .setSubtitle(getString(R.string.control_subtitle))
            .setDeviceType(DeviceTypes.TYPE_OUTLET)
            .build()

        return Flow.Publisher { subscriber ->
            subscriber.onNext(control)
            subscriber.onComplete()
        }
    }

    override fun createPublisherFor(controlIds: MutableList<String>): Flow.Publisher<Control> {
        updatePublisher = SubmissionPublisher()
        
        scope.launch {
            DeviceRepository.powerStatus.collectLatest { isOn ->
                val intent = Intent(this@PCControlService, MainActivity::class.java)
                val pendingIntent = PendingIntent.getActivity(this@PCControlService, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

                val control = Control.StatefulBuilder("ubuntu_pc", pendingIntent)
                    .setTitle(getString(R.string.control_title))
                    .setSubtitle(getString(if (isOn) R.string.control_status_running else R.string.control_status_stopped))
                    .setDeviceType(DeviceTypes.TYPE_OUTLET)
                    .setStatus(Control.STATUS_OK)
                    .setControlTemplate(ToggleTemplate("pc_toggle", ControlButton(isOn, getString(R.string.control_action_power))))
                    .build()
                
                updatePublisher?.submit(control)
            }
        }
        
        return updatePublisher!!
    }

    override fun performControlAction(controlId: String, action: ControlAction, consumer: java.util.function.Consumer<Int>) {
        if (controlId == "ubuntu_pc" && action is BooleanAction) {
            consumer.accept(ControlAction.RESPONSE_OK)
            scope.launch {
                if (action.newState) {
                    DeviceRepository.sendWakeOnLan(applicationContext)
                } else {
                    DeviceRepository.sendShutdownCommand(applicationContext)
                }
            }
        } else {
            consumer.accept(ControlAction.RESPONSE_UNKNOWN)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}
