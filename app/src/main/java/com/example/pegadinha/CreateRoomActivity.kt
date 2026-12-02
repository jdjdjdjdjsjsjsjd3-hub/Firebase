package com.example.pegadinha

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.pegadinha.databinding.ActivityCreateRoomBinding
import com.google.firebase.database.FirebaseDatabase
import kotlin.random.Random

class CreateRoomActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateRoomBinding
    private lateinit var roomCode: String

    private val videos = listOf(
        "Hamood habibi" to "meme1",
        "Gordo dançando" to "meme2"
    )

    companion object {
        const val PREFS_NAME = "pegadinha_prefs"
        const val KEY_ROOM_CODE_CONTROLADOR = "room_code_controlador"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        roomCode = prefs.getString(KEY_ROOM_CODE_CONTROLADOR, null) ?: generateRoomCode().also {
            prefs.edit().putString(KEY_ROOM_CODE_CONTROLADOR, it).apply()
        }

        atualizarTextoCodigo()
        garantirSalaNoFirebase()

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            videos.map { it.first }
        )
        binding.listVideos.adapter = adapter

        binding.listVideos.setOnItemClickListener { _, _, position, _ ->
            val videoFileName = videos[position].second
            dispararVideo(videoFileName)
        }

        binding.btnNovaSala.setOnClickListener {
            roomCode = generateRoomCode()
            prefs.edit().putString(KEY_ROOM_CODE_CONTROLADOR, roomCode).apply()
            atualizarTextoCodigo()
            garantirSalaNoFirebase()
        }
    }

    private fun atualizarTextoCodigo() {
        binding.tvRoomCode.text = "Código da sala: $roomCode"
    }

    private fun garantirSalaNoFirebase() {
        FirebaseDatabase.getInstance(Constants.FIREBASE_DATABASE_URL)
            .getReference("salas").child(roomCode)
            .child("criada_em").setValue(System.currentTimeMillis())
    }

    private fun dispararVideo(videoFileName: String) {
        val ref = FirebaseDatabase.getInstance(Constants.FIREBASE_DATABASE_URL)
            .getReference("salas").child(roomCode).child("comando")

        val payload = mapOf(
            "video" to videoFileName,
            "timestamp" to System.currentTimeMillis()
        )
        ref.setValue(payload)
    }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..5).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }
}
