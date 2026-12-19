package com.star.player

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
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
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import java.util.Locale

private val SPEEDS = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f, 2.5f, 3f)
private val ASPECT_MODES = listOf(
    AspectRatioFrameLayout.RESIZE_MODE_FIT to "احتواء",
    AspectRatioFrameLayout.RESIZE_MODE_FILL to "ملء الشاشة",
    AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "تكبير (قص)"
)

@Composable
fun PlayerScreen(
    activity: MainActivity,
    queue: List<VideoItem>,
    startIndex: Int,
    store: Store,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var bufferedMs by remember { mutableLongStateOf(0L) }
    var currentIndex by remember { mutableIntStateOf(startIndex) }
    var controlsVisible by remember { mutableStateOf(true) }
    var locked by remember { mutableStateOf(false) }
    var inPip by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(store.speed) }
    var aspectIdx by remember { mutableIntStateOf(store.aspectMode.coerceIn(0, ASPECT_MODES.lastIndex)) }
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
    val subtitleUris = remember { mutableStateMapOf<String, Pair<String, String>>() } // videoUri -> (subUri, mime)

    val currentItem = queue.getOrNull(currentIndex) ?: queue.firstOrNull()

    fun showFeedback(text: String) {
        feedback = text
        feedbackSeq++
    }

    // إخفاء رسالة التغذية الراجعة بعد شوية
    LaunchedEffect(feedbackSeq) {
        if (feedback != null) {
            delay(900)
            feedback = null
        }
    }

    // إخفاء التحكم تلقائياً أثناء التشغيل
    LaunchedEffect(controlsVisible, isPlaying, locked) {
        if (controlsVisible && isPlaying && !locked) {
            delay(3500)
            controlsVisible = false
        }
    }

    // PiP: إخفاء كل التحكم
    DisposableEffect(Unit) {
        PlayerHolder.playerOpen = true
        PlayerHolder.onPipModeChanged = { pip -> inPip = pip }
        onDispose {
            PlayerHolder.playerOpen = false
            PlayerHolder.isPlaying = false
            PlayerHolder.onPipModeChanged = null
        }
    }

    // الشاشة تفضل منورة + إخفاء أشرطة النظام
    DisposableEffect(Unit) {
        val window = activity.window
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controllerInsets = WindowInsetsControllerCompat(window, window.decorView)
        controllerInsets.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controllerInsets.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controllerInsets.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun buildMediaItem(item: VideoItem): MediaItem {
        val builder = MediaItem.Builder()
            .setUri(item.uri)
            .setMediaId(item.uri)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(item.title).build())
        subtitleUris[item.uri]?.let { (subUri, mime) ->
            builder.setSubtitleConfigurations(
                listOf(
                    MediaItem.SubtitleConfiguration.Builder(Uri.parse(subUri))
                        .setMimeType(mime)
                        .setLanguage("ar")
                        .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                        .build()
                )
            )
        }
        return builder.build()
    }

    // الاتصال بخدمة التشغيل
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            try {
                val c = future.get()
                controller = c
                val target = queue.getOrNull(startIndex)
                val alreadyLoaded = c.mediaItemCount > 0 &&
                    target != null && c.currentMediaItem?.mediaId == target.uri
                if (!alreadyLoaded && queue.isNotEmpty()) {
                    val resume = target?.let { store.resumePosition(it.uri) } ?: 0L
                    c.setMediaItems(queue.map { buildMediaItem(it) }, startIndex, resume)
                    c.playbackParameters = PlaybackParameters(speed)
                    c.prepare()
                    c.play()
                    if (resume > 5_000) showFeedback("كملنا من ${formatDuration(resume)}")
                }
                target?.let { store.addHistory(it) }
            } catch (e: Exception) {
                errorMsg = "مش قادر أوصل لخدمة التشغيل"
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            // نحفظ المكان ونوقف مؤقتاً، الخدمة تفضل موجودة للإشعار
            controller?.let { c ->
                val item = queue.getOrNull(c.currentMediaItemIndex)
                if (item != null) store.saveResume(item.uri, c.currentPosition, c.duration)
                c.pause()
            }
            MediaController.releaseFuture(future)
        }
    }

    // مستمع حالة المشغل + تحديث دوري للوقت
    LaunchedEffect(controller) {
        val c = controller ?: return@LaunchedEffect
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                PlayerHolder.isPlaying = playing
            }
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
            }
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentIndex = c.currentMediaItemIndex
                abA = null; abB = null
                queue.getOrNull(currentIndex)?.let { store.addHistory(it) }
            }
            override fun onPlayerError(error: PlaybackException) {
                errorMsg = "مش قادر أشغّل الفيديو ده (${error.errorCodeName}). " +
                    "ممكن الصيغة أو الكودك مش مدعوم على موبايلك."
                isBuffering = false
            }
            override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    PlayerHolder.videoWidth = videoSize.width
                    PlayerHolder.videoHeight = videoSize.height
                }
            }
        }
        c.addListener(listener)
        isPlaying = c.isPlaying
        var tick = 0
        try {
            while (true) {
                if (scrubbing == null) positionMs = c.currentPosition.coerceAtLeast(0)
                durationMs = if (c.duration > 0) c.duration else 0
                bufferedMs = c.bufferedPosition.coerceAtLeast(0)
                currentIndex = c.currentMediaItemIndex
                PlayerHolder.isPlaying = c.isPlaying
                // تكرار A-B
                val a = abA; val b = abB
                if (a != null && b != null && c.currentPosition >= b) c.seekTo(a)
                // مؤقّت النوم
                if (sleepEndAt > 0 && System.currentTimeMillis() >= sleepEndAt) {
                    c.pause()
                    sleepEndAt = 0
                    showFeedback("مؤقّت النوم وقّف التشغيل")
                }
                // حفظ مكان الوقوف كل ثانيتين تقريباً
                tick++
                if (tick % 8 == 0) {
                    queue.getOrNull(c.currentMediaItemIndex)?.let {
                        store.saveResume(it.uri, c.currentPosition, c.duration)
                    }
                }
                delay(250)
            }
        } finally {
            c.removeListener(listener)
        }
    }

    // منتقي ملف ترجمة خارجي
    val subtitlePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        val c = controller
        val item = currentItem
        if (uri != null && c != null && item != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) { /* مش كل المصادر بتسمح */ }
            val name = Library.displayName(context, uri).lowercase()
            val mime = when {
                name.endsWith(".vtt") -> MimeTypes.TEXT_VTT
                name.endsWith(".ass") || name.endsWith(".ssa") -> MimeTypes.TEXT_SSA
                else -> MimeTypes.APPLICATION_SUBRIP
            }
            subtitleUris[item.uri] = uri.toString() to mime
            val idx = c.currentMediaItemIndex
            val pos = c.currentPosition
            c.replaceMediaItem(idx, buildMediaItem(item))
            c.seekTo(idx, pos)
            c.prepare()
            c.play()
            showFeedback("اتحمّلت الترجمة: ${Library.displayName(context, uri)}")
        }
    }

    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    var brightness by remember {
        mutableFloatStateOf(
            activity.window.attributes.screenBrightness.takeIf { it in 0.01f..1f } ?: 0.5f
        )
    }
    var volumeAcc by remember { mutableFloatStateOf(0f) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // سطح الفيديو
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                        setBackgroundColor(android.graphics.Color.BLACK)
                    }
                },
                update = { view ->
                    view.player = controller
                    view.resizeMode = ASPECT_MODES[aspectIdx].first
                },
                modifier = Modifier.fillMaxSize()
            )

            // طبقة الإيماءات
            if (!inPip) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(locked) {
                            detectTapGestures(
                                onTap = {
                                    if (locked) showFeedback("الشاشة مقفولة — دوس القفل للفتح")
                                    else controlsVisible = !controlsVisible
                                },
                                onDoubleTap = { offset ->
                                    if (locked) return@detectTapGestures
                                    val c = controller ?: return@detectTapGestures
                                    if (offset.x > size.width / 2) {
                                        c.seekTo((c.currentPosition + 10_000).coerceAtMost(c.duration))
                                        showFeedback("⏩ +10 ثواني")
                                    } else {
                                        c.seekTo((c.currentPosition - 10_000).coerceAtLeast(0))
                                        showFeedback("⏪ -10 ثواني")
                                    }
                                }
                            )
                        }
                        .pointerInput(locked) {
                            if (locked) return@pointerInput
                            detectVerticalDragGestures { change, dragAmount ->
                                change.consume()
                                val fraction = -dragAmount / size.height
                                if (change.position.x > size.width / 2) {
                                    // يمين: الصوت
                                    val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    volumeAcc += fraction * max * 1.5f
                                    val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                    val target = (cur + volumeAcc.toInt()).coerceIn(0, max)
                                    if (target != cur) {
                                        audioManager.setStreamVolume(
                                            AudioManager.STREAM_MUSIC, target, 0
                                        )
                                        volumeAcc = 0f
                                    }
                                    val pct = (target * 100 / max.coerceAtLeast(1))
                                    showFeedback("🔊 الصوت $pct%")
                                } else {
                                    // شمال: الإضاءة
                                    brightness = (brightness + fraction * 1.5f).coerceIn(0.01f, 1f)
                                    val attrs = activity.window.attributes
                                    attrs.screenBrightness = brightness
                                    activity.window.attributes = attrs
                                    showFeedback("☀️ الإضاءة ${(brightness * 100).toInt()}%")
                                }
                            }
                        }
                )
            }

            // رسالة تغذية راجعة في النص
            feedback?.let { text ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            }

            if (isBuffering && !inPip) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = StarGold
                )
            }

            // زرار فتح القفل
            if (locked && !inPip) {
                IconButton(
                    onClick = { locked = false; controlsVisible = true },
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = "فتح القفل", tint = StarGold)
                }
            }

            // التحكم
            if (controlsVisible && !locked && !inPip) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                ) {
                    // الشريط العلوي
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع", tint = Color.White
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
                                "A-B", color = StarGold, fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        if (sleepEndAt > 0) {
                            Icon(
                                Icons.Filled.Bedtime, contentDescription = "مؤقّت نوم",
                                tint = StarGold, modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        IconButton(onClick = { activity.enterPip() }) {
                            Icon(
                                Icons.Filled.PictureInPictureAlt,
                                contentDescription = "نافذة عايمة PiP", tint = Color.White
                            )
                        }
                        IconButton(onClick = { locked = true; controlsVisible = false }) {
                            Icon(
                                Icons.Filled.LockOpen,
                                contentDescription = "قفل الشاشة", tint = Color.White
                            )
                        }
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                Icons.Filled.MoreVert,
                                contentDescription = "خيارات أكتر", tint = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // أزرار النص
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
                                Icons.Filled.SkipPrevious, contentDescription = "السابق",
                                tint = Color.White, modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(Modifier.width(24.dp))
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(StarGold)
                                .clickable {
                                    val c = controller ?: return@clickable
                                    if (c.isPlaying) c.pause() else c.play()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "إيقاف" else "تشغيل",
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
                                Icons.Filled.SkipNext, contentDescription = "التالي",
                                tint = Color.White, modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // الشريط السفلي
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        val shownPos = scrubbing?.let { (it * durationMs).toLong() } ?: positionMs
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                formatDuration(shownPos), color = Color.White,
                                fontSize = 13.sp, fontWeight = FontWeight.Bold
                            )
                            Slider(
                                value = if (durationMs > 0)
                                    (scrubbing ?: (positionMs.toFloat() / durationMs)) else 0f,
                                onValueChange = { scrubbing = it },
                                onValueChangeFinished = {
                                    scrubbing?.let { frac ->
                                        controller?.seekTo((frac * durationMs).toLong())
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
                                "-" + formatDuration((durationMs - shownPos).coerceAtLeast(0)),
                                color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { showSpeed = true }) {
                                Icon(
                                    Icons.Filled.Speed, contentDescription = null,
                                    tint = Color.White, modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    String.format(Locale.US, "%.2gx", speed),
                                    color = Color.White, fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { showTracks = true }) {
                                Icon(
                                    Icons.Filled.Subtitles,
                                    contentDescription = "الترجمة والصوت", tint = Color.White
                                )
                            }
                            IconButton(onClick = {
                                aspectIdx = (aspectIdx + 1) % ASPECT_MODES.size
                                store.aspectMode = aspectIdx
                                showFeedback("الأبعاد: ${ASPECT_MODES[aspectIdx].second}")
                            }) {
                                Icon(
                                    Icons.Filled.AspectRatio,
                                    contentDescription = "أبعاد العرض", tint = Color.White
                                )
                            }
                            IconButton(onClick = {
                                subtitlePicker.launch(arrayOf("*/*"))
                            }) {
                                Icon(
                                    Icons.Filled.AttachFile,
                                    contentDescription = "ملف ترجمة خارجي", tint = Color.White
                                )
                            }
                            IconButton(onClick = { activity.enterPip() }) {
                                Icon(
                                    Icons.Filled.PictureInPictureAlt,
                                    contentDescription = "PiP", tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- حوارات ---
    if (showSpeed) {
        AlertDialog(
            onDismissRequest = { showSpeed = false },
            title = { Text("سرعة التشغيل") },
            text = {
                LazyColumn {
                    items(SPEEDS) { s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    speed = s
                                    store.speed = s
                                    controller?.playbackParameters = PlaybackParameters(s)
                                    showSpeed = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                String.format(Locale.US, "%.2gx", s),
                                fontWeight = if (s == speed) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (s == speed) StarGold else StarText,
                                modifier = Modifier.weight(1f)
                            )
                            if (s == speed) Icon(Icons.Filled.Check, null, tint = StarGold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeed = false }) { Text("إغلاق") }
            }
        )
    }

    if (showTracks) {
        TracksDialog(
            controller = controller,
            onDismiss = { showTracks = false },
            onLoadExternal = {
                showTracks = false
                subtitlePicker.launch(arrayOf("*/*"))
            }
        )
    }

    if (showMenu) {
        AlertDialog(
            onDismissRequest = { showMenu = false },
            title = { Text("خيارات") },
            text = {
                Column {
                    MenuRow(Icons.Filled.Repeat, "تعيين نقطة A (بداية التكرار)") {
                        abA = controller?.currentPosition
                        showFeedback("اتعينت نقطة A عند ${formatDuration(abA ?: 0)}")
                        showMenu = false
                    }
                    MenuRow(Icons.Filled.Repeat, "تعيين نقطة B (نهاية التكرار)") {
                        abB = controller?.currentPosition
                        showFeedback("هيتكرر المقطع A-B")
                        showMenu = false
                    }
                    MenuRow(Icons.Filled.Close, "إلغاء تكرار A-B") {
                        abA = null; abB = null
                        showMenu = false
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text("مؤقّت النوم", fontWeight = FontWeight.Bold, color = StarMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0, 15, 30, 45, 60).forEach { min ->
                            FilterChip(
                                selected = (min == 0 && sleepEndAt == 0L),
                                onClick = {
                                    sleepEndAt = if (min == 0) 0
                                    else System.currentTimeMillis() + min * 60_000L
                                    showFeedback(
                                        if (min == 0) "اتلغى مؤقّت النوم"
                                        else "هيقف بعد $min دقيقة"
                                    )
                                    showMenu = false
                                },
                                label = { Text(if (min == 0) "إيقاف" else "$min د") }
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    MenuRow(Icons.Filled.AspectRatio, "أبعاد العرض: ${ASPECT_MODES[aspectIdx].second}") {
                        aspectIdx = (aspectIdx + 1) % ASPECT_MODES.size
                        store.aspectMode = aspectIdx
                    }
                    MenuRow(Icons.Filled.AttachFile, "تحميل ملف ترجمة SRT/VTT") {
                        showMenu = false
                        subtitlePicker.launch(arrayOf("*/*"))
                    }
                    MenuRow(Icons.Filled.PictureInPictureAlt, "نافذة عايمة (PiP)") {
                        showMenu = false
                        activity.enterPip()
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMenu = false }) { Text("إغلاق") }
            }
        )
    }

    errorMsg?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorMsg = null },
            title = { Text("مشكلة في التشغيل") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = {
                    errorMsg = null
                    controller?.prepare()
                    controller?.play()
                }) { Text("حاول تاني") }
            },
            dismissButton = {
                TextButton(onClick = { errorMsg = null; onBack() }) { Text("رجوع") }
            }
        )
    }
}

@Composable
private fun MenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = StarGold)
        Spacer(Modifier.width(12.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TracksDialog(
    controller: MediaController?,
    onDismiss: () -> Unit,
    onLoadExternal: () -> Unit
) {
    val groups = remember(controller) {
        controller?.currentTracks?.groups ?: emptyList()
    }
    val audioGroups = groups.filter { it.type == C.TRACK_TYPE_AUDIO }
    val textGroups = groups.filter { it.type == C.TRACK_TYPE_TEXT }
    var refresh by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("الترجمة والصوت") },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                item {
                    Text("تراك الصوت", fontWeight = FontWeight.ExtraBold, color = StarGold)
                    Spacer(Modifier.height(4.dp))
                }
                if (audioGroups.isEmpty()) {
                    item { Text("مفيش تراكات صوت منفصلة", color = StarMuted) }
                }
                items(audioGroups) { group ->
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        val label = format.label ?: format.language ?: "صوت ${i + 1}"
                        val selected = group.isTrackSelected(i)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    controller?.let { c ->
                                        c.trackSelectionParameters =
                                            c.trackSelectionParameters.buildUpon()
                                                .setOverrideForType(
                                                    TrackSelectionOverride(group.mediaTrackGroup, i)
                                                )
                                                .build()
                                    }
                                    refresh++
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Audiotrack, null, tint = StarMuted)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                label + (format.codecs?.let { " • $it" } ?: ""),
                                modifier = Modifier.weight(1f),
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (selected) StarGold else StarText
                            )
                            if (selected) Icon(Icons.Filled.Check, null, tint = StarGold)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(12.dp))
                    Text("الترجمة", fontWeight = FontWeight.ExtraBold, color = StarGold)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                controller?.let { c ->
                                    c.trackSelectionParameters =
                                        c.trackSelectionParameters.buildUpon()
                                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                                            .build()
                                }
                                refresh++
                            }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.SubtitlesOff, null, tint = StarMuted)
                        Spacer(Modifier.width(10.dp))
                        Text("إيقاف الترجمة", modifier = Modifier.weight(1f))
                    }
                }
                if (textGroups.isEmpty()) {
                    item {
                        Text(
                            "مفيش ترجمة جوه الفيديو — حمّل ملف خارجي",
                            color = StarMuted, modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                items(textGroups) { group ->
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        val label = format.label ?: format.language ?: "ترجمة ${i + 1}"
                        val selected = group.isTrackSelected(i)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    controller?.let { c ->
                                        c.trackSelectionParameters =
                                            c.trackSelectionParameters.buildUpon()
                                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                                .setOverrideForType(
                                                    TrackSelectionOverride(group.mediaTrackGroup, i)
                                                )
                                                .build()
                                    }
                                    refresh++
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Subtitles, null, tint = StarMuted)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                label,
                                modifier = Modifier.weight(1f),
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
                                color = if (selected) StarGold else StarText
                            )
                            if (selected) Icon(Icons.Filled.Check, null, tint = StarGold)
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = onLoadExternal, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.AttachFile, null)
                        Spacer(Modifier.width(8.dp))
                        Text("تحميل ملف ترجمة SRT/VTT")
                    }
                    // refresh مجرد عشان يعيد رسم الاختيار
                    if (refresh < 0) Text("")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}
