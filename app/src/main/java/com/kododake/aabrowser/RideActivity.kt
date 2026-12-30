package com.kododake.aabrowser

import android.app.Activity
import android.content.*
import android.graphics.Color
import android.net.Uri
import android.os.*
import android.speech.RecognizerIntent
import android.view.*
import android.webkit.WebView
import android.widget.*
import org.json.JSONArray

class RideActivity : Activity(), ServiceConnection, SurfaceHolder.Callback {
    companion object {
        fun open(activity: Activity, web: WebView?) {
            fun launch(url: String = "", position: Long = 0) {
                if (!activity.isFinishing && !activity.isDestroyed) activity.startActivity(
                    Intent(activity, RideActivity::class.java).putExtra("source", url).putExtra("position", position))
            }
            if (web == null) return launch()
            web.evaluateJavascript("""
                (() => {
                  const items = Array.from(document.querySelectorAll('video,audio'));
                  const m = items.find(x => !x.paused) || items[0];
                  if (!m || !m.currentSrc.startsWith('https://')) return [];
                  m.pause();
                  return [m.currentSrc, Math.floor(m.currentTime*1000)];
                })()
            """.trimIndent()) { raw ->
                val data = runCatching { JSONArray(raw) }.getOrNull()
                launch(data?.optString(0).orEmpty(), data?.optLong(1) ?: 0)
            }
        }
    }
    private lateinit var video: SurfaceView
    private lateinit var status: TextView
    private lateinit var url: EditText
    private lateinit var controls: LinearLayout
    private lateinit var toggle: Button
    private var service: RideService? = null
    private var policy: AutoCloseable? = null
    private var vehicleAllowsVideo = false
    private var resumed = false
    private var audioOnly = true
    private var hasSurface = false
    private var feedback = ""
    private fun refresh() {
        val visible = resumed && !audioOnly && vehicleAllowsVideo
        toggle.isEnabled = vehicleAllowsVideo
        video.visibility = if (visible) View.VISIBLE else View.GONE
        controls.visibility = if (!vehicleAllowsVideo || audioOnly && service?.session?.isActive == true) View.GONE else View.VISIBLE
        toggle.text = if (audioOnly) "Vidéo à l’arrêt" else "Audio seul"
        status.text = if (!vehicleAllowsVideo) "Audio seul • Vidéo indisponible" else feedback.ifEmpty { service?.status ?: "z12 Browser" }
        service?.display(if (visible && hasSurface) video.holder else null)
        video.keepScreenOn = visible && service?.session?.isActive == true
    }
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        audioOnly = state?.getBoolean("audio", true) ?: true
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(16, 12, 16, 12)
            setOnApplyWindowInsetsListener { v, i ->
                @Suppress("DEPRECATION")
                v.setPadding(i.systemWindowInsetLeft+16, i.systemWindowInsetTop+12,
                    i.systemWindowInsetRight+16, i.systemWindowInsetBottom+12)
                i
            }
        }
        status = TextView(this).apply { setTextColor(Color.WHITE); textSize = 17f; gravity = Gravity.CENTER }
        root.addView(status)
        video = SurfaceView(this).apply { holder.addCallback(this@RideActivity) }
        root.addView(video, LinearLayout.LayoutParams(-1,0,1f))
        controls = LinearLayout(this)
        url = EditText(this).apply {
            hint = "Lien HTTPS direct MP3, MP4 ou HLS"
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            setSingleLine()
            isSaveEnabled = false
            setText(intent.getStringExtra("source").orEmpty())
        }
        controls.addView(url, LinearLayout.LayoutParams(0,-2,1f))
        fun button(title: String, action: () -> Unit) = Button(this).apply {
            text = title
            isAllCaps = false
            setOnClickListener { feedback = ""; action() }
        }
        controls.addView(button("Charger") {
            val raw = url.text.toString().trim()
            val uri = Uri.parse(raw)
            if (uri.scheme != "https" || uri.host.isNullOrBlank() || uri.userInfo != null) {
                feedback = "Utilise une adresse HTTPS directe sans identifiants"
                refresh()
            } else {
                val pos = if (raw == intent.getStringExtra("source")) intent.getLongExtra("position",0) else 0L
                startForegroundService(Intent(this, RideService::class.java).setAction("load")
                    .setData(uri).putExtra("position",pos))
            }
        })
        root.addView(controls, LinearLayout.LayoutParams(-1,-2))
        val row = LinearLayout(this)
        toggle = button("") { audioOnly = !audioOnly; refresh() }
        row.addView(toggle)
        row.addView(button("Lecture") { service?.play() })
        row.addView(button("Pause") { service?.pause() })
        row.addView(button("Stop") { service?.finishStream() })
        row.addView(button("Voix") {
            runCatching {
                startActivityForResult(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fr-FR")
                    .putExtra(RecognizerIntent.EXTRA_PROMPT, "Lecture, pause, stop ou audio seul"), 12)
            }.onFailure { feedback = "Reconnaissance vocale indisponible"; refresh() }
        })
        root.addView(HorizontalScrollView(this).apply { addView(row) })
        setContentView(root)
        if (packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_AUTOMOTIVE)) {
            policy = runCatching {
                VehicleVideoPolicy(this) { allowed ->
                    vehicleAllowsVideo = allowed
                    refresh()
                }
            }.getOrNull()
        } else vehicleAllowsVideo = true
        bindService(Intent(this, RideService::class.java), this, BIND_AUTO_CREATE)
    }
    override fun onActivityResult(code: Int, result: Int, data: Intent?) {
        super.onActivityResult(code,result,data)
        if (code != 12 || result != RESULT_OK) return
        when (data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.lowercase()?.trim(' ','.','!')) {
            "lecture","reprendre","reprends","jouer" -> service?.play()
            "pause","mets en pause" -> service?.pause()
            "stop","arrêter","arrête" -> service?.finishStream()
            "audio","audio seul" -> audioOnly = true
            else -> feedback = "Commande inconnue • Lecture, pause, stop ou audio seul"
        }
        refresh()
    }
    override fun onServiceConnected(name: ComponentName, binder: IBinder) {
        service = (binder as RideService.Local).service
        service?.changed = { feedback = ""; refresh() }
        refresh()
    }
    override fun onServiceDisconnected(name: ComponentName) { service = null; refresh() }
    override fun onSaveInstanceState(out: Bundle) { out.putBoolean("audio",audioOnly); super.onSaveInstanceState(out) }
    override fun onResume() { super.onResume(); resumed = true; refresh() }
    override fun onPause() { resumed = false; refresh(); super.onPause() }
    override fun onDestroy() {
        policy?.close()
        service?.changed = null
        unbindService(this)
        super.onDestroy()
    }
    override fun surfaceCreated(h: SurfaceHolder) { hasSurface = true; refresh() }
    override fun surfaceDestroyed(h: SurfaceHolder) { hasSurface = false; service?.display(null) }
    override fun surfaceChanged(h: SurfaceHolder, format: Int, w: Int, height: Int) {}
}
