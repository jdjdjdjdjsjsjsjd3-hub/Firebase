package com.example.pegadinha

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pegadinha.databinding.ActivityJoinRoomBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class JoinRoomActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJoinRoomBinding
    private var lastTimestamp: Long = 0
    private var listening = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJoinRoomBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnEntrar.setOnClickListener {
            val code = binding.etRoomCode.text.toString().trim().uppercase()
            if (code.isEmpty()) {
                Toast.makeText(this, "Digite o código da sala", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            checarPermissaoEEntrar(code)
        }
    }

    private fun checarPermissaoEEntrar(code: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            // Leva o usuário até a tela nativa do Android pra ativar a permissão.
            // Essa tela é sempre visível e exige toque manual do dono do aparelho.
            Toast.makeText(
                this,
                "Ative a permissão 'Exibir sobre outros apps' para continuar",
                Toast.LENGTH_LONG
            ).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            return
        }
        entrarNaSala(code)
    }

    override fun onResume() {
        super.onResume()
        // Quando volta da tela de permissão, tenta de novo se já tinha um código digitado
        val code = binding.etRoomCode.text.toString().trim().uppercase()
        if (!listening && code.isNotEmpty() &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this))
        ) {
            entrarNaSala(code)
        }
    }

    private fun entrarNaSala(code: String) {
        if (listening) return
        listening = true

        binding.tvStatus.text = "Conectado à sala $code. Aguardando..."

        val ref = FirebaseDatabase.getInstance().getReference("salas").child(code).child("comando")
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val videoName = snapshot.child("video").getValue(String::class.java) ?: return
                val timestamp = snapshot.child("timestamp").getValue(Long::class.java) ?: 0

                // Evita repetir o mesmo vídeo ao reabrir o app ou reconectar
                if (timestamp <= lastTimestamp) return
                lastTimestamp = timestamp

                val serviceIntent = Intent(this@JoinRoomActivity, PrankOverlayService::class.java)
                serviceIntent.putExtra("video_name", videoName)
                startService(serviceIntent)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@JoinRoomActivity, "Erro: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
