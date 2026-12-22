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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SubtitlesOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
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
import androidx.media3.common.text.Cue
import androidx.media3.common.text.CueGroup
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.SubtitleView
import com.star.player.MainActivity
import com.star.player.core.localization.AppStrings
import com.star.player.core.localization.LocalAppStrings
import com.star.player.core.settings.AppDefaults
import com.star.player.core.settings.AppLanguage
import com.star.player.core.settings.AppSettings
import com.star.player.core.settings.ImageAdjustments
import com.star.player.core.theme.LocalStarPalette
import com.star.player.core.theme.StarGold
import com.star.player.data.library.LibraryRepository
import com.star.player.data.model.VideoItem
import com.star.player.data.store.Bookmark
import com.star.player.data.store.Store
import com.star.player.shared.ImageAdjustmentControls
import com.star.player.shared.formatSecondsLabel
import com.star.player.shared.formatDuration
import com.star.player.shared.formatSpeedMultiplier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

private class VideoSurfaceHolder {
    var aspectLayout: AspectRatioFrameLayout? = null
    var textureView: TextureView? = null
    var subtitleView: SubtitleView? = null
    var lastResizeMode: Int? = null
    var lastAspectRatio: Float? = null
    var lastImageAdjustments: ImageAdjustments? = null
    var lastSubtitleStyle: Triple<Int, Int, Float>? = null
}

/**
 * مخزن مؤقت لجمل الترجمة الداخلية لما المستخدم مأخرها:
 * بنحتفظ بكل جملة ووقت وصولها، ونعرضها لما ييجي وقتها بعد التأخير.
 */
private class EmbeddedCueBuffer {
    val entries = mutableListOf<Pair<Long, List<Cue>>>()
    var lastShownAtMs: Long = Long.MIN_VALUE

    fun clear() {
        entries.clear()
        lastShownAtMs = Long.MIN_VALUE
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
    val accentColor = LocalStarPalette.current.accent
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
    var holdSpeedActive by remember { mutableStateOf(false) }
    var speedBeforeHold by remember { mutableFloatStateOf(settings.playbackSpeed) }
    var wasPlayingBeforeHold by remember { mutableStateOf(false) }
    var aspectIdx by remember { mutableIntStateOf(settings.aspectMode.coerceIn(0, 2)) }
    var imageAdjustments by remember { mutableStateOf(settings.imageAdjustments) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var lastFeedback by remember { mutableStateOf("") }
    var feedbackSeq by remember { mutableIntStateOf(0) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var scrubbing by remember { mutableStateOf<Float?>(null) }
    var seekDragActive by remember { mutableStateOf(false) }
    var seekDragTargetMs by remember { mutableLongStateOf(0L) }
    var seekDragDeltaMs by remember { mutableLongStateOf(0L) }
    var abA by remember { mutableStateOf<Long?>(null) }
    var abB by remember { mutableStateOf<Long?>(null) }
    var sleepEndAt by remember { mutableLongStateOf(0L) }
    var showSpeed by remember { mutableStateOf(false) }
    var showTracks by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showImageSettings by remember { mutableStateOf(false) }
    var showSubtitleSync by remember { mutableStateOf(false) }
    var showBookmarks by remember { mutableStateOf(false) }
    var showAddBookmark by remember { mutableStateOf(false) }
    var bookmarkName by remember { mutableStateOf("") }
    var bookmarkPositionMs by remember { mutableLongStateOf(0L) }
    var bookmarks by remember { mutableStateOf<List<Bookmark>>(emptyList()) }
    var externalCues by remember { mutableStateOf<List<ParsedCue>>(emptyList()) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var zoomOffset by remember { mutableStateOf(Offset.Zero) }
    var previewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var manualOrientationOverride by remember { mutableStateOf(false) }
    // قفل مقصود من المستخدم يختلف عن اختفاء الشاشة بسبب النظام:
    // الأول ينضّف جلسة الميديا، والتاني ما يقتلش تشغيل الخلفية.
    var closeRequested by remember { mutableStateOf(false) }
    var pendingSubtitleUri by remember { mutableStateOf<String?>(null) }
    var pendingSubtitleIndex by remember { mutableIntStateOf(-1) }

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
    val detectedFormats = remember { mutableStateMapOf<String, DetectedFormat>() }
    val surfaceHolder = remember { VideoSurfaceHolder() }
    val cueBuffer = remember { EmbeddedCueBuffer() }
    val previewSource = remember { PreviewFrameSource() }
    val scope = rememberCoroutineScope()
    val currentItem = queue.getOrNull(currentIndex) ?: queue.firstOrNull()
    // المستمع وحلقة التوقيت بيتبنوا مرة واحدة، فبيقروا أحدث إعدادات من هنا
    // بدل ما يفضلوا شايفين القيم اللي كانت موجودة وقت إنشائهم.
    val currentSettings by rememberUpdatedState(settings)
    val externalCuesActive by rememberUpdatedState(externalCues.isNotEmpty())

    val aspectModes = remember(strings) {
        listOf(
            AspectRatioFrameLayout.RESIZE_MODE_FIT to strings.aspectFit,
            AspectRatioFrameLayout.RESIZE_MODE_FILL to strings.aspectFill,
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM to strings.aspectZoom
        )
    }

    fun showFeedback(text: String) {
        lastFeedback = text
        feedback = text
        feedbackSeq++
    }

    fun startHoldSpeed() {
        val mediaController = controller ?: return
        if (locked || inPip || holdSpeedActive) return
        speedBeforeHold = speed
        wasPlayingBeforeHold = mediaController.playWhenReady
        holdSpeedActive = true
        controlsVisible = false
        mediaController.playbackParameters =
            PlaybackParameters(settings.holdSpeedMultiplier)
        // لو الفيديو واقف، الضغط المطوّل يشغّله بالسرعة المؤقتة طول ما صباعك عليه.
        if (!wasPlayingBeforeHold) mediaController.play()
    }

    fun stopHoldSpeed() {
        if (!holdSpeedActive) return
        holdSpeedActive = false
        speed = speedBeforeHold
        controller?.playbackParameters = PlaybackParameters(speedBeforeHold)
        // وأول ما تشيل صباعك يرجع للي كان عليه: سرعته العادية، وواقف لو كان واقف.
        if (!wasPlayingBeforeHold) controller?.pause()
    }

    fun saveCurrentResume() {
        val mediaController = controller ?: return
        val item = queue.getOrNull(mediaController.currentMediaItemIndex) ?: return
        runCatching {
            store.saveResume(
                item.uri,
                mediaController.currentPosition,
                mediaController.duration
            )
        }
    }

    /**
     * قفل الفيديو قصداً والرجوع للمكتبة.
     * مجرد pause كان بيسيب الفيديو جوه جلسة الميديا، فأندرويد يفضل
     * عارض Media Output وإشعار التحكم. stop + clearMediaItems بينضفوا
     * الجلسة، والخدمة نفسها تفضل عايشة عشان الفتح اللي بعده يبقى سريع.
     */
    fun closePlayer() {
        if (closeRequested) return
        closeRequested = true
        saveCurrentResume()
        stopHoldSpeed()
        controller?.let { mediaController ->
            surfaceHolder.textureView?.let {
                mediaController.clearVideoTextureView(it)
            }
            mediaController.pause()
            mediaController.stop()
            mediaController.clearMediaItems()
        }
        PlayerHolder.playerOpen = false
        PlayerHolder.isPlaying = false
        PlayerHolder.playWhenReady = false
        PlayerHolder.hasPlaybackError = false
        onBack()
    }

    fun openCurrentInOtherPlayer() {
        val item = currentItem ?: return
        // ما نشغّلش صوتين فوق بعض، وما ندخلش PiP وإحنا رايحين لمشغل تاني.
        saveCurrentResume()
        stopHoldSpeed()
        controller?.pause()
        if (!openInOtherPlayer(context, item, strings.openInOtherPlayer)) {
            showFeedback(strings.noOtherPlayer)
        }
    }

    fun takeScreenshot() {
        val bitmap = surfaceHolder.textureView?.bitmap
        if (bitmap == null) {
            showFeedback(strings.screenshotFailed)
            return
        }
        scope.launch {
            val saved = withContext(Dispatchers.IO) { saveScreenshot(context, bitmap) }
            showFeedback(if (saved) strings.screenshotSaved else strings.screenshotFailed)
        }
    }

    fun markWatched(item: VideoItem) {
        // كتابة السجل JSON مش لازم تنافس أول frames على خيط الواجهة،
        // وفشلها ما ينفعش يظهر كأنه خطأ في خدمة التشغيل.
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) { store.addHistory(item) }
            }
            runCatching { onVideoWatched() }
        }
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
        // من Media3 1.5 المشغل بيطبّق دوران الفيديو بنفسه، والأبعاد اللي
        // بتوصل هنا جاهزة بالاتجاه الصح، فمفيش تبديل يدوي للعرض والطول.
        val effectiveWidth = videoSize.width * videoSize.pixelWidthHeightRatio
        val effectiveHeight = videoSize.height.toFloat()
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
        PlayerHolder.playWhenReady = mediaController.playWhenReady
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

    LaunchedEffect(settings.holdSpeedMultiplier, holdSpeedActive, controller) {
        if (holdSpeedActive) {
            controller?.playbackParameters =
                PlaybackParameters(settings.holdSpeedMultiplier)
        }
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
        showImageSettings,
        showSubtitleSync,
        showBookmarks,
        showAddBookmark,
        seekDragActive,
        scrubbing != null
    ) {
        if (controlsVisible && isPlaying && !locked && !seekDragActive &&
            scrubbing == null &&
            !showSpeed && !showTracks && !showMenu && !showImageSettings &&
            !showSubtitleSync && !showBookmarks && !showAddBookmark
        ) {
            if (settings.controlsHideMs > 0) {
                delay(settings.controlsHideMs.toLong())
                controlsVisible = false
            }
        }
    }

    // التكرار والعشوائي بيتطبقوا على المشغل كل ما الإعدادات تتغير.
    LaunchedEffect(controller, settings.repeatMode, settings.shuffle) {
        val mediaController = controller ?: return@LaunchedEffect
        mediaController.repeatMode = when (settings.repeatMode) {
            1 -> Player.REPEAT_MODE_ALL
            2 -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        mediaController.shuffleModeEnabled = settings.shuffle
    }

    // العلامات المرجعية بتاعة الفيديو الحالي، والزوم والمخزن المؤقت
    // بيتصفروا مع كل فيديو جديد.
    LaunchedEffect(currentItem?.uri) {
        bookmarks = currentItem?.let { store.bookmarks(it.uri) } ?: emptyList()
        zoomScale = 1f
        zoomOffset = Offset.Zero
        previewBitmap = null
        cueBuffer.clear()
    }

    // لو في ملف ترجمة خارجي للفيديو الحالي، نقراه بنفسنا عشان نقدر
    // نطبق تأخير المزامنة عليه. لو القراءة فشلت بنرجع لطريقة MediaItem.
    val externalSubtitle = currentItem?.let { subtitleUris[it.uri] }
    LaunchedEffect(externalSubtitle?.first, currentItem?.uri) {
        val subtitle = externalSubtitle
        externalCues = if (subtitle == null) {
            emptyList()
        } else {
            withContext(Dispatchers.IO) {
                parseSubtitleFile(context, Uri.parse(subtitle.first))
            }
        }
    }

    // طول ما بنعرض الترجمة الخارجية بنفسنا، تراك النص بتاع المشغل
    // لازم يقف عشان ما يعرضش نفس الجمل فوق عرضنا من غير تأخير.
    LaunchedEffect(controller, externalCues.isNotEmpty()) {
        val mediaController = controller ?: return@LaunchedEffect
        mediaController.trackSelectionParameters =
            mediaController.trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, externalCues.isNotEmpty())
                .build()
        if (externalCues.isEmpty()) {
            surfaceHolder.subtitleView?.setCues(mediaController.currentCues.cues)
        }
    }

    // عرض الترجمة الخارجية يدوياً مع تطبيق التأخير:
    // الوقت الفعال = موضع الفيديو - التأخير، فالتأخير الموجب
    // بيخلي الجملة تظهر بعد وقتها الأصلي.
    LaunchedEffect(externalCues, controller) {
        if (externalCues.isEmpty()) return@LaunchedEffect
        val mediaController = controller ?: return@LaunchedEffect
        var lastText: String? = null
        while (true) {
            val effectiveMs = mediaController.currentPosition -
                currentSettings.subtitleDelayMs
            val activeText = activeCueText(externalCues, effectiveMs)
            if (activeText != lastText) {
                lastText = activeText
                surfaceHolder.subtitleView?.setCues(
                    if (activeText.isEmpty()) {
                        emptyList()
                    } else {
                        listOf(Cue.Builder().setText(activeText).build())
                    }
                )
            }
            delay(if (mediaController.isPlaying) 100 else 250)
        }
    }

    // تغيير تأخير الترجمة يلغي أي جمل داخلية متخزنة بالتأخير القديم.
    LaunchedEffect(settings.subtitleDelayMs) {
        cueBuffer.clear()
        if (settings.subtitleDelayMs <= 0 && externalCues.isEmpty()) {
            surfaceHolder.subtitleView?.setCues(
                controller?.currentCues?.cues ?: emptyList()
            )
        }
    }

    // تجهيز مصدر صور المعاينة بدري في الخلفية بعد ما التشغيل يبدأ،
    // عشان أول صورة ما تستناش فتح الملف وتهيئة الـ retriever.
    LaunchedEffect(currentItem?.uri, controller) {
        val item = currentItem ?: return@LaunchedEffect
        if (controller == null) return@LaunchedEffect
        delay(700)
        withContext(Dispatchers.IO) {
            previewSource.warmUp(context, item.uri)
        }
    }
    LaunchedEffect(controlsVisible, currentItem?.uri) {
        val item = currentItem ?: return@LaunchedEffect
        if (controlsVisible) {
            withContext(Dispatchers.IO) {
                previewSource.warmUp(context, item.uri)
            }
        }
    }

    // صورة المعاينة أثناء السحب على شريط التقدم أو السحب الأفقي على
    // الفيديو. بنقرأ أحدث مكان كل 60ms بدل ما نبدأ تأخير جديد مع كل
    // حركة صباع، لأن التأخير القديم كان بيتصفّر طول ما الصباع بيتحرك
    // فالصورة ما تظهرش غير بعد ما المستخدم يقف. الصورة القديمة بتفضل
    // باينة لحد ما الجديدة تجهز، والصور بتتخزن مؤقتاً جوه المصدر.
    LaunchedEffect(currentItem?.uri) {
        val item = currentItem ?: return@LaunchedEffect
        var lastBucket = Long.MIN_VALUE
        while (true) {
            val fraction = scrubbing
            if (fraction != null && durationMs > 0) {
                val targetMs = (fraction * durationMs).toLong()
                    .coerceIn(0L, durationMs)
                val bucket = targetMs / 1000L
                if (bucket != lastBucket) {
                    lastBucket = bucket
                    val frame = withContext(Dispatchers.IO) {
                        previewSource.frameAt(context, item.uri, targetMs)
                    }
                    if (frame != null && scrubbing != null &&
                        currentItem?.uri == item.uri
                    ) {
                        previewBitmap = frame.asImageBitmap()
                    }
                }
            } else {
                lastBucket = Long.MIN_VALUE
            }
            delay(60)
        }
    }

    DisposableEffect(previewSource) {
        onDispose { previewSource.release() }
    }

    // نقرأ أبعاد الفيديو من بياناته نفسه، خصوصاً لو MediaStore رجع صفر
    // أو أبعاد من غير مراعاة الدوران. ExoPlayer كمان هيأكدها عند بدء العرض.
    LaunchedEffect(currentItem?.uri) {
        val item = currentItem ?: return@LaunchedEffect
        if (item.displayWidth > 0 && item.displayHeight > 0) {
            // أبعاد معروفة: ما نفتحش الملف تاني وننافس بدء التشغيل.
            updateVideoDimensions(item.displayWidth, item.displayHeight)
            return@LaunchedEffect
        }
        val isRemote = item.uri.startsWith("http://") || item.uri.startsWith("https://")
        if (isRemote) {
            // قراءة أبعاد رابط شبكي ممكن تعلّق؛ حجم الفيديو من المشغل يكفي.
            return@LaunchedEffect
        }
        // أبعاد مش معروفة: ندي التشغيل فرصة يبدأ الأول، وبعدين نقرأها.
        delay(600)
        if (videoWidth > 0 && videoHeight > 0) return@LaunchedEffect
        val dimensions = withContext(Dispatchers.IO) {
            LibraryRepository.videoDimensions(context, item.uri)
        }
        if (currentItem?.uri == item.uri && dimensions != null) {
            updateVideoDimensions(dimensions.first, dimensions.second)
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

    // مزامنة إعداد الخلفية مع النشاط (PiP) وإيقاف الفيديو عند الخروج لو مقفول.
    val currentController by rememberUpdatedState(controller)
    LaunchedEffect(settings.backgroundPlayback) {
        PlayerHolder.backgroundPlayback = settings.backgroundPlayback
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP &&
                !currentSettings.backgroundPlayback
            ) {
                currentController?.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // زرار رجوع النظام يقفل بنفس مسار زرار الرجوع اللي في الشاشة،
    // عشان جلسة الميديا تتنضف في الحالتين.
    BackHandler(enabled = !inPip) { closePlayer() }

    DisposableEffect(Unit) {
        PlayerHolder.playerOpen = true
        PlayerHolder.onPipModeChanged = { pip -> inPip = pip }
        onDispose {
            stopHoldSpeed()
            if (!closeRequested && !currentSettings.backgroundPlayback) {
                currentController?.pause()
            }
            if (closeRequested || !currentSettings.backgroundPlayback) {
                PlayerHolder.playerOpen = false
                PlayerHolder.isPlaying = false
                PlayerHolder.playWhenReady = false
            }
            PlayerHolder.onPipModeChanged = null
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    DisposableEffect(Unit) {
        val window = activity.window
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // الـ edge-to-edge متفعل مرة واحدة في MainActivity، فهنا
        // بنخفي ونبين أزرار الموبايل بس من غير ما نبدل decorFits.
        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            // إضاءة الشاشة اللي اتغيرت بالسحب تخص المشاهدة بس،
            // فترجع لإضاءة الموبايل العادية أول ما تخرج من الفيديو.
            val attrs = window.attributes
            attrs.screenBrightness =
                WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window.attributes = attrs
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // دوسة واحدة على الفيديو تبين عناصر التحكم ومعاها أزرار الموبايل
    // نفسها (الخروج والهوم وشريط الحالة)، ولما التحكم يختفي أو المستخدم
    // يدوس تاني يختفوا معاه. في الـ PiP يفضلوا مخفيين.
    LaunchedEffect(controlsVisible, inPip, settings.showSystemBarsWithControls) {
        val window = activity.window
        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (controlsVisible && !inPip && settings.showSystemBarsWithControls) {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        } else {
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    /**
     * يعرف صيغة الفيديو من الـ MIME type أو الامتداد، ولو الاتنين مش موجودين
     * يقرأ أول بايتات من الملف نفسه. كده ملف من غير امتداد يتعرف، ورسالة
     * الخطأ تقدر تقول الصيغة بالاسم لو مش مدعومة.
     */
    /**
     * fullDetect=false يعني من غير أي قراءة ملفات: MIME معروف أو امتداد بس.
     * ده اللي بيتبني بيه باقي قائمة التشغيل، عشان فتح فيديو من مكتبة
     * كبيرة ما يفحصش كل ملفاتها على خيط الواجهة قبل ما يشتغل.
     * الفحص الكامل للفيديو الحالي بس، أو عند ظهور خطأ صيغة.
     */
    fun detectFormat(item: VideoItem, fullDetect: Boolean = true): DetectedFormat {
        detectedFormats[item.uri]?.let { return it }
        val uri = Uri.parse(item.uri)
        var mimeType = normalizeMimeType(item.mimeType)
            ?: mimeTypeForName(item.title)
            ?: mimeTypeForName(item.uri)
        if (mimeType == null && fullDetect &&
            (uri.scheme == "content" || uri.scheme == "file")
        ) {
            mimeType = normalizeMimeType(
                runCatching { context.contentResolver.getType(uri) }.getOrNull()
            )
        }
        var label = formatLabelForMime(mimeType)
        if (mimeType == null && fullDetect &&
            (uri.scheme == "content" || uri.scheme == "file")
        ) {
            val header = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val buffer = ByteArray(1024)
                    val read = stream.read(buffer)
                    if (read > 0) buffer.copyOf(read) else ByteArray(0)
                }
            }.getOrNull()
            header?.let { sniffFormat(it) }?.let { sniffed ->
                mimeType = sniffed.mimeType
                label = sniffed.label
            }
        }
        val detected = DetectedFormat(mimeType, label)
        // نتيجة خفيفة مجهولة ما تتخزنش، عشان الفحص الكامل يقدر يشتغل بعدين.
        if (fullDetect || mimeType != null) {
            detectedFormats[item.uri] = detected
        }
        return detected
    }

    fun buildMediaItem(item: VideoItem, fullDetect: Boolean = false): MediaItem {
        val builder = MediaItem.Builder()
            .setUri(item.uri)
            .setMediaId(item.uri)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(item.title).build())
        // تمرير الصيغة المعروفة للمشغل مهم خصوصاً لروابط HLS/DASH من غير امتداد.
        detectFormat(item, fullDetect).mimeType?.let { builder.setMimeType(it) }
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

                if (queue.isEmpty()) {
                    errorMsg = strings.serviceError
                    return@addListener
                }
                // Index بره الحدود ما يوقعش المشغل ولا يظهر كخطأ خدمة غامض.
                val safeStartIndex = startIndex.coerceIn(0, queue.lastIndex)
                currentIndex = safeStartIndex
                val target = queue[safeStartIndex]
                val existingQueueIds = List(mediaController.mediaItemCount) { index ->
                    mediaController.getMediaItemAt(index).mediaId
                }
                val sameQueue = existingQueueIds == queue.map { it.uri }
                val storedResume = store.resumePosition(target.uri).coerceAtLeast(0L)
                // مكان استكمال بعد نهاية الملف الحالي (اتبدل أو اتقص) يبدأ من الأول.
                val resume = if (target.durationMs > 0 &&
                    storedResume > target.durationMs - 10_000L
                ) {
                    store.clearResume(target.uri)
                    0L
                } else {
                    storedResume
                }
                errorMsg = null
                PlayerHolder.hasPlaybackError = false
                if (!sameQueue) {
                    // فحص كامل للفيديو اللي هيتفتح بس؛ باقي القائمة خفيفة
                    // من غير فتح ملفات، فزمن الفتح ما يكبرش مع حجم المكتبة.
                    mediaController.setMediaItems(
                        queue.mapIndexed { index, item ->
                            buildMediaItem(item, fullDetect = index == safeStartIndex)
                        },
                        safeStartIndex,
                        resume
                    )
                    mediaController.playbackParameters = PlaybackParameters(
                        if (holdSpeedActive) settings.holdSpeedMultiplier else speed
                    )
                    mediaController.prepare()
                } else {
                    // نفس القائمة محملة أصلاً: seek بس عند الحاجة، من غير
                    // إعادة بناء العناصر أو prepare من الأول.
                    val ended = mediaController.playbackState == Player.STATE_ENDED
                    val idle = mediaController.playbackState == Player.STATE_IDLE
                    val playingThis = mediaController.currentMediaItemIndex ==
                        safeStartIndex && mediaController.playWhenReady && !ended
                    val shouldSeek = when {
                        ended -> true
                        mediaController.currentMediaItemIndex != safeStartIndex -> true
                        playingThis -> false
                        else -> kotlin.math.abs(
                            mediaController.currentPosition - resume
                        ) > 3_000L
                    }
                    if (shouldSeek) {
                        mediaController.seekTo(safeStartIndex, resume)
                    }
                    if (idle || ended) mediaController.prepare()
                    mediaController.playbackParameters = PlaybackParameters(
                        if (holdSpeedActive) settings.holdSpeedMultiplier else speed
                    )
                }
                mediaController.play()
                if (resume > 5_000) {
                    showFeedback(strings.resumedFrom.format(formatDuration(resume)))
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
                if (!closeRequested) {
                    // اختفاء الشاشة من غير قفل مقصود: احفظ المكان، واوقف
                    // بس لو الخلفية مقفولة. لو شغالة، التشغيل يكمل.
                    val item = queue.getOrNull(mediaController.currentMediaItemIndex)
                    if (item != null && mediaController.mediaItemCount > 0) {
                        store.saveResume(
                            item.uri,
                            mediaController.currentPosition,
                            mediaController.duration
                        )
                    }
                    if (!currentSettings.backgroundPlayback) {
                        mediaController.pause()
                    }
                }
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
                if (!playing && !closeRequested) saveCurrentResume()
            }

            override fun onPlayWhenReadyChanged(
                playWhenReadyValue: Boolean,
                reason: Int
            ) {
                syncPlaybackState(mediaController)
            }

            override fun onPlaybackStateChanged(state: Int) {
                syncPlaybackState(mediaController)
                if (state == Player.STATE_READY) {
                    errorMsg = null
                    PlayerHolder.hasPlaybackError = false
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                errorMsg = null
                PlayerHolder.hasPlaybackError = false
                currentIndex = mediaController.currentMediaItemIndex
                manualOrientationOverride = false
                abA = null
                abB = null
                cueBuffer.clear()
                queue.getOrNull(currentIndex)?.let { item ->
                    if (item.displayWidth > 0 && item.displayHeight > 0) {
                        updateVideoDimensions(item.displayWidth, item.displayHeight)
                    } else {
                        videoWidth = 0
                        videoHeight = 0
                        // ما نستخدمش نسبة أبعاد الفيديو اللي قبله في PiP.
                        PlayerHolder.videoWidth = 16
                        PlayerHolder.videoHeight = 9
                    }
                    markWatched(item)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                PlayerHolder.hasPlaybackError = true
                val item = queue.getOrNull(mediaController.currentMediaItemIndex)
                // عند الخطأ بس نعمل الفحص الكامل عشان الرسالة تبقى دقيقة.
                val detected = item?.let { detectFormat(it, fullDetect = true) }
                errorMsg = when (playbackErrorKind(error.errorCode)) {
                    PlaybackErrorKind.UNSUPPORTED_CONTAINER -> when {
                        detected?.isKnownUnsupported() == true ->
                            strings.errorUnsupportedFormat.format(detected.label)
                        else -> strings.errorUnknownContainer
                    }
                    PlaybackErrorKind.MALFORMED_CONTAINER ->
                        strings.errorMalformedContainer
                    PlaybackErrorKind.UNSUPPORTED_CODEC ->
                        strings.errorUnsupportedCodec
                    PlaybackErrorKind.NETWORK -> strings.errorNetwork
                    PlaybackErrorKind.FILE_NOT_FOUND -> strings.errorFileNotFound
                    PlaybackErrorKind.NO_PERMISSION -> strings.errorNoPermission
                    PlaybackErrorKind.DRM -> strings.errorDrm
                    PlaybackErrorKind.UNKNOWN ->
                        strings.playerError.format(error.errorCodeName)
                }
                isBuffering = false
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                syncVideoSize(videoSize)
            }

            override fun onCues(cueGroup: CueGroup) {
                // الترجمة الخارجية بنعرضها بنفسنا، فنتجاهل جمل المشغل.
                if (externalCuesActive) return
                if (currentSettings.subtitleDelayMs > 0) {
                    // الترجمة الداخلية ممكن تتأخر بس: بنخزن الجملة بوقتها
                    // وحلقة التوقيت تعرضها لما يعدي التأخير.
                    cueBuffer.entries.add(
                        mediaController.currentPosition to cueGroup.cues
                    )
                    while (cueBuffer.entries.size > 50) {
                        cueBuffer.entries.removeAt(0)
                    }
                } else {
                    surfaceHolder.subtitleView?.setCues(cueGroup.cues)
                }
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int
            ) {
                // بعد أي قفزة في الموضع، الجمل المخزنة ما بقتش صالحة.
                cueBuffer.clear()
                if (currentSettings.subtitleDelayMs > 0 && !externalCuesActive) {
                    surfaceHolder.subtitleView?.setCues(emptyList())
                }
            }
        }

        mediaController.addListener(listener)
        syncVideoSize(mediaController.videoSize)
        syncPlaybackState(mediaController)
        var lastResumeSaveAt = System.currentTimeMillis()
        try {
            while (true) {
                if (scrubbing == null) {
                    positionMs = mediaController.currentPosition.coerceAtLeast(0)
                }
                durationMs = if (mediaController.duration > 0) mediaController.duration else 0
                currentIndex = mediaController.currentMediaItemIndex
                syncPlaybackState(mediaController)

                // عرض جمل الترجمة الداخلية اللي جه وقتها بعد التأخير.
                val subtitleDelay = currentSettings.subtitleDelayMs
                if (subtitleDelay > 0 && !externalCuesActive &&
                    cueBuffer.entries.isNotEmpty()
                ) {
                    val targetMs = mediaController.currentPosition - subtitleDelay
                    val due = cueBuffer.entries.lastOrNull { it.first <= targetMs }
                    if (due != null && due.first != cueBuffer.lastShownAtMs) {
                        cueBuffer.lastShownAtMs = due.first
                        surfaceHolder.subtitleView?.setCues(due.second)
                    }
                }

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

                val now = System.currentTimeMillis()
                if (mediaController.isPlaying && now - lastResumeSaveAt >= 5_000L) {
                    lastResumeSaveAt = now
                    saveCurrentResume()
                }
                // تحديث سريع بس لما الواجهة محتاجاه فعلاً؛ غير كده ثانية
                // كفاية وبتوفر بطارية ومعالج أثناء المشاهدة الطويلة.
                val needsFastTick = controlsVisible || scrubbing != null ||
                    abA != null || sleepEndAt > 0L
                delay(if (needsFastTick) 250 else 1_000)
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
        // الترجمة تتربط بالفيديو اللي كان مفتوح لحظة فتح المنتقي،
        // مش بأي فيديو وصل له التشغيل وانت بتختار الملف.
        val item = queue.firstOrNull { it.uri == pendingSubtitleUri }
        val targetIndex = pendingSubtitleIndex
        pendingSubtitleUri = null
        pendingSubtitleIndex = -1
        if (uri != null && mediaController != null && item != null &&
            targetIndex in 0 until mediaController.mediaItemCount &&
            mediaController.getMediaItemAt(targetIndex).mediaId == item.uri
        ) {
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
            val wasCurrent = mediaController.currentMediaItemIndex == targetIndex
            val position = if (wasCurrent) mediaController.currentPosition else 0L
            val wasPlayWhenReady = mediaController.playWhenReady
            val trackParameters = mediaController.trackSelectionParameters
            mediaController.replaceMediaItem(targetIndex, buildMediaItem(item))
            if (wasCurrent) {
                mediaController.seekTo(targetIndex, position)
                mediaController.prepare()
                // ما نشغّلش غصب لو المستخدم كان موقف الفيديو قصداً.
                if (wasPlayWhenReady) mediaController.play() else mediaController.pause()
            }
            runCatching {
                mediaController.trackSelectionParameters = trackParameters
            }
            showFeedback(
                strings.subtitleLoaded.format(LibraryRepository.displayName(context, uri))
            )
        }
    }

    launchSubtitlePicker = {
        pendingSubtitleUri = currentItem?.uri
        pendingSubtitleIndex = controller?.currentMediaItemIndex ?: currentIndex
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
            // الزوم بالقرص بيتحرك هنا: الصورة والترجمة بيكبروا مع بعض.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = zoomScale,
                        scaleY = zoomScale,
                        translationX = zoomOffset.x,
                        translationY = zoomOffset.y
                    )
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
                            applySubtitleStyle(
                                this,
                                settings.subtitleColor,
                                settings.subtitleBackground,
                                settings.subtitleTextScale
                            )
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
                        surfaceHolder.lastSubtitleStyle = Triple(
                            settings.subtitleColor,
                            settings.subtitleBackground,
                            settings.subtitleTextScale
                        )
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
                    val subtitleStyle = Triple(
                        settings.subtitleColor,
                        settings.subtitleBackground,
                        settings.subtitleTextScale
                    )
                    if (surfaceHolder.lastSubtitleStyle != subtitleStyle) {
                        surfaceHolder.subtitleView?.let { view ->
                            applySubtitleStyle(
                                view,
                                subtitleStyle.first,
                                subtitleStyle.second,
                                subtitleStyle.third
                            )
                        }
                        surfaceHolder.lastSubtitleStyle = subtitleStyle
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            }

            if (!inPip) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(
                            locked,
                            settings.seekSeconds,
                            settings.holdSpeedMultiplier
                        ) {
                            detectTapGestures(
                                onPress = {
                                    try {
                                        tryAwaitRelease()
                                    } finally {
                                        stopHoldSpeed()
                                    }
                                },
                                onLongPress = {
                                    if (!locked) startHoldSpeed()
                                },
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
                                    // دوس مرتين في النص: تشغيل أو إيقاف.
                                    // على اليمين أو الشمال: تقديم أو تأخير.
                                    if (settings.doubleTapCenterPlayPause &&
                                        isCenterDoubleTap(offset.x, size.width)
                                    ) {
                                        if (mediaController.playbackState ==
                                            Player.STATE_ENDED
                                        ) {
                                            mediaController.seekTo(0)
                                            mediaController.prepare()
                                            mediaController.play()
                                            controlsVisible = false
                                            showFeedback("▶ " + strings.play)
                                        } else if (mediaController.playWhenReady) {
                                            mediaController.pause()
                                            controlsVisible = true
                                            showFeedback("⏸ " + strings.pause)
                                        } else {
                                            mediaController.play()
                                            controlsVisible = false
                                            showFeedback("▶ " + strings.play)
                                        }
                                        return@detectTapGestures
                                    }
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
                                            "⏩ " + strings.seekForward.format(
                                                formatSecondsLabel(
                                                    settings.seekSeconds,
                                                    settings.language == AppLanguage.AR_EG
                                                )
                                            )
                                        )
                                    } else {
                                        mediaController.seekTo(
                                            (mediaController.currentPosition - seekMs)
                                                .coerceAtLeast(0)
                                        )
                                        showFeedback(
                                            "⏪ " + strings.seekBack.format(
                                                formatSecondsLabel(
                                                    settings.seekSeconds,
                                                    settings.language == AppLanguage.AR_EG
                                                )
                                            )
                                        )
                                    }
                                    controlsVisible = false
                                }
                            )
                        }
                        .pointerInput(
                            locked,
                            settings.gestureHorizontalSeek,
                            settings.gestureVertical,
                            settings.swipeSeekMinutes
                        ) {
                            if (locked) return@pointerInput
                            // سحبة واحدة بقفل اتجاه: أفقي يعني تقديم
                            // وتأخير في التايم لاين بس، ورأسي يعني صوت
                            // من اليمين أو إضاءة من الشمال بس. كده
                            // الحركة يمين وشمال ما تعلّيش الصوت أو
                            // الإضاءة، والرأسية ما تحركش التايم لاين.
                            var axis = DragAxis.UNDECIDED
                            var startOffset = Offset.Zero
                            var totalX = 0f
                            var totalY = 0f
                            var startVolumePercent = 0f
                            var startBrightness = 0.5f
                            var seekStartPositionMs = 0L
                            var seekItemUri: String? = null
                            var lastVolumeShown = -1
                            var lastBrightnessShown = -1
                            detectDragGestures(
                                onDragStart = { offset ->
                                    axis = DragAxis.UNDECIDED
                                    startOffset = offset
                                    totalX = 0f
                                    totalY = 0f
                                    startVolumePercent =
                                        volumeController.currentPercent().toFloat()
                                    volumeDragPercent = startVolumePercent
                                    startBrightness = brightness
                                    seekStartPositionMs =
                                        controller?.currentPosition ?: positionMs
                                    seekItemUri = currentItem?.uri
                                    lastVolumeShown = -1
                                    lastBrightnessShown = -1
                                    if (holdSpeedActive) stopHoldSpeed()
                                },
                                onDragEnd = {
                                    if (axis == DragAxis.HORIZONTAL &&
                                        seekDragActive &&
                                        seekItemUri == currentItem?.uri
                                    ) {
                                        controller?.seekTo(seekDragTargetMs)
                                    }
                                    seekDragActive = false
                                    if (axis == DragAxis.HORIZONTAL) {
                                        scrubbing = null
                                    }
                                    axis = DragAxis.UNDECIDED
                                },
                                onDragCancel = {
                                    seekDragActive = false
                                    if (axis == DragAxis.HORIZONTAL) {
                                        scrubbing = null
                                    }
                                    axis = DragAxis.UNDECIDED
                                }
                            ) { change, dragAmount ->
                                totalX += dragAmount.x
                                totalY += dragAmount.y
                                if (axis == DragAxis.UNDECIDED) {
                                    axis = decideDragAxis(
                                        totalX,
                                        totalY,
                                        viewConfiguration.touchSlop
                                    )
                                    if (axis == DragAxis.HORIZONTAL &&
                                        settings.gestureHorizontalSeek
                                    ) {
                                        val duration = controller?.duration
                                            ?.takeIf { it > 0 } ?: durationMs
                                        if (duration > 0) {
                                            seekDragActive = true
                                            controlsVisible = true
                                            seekDragTargetMs = seekStartPositionMs
                                                .coerceIn(0L, duration)
                                            seekDragDeltaMs = 0L
                                            scrubbing = seekDragTargetMs.toFloat() /
                                                duration.toFloat()
                                        }
                                    }
                                }
                                when (axis) {
                                    DragAxis.UNDECIDED -> Unit
                                    DragAxis.HORIZONTAL -> {
                                        if (!settings.gestureHorizontalSeek) {
                                            return@detectDragGestures
                                        }
                                        change.consume()
                                        val duration = controller?.duration
                                            ?.takeIf { it > 0 } ?: durationMs
                                        if (duration > 0 && size.width > 0) {
                                            val target = horizontalSeekTargetMs(
                                                seekStartPositionMs,
                                                totalX / size.width.toFloat(),
                                                duration,
                                                settings.swipeSeekMinutes * 60_000L
                                            )
                                            seekDragActive = true
                                            seekDragTargetMs = target
                                            seekDragDeltaMs =
                                                target - seekStartPositionMs
                                            scrubbing = target.toFloat() /
                                                duration.toFloat()
                                        }
                                    }
                                    DragAxis.VERTICAL -> {
                                        if (!settings.gestureVertical) {
                                            return@detectDragGestures
                                        }
                                        change.consume()
                                        if (startOffset.x > size.width / 2) {
                                            volumeDragPercent = verticalDragValue(
                                                startVolumePercent,
                                                totalY,
                                                size.height,
                                                range = 150f,
                                                minValue = 0f,
                                                maxValue = 100f
                                            )
                                            val shown = volumeDragPercent.toInt()
                                            if (shown != lastVolumeShown) {
                                                lastVolumeShown = shown
                                                volumePercent = volumeController
                                                    .setPercent(volumeDragPercent)
                                                volumeOverlaySeq++
                                            }
                                        } else {
                                            brightness = verticalDragValue(
                                                startBrightness,
                                                totalY,
                                                size.height,
                                                range = 1.5f,
                                                minValue = 0.01f,
                                                maxValue = 1f
                                            )
                                            val shown = (brightness * 100).toInt()
                                            if (shown != lastBrightnessShown) {
                                                lastBrightnessShown = shown
                                                val attrs = activity.window.attributes
                                                attrs.screenBrightness = brightness
                                                activity.window.attributes = attrs
                                                showFeedback(
                                                    "☀️ " + strings.screenBrightness
                                                        .format(shown)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        .pointerInput(locked) {
                            if (locked) return@pointerInput
                            // الزوم بالقرص: بيشتغل بس لما صباعين ينزلوا،
                            // وبيستهلك الأحداث في مرحلة Initial قبل ما توصل
                            // لكاشفات اللمس والسحب اللي في مرحلة Main، فطول
                            // ما القرص شغال مفيش نقر أو صوت أو إضاءة بتتحرك.
                            // بصباع واحد ما بنستهلكش حاجة خالص، فكل الإيماءات
                            // التانية بتفضل شغالة زي ما هي.
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val pressed = event.changes.filter { it.pressed }
                                    if (pressed.size < 2) continue
                                    var previousDistance = run {
                                        val dx = pressed[0].position.x -
                                            pressed[1].position.x
                                        val dy = pressed[0].position.y -
                                            pressed[1].position.y
                                        sqrt(dx * dx + dy * dy)
                                    }
                                    var previousCentroid = Offset(
                                        (pressed[0].position.x + pressed[1].position.x) / 2f,
                                        (pressed[0].position.y + pressed[1].position.y) / 2f
                                    )
                                    event.changes.forEach { it.consume() }
                                    var pinching = true
                                    while (pinching) {
                                        val pinchEvent =
                                            awaitPointerEvent(PointerEventPass.Initial)
                                        val pointers =
                                            pinchEvent.changes.filter { it.pressed }
                                        if (pointers.size >= 2) {
                                            val dx = pointers[0].position.x -
                                                pointers[1].position.x
                                            val dy = pointers[0].position.y -
                                                pointers[1].position.y
                                            val distance = sqrt(dx * dx + dy * dy)
                                            val centroid = Offset(
                                                (pointers[0].position.x +
                                                    pointers[1].position.x) / 2f,
                                                (pointers[0].position.y +
                                                    pointers[1].position.y) / 2f
                                            )
                                            if (previousDistance > 0f) {
                                                zoomScale = (zoomScale *
                                                    distance / previousDistance)
                                                    .coerceIn(1f, 4f)
                                            }
                                            if (zoomScale > 1f) {
                                                val moved = zoomOffset +
                                                    (centroid - previousCentroid)
                                                zoomOffset = Offset(
                                                    moved.x.coerceIn(
                                                        -size.width / 2f,
                                                        size.width / 2f
                                                    ),
                                                    moved.y.coerceIn(
                                                        -size.height / 2f,
                                                        size.height / 2f
                                                    )
                                                )
                                            }
                                            previousDistance = distance
                                            previousCentroid = centroid
                                            pinchEvent.changes.forEach { it.consume() }
                                        } else {
                                            pinchEvent.changes.forEach { it.consume() }
                                            pinching = false
                                        }
                                    }
                                    if (zoomScale <= 1.01f) {
                                        zoomScale = 1f
                                        zoomOffset = Offset.Zero
                                    }
                                    showFeedback("${(zoomScale * 100).roundToInt()}%")
                                    // نستهلك رفع الصباع الأخير كمان عشان ما يتحسبش نقرة.
                                    var waitingRelease = true
                                    while (waitingRelease) {
                                        val releaseEvent =
                                            awaitPointerEvent(PointerEventPass.Initial)
                                        releaseEvent.changes.forEach { it.consume() }
                                        if (releaseEvent.changes.none { it.pressed }) {
                                            waitingRelease = false
                                        }
                                    }
                                }
                            }
                        }
                )
            }

            AnimatedVisibility(
                visible = holdSpeedActive && !inPip,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 12.dp),
                enter = fadeIn(tween(durationMillis = 160)) +
                    slideInVertically(tween(durationMillis = 200)) { -it / 2 } +
                    scaleIn(tween(durationMillis = 200), initialScale = 0.92f),
                exit = fadeOut(tween(durationMillis = 140)) +
                    slideOutVertically(tween(durationMillis = 160)) { -it / 2 } +
                    scaleOut(tween(durationMillis = 160), targetScale = 0.92f)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Speed,
                        contentDescription = strings.holdSpeedActive,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        formatSpeedMultiplier(settings.holdSpeedMultiplier),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            // أثناء السحب الأفقي على الفيديو: الوقت اللي رايح له ومقدار
            // التقديم أو التأخير وصورة المعاينة، في نص الشاشة بعيد عن صباعك.
            AnimatedVisibility(
                visible = seekDragActive && !inPip,
                modifier = Modifier.align(Alignment.Center),
                enter = fadeIn(tween(durationMillis = 120)) +
                    scaleIn(tween(durationMillis = 160), initialScale = 0.94f),
                exit = fadeOut(tween(durationMillis = 100)) +
                    scaleOut(tween(durationMillis = 120), targetScale = 0.94f)
            ) {
                Column(
                    modifier = Modifier
                        .width(190.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    previewBitmap?.let { bitmap ->
                        Image(
                            bitmap = bitmap,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    Text(
                        formatDuration(seekDragTargetMs) +
                            if (durationMs > 0) {
                                " / " + formatDuration(durationMs)
                            } else {
                                ""
                            },
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        when {
                            seekDragDeltaMs > 0 ->
                                "⏩ +" + formatDuration(seekDragDeltaMs)
                            seekDragDeltaMs < 0 ->
                                "⏪ -" + formatDuration(-seekDragDeltaMs)
                            else -> formatDuration(0)
                        },
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            AnimatedVisibility(
                visible = volumeOverlayVisible && !inPip,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 76.dp),
                enter = fadeIn(tween(durationMillis = 160)) +
                    slideInVertically(tween(durationMillis = 200)) { -it / 2 },
                exit = fadeOut(tween(durationMillis = 140)) +
                    slideOutVertically(tween(durationMillis = 160)) { -it / 2 }
            ) {
                Row(
                    modifier = Modifier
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
                        color = accentColor,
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

            AnimatedVisibility(
                visible = feedback != null && !inPip,
                modifier = Modifier.align(Alignment.Center),
                enter = fadeIn(tween(durationMillis = 160)) +
                    scaleIn(tween(durationMillis = 200), initialScale = 0.9f),
                exit = fadeOut(tween(durationMillis = 160)) +
                    scaleOut(tween(durationMillis = 160), targetScale = 0.94f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        lastFeedback,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            }

            AnimatedVisibility(
                visible = isBuffering && playWhenReady && errorMsg == null && !inPip,
                modifier = Modifier.align(Alignment.Center),
                enter = fadeIn(tween(durationMillis = 180)) +
                    scaleIn(tween(durationMillis = 220), initialScale = 0.85f),
                exit = fadeOut(tween(durationMillis = 140)) +
                    scaleOut(tween(durationMillis = 140), targetScale = 0.9f)
            ) {
                CircularProgressIndicator(color = accentColor)
            }

            AnimatedVisibility(
                visible = locked && !inPip,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp),
                enter = fadeIn(tween(durationMillis = 180)) +
                    slideInHorizontally(tween(durationMillis = 220)) { -it },
                exit = fadeOut(tween(durationMillis = 140)) +
                    slideOutHorizontally(tween(durationMillis = 160)) { -it }
            ) {
                IconButton(
                    onClick = {
                        locked = false
                        controlsVisible = true
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        Icons.Filled.Lock,
                        contentDescription = strings.unlockScreen,
                        tint = accentColor
                    )
                }
            }

            AnimatedVisibility(
                visible = controlsVisible && !locked && !inPip,
                enter = fadeIn(
                    tween(durationMillis = if (settings.animationsEnabled) 220 else 0)
                ) + slideInVertically(
                    tween(durationMillis = if (settings.animationsEnabled) 260 else 0)
                ) { it / 24 } + scaleIn(
                    tween(durationMillis = if (settings.animationsEnabled) 260 else 0),
                    initialScale = 0.985f
                ),
                exit = fadeOut(
                    tween(durationMillis = if (settings.animationsEnabled) 180 else 0)
                ) + slideOutVertically(
                    tween(durationMillis = if (settings.animationsEnabled) 220 else 0)
                ) { it / 24 } + scaleOut(
                    tween(durationMillis = if (settings.animationsEnabled) 220 else 0),
                    targetScale = 0.985f
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                        // الفيديو نفسه يفضل مالي الشاشة، بس عناصر التحكم
                        // تبعد عن أزرار الموبايل لما تظهر، خصوصًا في
                        // الفيديو الرأسي، فما يدخلوش في بعض.
                        .windowInsetsPadding(WindowInsets.systemBars)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 8.dp, top = 32.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { closePlayer() }) {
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
                        AnimatedVisibility(
                            visible = abA != null || abB != null,
                            enter = fadeIn(tween(durationMillis = 160)) +
                                scaleIn(tween(durationMillis = 180), initialScale = 0.8f),
                            exit = fadeOut(tween(durationMillis = 120)) +
                                scaleOut(tween(durationMillis = 120), targetScale = 0.8f)
                        ) {
                            Text(
                                "A-B",
                                color = accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        AnimatedVisibility(
                            visible = sleepEndAt > 0,
                            enter = fadeIn(tween(durationMillis = 160)) +
                                scaleIn(tween(durationMillis = 180), initialScale = 0.8f),
                            exit = fadeOut(tween(durationMillis = 120)) +
                                scaleOut(tween(durationMillis = 120), targetScale = 0.8f)
                        ) {
                            Icon(
                                Icons.Filled.Bedtime,
                                contentDescription = strings.sleepTimer,
                                tint = accentColor,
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
                        if (settings.backgroundPlayback) {
                            IconButton(onClick = { activity.enterPip() }) {
                                Icon(
                                    Icons.Filled.PictureInPictureAlt,
                                    contentDescription = strings.pip,
                                    tint = Color.White
                                )
                            }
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

                    Spacer(Modifier.weight(1f))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        val shownPosition = scrubbing?.let { (it * durationMs).toLong() }
                            ?: positionMs
                        // معاينة المشهد أثناء السحب: صورة صغيرة ووقتها
                        // بتتحرك فوق الشريط مع صباعك.
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val previewFraction = scrubbing ?: 0f
                            val previewX = (maxWidth * previewFraction - 80.dp)
                                .coerceIn(0.dp, (maxWidth - 160.dp).coerceAtLeast(0.dp))
                            androidx.compose.animation.AnimatedVisibility(
                                visible = scrubbing != null && !seekDragActive,
                                modifier = Modifier.offset(x = previewX),
                                enter = fadeIn(tween(durationMillis = 140)) +
                                    scaleIn(tween(durationMillis = 180), initialScale = 0.9f),
                                exit = fadeOut(tween(durationMillis = 120)) +
                                    scaleOut(tween(durationMillis = 140), targetScale = 0.9f)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(160.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black.copy(alpha = 0.8f))
                                        .padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    previewBitmap?.let { bitmap ->
                                        Image(
                                            bitmap = bitmap,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                        Spacer(Modifier.height(4.dp))
                                    }
                                    Text(
                                        formatDuration(shownPosition),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                formatDuration(shownPosition),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                Slider(
                                    value = if (durationMs > 0) {
                                        scrubbing ?: (positionMs.toFloat() / durationMs)
                                    } else {
                                        0f
                                    },
                                    onValueChange = { scrubbing = it },
                                    onValueChangeFinished = {
                                        scrubbing?.let { fraction ->
                                            if (durationMs > 0) {
                                                controller?.seekTo(
                                                    (fraction * durationMs).toLong()
                                                        .coerceIn(0L, durationMs)
                                                )
                                            }
                                        }
                                        scrubbing = null
                                    },
                                    colors = SliderDefaults.colors(
                                        thumbColor = accentColor,
                                        activeTrackColor = accentColor,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                // نقط العلامات المرجعية تحت شريط التقدم.
                                if (durationMs > 0 && bookmarks.isNotEmpty()) {
                                    BoxWithConstraints(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .align(Alignment.BottomCenter)
                                    ) {
                                        bookmarks.forEach { bookmark ->
                                            val fraction = (bookmark.positionMs.toFloat() /
                                                durationMs).coerceIn(0f, 1f)
                                            val dotX = (maxWidth * fraction - 3.dp)
                                                .coerceIn(
                                                    0.dp,
                                                    (maxWidth - 6.dp).coerceAtLeast(0.dp)
                                                )
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = dotX)
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(accentColor)
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                "-" + formatDuration(
                                    (durationMs - shownPosition).coerceAtLeast(0)
                                ),
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        // أزرار التحكم الأساسية (تشغيل/إيقاف وتقديم وتأخير) في النص تحت التايم لاين.
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(
                                10.dp,
                                Alignment.CenterHorizontally
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { controller?.seekToPreviousMediaItem() },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Filled.SkipPrevious,
                                    contentDescription = strings.previous,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    controller?.let {
                                        it.seekTo(
                                            (it.currentPosition -
                                                settings.seekSeconds * 1000L)
                                                .coerceAtLeast(0L)
                                        )
                                    }
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    Icons.Filled.FastRewind,
                                    contentDescription = strings.seekBack.format(
                                        settings.seekSeconds
                                    ),
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                                    .clickable {
                                        val mediaController = controller
                                            ?: return@clickable
                                        if (mediaController.isPlaying) {
                                            mediaController.pause()
                                        } else {
                                            mediaController.play()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedContent(
                                    targetState = isPlaying,
                                    transitionSpec = {
                                        (fadeIn(tween(durationMillis = 140)) +
                                            scaleIn(
                                                tween(durationMillis = 180),
                                                initialScale = 0.75f
                                            )) togetherWith
                                            (fadeOut(tween(durationMillis = 100)) +
                                                scaleOut(
                                                    tween(durationMillis = 120),
                                                    targetScale = 0.75f
                                                ))
                                    },
                                    label = "playPauseIcon"
                                ) { playing ->
                                    Icon(
                                        if (playing) {
                                            Icons.Filled.Pause
                                        } else {
                                            Icons.Filled.PlayArrow
                                        },
                                        contentDescription = if (playing) {
                                            strings.pause
                                        } else {
                                            strings.play
                                        },
                                        tint = Color.Black,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    controller?.let {
                                        val target = it.currentPosition +
                                            settings.seekSeconds * 1000L
                                        it.seekTo(
                                            if (durationMs > 0) {
                                                target.coerceAtMost(durationMs)
                                            } else {
                                                target
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    Icons.Filled.FastForward,
                                    contentDescription = strings.seekForward.format(
                                        settings.seekSeconds
                                    ),
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            IconButton(
                                onClick = { controller?.seekToNextMediaItem() },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Filled.SkipNext,
                                    contentDescription = strings.next,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // الأدوات السريعة قريبة للإيد في شريط ملموم ومرتب تحت أزرار التشغيل.
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val speedTint = if (holdSpeedActive || speed != 1f) {
                                    accentColor
                                } else {
                                    Color.White
                                }
                                TextButton(onClick = { showSpeed = true }) {
                                    Icon(
                                        Icons.Filled.Speed,
                                        contentDescription = null,
                                        tint = speedTint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        formatSpeedMultiplier(
                                            if (holdSpeedActive) {
                                                settings.holdSpeedMultiplier
                                            } else {
                                                speed
                                            }
                                        ),
                                        color = speedTint,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(40.dp),
                                    onClick = { showTracks = true }
                                ) {
                                    Icon(
                                        Icons.Filled.Subtitles,
                                        contentDescription = strings.subtitlesAndAudio,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(40.dp),
                                    onClick = {
                                        aspectIdx = (aspectIdx + 1) % aspectModes.size
                                        onSettingsChanged(settings.copy(aspectMode = aspectIdx))
                                        showFeedback(
                                            "${strings.aspect}: ${aspectModes[aspectIdx].second}"
                                        )
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.AspectRatio,
                                        contentDescription = strings.aspect,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(40.dp),
                                    onClick = { showImageSettings = true }
                                ) {
                                    Icon(
                                        Icons.Filled.Tune,
                                        contentDescription = strings.imageSettings,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(40.dp),
                                    onClick = { launchSubtitlePicker() }
                                ) {
                                    Icon(
                                        Icons.Filled.AttachFile,
                                        contentDescription = strings.externalSubtitle,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(40.dp),
                                    onClick = {
                                        val nextMode = (settings.repeatMode + 1) % 3
                                        onSettingsChanged(settings.copy(repeatMode = nextMode))
                                        showFeedback(
                                            when (nextMode) {
                                                1 -> strings.repeatAll
                                                2 -> strings.repeatOne
                                                else -> strings.repeatOff
                                            }
                                        )
                                    }
                                ) {
                                    Icon(
                                        if (settings.repeatMode == 2) {
                                            Icons.Filled.RepeatOne
                                        } else {
                                            Icons.Filled.Repeat
                                        },
                                        contentDescription = when (settings.repeatMode) {
                                            1 -> strings.repeatAll
                                            2 -> strings.repeatOne
                                            else -> strings.repeatOff
                                        },
                                        tint = if (settings.repeatMode != 0) {
                                            accentColor
                                        } else {
                                            Color.White
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(40.dp),
                                    onClick = {
                                        val nextShuffle = !settings.shuffle
                                        onSettingsChanged(settings.copy(shuffle = nextShuffle))
                                        showFeedback(
                                            if (nextShuffle) strings.shuffleOn else strings.shuffleOff
                                        )
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.Shuffle,
                                        contentDescription = if (settings.shuffle) {
                                            strings.shuffleOn
                                        } else {
                                            strings.shuffleOff
                                        },
                                        tint = if (settings.shuffle) accentColor else Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSpeed) {
        // الاتنين باينين مع بعض في نفس النافذة: سرعة التشغيل العادية
        // وسرعة الضغط المطوّل، واختيار أي واحدة ما يقفلش النافذة عشان
        // تقدر تظبط التانية في نفس المرة.
        AlertDialog(
            onDismissRequest = { showSpeed = false },
            title = { Text(strings.speedTitle) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        strings.normalSpeed,
                        fontWeight = FontWeight.ExtraBold,
                        color = LocalStarPalette.current.text
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        strings.normalSpeedHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalStarPalette.current.muted
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppDefaults.PLAYBACK_SPEEDS.forEach { option ->
                            FilterChip(
                                selected = option == speed,
                                onClick = {
                                    speed = option
                                    onSettingsChanged(
                                        settings.copy(playbackSpeed = option)
                                    )
                                    if (holdSpeedActive) {
                                        speedBeforeHold = option
                                    } else {
                                        controller?.playbackParameters =
                                            PlaybackParameters(option)
                                    }
                                },
                                label = { Text(formatSpeedMultiplier(option)) },
                                leadingIcon = if (option == speed) {
                                    {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                    Text(
                        strings.holdSpeed,
                        fontWeight = FontWeight.ExtraBold,
                        color = LocalStarPalette.current.text
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        strings.holdSpeedHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalStarPalette.current.muted
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppDefaults.HOLD_SPEED_MULTIPLIERS.forEach { option ->
                            FilterChip(
                                selected = option == settings.holdSpeedMultiplier,
                                onClick = {
                                    onSettingsChanged(
                                        settings.copy(holdSpeedMultiplier = option)
                                    )
                                },
                                label = { Text(formatSpeedMultiplier(option)) },
                                leadingIcon = if (
                                    option == settings.holdSpeedMultiplier
                                ) {
                                    {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else {
                                    null
                                }
                            )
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
                        val pointB = controller?.currentPosition
                        val pointA = abA
                        if (pointB != null && pointA != null &&
                            pointB <= pointA + 1_000L
                        ) {
                            showFeedback(strings.abInvalid)
                        } else {
                            abB = pointB
                            showFeedback(strings.abWillRepeat)
                        }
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
                    MenuRow(Icons.Filled.Subtitles, strings.subtitleSync) {
                        showMenu = false
                        showSubtitleSync = true
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    MenuRow(Icons.Filled.BookmarkAdd, strings.addBookmark) {
                        bookmarkPositionMs = controller?.currentPosition ?: positionMs
                        bookmarkName = formatDuration(bookmarkPositionMs)
                        showMenu = false
                        showAddBookmark = true
                    }
                    MenuRow(Icons.Filled.Bookmarks, strings.bookmarks) {
                        showMenu = false
                        showBookmarks = true
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    MenuRow(Icons.Filled.PhotoCamera, strings.screenshot) {
                        showMenu = false
                        takeScreenshot()
                    }
                    MenuRow(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        strings.openInOtherPlayer
                    ) {
                        showMenu = false
                        openCurrentInOtherPlayer()
                    }
                    MenuRow(Icons.Filled.ZoomOutMap, strings.zoomReset) {
                        zoomScale = 1f
                        zoomOffset = Offset.Zero
                        showMenu = false
                    }
                    if (settings.backgroundPlayback) {
                        MenuRow(Icons.Filled.PictureInPictureAlt, strings.pip) {
                            showMenu = false
                            activity.enterPip()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMenu = false }) { Text(strings.close) }
            }
        )
    }

    if (showSubtitleSync) {
        val palette = LocalStarPalette.current
        val delayMs = settings.subtitleDelayMs
        val delayLabel = when {
            delayMs > 0 -> String.format(Locale.US, "+%.1fs", delayMs / 1000f)
            delayMs < 0 -> String.format(Locale.US, "%.1fs", delayMs / 1000f)
            else -> "0s"
        }
        AlertDialog(
            onDismissRequest = { showSubtitleSync = false },
            title = { Text(strings.subtitleSync) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        strings.subtitleDelay,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.text
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        delayLabel,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        color = palette.accent
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            onSettingsChanged(
                                settings.copy(
                                    subtitleDelayMs = (delayMs - 500).coerceIn(-10_000, 10_000)
                                )
                            )
                        }) {
                            Text(strings.subtitleEarlier)
                        }
                        OutlinedButton(onClick = {
                            onSettingsChanged(settings.copy(subtitleDelayMs = 0))
                        }) {
                            Text(strings.subtitleDelayReset)
                        }
                        OutlinedButton(onClick = {
                            onSettingsChanged(
                                settings.copy(
                                    subtitleDelayMs = (delayMs + 500).coerceIn(-10_000, 10_000)
                                )
                            )
                        }) {
                            Text(strings.subtitleLater)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "${strings.subtitleSize}: " +
                            "${(settings.subtitleTextScale * 100).roundToInt()}%",
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.text
                    )
                    Slider(
                        value = settings.subtitleTextScale,
                        onValueChange = { value ->
                            onSettingsChanged(settings.copy(subtitleTextScale = value))
                        },
                        valueRange = 0.7f..1.6f,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor,
                            inactiveTrackColor = palette.muted.copy(alpha = 0.3f)
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        strings.subtitleColor,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.text
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            strings.colorWhite,
                            strings.colorYellow,
                            strings.colorCyan,
                            strings.colorGreen
                        ).forEachIndexed { index, label ->
                            FilterChip(
                                selected = settings.subtitleColor == index,
                                onClick = {
                                    onSettingsChanged(settings.copy(subtitleColor = index))
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        strings.subtitleBackground,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.text
                    )
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            strings.backgroundNone,
                            strings.backgroundTranslucent,
                            strings.backgroundBlack
                        ).forEachIndexed { index, label ->
                            FilterChip(
                                selected = settings.subtitleBackground == index,
                                onClick = {
                                    onSettingsChanged(
                                        settings.copy(subtitleBackground = index)
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        strings.subtitleSyncHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubtitleSync = false }) { Text(strings.close) }
            }
        )
    }

    if (showAddBookmark) {
        AlertDialog(
            onDismissRequest = { showAddBookmark = false },
            title = { Text(strings.addBookmark) },
            text = {
                Column {
                    Text(
                        formatDuration(bookmarkPositionMs),
                        fontWeight = FontWeight.ExtraBold,
                        color = LocalStarPalette.current.accent
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = bookmarkName,
                        onValueChange = { bookmarkName = it },
                        label = { Text(strings.bookmarkName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val item = currentItem
                    if (item != null) {
                        bookmarks = store.addBookmark(
                            item.uri,
                            Bookmark(
                                positionMs = bookmarkPositionMs,
                                label = bookmarkName.ifBlank {
                                    formatDuration(bookmarkPositionMs)
                                }
                            )
                        )
                        showFeedback(strings.bookmarkAdded)
                    }
                    showAddBookmark = false
                }) {
                    Text(strings.addBookmark)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBookmark = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showBookmarks) {
        val palette = LocalStarPalette.current
        AlertDialog(
            onDismissRequest = { showBookmarks = false },
            title = { Text(strings.bookmarks) },
            text = {
                if (bookmarks.isEmpty()) {
                    Text(strings.noBookmarks, color = palette.muted)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                        items(bookmarks) { bookmark ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        controller?.seekTo(bookmark.positionMs)
                                        showBookmarks = false
                                    }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Bookmarks,
                                    contentDescription = null,
                                    tint = palette.accent
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        bookmark.label,
                                        color = palette.text,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        formatDuration(bookmark.positionMs),
                                        color = palette.muted,
                                        fontSize = 13.sp
                                    )
                                }
                                IconButton(onClick = {
                                    val item = currentItem
                                    if (item != null) {
                                        bookmarks = store.deleteBookmark(item.uri, bookmark)
                                    }
                                }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = strings.deleteBookmark,
                                        tint = palette.muted
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBookmarks = false }) { Text(strings.close) }
            }
        )
    }

    errorMsg?.let { message ->
        AlertDialog(
            onDismissRequest = { errorMsg = null },
            title = { Text(strings.playbackProblem) },
            text = {
                Column {
                    Text(message)
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = {
                            errorMsg = null
                            openCurrentInOtherPlayer()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(strings.openInOtherPlayer)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    errorMsg = null
                    PlayerHolder.hasPlaybackError = false
                    controller?.let { mediaController ->
                        if (mediaController.mediaItemCount > 0) {
                            if (mediaController.playbackState == Player.STATE_ENDED) {
                                mediaController.seekTo(
                                    mediaController.currentMediaItemIndex,
                                    0L
                                )
                            }
                            mediaController.prepare()
                            mediaController.play()
                        }
                    }
                }) {
                    Text(strings.retry)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    errorMsg = null
                    closePlayer()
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
