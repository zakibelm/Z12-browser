package com.kododake.aabrowser

import android.app.*
import android.content.*
import android.media.*
import android.media.browse.MediaBrowser
import android.media.session.*
import android.net.Uri
import android.os.*
import android.service.media.MediaBrowserService
import android.view.SurfaceHolder

// Only session controls are exposed to the car. URLs stay in the private service.
class RideBrowser : MediaBrowserService(), ServiceConnection {
    private var playback: RideService? = null
    private var bound = false
    override fun onCreate() {
        super.onCreate()
        bound = bindService(Intent(this, RideService::class.java), this, BIND_AUTO_CREATE)
    }
    override fun onServiceConnected(name: ComponentName, binder: IBinder) {
        val service = (binder as RideService.Local).service
        playback = service
        service.catalogChanged = { notifyChildrenChanged("root") }
        sessionToken = service.session.sessionToken
        notifyChildrenChanged("root")
    }
    override fun onServiceDisconnected(name: ComponentName) {}
    override fun onGetRoot(pkg: String, uid: Int, extras: Bundle?): BrowserRoot? {
        val accepted = pkg in setOf(packageName, AUTO, "com.android.car.media",
            "com.google.android.apps.automotive.media")
        if (pkg != packageName) {
            val key = if (pkg == AUTO) "auto" else if (accepted) "other" else "rejected"
            record(key)
        }
        return if (accepted) BrowserRoot("root", null) else null
    }

    private fun record(key: String) {
        getSharedPreferences("auto_probe_14", MODE_PRIVATE).edit()
            .putLong(key, System.currentTimeMillis()).apply()
    }

    override fun onLoadChildren(id: String, result: Result<MutableList<MediaBrowser.MediaItem>>) {
        val items = mutableListOf<MediaBrowser.MediaItem>()
        if (id == "root") {
            if (currentBrowserInfo.packageName == AUTO) record("catalog")
            val active = playback?.session?.isActive == true
            val track = MediaDescription.Builder()
                .setMediaId(if (active) "current" else "test")
                .setTitle(if (active) "z12 • Lecture en cours" else "Test audio • Deux bips")
                .setSubtitle(if (active) "z12 Browser" else "2 secondes • Hors ligne").build()
            items.add(MediaBrowser.MediaItem(track, MediaBrowser.MediaItem.FLAG_PLAYABLE))
        }
        result.sendResult(items)
    }
    companion object {
        const val AUTO = "com.google.android.projection.gearhead"
    }
    override fun onDestroy() {
        playback?.catalogChanged = null
        if (bound) unbindService(this)
        super.onDestroy()
    }
}

class RideService : Service() {
    inner class Local : Binder() { val service get() = this@RideService }
    override fun onBind(intent: Intent) = Local()
    lateinit var session: MediaSession
    private lateinit var focus: AudioFocusRequest
    private val audio by lazy { getSystemService(AudioManager::class.java) }
    private val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE).build()
    private var player: MediaPlayer? = null
    private var surface: SurfaceHolder? = null
    private var ready = false
    private var playing = false
    private var wanted = false
    private var interrupted = false
    var status = "Choisis un flux HTTPS direct"
        private set
    var catalogChanged: (() -> Unit)? = null
    var changed: (() -> Unit)? = null
    private val noisy = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) { if (i.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) pause() }
    }

    override fun onCreate() {
        super.onCreate()
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel("ride", "Lecture audio", NotificationManager.IMPORTANCE_LOW))
        focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attrs)
            .setOnAudioFocusChangeListener { change ->
                when (change) {
                    AudioManager.AUDIOFOCUS_LOSS -> pause()
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                        val resume = playing
                        pause(false)
                        interrupted = resume
                    }
                    AudioManager.AUDIOFOCUS_GAIN -> if (interrupted) play()
                }
            }.build()
        session = MediaSession(this, "z12").apply {
            setPlaybackState(PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PLAY_FROM_MEDIA_ID)
                .setState(PlaybackState.STATE_NONE, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 0f).build())
            setMetadata(MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE, "z12 Browser").build())
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = play()
                override fun onPause() = pause()
                override fun onStop() = finishStream()
                override fun onPlayFromMediaId(id: String?, extras: Bundle?) {
                    when (id) {
                        "current" -> play()
                        "test" -> if (player == null) runCatching {
                            startForegroundService(Intent(this@RideService, RideService::class.java).setAction("test"))
                        }.onFailure {
                            session.setPlaybackState(PlaybackState.Builder()
                                .setState(PlaybackState.STATE_ERROR, 0, 0f)
                                .setErrorMessage("Ouvre z12 sur le téléphone à l’arrêt").build())
                        }
                    }
                }
                override fun onPlayFromSearch(query: String?, extras: Bundle?) = play()
            })
        }
        androidx.core.content.ContextCompat.registerReceiver(this, noisy,
            IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, id: Int): Int {
        when (intent?.action) {
            "test" -> if (player == null) load(null, 0)
            "pause" -> pause()
            "play" -> play()
            "stop" -> finishStream()
            "load" -> intent.data?.takeIf { it.scheme == "https" && !it.host.isNullOrBlank() }?.let {
                load(it, intent.getLongExtra("position", 0))
            }
        }
        return START_NOT_STICKY
    }

    fun display(holder: SurfaceHolder?) {
        surface = holder
        player?.setDisplay(holder)
    }

    private fun load(uri: Uri?, position: Long) {
        clearPlayer()
        wanted = true
        session.isActive = true
        catalogChanged?.invoke()
        update("Connexion…")
        runCatching {
            val p = MediaPlayer()
            player = p
            p.setAudioAttributes(attrs)
            p.setWakeMode(this, PowerManager.PARTIAL_WAKE_LOCK)
            p.setDisplay(surface)
            p.setOnErrorListener { source, _, _ ->
                if (source === player) finishStream("Flux inaccessible ou incompatible")
                true
            }
            p.setOnCompletionListener { if (it === player) finishStream("Lecture terminée") }
            p.setOnPreparedListener {
                if (it === player) {
                    ready = true
                    if (position in 1L until it.duration.toLong()) it.seekTo(position, MediaPlayer.SEEK_CLOSEST_SYNC)
                    if (wanted) play() else update("En pause")
                }
            }
            if (uri == null) {
                resources.openRawResourceFd(R.raw.auto_test).use {
                    p.setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
            } else p.setDataSource(uri.toString())
            p.prepareAsync()
        }.onFailure { finishStream("Impossible de lire ce flux") }
    }

    fun play() {
        if (player == null || playing) return
        interrupted = false
        wanted = true
        if (!ready) return
        if (audio.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            pause()
            return
        }
        player?.start()
        playing = true
        update("Lecture en cours")
    }
    fun pause(abandon: Boolean = true) {
        wanted = false
        interrupted = false
        if (playing) player?.pause()
        playing = false
        if (abandon) audio.abandonAudioFocusRequest(focus)
        if (player != null) update("En pause")
    }
    private fun update(message: String) {
        status = message
        changed?.invoke()
        val state = when {
            playing -> PlaybackState.STATE_PLAYING
            !wanted -> PlaybackState.STATE_PAUSED
            else -> PlaybackState.STATE_BUFFERING
        }
        session.setPlaybackState(PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_STOP or
            PlaybackState.ACTION_PLAY_FROM_MEDIA_ID or PlaybackState.ACTION_PLAY_FROM_SEARCH)
            .setState(state, PlaybackState.PLAYBACK_POSITION_UNKNOWN, if (playing) 1f else 0f).build())
        fun action(cmd: String, title: String, icon: Int) = Notification.Action.Builder(
            android.graphics.drawable.Icon.createWithResource(this, icon), title,
            PendingIntent.getService(this, 0, Intent(this, RideService::class.java).setAction(cmd),
                PendingIntent.FLAG_IMMUTABLE)).build()
        val n = Notification.Builder(this, "ride").setContentTitle("z12 Browser").setContentText(status)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, RideActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT), PendingIntent.FLAG_IMMUTABLE))
            .addAction(if (wanted) action("pause","Pause",android.R.drawable.ic_media_pause)
                else action("play","Lecture",android.R.drawable.ic_media_play))
            .addAction(action("stop","Arrêter",android.R.drawable.ic_menu_close_clear_cancel))
            .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken).setShowActionsInCompactView(0,1))
            .setOnlyAlertOnce(true).build()
        startForeground(120, n)
    }
    private fun clearPlayer() {
        val old = player
        player = null
        old?.release()
        ready = false
        wanted = false
        playing = false
        interrupted = false
        audio.abandonAudioFocusRequest(focus)
    }
    fun finishStream(message: String = "Lecture arrêtée") {
        clearPlayer()
        session.isActive = false
        catalogChanged?.invoke()
        session.setPlaybackState(PlaybackState.Builder().setActions(PlaybackState.ACTION_PLAY_FROM_MEDIA_ID).setState(PlaybackState.STATE_STOPPED,0,0f).build())
        status = message
        changed?.invoke()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
    override fun onDestroy() {
        clearPlayer()
        unregisterReceiver(noisy)
        session.release()
        super.onDestroy()
    }
}
