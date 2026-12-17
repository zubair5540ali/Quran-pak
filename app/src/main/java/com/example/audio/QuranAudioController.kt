package com.example.audio

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.catalog.IslamicAudioItem
import com.example.data.catalog.ReciterInfo
import com.example.data.catalog.RecitersCatalog
import com.example.data.catalog.SurahCatalog
import com.example.data.local.PlaybackHistoryEntity
import com.example.data.repository.LibraryRepository
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AudioRepeatMode(val label: String) {
    NONE("Off"),
    REPEAT_AYAH("Repeat Ayah"),
    REPEAT_SURAH("Repeat Surah")
}

data class AudioPlaybackState(
    val hasActiveItem: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val reciterId: String = "ar.alafasy",
    val reciterName: String = "Mishary Rashid Alafasy",
    val surahNumber: Int = 1,
    val currentAyahInSurah: Int? = null, // Non-null only when genuine Ayah-by-Ayah playlist is playing
    val hasAyahSync: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.NONE,
    val isOfflineFile: Boolean = false,
    val errorMessage: String? = null
)

class QuranAudioController(
    private val context: Context,
    private val libraryRepository: LibraryRepository
) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var pendingAction: ((MediaController) -> Unit)? = null

    private fun ensureControllerConnected(onReady: (MediaController) -> Unit) {
        val existing = mediaController
        if (existing != null && existing.isConnected) {
            onReady(existing)
            return
        }
        pendingAction = onReady
        if (controllerFuture == null) {
            val token = SessionToken(context, ComponentName(context, QuranPlaybackService::class.java))
            val future = MediaController.Builder(context, token).buildAsync()
            controllerFuture = future
            future.addListener(
                {
                    runCatching { future.get() }.onSuccess { controller ->
                        mediaController = controller
                        attachListener(controller)
                        pendingAction?.invoke(controller)
                        pendingAction = null
                    }.onFailure { err ->
                        _state.update { it.copy(errorMessage = err.message ?: "Audio service unavailable") }
                        controllerFuture = null
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        }
    }

    private fun attachListener(controller: MediaController) {
        controller.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                if (isPlaying) startProgressPolling() else progressJob?.cancel()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val buffering = playbackState == Player.STATE_BUFFERING
                _state.update {
                    it.copy(
                        isBuffering = buffering,
                        durationMs = controller.duration.coerceAtLeast(0L)
                    )
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val extras = mediaItem?.mediaMetadata?.extras
                val ayahNum = extras?.getInt(EXTRA_AYAH_IN_SURAH, 0)?.takeIf { it > 0 }
                val surahNum = extras?.getInt(EXTRA_SURAH_NUM, _state.value.surahNumber)
                    ?: _state.value.surahNumber
                val hasSync = extras?.getBoolean(EXTRA_HAS_SYNC, false) ?: false
                _state.update {
                    it.copy(
                        surahNumber = surahNum,
                        currentAyahInSurah = if (hasSync) ayahNum else null,
                        hasAyahSync = hasSync,
                        title = mediaItem?.mediaMetadata?.title?.toString() ?: it.title,
                        subtitle = mediaItem?.mediaMetadata?.artist?.toString() ?: it.subtitle
                    )
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Playback stream unavailable (${error.errorCodeName}). Check network or download offline."
                    )
                }
            }
        })
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val ctrl = mediaController ?: break
                _state.update {
                    it.copy(
                        currentPositionMs = ctrl.currentPosition.coerceAtLeast(0L),
                        durationMs = ctrl.duration.coerceAtLeast(0L)
                    )
                }
                delay(350L)
            }
        }
    }

    /**
     * Plays an Ayah-by-Ayah Media3 playlist for genuine Ayah-level synchronization & highlighting.
     */
    fun playSurahAyahByAyah(
        surahNumber: Int,
        startAyahInSurah: Int = 1,
        reciter: ReciterInfo
    ) {
        val surah = SurahCatalog.getSurah(surahNumber) ?: return
        val items = (1..surah.ayahCount).map { ayahInSurah ->
            val globalAyah = SurahCatalog.globalAyahNumber(surahNumber, ayahInSurah)
            val url = reciter.ayahStreamUrl(surahNumber, ayahInSurah, globalAyah)
            val extras = Bundle().apply {
                putInt(EXTRA_SURAH_NUM, surahNumber)
                putInt(EXTRA_AYAH_IN_SURAH, ayahInSurah)
                putBoolean(EXTRA_HAS_SYNC, true)
            }
            MediaItem.Builder()
                .setMediaId("ayah:${reciter.id}:$surahNumber:$ayahInSurah")
                .setUri(url)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("${surah.englishName} • Ayah $ayahInSurah")
                        .setArtist(reciter.name)
                        .setExtras(extras)
                        .build()
                )
                .build()
        }

        val startIndex = (startAyahInSurah - 1).coerceIn(0, (items.size - 1).coerceAtLeast(0))
        _state.update {
            it.copy(
                hasActiveItem = true,
                isBuffering = true,
                title = "${surah.englishName} • Ayah $startAyahInSurah",
                subtitle = reciter.name,
                reciterId = reciter.id,
                reciterName = reciter.name,
                surahNumber = surahNumber,
                currentAyahInSurah = startAyahInSurah,
                hasAyahSync = true,
                isOfflineFile = false,
                errorMessage = null
            )
        }

        ensureControllerConnected { ctrl ->
            ctrl.setMediaItems(items, startIndex, 0L)
            ctrl.setPlaybackSpeed(_state.value.playbackSpeed)
            applyRepeatMode(ctrl, _state.value.repeatMode)
            ctrl.prepare()
            ctrl.play()
        }

        scope.launch {
            libraryRepository.recordPlayback(
                PlaybackHistoryEntity(
                    id = "${reciter.id}:$surahNumber",
                    reciterId = reciter.id,
                    reciterName = reciter.name,
                    surahNumber = surahNumber,
                    title = "Surah ${surah.englishName}",
                    subtitle = "${reciter.name} • Ayah Sync",
                    streamUrl = reciter.surahStreamUrl(surahNumber)
                )
            )
        }
    }

    /**
     * Plays a complete Surah MP3 (offline file if downloaded, otherwise HTTPS stream).
     * Never fakes Ayah timestamps: sets hasAyahSync = false.
     */
    fun playFullSurah(
        surahNumber: Int,
        reciter: ReciterInfo
    ) {
        val surah = SurahCatalog.getSurah(surahNumber) ?: return
        scope.launch {
            val localPath = libraryRepository.getLocalAudioPathIfExists("${reciter.id}:$surahNumber")
            val uri = if (localPath != null) Uri.fromFile(java.io.File(localPath)) else Uri.parse(reciter.surahStreamUrl(surahNumber))
            val extras = Bundle().apply {
                putInt(EXTRA_SURAH_NUM, surahNumber)
                putInt(EXTRA_AYAH_IN_SURAH, 0)
                putBoolean(EXTRA_HAS_SYNC, false)
            }
            val item = MediaItem.Builder()
                .setMediaId("surah:${reciter.id}:$surahNumber")
                .setUri(uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Surah ${surah.englishName} (${surah.arabicName})")
                        .setArtist(reciter.name)
                        .setExtras(extras)
                        .build()
                )
                .build()

            _state.update {
                it.copy(
                    hasActiveItem = true,
                    isBuffering = localPath == null,
                    title = "Surah ${surah.englishName}",
                    subtitle = reciter.name,
                    reciterId = reciter.id,
                    reciterName = reciter.name,
                    surahNumber = surahNumber,
                    currentAyahInSurah = null,
                    hasAyahSync = false,
                    isOfflineFile = localPath != null,
                    errorMessage = null
                )
            }

            ensureControllerConnected { ctrl ->
                ctrl.setMediaItem(item)
                ctrl.setPlaybackSpeed(_state.value.playbackSpeed)
                applyRepeatMode(ctrl, _state.value.repeatMode)
                ctrl.prepare()
                ctrl.play()
            }

            libraryRepository.recordPlayback(
                PlaybackHistoryEntity(
                    id = "${reciter.id}:$surahNumber",
                    reciterId = reciter.id,
                    reciterName = reciter.name,
                    surahNumber = surahNumber,
                    title = "Surah ${surah.englishName}",
                    subtitle = reciter.name,
                    streamUrl = reciter.surahStreamUrl(surahNumber)
                )
            )
        }
    }

    fun playIslamicAudio(item: IslamicAudioItem) {
        val extras = Bundle().apply {
            putInt(EXTRA_SURAH_NUM, 0)
            putInt(EXTRA_AYAH_IN_SURAH, 0)
            putBoolean(EXTRA_HAS_SYNC, false)
        }
        val mediaItem = MediaItem.Builder()
            .setMediaId(item.id)
            .setUri(item.streamUrl)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(item.title)
                    .setArtist(item.reciterOrSpeaker)
                    .setExtras(extras)
                    .build()
            )
            .build()

        _state.update {
            it.copy(
                hasActiveItem = true,
                isBuffering = true,
                title = item.title,
                subtitle = item.reciterOrSpeaker,
                reciterId = item.id,
                reciterName = item.reciterOrSpeaker,
                surahNumber = 0,
                currentAyahInSurah = null,
                hasAyahSync = false,
                isOfflineFile = false,
                errorMessage = null
            )
        }

        ensureControllerConnected { ctrl ->
            ctrl.setMediaItem(mediaItem)
            ctrl.setPlaybackSpeed(_state.value.playbackSpeed)
            ctrl.repeatMode = Player.REPEAT_MODE_OFF
            ctrl.prepare()
            ctrl.play()
        }

        scope.launch {
            libraryRepository.recordPlayback(
                PlaybackHistoryEntity(
                    id = item.id,
                    reciterId = item.id,
                    reciterName = item.reciterOrSpeaker,
                    surahNumber = 0,
                    title = item.title,
                    subtitle = "${item.category} • ${item.reciterOrSpeaker}",
                    streamUrl = item.streamUrl
                )
            )
        }
    }

    fun togglePlayPause() {
        val ctrl = mediaController ?: return
        if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs.coerceAtLeast(0L))
    }

    fun nextAyah() {
        val ctrl = mediaController ?: return
        if (ctrl.hasNextMediaItem()) ctrl.seekToNextMediaItem()
    }

    fun previousAyah() {
        val ctrl = mediaController ?: return
        if (ctrl.hasPreviousMediaItem()) ctrl.seekToPreviousMediaItem()
    }

    fun nextSurah() {
        val current = _state.value.surahNumber
        if (current in 1..113) {
            val reciter = RecitersCatalog.getReciter(_state.value.reciterId)
            if (_state.value.hasAyahSync) {
                playSurahAyahByAyah(current + 1, 1, reciter)
            } else {
                playFullSurah(current + 1, reciter)
            }
        }
    }

    fun previousSurah() {
        val current = _state.value.surahNumber
        if (current in 2..114) {
            val reciter = RecitersCatalog.getReciter(_state.value.reciterId)
            if (_state.value.hasAyahSync) {
                playSurahAyahByAyah(current - 1, 1, reciter)
            } else {
                playFullSurah(current - 1, reciter)
            }
        }
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            AudioRepeatMode.NONE -> AudioRepeatMode.REPEAT_AYAH
            AudioRepeatMode.REPEAT_AYAH -> AudioRepeatMode.REPEAT_SURAH
            AudioRepeatMode.REPEAT_SURAH -> AudioRepeatMode.NONE
        }
        _state.update { it.copy(repeatMode = next) }
        mediaController?.let { applyRepeatMode(it, next) }
    }

    private fun applyRepeatMode(ctrl: MediaController, mode: AudioRepeatMode) {
        ctrl.repeatMode = when (mode) {
            AudioRepeatMode.NONE -> Player.REPEAT_MODE_OFF
            AudioRepeatMode.REPEAT_AYAH -> Player.REPEAT_MODE_ONE
            AudioRepeatMode.REPEAT_SURAH -> Player.REPEAT_MODE_ALL
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _state.update { it.copy(playbackSpeed = speed) }
        mediaController?.setPlaybackSpeed(speed)
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }

    companion object {
        private const val EXTRA_SURAH_NUM = "extra_surah_num"
        private const val EXTRA_AYAH_IN_SURAH = "extra_ayah_in_surah"
        private const val EXTRA_HAS_SYNC = "extra_has_sync"
    }
}
