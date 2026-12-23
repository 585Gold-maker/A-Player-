package com.example.aplayerplus

import android.content.Intent
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class PlayerActivity : AppCompatActivity() {

    private var player: MediaPlayer? = null
    private var paths: ArrayList<String> = ArrayList()
    private var index = 0
    private var prepared = false

    private lateinit var root: FrameLayout
    private lateinit var bgView: ImageView

    private val silver = 0xFFC0C0C0.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContentView(R.layout.activity_player)

        root = findViewById(android.R.id.content)
        bgView = findViewById(R.id.bgView)

        paths = intent.getStringArrayListExtra("paths") ?: ArrayList()
        index = intent.getIntExtra("index", 0)
        if (index < 0 || index >= paths.size) index = 0

        applyBackground()

        val title = findViewById<TextView>(R.id.trackTitle)
        title.setTextColor(silver)
        if (paths.isNotEmpty()) {
            title.text = File(paths[index]).nameWithoutExtension
        }

        findViewById<Button>(R.id.btnRestart).setOnClickListener { restart() }
        findViewById<Button>(R.id.btnPlayPause).setOnClickListener { playPause() }
        findViewById<Button>(R.id.btnExit).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        startPlayback()
    }

    private fun applyBackground() {
        BgLoader.apply(root, bgView, this, BgLoader.SCREEN_PLAYER)
        findViewById<TextView>(R.id.trackTitle).setTextColor(silver)
    }

    override fun onResume() {
        super.onResume()
        applyBackground()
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
                if (AppSettings.getBonus(this) && index < paths.size - 1) {
                    index++
                    findViewById<TextView>(R.id.trackTitle).text =
                        File(paths[index]).nameWithoutExtension
                    startPlayback()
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
