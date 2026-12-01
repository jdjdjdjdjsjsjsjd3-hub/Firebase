package com.example.pegadinha

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.VideoView

class PrankOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private val handler = Handler(Looper.getMainLooper())
    private var safetyTimeout: Runnable? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val videoName = intent?.getStringExtra("video_name") ?: return START_NOT_STICKY
        showOverlay(videoName)
        return START_NOT_STICKY
    }

    private fun showOverlay(videoName: String) {
        // Se já tiver um overlay aberto, fecha antes de abrir outro
        if (overlayView != null) closeOverlay()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val inflater = LayoutInflater.from(this)
        overlayView = inflater.inflate(R.layout.overlay_video, null)

        val overlayType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        windowManager.addView(overlayView, params)

        val videoView = overlayView!!.findViewById<VideoView>(R.id.overlayVideoView)
        val videoId = resources.getIdentifier(videoName, "raw", packageName)

        if (videoId == 0) {
            // Vídeo não encontrado em res/raw - fecha pra não travar tela preta
            closeOverlay()
            return
        }

        val uri = Uri.parse("android.resource://$packageName/$videoId")
        videoView.setVideoURI(uri)

        videoView.setOnCompletionListener {
            closeOverlay()
        }

        videoView.setOnErrorListener { _, _, _ ->
            closeOverlay()
            true
        }

        // Toque na tela também fecha, caso queira permitir pular
        overlayView!!.setOnClickListener {
            closeOverlay()
        }

        videoView.start()

        // Trava de segurança: fecha sozinho no máximo em 30s mesmo se algo travar
        safetyTimeout = Runnable { closeOverlay() }
        handler.postDelayed(safetyTimeout!!, 30_000)
    }

    private fun closeOverlay() {
        safetyTimeout?.let { handler.removeCallbacks(it) }
        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (e: Exception) {
                // view já pode ter sido removida
            }
        }
        overlayView = null
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        safetyTimeout?.let { handler.removeCallbacks(it) }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
