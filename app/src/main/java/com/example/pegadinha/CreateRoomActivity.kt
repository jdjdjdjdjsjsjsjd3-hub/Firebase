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

    // Lista de vídeos disponíveis: nome de exibição -> nome do arquivo em res/raw (sem extensão)
    private val videos = listOf(
        "Meme 1" to "meme1"
        // Adicione mais linhas aqui quando colocar outros vídeos em res/raw,
        // ex: "Meme 2" to "meme2"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        roomCode = generateRoomCode()
        binding.tvRoomCode.text = "Código da sala: $roomCode"

        // Garante que a sala existe no Firebase antes de qualquer disparo
        FirebaseDatabase.getInstance().getReference("salas").child(roomCode)
            .child("criada_em").setValue(System.currentTimeMillis())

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
    }

    private fun dispararVideo(videoFileName: String) {
        val ref = FirebaseDatabase.getInstance().getReference("salas")
            .child(roomCode).child("comando")

        // Usa timestamp junto pra garantir que o Firebase dispare o evento
        // mesmo se a pessoa escolher o mesmo vídeo duas vezes seguidas
        val payload = mapOf(
            "video" to videoFileName,
            "timestamp" to System.currentTimeMillis()
        )
        ref.setValue(payload)
    }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // sem caracteres ambíguos
        return (1..5).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }
}
