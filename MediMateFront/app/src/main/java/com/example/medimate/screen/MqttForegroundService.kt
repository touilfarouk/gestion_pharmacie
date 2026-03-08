package com.example.medimate.screen

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.medimate.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.eclipse.paho.client.mqttv3.*
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.util.concurrent.Executors
class MqttForegroundService : Service(), MqttCallback {

    private lateinit var mqttClient: MqttClient
    private var brokerUrl: String? = null
    private val clientId = MqttClient.generateClientId()

    private val channelId = "mqtt_foreground_service"
    private val channelName = "MQTT Foreground Service"

    private val brokerBaseUrl = "tcp://105.96.71.114:1883"

    // Coroutine scope for background tasks
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForegroundService()
        setBrokerAndConnect()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for MQTT Foreground Service"
                enableVibration(true)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    null
                )
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("ForegroundServiceType")
    private fun startForegroundService() {
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("MQTT Service Running")
            .setContentText("Listening for MQTT messages")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()

        startForeground(1, notification)
    }

    private fun setBrokerAndConnect() {
        brokerUrl = brokerBaseUrl
        connectToMqttBroker()
    }

    private fun connectToMqttBroker() {
        serviceScope.launch {
            try {
                mqttClient = MqttClient(brokerUrl ?: brokerBaseUrl, clientId, MemoryPersistence())
                val options = MqttConnectOptions().apply {
                    isCleanSession = true
                    isAutomaticReconnect = true
                }
                mqttClient.connect(options)
                mqttClient.setCallback(this@MqttForegroundService)
                mqttClient.subscribe("product/added")
                Log.d("MQTT", "Connected to broker and subscribed to topic")
            } catch (e: MqttException) {
                Log.e("MQTT", "Connection failed", e)
                delay(5000) // Delay before retrying
                connectToMqttBroker() // Retry connection
            }
        }
    }

    override fun connectionLost(cause: Throwable?) {
        Log.d("MQTT", "Connection lost")
        serviceScope.launch {
            delay(5000) // Delay before retrying
            connectToMqttBroker() // Retry connection
        }
    }

    override fun messageArrived(topic: String?, message: MqttMessage?) {
        val payload = String(message?.payload ?: byteArrayOf())
        Log.d("MQTT", "Message received: $payload on topic: $topic")
        showNotification(payload)
    }

    override fun deliveryComplete(token: IMqttDeliveryToken?) {
        Log.d("MQTT", "Delivery complete")
    }

    private fun showNotification(message: String) {
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("New MQTT Message")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Corrected constant
            .setAutoCancel(true)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setVibrate(longArrayOf(1000, 1000, 1000))
            .build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.launch {
            try {
                if (::mqttClient.isInitialized && mqttClient.isConnected) {
                    mqttClient.disconnect()
                    Log.d("MQTT", "Disconnected from broker")
                }
            } catch (e: MqttException) {
                Log.e("MQTT", "Disconnection failed", e)
            }
        }
        serviceScope.cancel() // Cancel the coroutine scope when the service is destroyed
    }
}
