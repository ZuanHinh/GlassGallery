package com.kyant.backdrop.catalog

import android.content.Context
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay

/** Plays one video with the system MediaPlayer on a TextureView. */
internal class AndroidViewerVideo(private val context: Context, private val uri: Uri, private val muted: Boolean = false) : ViewerVideo {
    override var playing by mutableStateOf(false)
        private set
    override var hasFrame by mutableStateOf(false)
        private set
    private var pos by mutableLongStateOf(0L)
    private var dur by mutableLongStateOf(0L)
    override val positionMs: Long get() = pos
    override val durationMs: Long get() = dur

    override var loop: Boolean = false
        set(value) {
            field = value
            try { player?.isLooping = value } catch (_: Throwable) {}
        }

    private var player: MediaPlayer? = null
    private var surface: Surface? = null
    private var prepared = false
    private var released = false
    private var wantPlay = false
    private var view: TextureView? = null
    private var vw = 0
    private var vh = 0

    /** The texture is stretched to its view: scale it back so the picture fills the view, cropped, never squashed. */
    private fun applyTransform() {
        val v = view ?: return
        val w = v.width.toFloat()
        val h = v.height.toFloat()
        if (w < 1f || h < 1f || vw < 1 || vh < 1) return
        val s = maxOf(w / vw, h / vh)
        v.setTransform(Matrix().apply { setScale(vw * s / w, vh * s / h, w / 2f, h / 2f) })
    }

    private fun startPlayer() {
        if (released || player != null) return
        val s = surface ?: return
        try {
            val mp = MediaPlayer()
            player = mp
            mp.setDataSource(context, uri)
            if (muted) mp.setVolume(0f, 0f)
            mp.setSurface(s)
            mp.isLooping = loop
            mp.setOnVideoSizeChangedListener { _, w, h -> vw = w; vh = h; view?.post { applyTransform() } }
            mp.setOnPreparedListener {
                prepared = true
                dur = it.duration.toLong()
                // Show the first picture
                try { it.seekTo(0) } catch (_: Throwable) {}
                if (wantPlay) { it.start(); playing = true }
            }
            mp.setOnCompletionListener {
                playing = false
                wantPlay = false
                pos = dur
            }
            mp.prepareAsync()
        } catch (_: Throwable) {
        }
    }

    override fun play() {
        wantPlay = true
        val mp = player
        if (mp != null && prepared && !released) {
            try {
                if (pos >= dur - 50 && dur > 0) mp.seekTo(0)
                mp.start()
                playing = true
            } catch (_: Throwable) {}
        }
    }

    override fun pause() {
        wantPlay = false
        val mp = player
        if (mp != null && prepared && !released) {
            try { mp.pause() } catch (_: Throwable) {}
        }
        playing = false
    }

    override fun seekTo(ms: Long) {
        val mp = player ?: return
        if (!prepared || released) return
        pos = ms.coerceIn(0L, dur)
        try {
            if (Build.VERSION.SDK_INT >= 26) mp.seekTo(pos, MediaPlayer.SEEK_CLOSEST)
            else mp.seekTo(pos.toInt())
        } catch (_: Throwable) {}
    }

    override fun release() {
        released = true
        playing = false
        try { player?.release() } catch (_: Throwable) {}
        player = null
        try { surface?.release() } catch (_: Throwable) {}
        surface = null
    }

    @Composable
    override fun Content(modifier: Modifier) {
        LaunchedEffect(this) {
            while (true) {
                delay(50)
                val mp = player
                if (mp != null && prepared && !released && playing) {
                    try { pos = mp.currentPosition.toLong() } catch (_: Throwable) {}
                }
            }
        }
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    view = this
                    addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> applyTransform() }
                    surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                        override fun onSurfaceTextureAvailable(st: SurfaceTexture, w: Int, h: Int) {
                            surface = Surface(st)
                            startPlayer()
                        }
                        override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, w: Int, h: Int) { applyTransform() }
                        override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean = true
                        override fun onSurfaceTextureUpdated(st: SurfaceTexture) {
                            if (prepared && !hasFrame) hasFrame = true
                        }
                    }
                }
            },
            modifier = modifier
        )
    }
}
