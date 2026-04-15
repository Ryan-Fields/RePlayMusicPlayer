package com.example.replaymusicplayer

import android.app.Application
import android.content.ComponentName
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class RePlaySkin {
    WALKMAN, BOOMBOX, JUKEBOX, CD_PLAYER, VISUALIZER
}

enum class RePlayScreen {
    PLAYER, LIBRARY, PLAYLISTS, PLAYLIST_DETAIL
}

class RePlayViewModel(application: Application) : AndroidViewModel(application) {

    private var mediaController: MediaController? = null
    private val repository = MusicRepository(application)
    private val database = AppDatabase.getDatabase(application)
    private val playlistDao = database.playlistDao()

    private val _trackList = MutableStateFlow<List<RePlayTrack>>(emptyList())
    val trackList: StateFlow<List<RePlayTrack>> = _trackList.asStateFlow()

    private val _currentTrack = MutableStateFlow<MediaItem?>(null)
    val currentTrack: StateFlow<MediaItem?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isShuffleEnabled = MutableStateFlow(false)
    val isShuffleEnabled: StateFlow<Boolean> = _isShuffleEnabled.asStateFlow()

    private val _currentSkin = MutableStateFlow(RePlaySkin.WALKMAN)
    val currentSkin: StateFlow<RePlaySkin> = _currentSkin.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _currentScreen = MutableStateFlow(RePlayScreen.PLAYER)
    val currentScreen: StateFlow<RePlayScreen> = _currentScreen.asStateFlow()

    private val _selectedPlaylist = MutableStateFlow<Playlist?>(null)
    val selectedPlaylist: StateFlow<Playlist?> = _selectedPlaylist.asStateFlow()

    private val _playlistTracks = MutableStateFlow<List<RePlayTrack>>(emptyList())
    val playlistTracks: StateFlow<List<RePlayTrack>> = _playlistTracks.asStateFlow()

    // ContentObserver to detect media store changes automatically
    private val mediaObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            super.onChange(selfChange)
            loadMusic()
        }
    }

    init {
        initializeController()
        loadPlaylists()
        loadMusic()
        
        // Register observer for automatic updates
        application.contentResolver.registerContentObserver(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            true,
            mediaObserver
        )
    }

    private fun initializeController() {
        val sessionToken = SessionToken(
            getApplication(),
            ComponentName(getApplication(), RePlayPlaybackService::class.java)
        )
        val controllerFuture = MediaController.Builder(getApplication(), sessionToken).buildAsync()
        controllerFuture.addListener({
            try {
                mediaController = controllerFuture.get().apply {
                    addListener(object : Player.Listener {
                        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                            _currentTrack.value = mediaItem
                        }

                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            _isPlaying.value = isPlaying
                        }

                        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                            _isShuffleEnabled.value = shuffleModeEnabled
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            if (playbackState == Player.STATE_READY) {
                                _currentTrack.value = currentMediaItem
                            }
                        }
                    })
                    _isShuffleEnabled.value = shuffleModeEnabled
                    syncTracksToController(this, _trackList.value)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    private fun syncTracksToController(controller: MediaController, tracks: List<RePlayTrack>) {
        if (tracks.isNotEmpty()) {
            val mediaItems = tracks.map { it.toMediaItem() }
            controller.setMediaItems(mediaItems)
            controller.prepare()
        }
    }

    private fun RePlayTrack.toMediaItem(): MediaItem {
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uri)
            .setMediaMetadata(
                androidx.media3.common.MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artist)
                    .setAlbumTitle(album)
                    .setArtworkUri(artworkUri)
                    .build()
            )
            .build()
    }

    fun setSkin(skin: RePlaySkin) {
        _currentSkin.value = skin
    }

    fun setScreen(screen: RePlayScreen) {
        _currentScreen.value = screen
    }

    fun loadMusic() {
        if (_isScanning.value) return
        viewModelScope.launch {
            _isScanning.value = true
            try {
                val music = repository.scanDeviceForMusic()
                _trackList.value = music
                mediaController?.let { syncTracksToController(it, music) }
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun playTrack(track: RePlayTrack, fromList: List<RePlayTrack> = _trackList.value) {
        mediaController?.let { controller ->
            // Update controller's queue if the list is different
            val currentQueueIds = (0 until controller.mediaItemCount).map { controller.getMediaItemAt(it).mediaId }
            val newListIds = fromList.map { it.id.toString() }
            
            if (currentQueueIds != newListIds) {
                controller.setMediaItems(fromList.map { it.toMediaItem() })
                controller.prepare()
            }
            
            val index = fromList.indexOf(track)
            if (index != -1) {
                controller.seekTo(index, 0)
                controller.play()
            }
        }
    }

    fun togglePlayPause() {
        mediaController?.let {
            if (it.mediaItemCount == 0 && _trackList.value.isNotEmpty()) {
                syncTracksToController(it, _trackList.value)
            }
            if (it.playbackState == Player.STATE_IDLE) it.prepare()
            if (it.playbackState == Player.STATE_ENDED) it.seekTo(0)
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    fun toggleShuffle() {
        mediaController?.let {
            it.shuffleModeEnabled = !it.shuffleModeEnabled
        }
    }

    fun skipNext() {
        mediaController?.let { if (it.hasNextMediaItem()) it.seekToNext() }
    }

    fun skipPrevious() {
        mediaController?.let { if (it.hasPreviousMediaItem()) it.seekToPrevious() }
    }

    fun triggerAntiSkip() {
        mediaController?.let { it.seekTo(it.currentPosition + 500) }
    }

    // Playlist Operations
    private fun loadPlaylists() {
        viewModelScope.launch {
            playlistDao.getAllPlaylists().collectLatest { list ->
                // Custom sorting to ensure "2000s" follows "90s", "80s", etc.
                _playlists.value = list.sortedBy { playlist ->
                    when (playlist.name) {
                        "50s" -> "1950"
                        "60s" -> "1960"
                        "70s" -> "1970"
                        "80s" -> "1980"
                        "90s" -> "1990"
                        "2000s" -> "2000"
                        else -> "Z_" + playlist.name // Non-decade playlists come after
                    }
                }
            }
        }
    }

    fun selectPlaylist(playlist: Playlist) {
        _selectedPlaylist.value = playlist
        _currentScreen.value = RePlayScreen.PLAYLIST_DETAIL
        viewModelScope.launch {
            playlistDao.getTrackIdsForPlaylist(playlist.id).collectLatest { ids ->
                _playlistTracks.value = _trackList.value.filter { it.id in ids }
            }
        }
    }

    fun createPlaylist(name: String, genre: String) {
        viewModelScope.launch {
            playlistDao.insertPlaylist(Playlist(name = name, genre = genre))
        }
    }

    fun addTrackToPlaylist(playlist: Playlist, track: RePlayTrack) {
        viewModelScope.launch {
            playlistDao.addTrackToPlaylist(PlaylistTrack(playlist.id, track.id))
        }
    }

    fun removeTrackFromPlaylist(playlist: Playlist, track: RePlayTrack) {
        viewModelScope.launch {
            playlistDao.removeTrackFromPlaylist(playlist.id, track.id)
        }
    }

    fun deletePlaylist(playlist: Playlist) {
        viewModelScope.launch {
            playlistDao.deletePlaylist(playlist)
        }
    }

    override fun onCleared() {
        super.onCleared()
        getApplication<Application>().contentResolver.unregisterContentObserver(mediaObserver)
        mediaController?.release()
    }
}
