package com.example.medimate.screen

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.medimate.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttException
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
//curl -X POST -F "name=Test Product" -F "price=10.99" -F "category=Electronics" -F "stock=100" -F "certified=Yes" http://105.98.231.161:3000/addProduct
class MqttClientHelper(private val context: Context) : MqttCallback {

    private var brokerUrl: String? = null
    private val clientId = MqttClient.generateClientId()
    private lateinit var mqttClient: MqttClient

    private var onMessageReceived: ((String) -> Unit)? = null

    private val brokerBaseUrl = "tcp://105.96.71.114:1883"

    // Notification channel ID and name
    private val channelId = "mqtt_notifications"
    private val channelName = "MQTT Notifications"

    // Coroutine scope for background tasks
    private val helperScope = CoroutineScope(Dispatchers.IO)

    // Connection state
    private var isConnected = false

    init {
        createNotificationChannel() // Create the notification channel
        setBrokerAndConnect()
    }

    private fun createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Notifications for MQTT messages"
                enableVibration(true)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    null
                )
            }
            // Register the channel with the system
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun setBrokerAndConnect() {
        brokerUrl = brokerBaseUrl
        connect()
    }

    private fun connect() {
        helperScope.launch {
            try {
                mqttClient = MqttClient(brokerUrl ?: brokerBaseUrl, clientId, MemoryPersistence())
                val options = MqttConnectOptions().apply {
                    isCleanSession = true
                    isAutomaticReconnect = true
                }
                mqttClient.connect(options)
                mqttClient.setCallback(this@MqttClientHelper)
                isConnected = true
                Log.d("MQTT", "Connected to broker")
            } catch (e: MqttException) {
                Log.e("MQTT", "Connection failed", e)
                isConnected = false
                delay(5000) // Delay before retrying
                connect() // Retry connection
            }
        }
    }

    fun subscribe(topic: String) {
        helperScope.launch {
            if (::mqttClient.isInitialized && isConnected) {
                try {
                    mqttClient.subscribe(topic)
                    Log.d("MQTT", "Subscribed to topic: $topic")
                } catch (e: MqttException) {
                    Log.e("MQTT", "Subscription failed", e)
                }
            } else {
                Log.e("MQTT", "MQTT client is not initialized or connected")
            }
        }
    }

    override fun connectionLost(cause: Throwable?) {
        Log.d("MQTT", "Connection lost")
        isConnected = false
        helperScope.launch {
            delay(5000) // Delay before retrying
            connect() // Retry connection
        }
    }

    override fun messageArrived(topic: String?, message: MqttMessage?) {
        val payload = String(message?.payload ?: byteArrayOf())
        Log.d("MQTT", "Message received: $payload on topic: $topic")

        // Notify the ViewModel
        onMessageReceived?.invoke(payload)

        // Show a system notification
        showNotification(payload)
    }

    override fun deliveryComplete(token: IMqttDeliveryToken?) {
        Log.d("MQTT", "Delivery complete")
    }

    private fun showNotification(message: String) {
        // Create an intent that will be fired when the user clicks the notification.
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Set your app's notification icon
            .setContentTitle("New MQTT Message")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Automatically remove the notification when tapped
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)) // Add sound
            .setVibrate(longArrayOf(1000, 1000, 1000)) // Add vibration
            .build()

        // Check for notification permission (required for Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context, // Pass the context here
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Handle the case where permission is not granted
                Log.e("MQTT_NOTIFICATION", "Notification permission not granted")
                return
            }
        }

        // Show the notification
        with(NotificationManagerCompat.from(context)) {
            notify(System.currentTimeMillis().toInt(), notification) // Use a unique ID for each notification
        }
    }

    fun setOnMessageReceived(listener: (String) -> Unit) {
        onMessageReceived = listener
    }

    fun disconnect() {
        helperScope.launch {
            try {
                if (::mqttClient.isInitialized && mqttClient.isConnected) {
                    mqttClient.disconnect()
                    isConnected = false
                    Log.d("MQTT", "Disconnected from broker")
                }
            } catch (e: MqttException) {
                Log.e("MQTT", "Disconnection failed", e)
            }
        }
    }
}
