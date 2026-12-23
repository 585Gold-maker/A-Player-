package com.example.aplayerplus

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var trackList: ListView
    private lateinit var bgView: ImageView
    private lateinit var root: FrameLayout

    private val tracks = ArrayList<String>()   // полные пути к файлам
    private val display = ArrayList<String>()  // что видно в списке

    private val silver = 0xFFC0C0C0.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        root = findViewById(android.R.id.content)
        bgView = findViewById(R.id.bgView)
        statusText = findViewById(R.id.statusText)
        trackList = findViewById(R.id.trackList)

        findViewById<ImageButton>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        File(Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOWNLOADS), "A-Player+/Mus").mkdirs()
    }

    override fun onResume() {
        super.onResume()
        applyBackground()

        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_MEDIA_AUDIO
        ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            refresh()
        } else {
            statusText.text = "Разрешение не выдано — нажмите, чтобы открыть настройки"
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.READ_MEDIA_AUDIO), 1
            )
        }
    }

    private fun applyBackground() {
        BgLoader.apply(root, bgView, this, BgLoader.SCREEN_MENU)
        statusText.setTextColor(silver)
        trackList.adapter = BgAdapter()
    }

    private inner class BgAdapter :
        ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, display) {
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val v = super.getView(position, convertView, parent) as TextView
            v.setTextColor(silver)
            return v
        }
    }

    private fun musicRoot(): File {
        val base = Environment.getExternalStoragePublicDirectory(
            Environment.DIRECTORY_DOWNLOADS)
        return File(base, "A-Player+/Mus")
    }

    private fun refresh() {
        val rootDir = musicRoot()
        val depth = AppSettings.getDepth(this)
        tracks.clear()
        display.clear()

        if (depth == 0) {
            rootDir.listFiles()?.filter { it.isFile }?.forEach { tracks.add(it.absolutePath) }
        } else {
            scanAll(rootDir)
        }
        tracks.sort()
        display.addAll(tracks.map { shorten(it, rootDir.absolutePath) })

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
        trackList.adapter = BgAdapter()
        trackList.onItemClickListener = AdapterView.OnItemClickListener { _, _, pos, _ ->
            val intent = Intent(this, PlayerActivity::class.java)
            intent.putStringArrayListExtra("paths", ArrayList(tracks))
            intent.putExtra("index", pos)
            startActivity(intent)
        }
    }
}
