package com.zenovafy.app.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.zenovafy.app.data.SaavnParser
import com.zenovafy.app.model.Song
import kotlinx.coroutines.CompletableDeferred

/** Binds to [PlaybackService] and exposes the single [MediaController]. */
class PlayerConnection(context: Context) {

    private val appContext = context.applicationContext
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private val ready = CompletableDeferred<MediaController>()

    @Volatile
    var controller: MediaController? = null
        private set

    fun connect() {
        if (controllerFuture != null) return
        val sessionToken = SessionToken(appContext, ComponentName(appContext, PlaybackService::class.java))
        val future = MediaController.Builder(appContext, sessionToken).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                val built = future.get()
                controller = built
                ready.complete(built)
            } catch (t: Throwable) {
                ready.completeExceptionally(t)
            }
        }, ContextCompat.getMainExecutor(appContext))
    }

    suspend fun await(): MediaController = ready.await()

    fun release() {
        controller?.release()
        controller = null
        controllerFuture?.let { runCatching { MediaController.releaseFuture(it) } }
        controllerFuture = null
    }

    companion object {
        fun mediaItemFor(song: Song): MediaItem {
            val metadata = MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artist)
                .setAlbumTitle(song.album)
                .setArtworkUri(song.imageUrl.takeIf { it.isNotBlank() }?.let(Uri::parse))
                .build()
            return MediaItem.Builder()
                .setMediaId(song.id)
                .setUri(SaavnParser.streamUrl(song))
                .setMediaMetadata(metadata)
                .build()
        }
    }
}
