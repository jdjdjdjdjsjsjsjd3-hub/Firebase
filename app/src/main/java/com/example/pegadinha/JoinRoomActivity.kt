package com.example.pegadinha

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pegadinha.databinding.ActivityJoinRoomBinding

class JoinRoomActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJoinRoomBinding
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

        binding.tvStatus.text =
            "Conectado à sala $code.\nPode fechar o app — a escuta continua rodando " +
            "em segundo plano (veja a notificação)."

        val serviceIntent = Intent(this, ListenerService::class.java)
        serviceIntent.putExtra("room_code", code)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }
}
