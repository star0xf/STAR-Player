package com.star.player.feature.player

import android.content.ComponentName
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import android.view.Gravity
import android.view.TextureView
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SubtitlesOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.VideoSize
import androidx.media3.common.text.CueGroup
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.SubtitleView
import com.star.player.MainActivity
import com.star.player.core.localization.AppStrings
import com.star.player.core.localization.LocalAppStrings
import com.star.player.core.settings.AppDefaults
import com.star.player.core.settings.AppSettings
import com.star.player.core.settings.ImageAdjustments
import com.star.player.core.theme.LocalStarPalette
import com.star.player.core.theme.StarGold
import com.star.player.data.library.LibraryRepository
import com.star.player.data.model.VideoItem
import com.star.player.data.store.Store
import com.star.player.shared.ImageAdjustmentControls
import com.star.player.shared.formatDuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

private class VideoSurfaceHolder {
    var aspectLayout: AspectRatioFrameLayout? = null
    var textureView: TextureView? = null
    var subtitleView: SubtitleView? = null
    var lastResizeMode: Int? = null
    var lastAspectRatio: Float? = null
    var lastImageAdjustments: ImageAdjustments? = null
}

@Composable
fun PlayerScreen(
    activity: MainActivity,
    queue: List<VideoItem>,
    startIndex: Int,
    store: Store,
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit,
    onVideoWatched: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val configuration = LocalConfiguration.current

    var controller by remember { mutableStateOf<MediaController?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var playWhenReady by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var currentIndex by remember { mutableIntStateOf(startIndex) }
    var controlsVisible by remember { mutableStateOf(true) }
    var locked by remember { mutableStateOf(false) }
    var inPip by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(settings.playbackSpeed) }
    var aspectIdx by remember { mutableIntStateOf(settings.aspectMode.coerceIn(0, 2)) }
    var imageAdjustments by remember { mutableStateOf(settings.imageAdjustments) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackSeq by remember { mutableIntStateOf(0) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var scrubbing by remember { mutableStateOf<Float?>(null) }
    var abA by remember { mutableStateOf<Long?>(null) }
    var abB by remember { mutableStateOf<Long?>(null) }
    var sleepEndAt by remember { mutableLongStateOf(0L) }
    var showSpeed by remember { mutableStateOf(false) }
    var showTracks by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showImageSettings by remember { mutableStateOf(false) }
    var manualOrientationOverride by remember { mutableStateOf(false) }

    val initialItem = queue.getOrNull(startIndex)
    // صفر يعني الأبعاد لسه مش معروفة؛ ما نخمنش 16:9 عشان الاتجاه ما يطلعش غلط.
    var videoWidth by remember {
        mutableIntStateOf(initialItem?.displayWidth?.takeIf { it > 0 } ?: 0)
    }
    var videoHeight by remember {
        mutableIntStateOf(initialItem?.displayHeight?.takeIf { it > 0 } ?: 0)
    }
    var videoAspectRatio by remember {
        mutableFloatStateOf(
            if (videoWidth > 0 && videoHeight > 0) {
                videoWidth.toFloat() / videoHeight.toFloat()
            } else {
                16f / 9f
            }
        )
    }

    val subtitleUris = remember { mutableStateMapOf<String, Pair<String, String>>() }
    val surfaceHolder = remember { VideoSurfaceHolder() }
    val currentItem = queue.getOrNull(currentIndex) ?: queue.firstOrNull()

    val aspectModes = remember(strings) {
        listOf(
            AspectRatioFrameLayout.RESIZE_MODE_FIT to strings.aspectFit,
            AspectRatioFrameLayout.RESIZE_MODE_FILL to strings.aspectFill,
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM to strings.aspectZoom
        )
    }

    fun showFeedback(text: String) {
        feedback = text
        feedbackSeq++
    }

    fun markWatched(item: VideoItem) {
        store.addHistory(item)
        onVideoWatched()
    }

    fun updateVideoDimensions(width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        videoWidth = width
        videoHeight = height
        videoAspectRatio = width.toFloat() / height.toFloat()
        PlayerHolder.videoWidth = width
        PlayerHolder.videoHeight = height
    }

    fun syncVideoSize(videoSize: VideoSize) {
        if (videoSize.width <= 0 || videoSize.height <= 0) return
        var effectiveWidth = videoSize.width * videoSize.pixelWidthHeightRatio
        var effectiveHeight = videoSize.height.toFloat()
        if (videoSize.unappliedRotationDegrees == 90 ||
            videoSize.unappliedRotationDegrees == 270
        ) {
            val swap = effectiveWidth
            effectiveWidth = effectiveHeight
            effectiveHeight = swap
        }
        updateVideoDimensions(
            effectiveWidth.roundToInt().coerceAtLeast(1),
            effectiveHeight.roundToInt().coerceAtLeast(1)
        )
    }

    fun syncPlaybackState(mediaController: MediaController) {
        isPlaying = mediaController.isPlaying
        playWhenReady = mediaController.playWhenReady
        // علامة التحميل تظهر بس لو المشغل فعلاً بيحاول يشغل ولسه بيجهز.
        // لو الفيديو واقف عند نقطة الاستكمال، دي مش حالة تحميل.
        isBuffering = mediaController.playbackState == Player.STATE_BUFFERING &&
            mediaController.playWhenReady
        PlayerHolder.isPlaying = mediaController.isPlaying
    }

    fun applyRequestedOrientation(requested: RequestedOrientation) {
        activity.requestedOrientation = when (requested) {
            RequestedOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
            RequestedOrientation.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            RequestedOrientation.UNSPECIFIED -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    fun toggleOrientation() {
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val target = if (isLandscape) {
            RequestedOrientation.PORTRAIT
        } else {
            RequestedOrientation.LANDSCAPE
        }
        manualOrientationOverride = true
        applyRequestedOrientation(target)
        showFeedback(
            if (target == RequestedOrientation.PORTRAIT) strings.portrait else strings.landscape
        )
    }

    LaunchedEffect(feedbackSeq) {
        if (feedback != null) {
            delay(900)
            feedback = null
        }
    }

    LaunchedEffect(
        controlsVisible,
        isPlaying,
        locked,
        showSpeed,
        showTracks,
        showMenu,
        showImageSettings
    ) {
        if (controlsVisible && isPlaying && !locked &&
            !showSpeed && !showTracks && !showMenu && !showImageSettings
        ) {
            delay(3500)
            controlsVisible = false
        }
    }

    // نقرأ أبعاد الفيديو من بياناته نفسه، خصوصاً لو MediaStore رجع صفر
    // أو أبعاد من غير مراعاة الدوران. ExoPlayer كمان هيأكدها عند بدء العرض.
    LaunchedEffect(currentItem?.uri) {
        val item = currentItem ?: return@LaunchedEffect
        val isRemote = item.uri.startsWith("http://") || item.uri.startsWith("https://")
        if (isRemote && item.displayWidth > 0 && item.displayHeight > 0) {
            updateVideoDimensions(item.displayWidth, item.displayHeight)
            return@LaunchedEffect
        }
        val dimensions = withContext(Dispatchers.IO) {
            LibraryRepository.videoDimensions(context, item.uri)
        }
        if (currentItem?.uri == item.uri) {
            if (dimensions != null) {
                updateVideoDimensions(dimensions.first, dimensions.second)
            } else if (item.displayWidth > 0 && item.displayHeight > 0) {
                updateVideoDimensions(item.displayWidth, item.displayHeight)
            }
        }
    }

    // اتجاه الشاشة حسب الإعداد وأبعاد الفيديو، إلا لو المستخدم لفها بنفسه.
    LaunchedEffect(
        settings.orientationMode,
        videoWidth,
        videoHeight,
        currentIndex,
        manualOrientationOverride
    ) {
        if (!manualOrientationOverride) {
            applyRequestedOrientation(
                decideOrientation(settings.orientationMode, videoWidth, videoHeight)
            )
        }
    }

    DisposableEffect(Unit) {
        PlayerHolder.playerOpen = true
        PlayerHolder.onPipModeChanged = { pip -> inPip = pip }
        onDispose {
            PlayerHolder.playerOpen = false
            PlayerHolder.isPlaying = false
            PlayerHolder.onPipModeChanged = null
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    DisposableEffect(Unit) {
        val window = activity.window
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun buildMediaItem(item: VideoItem): MediaItem {
        val builder = MediaItem.Builder()
            .setUri(item.uri)
            .setMediaId(item.uri)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(item.title).build())
        subtitleUris[item.uri]?.let { (subtitleUri, mime) ->
            builder.setSubtitleConfigurations(
                listOf(
                    MediaItem.SubtitleConfiguration.Builder(Uri.parse(subtitleUri))
                        .setMimeType(mime)
                        .setLanguage("ar")
                        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                        .build()
                )
            )
        }
        return builder.build()
    }

    DisposableEffect(Unit) {
        var disposed = false
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = try {
            MediaController.Builder(context, token).buildAsync()
        } catch (e: Exception) {
            errorMsg = strings.serviceError
            null
        }
        future?.addListener({
            if (disposed) return@addListener
            try {
                val mediaController = future.get()
                controller = mediaController
                mediaController.volume = 1f
                surfaceHolder.textureView?.let { mediaController.setVideoTextureView(it) }
                surfaceHolder.subtitleView?.setCues(mediaController.currentCues.cues)

                val target = queue.getOrNull(startIndex)
                val existingQueueIds = List(mediaController.mediaItemCount) { index ->
                    mediaController.getMediaItemAt(index).mediaId
                }
                val alreadyLoaded = target != null &&
                    existingQueueIds == queue.map { it.uri } &&
                    mediaController.currentMediaItemIndex == startIndex
                if (queue.isNotEmpty()) {
                    val resume = target?.let { store.resumePosition(it.uri) } ?: 0L
                    if (!alreadyLoaded) {
                        mediaController.setMediaItems(
                            queue.map { buildMediaItem(it) },
                            startIndex,
                            resume
                        )
                        mediaController.playbackParameters = PlaybackParameters(speed)
                        mediaController.prepare()
                    } else {
                        // نفس الفيديو كان محمل قبل الخروج: نرجع لنقطة الوقوف
                        // ونشغل فوراً بدل ما نسيبه واقف وعلامة التحميل ظاهرة.
                        if (mediaController.playbackState == Player.STATE_IDLE) {
                            mediaController.prepare()
                        }
                        val shouldSeekToResume = resume > 5_000 &&
                            kotlin.math.abs(mediaController.currentPosition - resume) > 3_000
                        if (shouldSeekToResume) {
                            mediaController.seekTo(startIndex, resume)
                        }
                    }
                    mediaController.play()
                    if (resume > 5_000) {
                        showFeedback(strings.resumedFrom.format(formatDuration(resume)))
                    }
                }
                syncVideoSize(mediaController.videoSize)
                syncPlaybackState(mediaController)
                target?.let { markWatched(it) }
            } catch (e: Exception) {
                errorMsg = strings.serviceError
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            controller?.let { mediaController ->
                val item = queue.getOrNull(mediaController.currentMediaItemIndex)
                if (item != null) {
                    store.saveResume(
                        item.uri,
                        mediaController.currentPosition,
                        mediaController.duration
                    )
                }
                mediaController.pause()
                surfaceHolder.textureView?.let { mediaController.clearVideoTextureView(it) }
            }
            future?.let { MediaController.releaseFuture(it) }
        }
    }

    LaunchedEffect(controller) {
        val mediaController = controller ?: return@LaunchedEffect
        mediaController.volume = 1f
        surfaceHolder.textureView?.let { mediaController.setVideoTextureView(it) }
        surfaceHolder.subtitleView?.setCues(mediaController.currentCues.cues)

        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                syncPlaybackState(mediaController)
            }

            override fun onPlayWhenReadyChanged(
                playWhenReadyValue: Boolean,
                reason: Int
            ) {
                syncPlaybackState(mediaController)
            }

            override fun onPlaybackStateChanged(state: Int) {
                syncPlaybackState(mediaController)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentIndex = mediaController.currentMediaItemIndex
                manualOrientationOverride = false
                abA = null
                abB = null
                queue.getOrNull(currentIndex)?.let { item ->
                    if (item.displayWidth > 0 && item.displayHeight > 0) {
                        updateVideoDimensions(item.displayWidth, item.displayHeight)
                    } else {
                        videoWidth = 0
                        videoHeight = 0
                    }
                    markWatched(item)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                errorMsg = strings.playerError.format(error.errorCodeName)
                isBuffering = false
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                syncVideoSize(videoSize)
            }

            override fun onCues(cueGroup: CueGroup) {
                surfaceHolder.subtitleView?.setCues(cueGroup.cues)
            }
        }

        mediaController.addListener(listener)
        syncVideoSize(mediaController.videoSize)
        syncPlaybackState(mediaController)
        var tick = 0
        try {
            while (true) {
                if (scrubbing == null) {
                    positionMs = mediaController.currentPosition.coerceAtLeast(0)
                }
                durationMs = if (mediaController.duration > 0) mediaController.duration else 0
                currentIndex = mediaController.currentMediaItemIndex
                syncPlaybackState(mediaController)

                val pointA = abA
                val pointB = abB
                if (pointA != null && pointB != null &&
                    mediaController.currentPosition >= pointB
                ) {
                    mediaController.seekTo(pointA)
                }

                if (sleepEndAt > 0 && System.currentTimeMillis() >= sleepEndAt) {
                    mediaController.pause()
                    sleepEndAt = 0
                    showFeedback(strings.sleepStopped)
                }

                tick++
                if (tick % 8 == 0) {
                    queue.getOrNull(mediaController.currentMediaItemIndex)?.let {
                        store.saveResume(
                            it.uri,
                            mediaController.currentPosition,
                            mediaController.duration
                        )
                    }
                }
                delay(250)
            }
        } finally {
            mediaController.removeListener(listener)
        }
    }

    var launchSubtitlePicker: () -> Unit = {}
    val subtitlePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        val mediaController = controller
        val item = currentItem
        if (uri != null && mediaController != null && item != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // مش كل المصادر بتسمح بصلاحية دائمة.
            }
            val name = LibraryRepository.displayName(context, uri).lowercase()
            val mime = when {
                name.endsWith(".vtt") -> MimeTypes.TEXT_VTT
                name.endsWith(".ass") || name.endsWith(".ssa") -> MimeTypes.TEXT_SSA
                else -> MimeTypes.APPLICATION_SUBRIP
            }
            subtitleUris[item.uri] = uri.toString() to mime
            val index = mediaController.currentMediaItemIndex
            val position = mediaController.currentPosition
            mediaController.replaceMediaItem(index, buildMediaItem(item))
            mediaController.seekTo(index, position)
            mediaController.prepare()
            mediaController.play()
            showFeedback(
                strings.subtitleLoaded.format(LibraryRepository.displayName(context, uri))
            )
        }
    }

    launchSubtitlePicker = {
        try {
            subtitlePicker.launch(arrayOf("*/*"))
        } catch (e: Exception) {
            showFeedback(strings.operationCancelled)
        }
    }

    // الصوت: مرجع واحد هو صوت النظام، والسحب والأزرار الفيزيائية متزامنين عليه.
    val volumeController = remember(context) { VolumeController(context) }
    var volumePercent by remember { mutableIntStateOf(volumeController.currentPercent()) }
    var volumeDragPercent by remember { mutableFloatStateOf(volumePercent.toFloat()) }
    var volumeOverlayVisible by remember { mutableStateOf(false) }
    var volumeOverlaySeq by remember { mutableIntStateOf(0) }

    DisposableEffect(volumeController) {
        volumePercent = volumeController.currentPercent()
        volumeController.register { percent ->
            volumePercent = percent
            volumeDragPercent = percent.toFloat()
            volumeOverlaySeq++
        }
        onDispose { volumeController.unregister() }
    }

    LaunchedEffect(volumeOverlaySeq) {
        if (volumeOverlaySeq > 0) {
            volumeOverlayVisible = true
            delay(1200)
            volumeOverlayVisible = false
        }
    }

    var brightness by remember {
        mutableFloatStateOf(
            activity.window.attributes.screenBrightness.takeIf { it in 0.01f..1f } ?: 0.5f
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)

                        val aspectLayout = AspectRatioFrameLayout(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                Gravity.CENTER
                            )
                            resizeMode = aspectModes[aspectIdx].first
                            setAspectRatio(videoAspectRatio)
                        }
                        val textureView = TextureView(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                        }
                        val subtitleView = SubtitleView(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            )
                            setApplyEmbeddedStyles(true)
                            setApplyEmbeddedFontSizes(true)
                        }
                        aspectLayout.addView(textureView)
                        aspectLayout.addView(subtitleView)
                        addView(aspectLayout)

                        surfaceHolder.aspectLayout = aspectLayout
                        surfaceHolder.textureView = textureView
                        surfaceHolder.subtitleView = subtitleView
                        surfaceHolder.lastResizeMode = aspectModes[aspectIdx].first
                        surfaceHolder.lastAspectRatio = videoAspectRatio
                        surfaceHolder.lastImageAdjustments = imageAdjustments
                        applyImageAdjustments(textureView, imageAdjustments)
                    }
                },
                update = {
                    // تحديثات وقت التشغيل بتحصل كذا مرة في الثانية؛
                    // ما نلمسش سطح الفيديو إلا لو الإعدادات اتغيرت فعلاً.
                    val resizeMode = aspectModes[aspectIdx].first
                    if (surfaceHolder.lastResizeMode != resizeMode ||
                        surfaceHolder.lastAspectRatio != videoAspectRatio
                    ) {
                        surfaceHolder.aspectLayout?.apply {
                            this.resizeMode = resizeMode
                            setAspectRatio(videoAspectRatio)
                        }
                        surfaceHolder.lastResizeMode = resizeMode
                        surfaceHolder.lastAspectRatio = videoAspectRatio
                    }
                    if (surfaceHolder.lastImageAdjustments != imageAdjustments) {
                        applyImageAdjustments(surfaceHolder.textureView, imageAdjustments)
                        surfaceHolder.lastImageAdjustments = imageAdjustments
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            if (!inPip) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(locked, settings.seekSeconds) {
                            detectTapGestures(
                                onTap = {
                                    if (locked) {
                                        showFeedback(strings.screenLocked)
                                    } else {
                                        controlsVisible = !controlsVisible
                                    }
                                },
                                onDoubleTap = { offset ->
                                    if (locked) return@detectTapGestures
                                    val mediaController = controller
                                        ?: return@detectTapGestures
                                    val seekMs = settings.seekSeconds * 1000L
                                    if (offset.x > size.width / 2) {
                                        val target = mediaController.currentPosition + seekMs
                                        mediaController.seekTo(
                                            if (mediaController.duration > 0) {
                                                target.coerceAtMost(mediaController.duration)
                                            } else {
                                                target
                                            }
                                        )
                                        showFeedback(
                                            "⏩ " + strings.seekForward.format(settings.seekSeconds)
                                        )
                                    } else {
                                        mediaController.seekTo(
                                            (mediaController.currentPosition - seekMs)
                                                .coerceAtLeast(0)
                                        )
                                        showFeedback(
                                            "⏪ " + strings.seekBack.format(settings.seekSeconds)
                                        )
                                    }
                                    controlsVisible = false
                                }
                            )
                        }
                        .pointerInput(locked) {
                            if (locked) return@pointerInput
                            detectVerticalDragGestures(
                                onDragStart = { offset ->
                                    if (offset.x > size.width / 2) {
                                        volumeDragPercent =
                                            volumeController.currentPercent().toFloat()
                                    }
                                }
                            ) { change, dragAmount ->
                                change.consume()
                                val fraction = -dragAmount / size.height
                                if (change.position.x > size.width / 2) {
                                    volumeDragPercent =
                                        (volumeDragPercent + fraction * 150f)
                                            .coerceIn(0f, 100f)
                                    volumePercent = volumeController.setPercent(volumeDragPercent)
                                    volumeOverlaySeq++
                                } else {
                                    brightness = (brightness + fraction * 1.5f)
                                        .coerceIn(0.01f, 1f)
                                    val attrs = activity.window.attributes
                                    attrs.screenBrightness = brightness
                                    activity.window.attributes = attrs
                                    showFeedback(
                                        "☀️ " + strings.screenBrightness.format(
                                            (brightness * 100).toInt()
                                        )
                                    )
                                }
                            }
                        }
                )
            }

            if (volumeOverlayVisible && !inPip) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 76.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (volumePercent == 0) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = strings.volume.format(volumePercent),
                        tint = Color.White
                    )
                    Spacer(Modifier.width(10.dp))
                    LinearProgressIndicator(
                        progress = { volumePercent / 100f },
                        color = StarGold,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.width(150.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "$volumePercent%",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            feedback?.let { text ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            }

            if (isBuffering && playWhenReady && errorMsg == null && !inPip) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = StarGold
                )
            }

            if (locked && !inPip) {
                IconButton(
                    onClick = {
                        locked = false
                        controlsVisible = true
                    },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = strings.unlockScreen,
                        tint = StarGold
                    )
                }
            }

            if (controlsVisible && !locked && !inPip) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.back,
                                tint = Color.White
                            )
                        }
                        Text(
                            currentItem?.title ?: "",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (abA != null || abB != null) {
                            Text(
                                "A-B",
                                color = StarGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        if (sleepEndAt > 0) {
                            Icon(
                                Icons.Filled.Bedtime,
                                contentDescription = strings.sleepTimer,
                                tint = StarGold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        IconButton(onClick = { toggleOrientation() }) {
                            Icon(
                                Icons.Filled.ScreenRotation,
                                contentDescription = strings.rotateScreen,
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { activity.enterPip() }) {
                            Icon(
                                Icons.Filled.PictureInPictureAlt,
                                contentDescription = strings.pip,
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = {
                            locked = true
                            controlsVisible = false
                        }) {
                            Icon(
                                Icons.Filled.LockOpen,
                                contentDescription = strings.lockScreen,
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                Icons.Filled.MoreVert,
                                contentDescription = strings.moreOptions,
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { controller?.seekToPreviousMediaItem() },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                Icons.Filled.SkipPrevious,
                                contentDescription = strings.previous,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(Modifier.width(24.dp))
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(StarGold)
                                .clickable {
                                    val mediaController = controller ?: return@clickable
                                    if (mediaController.isPlaying) {
                                        mediaController.pause()
                                    } else {
                                        mediaController.play()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) strings.pause else strings.play,
                                tint = Color.Black,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                        Spacer(Modifier.width(24.dp))
                        IconButton(
                            onClick = { controller?.seekToNextMediaItem() },
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                Icons.Filled.SkipNext,
                                contentDescription = strings.next,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        val shownPosition = scrubbing?.let { (it * durationMs).toLong() }
                            ?: positionMs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                formatDuration(shownPosition),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Slider(
                                value = if (durationMs > 0) {
                                    scrubbing ?: (positionMs.toFloat() / durationMs)
                                } else {
                                    0f
                                },
                                onValueChange = { scrubbing = it },
                                onValueChangeFinished = {
                                    scrubbing?.let { fraction ->
                                        controller?.seekTo((fraction * durationMs).toLong())
                                    }
                                    scrubbing = null
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = StarGold,
                                    activeTrackColor = StarGold,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "-" + formatDuration(
                                    (durationMs - shownPosition).coerceAtLeast(0)
                                ),
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { showSpeed = true }) {
                                Icon(
                                    Icons.Filled.Speed,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    String.format(Locale.US, "%.2gx", speed),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { showTracks = true }) {
                                Icon(
                                    Icons.Filled.Subtitles,
                                    contentDescription = strings.subtitlesAndAudio,
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = {
                                aspectIdx = (aspectIdx + 1) % aspectModes.size
                                onSettingsChanged(settings.copy(aspectMode = aspectIdx))
                                showFeedback(
                                    "${strings.aspect}: ${aspectModes[aspectIdx].second}"
                                )
                            }) {
                                Icon(
                                    Icons.Filled.AspectRatio,
                                    contentDescription = strings.aspect,
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = { showImageSettings = true }) {
                                Icon(
                                    Icons.Filled.Tune,
                                    contentDescription = strings.imageSettings,
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = { launchSubtitlePicker() }) {
                                Icon(
                                    Icons.Filled.AttachFile,
                                    contentDescription = strings.externalSubtitle,
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSpeed) {
        AlertDialog(
            onDismissRequest = { showSpeed = false },
            title = { Text(strings.speedTitle) },
            text = {
                LazyColumn {
                    items(AppDefaults.PLAYBACK_SPEEDS) { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    speed = option
                                    onSettingsChanged(settings.copy(playbackSpeed = option))
                                    controller?.playbackParameters = PlaybackParameters(option)
                                    showSpeed = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                String.format(Locale.US, "%.2gx", option),
                                fontWeight = if (option == speed) {
                                    FontWeight.ExtraBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (option == speed) {
                                    LocalStarPalette.current.accent
                                } else {
                                    LocalStarPalette.current.text
                                },
                                modifier = Modifier.weight(1f)
                            )
                            if (option == speed) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = LocalStarPalette.current.accent
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeed = false }) { Text(strings.close) }
            }
        )
    }

    if (showImageSettings) {
        AlertDialog(
            onDismissRequest = { showImageSettings = false },
            title = { Text(strings.imageSettings) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        strings.imageHint,
                        color = LocalStarPalette.current.muted,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(12.dp))
                    ImageAdjustmentControls(
                        adjustments = imageAdjustments,
                        strings = strings,
                        onChange = { updated ->
                            imageAdjustments = updated
                            onSettingsChanged(settings.copy(imageAdjustments = updated))
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            imageAdjustments = ImageAdjustments()
                            onSettingsChanged(
                                settings.copy(imageAdjustments = ImageAdjustments())
                            )
                        },
                        enabled = !imageAdjustments.isDefault,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.resetImage)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showImageSettings = false }) { Text(strings.close) }
            }
        )
    }

    if (showTracks) {
        TracksDialog(
            controller = controller,
            strings = strings,
            onDismiss = { showTracks = false },
            onLoadExternal = {
                showTracks = false
                launchSubtitlePicker()
            }
        )
    }

    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            title = { Text(strings.options) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    MenuRow(Icons.Filled.ScreenRotation, strings.rotateScreen) {
                        showMenu = false
                        toggleOrientation()
                    }
                    MenuRow(Icons.Filled.Tune, strings.imageSettings) {
                        showMenu = false
                        showImageSettings = true
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    MenuRow(Icons.Filled.Repeat, strings.setPointA) {
                        abA = controller?.currentPosition
                        showFeedback(
                            strings.pointASet.format(formatDuration(abA ?: 0L))
                        )
                        showMenu = false
                    }
                    MenuRow(Icons.Filled.Repeat, strings.setPointB) {
                        abB = controller?.currentPosition
                        showFeedback(strings.abWillRepeat)
                        showMenu = false
                    }
                    MenuRow(Icons.Filled.Close, strings.cancelAb) {
                        abA = null
                        abB = null
                        showMenu = false
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        strings.sleepTimer,
                        fontWeight = FontWeight.Bold,
                        color = LocalStarPalette.current.muted
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppDefaults.SLEEP_TIMER_MINUTES.forEach { minutes ->
                            FilterChip(
                                selected = minutes == 0 && sleepEndAt == 0L,
                                onClick = {
                                    sleepEndAt = if (minutes == 0) {
                                        0L
                                    } else {
                                        System.currentTimeMillis() + minutes * 60_000L
                                    }
                                    showFeedback(
                                        if (minutes == 0) {
                                            strings.sleepCancelled
                                        } else {
                                            strings.sleepWillStop.format(minutes)
                                        }
                                    )
                                    showMenu = false
                                },
                                label = {
                                    Text(
                                        if (minutes == 0) {
                                            strings.off
                                        } else {
                                            strings.minutesShort.format(minutes)
                                        }
                                    )
                                }
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    MenuRow(
                        Icons.Filled.AspectRatio,
                        "${strings.aspect}: ${aspectModes[aspectIdx].second}"
                    ) {
                        aspectIdx = (aspectIdx + 1) % aspectModes.size
                        onSettingsChanged(settings.copy(aspectMode = aspectIdx))
                    }
                    MenuRow(Icons.Filled.AttachFile, strings.loadSubtitleFile) {
                        showMenu = false
                        launchSubtitlePicker()
                    }
                    MenuRow(Icons.Filled.PictureInPictureAlt, strings.pip) {
                        showMenu = false
                        activity.enterPip()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMenu = false }) { Text(strings.close) }
            }
        )
    }

    errorMsg?.let { message ->
        AlertDialog(
            onDismissRequest = { errorMsg = null },
            title = { Text(strings.playbackProblem) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = {
                    errorMsg = null
                    controller?.prepare()
                    controller?.play()
                }) {
                    Text(strings.retry)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    errorMsg = null
                    onBack()
                }) {
                    Text(strings.back)
                }
            }
        )
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    val palette = LocalStarPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent)
        Spacer(Modifier.width(12.dp))
        Text(label, color = palette.text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TracksDialog(
    controller: MediaController?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onLoadExternal: () -> Unit
) {
    val palette = LocalStarPalette.current
    var refresh by remember { mutableIntStateOf(0) }
    val groups = remember(controller, refresh) {
        controller?.currentTracks?.groups ?: emptyList()
    }
    val audioGroups = groups.filter { it.type == C.TRACK_TYPE_AUDIO }
    val textGroups = groups.filter { it.type == C.TRACK_TYPE_TEXT }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.subtitlesAndAudio) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                item {
                    Text(
                        strings.audioTrack,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accent
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (audioGroups.isEmpty()) {
                    item { Text(strings.noSeparateAudio, color = palette.muted) }
                }
                items(audioGroups) { group ->
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        val label = format.label ?: format.language ?: "${strings.audioTrack} ${i + 1}"
                        val selected = group.isTrackSelected(i)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    controller?.let { mediaController ->
                                        mediaController.trackSelectionParameters =
                                            mediaController.trackSelectionParameters.buildUpon()
                                                .setOverrideForType(
                                                    TrackSelectionOverride(
                                                        group.mediaTrackGroup,
                                                        i
                                                    )
                                                )
                                                .build()
                                    }
                                    refresh++
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Audiotrack, null, tint = palette.muted)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                label + (format.codecs?.let { " • $it" } ?: ""),
                                modifier = Modifier.weight(1f),
                                fontWeight = if (selected) {
                                    FontWeight.ExtraBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (selected) palette.accent else palette.text
                            )
                            if (selected) {
                                Icon(Icons.Filled.Check, null, tint = palette.accent)
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        strings.subtitles,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.accent
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                controller?.let { mediaController ->
                                    mediaController.trackSelectionParameters =
                                        mediaController.trackSelectionParameters.buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                            .build()
                                }
                                refresh++
                            }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.SubtitlesOff, null, tint = palette.muted)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            strings.disableSubtitles,
                            color = palette.text,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (textGroups.isEmpty()) {
                    item {
                        Text(
                            strings.noEmbeddedSubtitles,
                            color = palette.muted,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                items(textGroups) { group ->
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        val label = format.label ?: format.language ?: "${strings.subtitles} ${i + 1}"
                        val selected = group.isTrackSelected(i)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    controller?.let { mediaController ->
                                        mediaController.trackSelectionParameters =
                                            mediaController.trackSelectionParameters.buildUpon()
                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                                .setOverrideForType(
                                                    TrackSelectionOverride(
                                                        group.mediaTrackGroup,
                                                        i
                                                    )
                                                )
                                                .build()
                                    }
                                    refresh++
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Subtitles, null, tint = palette.muted)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                label,
                                modifier = Modifier.weight(1f),
                                fontWeight = if (selected) {
                                    FontWeight.ExtraBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = if (selected) palette.accent else palette.text
                            )
                            if (selected) {
                                Icon(Icons.Filled.Check, null, tint = palette.accent)
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onLoadExternal, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.AttachFile, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.loadSubtitleFile)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}
