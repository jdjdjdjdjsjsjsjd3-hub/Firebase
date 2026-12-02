package com.example.pegadinha

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ListenerService : Service() {

    companion object {
        const val CHANNEL_ID = "pegadinha_listener_channel"
        const val NOTIFICATION_ID = 1
        const val PREFS_NAME = "pegadinha_prefs"
        const val KEY_ROOM_CODE = "room_code"
    }

    private var lastTimestamp: Long = 0
    private var currentRoomCode: String? = null

    override fun onCreate() {
        super.onCreate()
        criarCanalNotificacao()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val prefs: SharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val roomCode = intent?.getStringExtra("room_code")
            ?: prefs.getString(KEY_ROOM_CODE, null)

        if (roomCode == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        prefs.edit().putString(KEY_ROOM_CODE, roomCode).apply()

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Pegadinha ativa")
            .setContentText("Conectado à sala $roomCode")
            .setSmallIcon(android.R.drawable.ic_popup_sync)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        if (currentRoomCode != roomCode) {
            currentRoomCode = roomCode
            escutarComandos(roomCode)
        }

        return START_STICKY
    }

    private fun escutarComandos(roomCode: String) {
        val ref = FirebaseDatabase.getInstance(Constants.FIREBASE_DATABASE_URL)
            .getReference("salas").child(roomCode).child("comando")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val videoName = snapshot.child("video").getValue(String::class.java) ?: return
                val timestamp = snapshot.child("timestamp").getValue(Long::class.java) ?: 0

                if (timestamp <= lastTimestamp) return
                lastTimestamp = timestamp

                val serviceIntent = Intent(this@ListenerService, PrankOverlayService::class.java)
                serviceIntent.putExtra("video_name", videoName)
                startService(serviceIntent)
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun criarCanalNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pegadinha - escuta ativa",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
