package com.example.aplayerplus

import android.annotation.SuppressLint
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class PlayerActivity : AppCompatActivity() {

    private var player: MediaPlayer? = null
    private var paths: ArrayList<String> = ArrayList()
    private var index = 0
    private var prepared = false

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContentView(R.layout.activity_player)

        applyBackground()

        paths = intent.getStringArrayListExtra("paths") ?: ArrayList()
        index = intent.getIntExtra("index", 0)
        if (index < 0 || index >= paths.size) index = 0

        val title = findViewById<TextView>(R.id.trackTitle)
        title.text = File(paths[index]).nameWithoutExtension

        val btnRestart = findViewById<Button>(R.id.btnRestart)
        val btnPlayPause = findViewById<Button>(R.id.btnPlayPause)
        val btnExit = findViewById<Button>(R.id.btnExit)

        btnRestart.setOnClickListener { restart() }
        btnPlayPause.setOnClickListener { playPause() }
        btnExit.setOnClickListener { finish() }

        startPlayback()
    }

    private fun applyBackground() {
        val root = findViewById<LinearLayout>(R.id.playerRoot)
        when (AppSettings.getBackground(this)) {
            0 -> root.setBackgroundResource(android.R.color.black)
            1 -> root.setBackgroundResource(R.drawable.bg_gradient)
            2 -> root.setBackgroundResource(R.drawable.bg_translucent)
            3 -> root.setBackgroundResource(R.drawable.bg_color)
        }
    }

    private fun startPlayback() {
        player?.release()
        player = MediaPlayer()
        prepared = false
        try {
            player?.setAudioStreamType(AudioManager.STREAM_MUSIC)
            player?.setDataSource(paths[index])
            player?.setOnCompletionListener {
                prepared = false
                if (AppSettings.getBonus(this)) {
                    if (index < paths.size - 1) {
                        index++
                        findViewById<TextView>(R.id.trackTitle).text =
                            File(paths[index]).nameWithoutExtension
                        startPlayback()
                    }
                }
            }
            player?.setOnPreparedListener { mp ->
                prepared = true
                mp.start()
                findViewById<Button>(R.id.btnPlayPause).text = "II"
            }
            player?.prepareAsync()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun restart() {
        player?.let { if (prepared) it.seekTo(0) }
    }

    private fun playPause() {
        val btn = findViewById<Button>(R.id.btnPlayPause)
        player?.let {
            if (!prepared) return
            if (it.isPlaying) {
                it.pause()
                btn.text = ">"
            } else {
                it.start()
                btn.text = "II"
            }
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
