package com.example.aplayerplus

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var trackList: ListView
    private val tracks = ArrayList<String>()   // полные пути к файлам
    private val display = ArrayList<String>()  // что видно в списке
    private var currentDir: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        trackList = findViewById(R.id.trackList)

        statusText.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        ensureMusicDir()
    }

    override fun onResume() {
        super.onResume()
        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_MEDIA_AUDIO
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            refresh()
        } else {
            statusText.text = "Нажмите, чтобы открыть настройки. Разрешение не выдано"
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.READ_MEDIA_AUDIO), 1
            )
        }
    }

    private fun ensureMusicDir() {
        val dir = File(
            getExternalFilesDir(null)?.absoluteFile?.parentFile,
            ""
        )
        val musicDir = File(
            android.os.Environment
                .getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS),
            "A-Player+/Mus"
        )
        if (!musicDir.exists()) musicDir.mkdirs()
    }

    private fun musicRoot(): File {
        val base = android.os.Environment
            .getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
        return File(base, "A-Player+/Mus")
    }

    private fun refresh() {
        val root = musicRoot()
        currentDir = root
        val depth = AppSettings.getDepth(this)
        tracks.clear()
        display.clear()

        if (depth == 0) {
            root.listFiles()?.filter { it.isFile }?.forEach { tracks.add(it.absolutePath) }
        } else {
            scanAll(root)
        }
        tracks.sort()
        display.addAll(tracks.map { shorten(it, root.absolutePath) })

        statusText.text = "Mus — файлов: ${tracks.size}"
        showList()
    }

    private fun scanAll(dir: File) {
        val files = dir.listFiles() ?: return
        for (f in files) {
            if (f.isDirectory) scanAll(f)
            else if (isAudio(f.name)) tracks.add(f.absolutePath)
        }
    }

    private fun isAudio(name: String): Boolean {
        val n = name.lowercase()
        return n.endsWith(".mp3") || n.endsWith(".m4a") ||
            n.endsWith(".wav") || n.endsWith(".ogg")
    }

    private fun shorten(path: String, rootPath: String): String {
        val rel = path.removePrefix(rootPath).removePrefix("/")
        val parts = rel.split("/")
        return if (parts.size > 1) parts.dropLast(1).last() + "/" + parts.last() else rel
    }

    private fun showList() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, display)
        trackList.adapter = adapter
        trackList.onItemClickListener = AdapterView.OnItemClickListener { _, _, pos, _ ->
            val intent = Intent(this, PlayerActivity::class.java)
            intent.putStringArrayListExtra("paths", ArrayList(tracks))
            intent.putExtra("index", pos)
            startActivity(intent)
        }
    }
}
