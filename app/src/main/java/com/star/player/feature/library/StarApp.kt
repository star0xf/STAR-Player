package com.star.player.feature.library

import android.Manifest
import android.app.Activity
import android.content.IntentSender
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.star.player.MainActivity
import com.star.player.core.localization.AppStrings
import com.star.player.core.localization.LocalAppStrings
import com.star.player.core.settings.AppLanguage
import com.star.player.core.settings.AppSettings
import com.star.player.core.theme.LocalStarPalette
import com.star.player.data.library.FileConsentAction
import com.star.player.data.library.FileOperationResult
import com.star.player.data.library.LibraryRepository
import com.star.player.data.library.MediaFileActions
import com.star.player.data.library.SortMode
import com.star.player.data.library.childFolders
import com.star.player.data.library.isValidMoveDestination
import com.star.player.data.library.normalizeMoveDestination
import com.star.player.data.library.sortVideos
import com.star.player.data.library.toggleSelection
import com.star.player.data.model.Playlist
import com.star.player.data.model.VideoItem
import com.star.player.data.model.folderSegments
import com.star.player.data.model.isVideoInFolder
import com.star.player.data.model.parentFolderPath
import com.star.player.data.store.Store
import com.star.player.data.update.AppUpdate
import com.star.player.data.update.UpdateCheckResult
import com.star.player.data.update.UpdateDownloadException
import com.star.player.data.update.UpdateDownloadFailure
import com.star.player.data.update.UpdateRepository
import com.star.player.feature.player.PlayerHolder
import com.star.player.feature.player.PlayerScreen
import com.star.player.shared.CenterMessage
import com.star.player.shared.ReleaseNotesText
import com.star.player.shared.formatDuration
import com.star.player.shared.formatSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.absoluteValue

private enum class Tab { LIBRARY, FAVORITES, PLAYLISTS, HISTORY, SETTINGS }

private enum class LibraryMode { ALL, FOLDERS }

private data class TabItem(val tab: Tab, val icon: ImageVector, val label: String)

private data class PendingFileConsent(
    val action: FileConsentAction,
    val items: List<VideoItem>,
    val deferredItems: List<VideoItem>,
    val destination: String = "",
    val successCount: Int = 0,
    val failedCount: Int = 0,
    val skippedCount: Int = 0
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StarApp(
    activity: MainActivity,
    settings: AppSettings,
    onSettingsChanged: (AppSettings) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val palette = LocalStarPalette.current
    val store = remember { Store(context) }
    val scope = rememberCoroutineScope()

    val pagerState = rememberPagerState(
        initialPage = Tab.LIBRARY.ordinal,
        pageCount = { Tab.entries.size }
    )
    val currentTab = Tab.entries[pagerState.currentPage]
    val navigationAlpha = remember { Animatable(1f) }
    val navigationScale = remember { Animatable(1f) }
    var navigationJob by remember { mutableStateOf<Job?>(null) }

    fun navigateToTab(tab: Tab) {
        val targetPage = tab.ordinal
        val startPage = pagerState.currentPage
        navigationJob?.cancel()
        if (targetPage == startPage) {
            navigationJob = scope.launch {
                navigationAlpha.snapTo(1f)
                navigationScale.snapTo(1f)
            }
            return
        }

        navigationJob = scope.launch {
            if (kotlin.math.abs(targetPage - startPage) == 1) {
                navigationAlpha.snapTo(1f)
                navigationScale.snapTo(1f)
                pagerState.animateScrollToPage(
                    page = targetPage,
                    animationSpec = tween(durationMillis = 280)
                )
            } else {
                // القفز المباشر يمنع ظهور الصفحات اللي في النص،
                // والتلاشي البسيط يخلي الانتقال ناعم بدل ما يقطع فجأة.
                coroutineScope {
                    launch { navigationAlpha.animateTo(0f, tween(durationMillis = 90)) }
                    launch { navigationScale.animateTo(0.985f, tween(durationMillis = 90)) }
                }
                pagerState.scrollToPage(targetPage)
                coroutineScope {
                    launch { navigationAlpha.animateTo(1f, tween(durationMillis = 190)) }
                    launch { navigationScale.animateTo(1f, tween(durationMillis = 190)) }
                }
            }
        }
    }

    var videos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var newVideoUris by remember { mutableStateOf(store.newVideoUris()) }
    var resumePositions by remember { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var loading by remember { mutableStateOf(true) }
    var scanning by remember { mutableStateOf(false) }
    var lastScanAtMs by remember { mutableLongStateOf(0L) }
    var hasPermission by remember { mutableStateOf(false) }
    var permissionPermanentlyDenied by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(SortMode.NEWEST) }
    var libraryMode by remember { mutableStateOf(LibraryMode.ALL) }
    var currentFolderPath by remember { mutableStateOf("") }
    var refreshKey by remember { mutableIntStateOf(0) }
    var libraryObserverJob by remember { mutableStateOf<Job?>(null) }

    var playerQueue by remember { mutableStateOf<List<VideoItem>?>(null) }
    var playerStart by remember { mutableIntStateOf(0) }

    var showUrlDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var addToPlaylistFor by remember { mutableStateOf<VideoItem?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var openPlaylistIdx by remember { mutableStateOf<Int?>(null) }

    var selectedUris by remember { mutableStateOf<Set<String>>(emptySet()) }
    var dialogItems by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMoveDialog by remember { mutableStateOf(false) }
    var moveDestination by remember { mutableStateOf("") }
    var operationBusy by remember { mutableStateOf(false) }
    var operationMessage by remember { mutableStateOf<String?>(null) }
    var pendingConsent by remember { mutableStateOf<PendingFileConsent?>(null) }
    var consentSenderToLaunch by remember { mutableStateOf<IntentSender?>(null) }
    var libraryScanQueued by remember { mutableStateOf(false) }

    val videoPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_VIDEO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    fun loadLibrary(force: Boolean = false) {
        if (scanning) {
            if (force) libraryScanQueued = true
            return
        }
        val now = System.currentTimeMillis()
        if (!force && videos.isNotEmpty() && now - lastScanAtMs < LIBRARY_CACHE_MS) return

        scanning = true
        if (videos.isEmpty()) loading = true
        scope.launch {
            try {
                val (result, reconciledNewUris) = withContext(Dispatchers.IO) {
                    val scan = LibraryRepository.queryVideos(context)
                    val newUris = if (scan.success) {
                        store.reconcileLibrary(scan.videos.mapTo(mutableSetOf()) { it.uri })
                    } else {
                        store.newVideoUris()
                    }
                    scan to newUris
                }
                if (result.success) {
                    videos = result.videos
                    newVideoUris = reconciledNewUris
                    lastScanAtMs = System.currentTimeMillis()
                }
            } finally {
                scanning = false
                loading = false
                if (libraryScanQueued) {
                    libraryScanQueued = false
                    loadLibrary(force = true)
                }
            }
        }
    }

    val permissionPrefs = remember {
        context.getSharedPreferences("star_player_permissions", android.content.Context.MODE_PRIVATE)
    }

    fun isVideoPermissionGranted(): Boolean =
        ContextCompat.checkSelfPermission(context, videoPermission) ==
            PackageManager.PERMISSION_GRANTED

    fun refreshPermissionState() {
        val granted = isVideoPermissionGranted()
        if (granted) {
            val wasDenied = !hasPermission
            hasPermission = true
            permissionPermanentlyDenied = false
            if (wasDenied) loadLibrary(force = true)
        } else {
            hasPermission = false
            loading = false
            val requestedBefore = permissionPrefs.getBoolean("requested_video_permission", false)
            permissionPermanentlyDenied = requestedBefore &&
                !activity.shouldShowRequestPermissionRationale(videoPermission)
        }
    }

    fun openAppSettings() {
        try {
            activity.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                )
            )
        } catch (e: Exception) {
            operationMessage = strings.operationCancelled
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        // رفض الإشعارات لا يوقف التطبيق؛ التشغيل في الخلفية يكمل من غير إشعار ظاهر.
        permissionPrefs.edit().putBoolean("requested_video_permission", true).apply()
        hasPermission = result[videoPermission] == true || isVideoPermissionGranted()
        permissionPermanentlyDenied = !hasPermission &&
            !activity.shouldShowRequestPermissionRationale(videoPermission)
        if (hasPermission) loadLibrary(force = true) else loading = false
    }

    LaunchedEffect(Unit) {
        hasPermission = isVideoPermissionGranted()
        val requestedBefore = permissionPrefs.getBoolean("requested_video_permission", false)
        permissionPermanentlyDenied = !hasPermission && requestedBefore &&
            !activity.shouldShowRequestPermissionRationale(videoPermission)

        val permissions = mutableListOf<String>()
        if (!hasPermission && !permissionPermanentlyDenied) permissions.add(videoPermission)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED &&
            !permissionPrefs.getBoolean("requested_notification_permission", false)
        ) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            permissionPrefs.edit().putBoolean("requested_notification_permission", true).apply()
        }
        if (permissions.isNotEmpty()) {
            try {
                permissionLauncher.launch(permissions.toTypedArray())
            } catch (e: Exception) {
                loading = false
            }
        } else if (hasPermission) {
            loadLibrary(force = true)
        } else {
            loading = false
        }
    }

    // لو المستخدم غيّر الصلاحية من إعدادات الجهاز ورجع، نحدّث الحالة فوراً.
    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshPermissionState()
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    // أي فيديو يضاف للجهاز والتطبيق مفتوح يحدّث المكتبة بعد تجميع التغييرات المتتالية.
    DisposableEffect(hasPermission) {
        if (!hasPermission) {
            onDispose { }
        } else {
            val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    libraryObserverJob?.cancel()
                    libraryObserverJob = scope.launch {
                        delay(MEDIASTORE_DEBOUNCE_MS)
                        loadLibrary(force = true)
                    }
                }
            }
            try {
                context.contentResolver.registerContentObserver(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    true,
                    observer
                )
            } catch (e: Exception) {
                // لو الصلاحية اتسحبت فجأة، المكتبة تفضل شغالة من غير تحديث تلقائي.
            }
            onDispose {
                libraryObserverJob?.cancel()
                try {
                    context.contentResolver.unregisterContentObserver(observer)
                } catch (e: Exception) {
                    // تجاهل: المراقب ممكن يكون اتشال من النظام أصلاً.
                }
            }
        }
    }

    // فيديو جاي من تطبيق تاني (فتح بـ STAR Player).
    val pendingUri = PlayerHolder.pendingUri
    LaunchedEffect(pendingUri) {
        if (pendingUri != null) {
            PlayerHolder.pendingUri = null
            val uri = Uri.parse(pendingUri)
            val (title, mimeType) = withContext(Dispatchers.IO) {
                LibraryRepository.displayName(context, uri) to
                    runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
            }
            playerQueue = listOf(
                VideoItem(
                    uri = pendingUri,
                    title = if (title == "Video") strings.video else title,
                    mimeType = mimeType
                )
            )
            playerStart = 0
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val items = withContext(Dispatchers.IO) {
                    uris.map { uri ->
                        try {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        } catch (e: Exception) {
                            // بعض المصادر لا تسمح بصلاحية دائمة، لكن التشغيل الحالي يظل ممكناً.
                        }
                        val title = LibraryRepository.displayName(context, uri)
                        VideoItem(
                            uri = uri.toString(),
                            title = if (title == "Video") strings.video else title,
                            sizeBytes = LibraryRepository.sizeOf(context, uri),
                            mimeType = runCatching {
                                context.contentResolver.getType(uri)
                            }.getOrNull().orEmpty()
                        )
                    }
                }
                playerQueue = items
                playerStart = 0
            }
        }
    }

    fun play(queue: List<VideoItem>, index: Int) {
        if (queue.isEmpty()) return
        playerQueue = queue
        playerStart = index.coerceIn(queue.indices)
    }

    fun toggleFavorite(item: VideoItem) {
        store.toggleFavorite(item)
        refreshKey++
    }

    fun startOver(item: VideoItem) {
        store.clearResume(item.uri)
        refreshKey++
    }

    fun clearSelection() {
        selectedUris = emptySet()
    }

    fun toggleVideoSelection(item: VideoItem) {
        selectedUris = toggleSelection(selectedUris, item.uri)
    }

    fun toggleFolderSelection(folderPath: String) {
        val folderUris = videos
            .filter { isVideoInFolder(it, folderPath, recursive = true) }
            .mapTo(mutableSetOf()) { it.uri }
        selectedUris = if (folderUris.isNotEmpty() && selectedUris.containsAll(folderUris)) {
            selectedUris - folderUris
        } else {
            selectedUris + folderUris
        }
    }

    fun handleVideoClick(item: VideoItem, queue: List<VideoItem>, index: Int) {
        if (selectedUris.isNotEmpty()) {
            toggleVideoSelection(item)
        } else {
            play(queue, index)
        }
    }

    fun openDetails(items: List<VideoItem>) {
        if (items.isEmpty()) return
        dialogItems = items.distinctBy { it.uri }
        showDetailsDialog = true
    }

    fun openDelete(items: List<VideoItem>) {
        if (items.isEmpty() || operationBusy) return
        dialogItems = items.distinctBy { it.uri }
        showDeleteDialog = true
    }

    fun openMove(items: List<VideoItem>) {
        if (items.isEmpty() || operationBusy) return
        dialogItems = items.distinctBy { it.uri }
        moveDestination = dialogItems
            .map { it.folderPath }
            .distinct()
            .singleOrNull()
            .orEmpty()
        showMoveDialog = true
    }

    fun operationResultMessage(successText: String, failedCount: Int): String =
        if (failedCount > 0) {
            successText + "\n" + strings.someItemsFailed.format(failedCount)
        } else {
            successText
        }

    fun finishDelete(successCount: Int, failedCount: Int) {
        operationBusy = false
        operationMessage = operationResultMessage(
            strings.deletedCount.format(successCount),
            failedCount
        )
        refreshKey++
        newVideoUris = store.newVideoUris()
        loadLibrary(force = true)
    }

    fun finishMove(successCount: Int, failedCount: Int) {
        operationBusy = false
        operationMessage = operationResultMessage(
            strings.movedCount.format(successCount),
            failedCount
        )
        refreshKey++
        loadLibrary(force = true)
    }

    fun handleDeleteResult(
        result: FileOperationResult,
        allItems: List<VideoItem>,
        priorSuccessCount: Int = 0,
        priorFailedCount: Int = 0
    ) {
        if (result.successUris.isNotEmpty()) {
            store.removeVideos(result.successUris)
            selectedUris = selectedUris - result.successUris
        }
        val successCount = priorSuccessCount + result.successUris.size
        val failedCount = priorFailedCount + result.failedUris.size

        if (result.needsConsent) {
            val itemsByUri = allItems.associateBy { it.uri }
            pendingConsent = PendingFileConsent(
                action = result.consentAction!!,
                items = result.consentUris.mapNotNull { itemsByUri[it] },
                deferredItems = result.deferredUris.mapNotNull { itemsByUri[it] },
                successCount = successCount,
                failedCount = failedCount
            )
            consentSenderToLaunch = result.consentIntentSender
        } else {
            finishDelete(successCount, failedCount)
        }
    }

    fun startDelete(
        items: List<VideoItem>,
        alreadyGrantedUris: Set<String> = emptySet(),
        priorSuccessCount: Int = 0,
        priorFailedCount: Int = 0
    ) {
        if (items.isEmpty()) {
            finishDelete(priorSuccessCount, priorFailedCount)
            return
        }
        operationBusy = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                MediaFileActions.deleteVideos(context, items, alreadyGrantedUris)
            }
            handleDeleteResult(result, items, priorSuccessCount, priorFailedCount)
        }
    }

    fun handleMoveResult(
        result: FileOperationResult,
        allItems: List<VideoItem>,
        destination: String,
        priorSuccessCount: Int = 0,
        priorFailedCount: Int = 0,
        priorSkippedCount: Int = 0
    ) {
        if (result.successUris.isNotEmpty()) {
            store.updateVideoFolder(result.successUris, destination)
        }
        selectedUris = selectedUris - result.successUris - result.skippedUris
        val successCount = priorSuccessCount + result.successUris.size
        val failedCount = priorFailedCount + result.failedUris.size
        val skippedCount = priorSkippedCount + result.skippedUris.size

        if (result.needsConsent) {
            val itemsByUri = allItems.associateBy { it.uri }
            pendingConsent = PendingFileConsent(
                action = result.consentAction!!,
                items = result.consentUris.mapNotNull { itemsByUri[it] },
                deferredItems = result.deferredUris.mapNotNull { itemsByUri[it] },
                destination = destination,
                successCount = successCount,
                failedCount = failedCount,
                skippedCount = skippedCount
            )
            consentSenderToLaunch = result.consentIntentSender
        } else {
            finishMove(successCount + skippedCount, failedCount)
        }
    }

    fun startMove(
        items: List<VideoItem>,
        destination: String,
        alreadyGrantedUris: Set<String> = emptySet(),
        useConsentRequest: Boolean = true,
        priorSuccessCount: Int = 0,
        priorFailedCount: Int = 0,
        priorSkippedCount: Int = 0
    ) {
        if (items.isEmpty()) {
            finishMove(priorSuccessCount + priorSkippedCount, priorFailedCount)
            return
        }
        operationBusy = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                MediaFileActions.moveVideos(
                    context = context,
                    items = items,
                    destinationFolder = destination,
                    alreadyGrantedUris = alreadyGrantedUris,
                    useConsentRequest = useConsentRequest
                )
            }
            handleMoveResult(
                result = result,
                allItems = items,
                destination = destination,
                priorSuccessCount = priorSuccessCount,
                priorFailedCount = priorFailedCount,
                priorSkippedCount = priorSkippedCount
            )
        }
    }

    // موافقة النظام للحذف/النقل على أندرويد الحديث.
    val consentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { activityResult ->
        val pending = pendingConsent
        pendingConsent = null
        if (pending == null) return@rememberLauncherForActivityResult

        if (activityResult.resultCode != Activity.RESULT_OK) {
            operationBusy = false
            operationMessage = strings.operationCancelled
            return@rememberLauncherForActivityResult
        }

        when (pending.action) {
            FileConsentAction.DELETE_REQUEST -> {
                val deletedUris = pending.items.mapTo(mutableSetOf()) { it.uri }
                store.removeVideos(deletedUris)
                selectedUris = selectedUris - deletedUris
                val successCount = pending.successCount + deletedUris.size
                if (pending.deferredItems.isEmpty()) {
                    finishDelete(successCount, pending.failedCount)
                } else {
                    startDelete(
                        items = pending.deferredItems,
                        priorSuccessCount = successCount,
                        priorFailedCount = pending.failedCount
                    )
                }
            }

            FileConsentAction.RECOVERABLE_DELETE -> startDelete(
                items = pending.items + pending.deferredItems,
                alreadyGrantedUris = pending.items.mapTo(mutableSetOf()) { it.uri },
                priorSuccessCount = pending.successCount,
                priorFailedCount = pending.failedCount
            )

            FileConsentAction.WRITE_REQUEST -> startMove(
                items = pending.items + pending.deferredItems,
                destination = pending.destination,
                useConsentRequest = false,
                priorSuccessCount = pending.successCount,
                priorFailedCount = pending.failedCount,
                priorSkippedCount = pending.skippedCount
            )

            FileConsentAction.RECOVERABLE_WRITE -> startMove(
                items = pending.items + pending.deferredItems,
                destination = pending.destination,
                alreadyGrantedUris = pending.items.mapTo(mutableSetOf()) { it.uri },
                priorSuccessCount = pending.successCount,
                priorFailedCount = pending.failedCount,
                priorSkippedCount = pending.skippedCount
            )
        }
    }

    LaunchedEffect(consentSenderToLaunch) {
        val sender = consentSenderToLaunch ?: return@LaunchedEffect
        consentSenderToLaunch = null
        try {
            consentLauncher.launch(IntentSenderRequest.Builder(sender).build())
        } catch (e: Exception) {
            pendingConsent = null
            operationBusy = false
            operationMessage = strings.operationCancelled
        }
    }

    // ---------- تحديث التطبيق ----------
    var checkingForUpdates by remember { mutableStateOf(false) }
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var showLatestVersionDialog by remember { mutableStateOf(false) }
    var updateMessage by remember { mutableStateOf<String?>(null) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    var updateDownloadProgress by remember { mutableStateOf<Int?>(null) }
    var cancelUpdateDownload by remember { mutableStateOf(false) }
    var downloadedUpdateFile by remember { mutableStateOf<File?>(null) }
    var showInstallPermissionDialog by remember { mutableStateOf(false) }
    var showUpdateReadyDialog by remember { mutableStateOf(false) }

    fun updateFailureMessage(failure: UpdateDownloadFailure): String = when (failure) {
        UpdateDownloadFailure.NETWORK -> strings.updateNetworkFailed
        UpdateDownloadFailure.SHA_MISMATCH -> strings.updateShaMismatch
        UpdateDownloadFailure.VERSION_MISMATCH -> strings.updateVersionMismatch
        UpdateDownloadFailure.SIGNATURE_MISMATCH -> strings.updateSignatureMismatch
        UpdateDownloadFailure.STORAGE -> strings.updateStorageFailed
        else -> strings.updateDownloadFailed
    }

    fun launchUpdateInstaller(file: File) {
        if (!file.exists() || file.length() <= 0L) {
            downloadedUpdateFile = null
            updateMessage = strings.updateStorageFailed
            return
        }
        try {
            activity.startActivity(UpdateRepository.installerIntent(context, file))
        } catch (e: Exception) {
            showUpdateReadyDialog = true
            updateMessage = strings.updateDownloadFailed
        }
    }

    val installPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val file = downloadedUpdateFile
        if (file != null && UpdateRepository.canInstallUpdates(context)) {
            showInstallPermissionDialog = false
            launchUpdateInstaller(file)
        } else if (file != null) {
            // المستخدم رجع من غير ما يفعّل الإذن؛ نخلي التحديث جاهز ومش هنزعجه بنفس النافذة.
            showInstallPermissionDialog = false
            showUpdateReadyDialog = true
        }
    }

    fun continueWithDownloadedUpdate(file: File) {
        downloadedUpdateFile = file
        if (UpdateRepository.canInstallUpdates(context)) {
            launchUpdateInstaller(file)
        } else {
            showInstallPermissionDialog = true
        }
    }

    fun startUpdateDownload(update: AppUpdate) {
        if (downloadingUpdate) return
        availableUpdate = null
        downloadingUpdate = true
        updateDownloadProgress = 0
        cancelUpdateDownload = false
        scope.launch {
            try {
                val file = withContext(Dispatchers.IO) {
                    UpdateRepository.downloadUpdate(
                        context = context,
                        update = update,
                        isCancelled = { cancelUpdateDownload },
                        onProgress = { progress -> updateDownloadProgress = progress }
                    )
                }
                downloadingUpdate = false
                continueWithDownloadedUpdate(file)
            } catch (e: UpdateDownloadException) {
                downloadingUpdate = false
                if (e.failure != UpdateDownloadFailure.CANCELLED) {
                    updateMessage = updateFailureMessage(e.failure)
                }
            } catch (e: Exception) {
                downloadingUpdate = false
                if (!cancelUpdateDownload) {
                    updateMessage = strings.updateDownloadFailed
                }
            }
        }
    }

    fun checkForUpdates(manual: Boolean) {
        if (checkingForUpdates || downloadingUpdate) return
        if (!UpdateRepository.isConfigured) {
            if (manual) updateMessage = strings.updateNotConfigured
            return
        }
        checkingForUpdates = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                UpdateRepository.checkForUpdate()
            }
            checkingForUpdates = false
            when (result) {
                is UpdateCheckResult.Available -> {
                    val dismissed = UpdateRepository.dismissedVersionCode(context)
                    if (manual || result.update.mandatory ||
                        result.update.versionCode != dismissed
                    ) {
                        availableUpdate = result.update
                    }
                }
                UpdateCheckResult.Latest -> {
                    if (manual) showLatestVersionDialog = true
                }
                UpdateCheckResult.NotConfigured -> {
                    if (manual) updateMessage = strings.updateNotConfigured
                }
                UpdateCheckResult.Failed -> {
                    if (manual) updateMessage = strings.updateCheckFailed
                }
            }
        }
    }

    LaunchedEffect(settings.autoCheckUpdates) {
        if (settings.autoCheckUpdates) checkForUpdates(manual = false)
    }

    val queue = playerQueue
    if (queue != null) {
        key(queue, playerStart) {
        BackHandler {
            playerQueue = null
            refreshKey++
            newVideoUris = store.newVideoUris()
            loadLibrary()
        }
        PlayerScreen(
            activity = activity,
            queue = queue,
            startIndex = playerStart,
            store = store,
            settings = settings,
            onSettingsChanged = onSettingsChanged,
            onVideoWatched = {
                newVideoUris = store.newVideoUris()
                refreshKey++
            },
            onBack = {
                playerQueue = null
                refreshKey++
                newVideoUris = store.newVideoUris()
                loadLibrary()
            }
        )
        }
        return
    }

    val favoriteUris = remember(refreshKey) { store.favoriteUris() }
    val lastWatchedAt = remember(refreshKey) { store.lastWatchedAt() }
    val favorites = remember(refreshKey) { store.favorites() }
    val history = remember(refreshKey) { store.history() }
    val playlists = remember(refreshKey) { store.playlists() }

    LaunchedEffect(videos, refreshKey) {
        resumePositions = withContext(Dispatchers.IO) {
            store.resumePositions(videos.map { it.uri })
        }
    }

    val filteredVideos = remember(videos, search, sortMode, lastWatchedAt) {
        val searched = if (search.isBlank()) {
            videos
        } else {
            videos.filter { it.title.contains(search, ignoreCase = true) }
        }
        sortVideos(searched, sortMode, lastWatchedAt)
    }

    val folderChildren = remember(videos, currentFolderPath, newVideoUris) {
        childFolders(videos, currentFolderPath, newVideoUris)
    }

    val directFolderVideos = remember(videos, currentFolderPath, sortMode, lastWatchedAt) {
        sortVideos(
            videos.filter { isVideoInFolder(it, currentFolderPath, recursive = false) },
            sortMode,
            lastWatchedAt
        )
    }

    val newVideosInCurrentFolder = remember(videos, currentFolderPath, newVideoUris) {
        videos.filter {
            it.uri in newVideoUris && isVideoInFolder(it, currentFolderPath, recursive = true)
        }
    }

    val allKnownVideos = remember(videos, favorites, history, playlists) {
        (videos + favorites + history + playlists.flatMap { it.items })
            .distinctBy { it.uri }
    }
    val selectedItems = remember(selectedUris, allKnownVideos) {
        selectedUris.mapNotNull { uri -> allKnownVideos.firstOrNull { it.uri == uri } }
    }
    val visibleSelectableVideos = when (currentTab) {
        Tab.LIBRARY -> if (search.isBlank() && libraryMode == LibraryMode.FOLDERS) {
            videos.filter { isVideoInFolder(it, currentFolderPath, recursive = true) }
        } else {
            filteredVideos
        }
        Tab.FAVORITES -> favorites
        Tab.PLAYLISTS -> openPlaylistIdx
            ?.let { idx -> playlists.getOrNull(idx)?.items?.toList() }
            .orEmpty()
        Tab.HISTORY -> history
        Tab.SETTINGS -> emptyList()
    }
    val existingFolders = remember(videos) {
        videos.map { it.folderPath }
            .filter { it.isNotBlank() }
            .distinct()
            .sortedBy { it.lowercase() }
    }

    /**
     * قائمة فيديوهات واحدة بتتعرض قائمة أو شبكة حسب إعداد العرض،
     * عشان المكتبة والمفضلة والقوائم والسجل يفضلوا بنفس السلوك بالظبط
     * (تشغيل، تحديد، دوس مطول) من غير تكرار الكود أربع مرات.
     */
    @Composable
    fun VideoListOrGrid(
        rawItems: List<VideoItem>,
        modifier: Modifier = Modifier,
        onRemove: ((VideoItem) -> Unit)? = null
    ) {
        // تكرار URI في بيانات قديمة كان ممكن يوقع Lazy بمفاتيح مكررة.
        val items = remember(rawItems) { rawItems.distinctBy { it.uri } }
        if (settings.libraryGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                modifier = modifier,
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gridItemsIndexed(
                    items,
                    key = { _, item -> item.uri },
                    contentType = { _, _ -> "video" }
                ) { index, item ->
                    VideoGridItem(
                        item = item,
                        isFavorite = item.uri in favoriteUris,
                        isNew = item.uri in newVideoUris,
                        resumeMs = resumePositions[item.uri] ?: 0L,
                        strings = strings,
                        onClick = {
                            handleVideoClick(item, items, index)
                        },
                        selectionMode = selectedUris.isNotEmpty(),
                        selected = item.uri in selectedUris,
                        onLongClick = { toggleVideoSelection(item) },
                        onSelect = { selectedUris = selectedUris + item.uri }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(
                    items,
                    key = { _, item -> item.uri },
                    contentType = { _, _ -> "video" }
                ) { index, item ->
                    VideoRow(
                        item = item,
                        isFavorite = item.uri in favoriteUris,
                        isNew = item.uri in newVideoUris,
                        resumeMs = resumePositions[item.uri] ?: 0L,
                        strings = strings,
                        onClick = {
                            handleVideoClick(item, items, index)
                        },
                        onToggleFavorite = { toggleFavorite(item) },
                        onAddToPlaylist = { addToPlaylistFor = item },
                        onStartOver = { startOver(item) },
                        selectionMode = selectedUris.isNotEmpty(),
                        selected = item.uri in selectedUris,
                        onLongClick = { toggleVideoSelection(item) },
                        onSelect = { selectedUris = selectedUris + item.uri },
                        onDetails = { openDetails(listOf(item)) },
                        onDelete = { openDelete(listOf(item)) },
                        onMove = { openMove(listOf(item)) },
                        onRemove = onRemove?.let { remove -> { remove(item) } }
                    )
                }
            }
        }
    }

    LaunchedEffect(currentTab) {
        if (selectedUris.isNotEmpty()) clearSelection()
    }

    BackHandler(enabled = selectedUris.isNotEmpty()) {
        clearSelection()
    }

    val tabItems = listOf(
        TabItem(Tab.LIBRARY, Icons.Filled.VideoLibrary, strings.library),
        TabItem(Tab.FAVORITES, Icons.Filled.Favorite, strings.favorites),
        TabItem(Tab.PLAYLISTS, Icons.AutoMirrored.Filled.QueueMusic, strings.playlists),
        TabItem(Tab.HISTORY, Icons.Filled.History, strings.history),
        TabItem(Tab.SETTINGS, Icons.Filled.Settings, strings.settings)
    )

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.background)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                if (selectedUris.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { clearSelection() },
                            enabled = !operationBusy
                        ) {
                            Icon(
                                Icons.Filled.Close,
                                contentDescription = strings.clearSelection,
                                tint = palette.text
                            )
                        }
                        Text(
                            strings.selectedCount.format(selectedUris.size),
                            color = palette.text,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (operationBusy) {
                            CircularProgressIndicator(
                                color = palette.accent,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            IconButton(onClick = {
                                val visibleUris = visibleSelectableVideos
                                    .mapTo(mutableSetOf()) { it.uri }
                                selectedUris = if (visibleUris.isNotEmpty() &&
                                    selectedUris.containsAll(visibleUris)
                                ) {
                                    selectedUris - visibleUris
                                } else {
                                    selectedUris + visibleUris
                                }
                            }) {
                                Icon(
                                    Icons.Filled.DoneAll,
                                    contentDescription = strings.selectAll,
                                    tint = palette.text
                                )
                            }
                            IconButton(onClick = { openDetails(selectedItems) }) {
                                Icon(
                                    Icons.Filled.Info,
                                    contentDescription = strings.videoDetails,
                                    tint = palette.text
                                )
                            }
                            IconButton(onClick = { openMove(selectedItems) }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.DriveFileMove,
                                    contentDescription = strings.moveVideos,
                                    tint = palette.text
                                )
                            }
                            IconButton(onClick = { openDelete(selectedItems) }) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = strings.deleteVideos,
                                    tint = palette.text
                                )
                            }
                        }
                    }
                } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "STAR Player",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.text,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showUrlDialog = true }) {
                        Icon(Icons.Filled.Link, strings.playFromLink, tint = palette.text)
                    }
                    IconButton(onClick = {
                                try {
                                    filePicker.launch(arrayOf("video/*"))
                                } catch (e: Exception) {
                                    operationMessage = strings.operationCancelled
                                }
                            }) {
                        Icon(Icons.Filled.FolderOpen, strings.openFile, tint = palette.text)
                    }
                    if (currentTab == Tab.LIBRARY) {
                        IconButton(onClick = { loadLibrary(force = true) }) {
                            Icon(Icons.Filled.Refresh, strings.refresh, tint = palette.text)
                        }
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.AutoMirrored.Filled.Sort, strings.sort, tint = palette.text)
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortMode.entries.forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(sortLabel(mode, strings)) },
                                        leadingIcon = {
                                            if (mode == sortMode) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = palette.accent
                                                )
                                            }
                                        },
                                        onClick = {
                                            sortMode = mode
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = currentTab == Tab.LIBRARY,
                    enter = fadeIn(tween(durationMillis = 180)) +
                        expandVertically(tween(durationMillis = 220)),
                    exit = fadeOut(tween(durationMillis = 140)) +
                        shrinkVertically(tween(durationMillis = 180))
                ) {
                    Column {
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text(strings.searchHint) },
                            leadingIcon = { Icon(Icons.Filled.Search, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = palette.surface) {
                tabItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentTab == item.tab,
                        onClick = { navigateToTab(item.tab) },
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(palette.background)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = navigationAlpha.value
                        scaleX = navigationScale.value
                        scaleY = navigationScale.value
                    },
                beyondViewportPageCount = 1
            ) { page ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val pageOffset = (
                                (pagerState.currentPage - page) +
                                    pagerState.currentPageOffsetFraction
                                ).absoluteValue.coerceIn(0f, 1f)
                            alpha = 1f - (pageOffset * 0.18f)
                            val pageScale = 1f - (pageOffset * 0.025f)
                            scaleX = pageScale
                            scaleY = pageScale
                        }
                ) {
                when (Tab.entries[page]) {
                    Tab.LIBRARY -> {
                        BackHandler(
                            enabled = selectedUris.isEmpty() &&
                                currentTab == Tab.LIBRARY &&
                                libraryMode == LibraryMode.FOLDERS &&
                                search.isBlank() &&
                                currentFolderPath.isNotBlank()
                        ) {
                            currentFolderPath = parentFolderPath(currentFolderPath)
                        }

                        when {
                            loading && videos.isEmpty() -> CenterMessage(
                                icon = null,
                                text = strings.loadingVideos,
                                showSpinner = true
                            )

                            !hasPermission -> Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    strings.permissionTitle,
                                    color = palette.text,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    if (permissionPermanentlyDenied) {
                                        strings.permissionDeniedBody
                                    } else {
                                        strings.permissionBody
                                    },
                                    color = palette.muted
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = {
                                    if (permissionPermanentlyDenied) {
                                        openAppSettings()
                                    } else {
                                        try {
                                            permissionLauncher.launch(arrayOf(videoPermission))
                                        } catch (e: Exception) {
                                            openAppSettings()
                                        }
                                    }
                                }) {
                                    Text(
                                        if (permissionPermanentlyDenied) {
                                            strings.openAppSettings
                                        } else {
                                            strings.allowAccess
                                        }
                                    )
                                }
                            }

                            else -> Column(Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = libraryMode == LibraryMode.ALL,
                                        onClick = { libraryMode = LibraryMode.ALL },
                                        label = {
                                            Text("${strings.allVideos} (${videos.size})")
                                        }
                                    )
                                    FilterChip(
                                        selected = libraryMode == LibraryMode.FOLDERS,
                                        onClick = { libraryMode = LibraryMode.FOLDERS },
                                        label = { Text(strings.folders) }
                                    )
                                    Spacer(Modifier.weight(1f))
                                    // زرار تبديل العرض: شبكة أو قائمة، واختيارك بيتحفظ
                                    IconButton(
                                        onClick = {
                                            onSettingsChanged(
                                                settings.copy(
                                                    libraryGridView = !settings.libraryGridView
                                                )
                                            )
                                        }
                                    ) {
                                        Icon(
                                            if (settings.libraryGridView) {
                                                Icons.AutoMirrored.Filled.ViewList
                                            } else {
                                                Icons.Filled.GridView
                                            },
                                            contentDescription = if (settings.libraryGridView) {
                                                strings.listView
                                            } else {
                                                strings.gridView
                                            },
                                            tint = palette.muted
                                        )
                                    }
                                }

                                if (search.isBlank() && libraryMode == LibraryMode.FOLDERS) {
                                    Breadcrumb(
                                        currentPath = currentFolderPath,
                                        strings = strings,
                                        onNavigate = { currentFolderPath = it }
                                    )

                                    if (newVideosInCurrentFolder.isNotEmpty()) {
                                        Button(
                                            onClick = {
                                                store.markVideosWatched(
                                                    newVideosInCurrentFolder.map { it.uri }
                                                )
                                                newVideoUris = store.newVideoUris()
                                                refreshKey++
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Filled.DoneAll, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                "${strings.markAllWatched} " +
                                                    "(${newVideosInCurrentFolder.size})"
                                            )
                                        }
                                    }

                                    if (folderChildren.isEmpty() && directFolderVideos.isEmpty()) {
                                        CenterMessage(
                                            icon = Icons.Filled.Movie,
                                            text = strings.folderEmpty,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            items(
                                                folderChildren,
                                                key = { "folder:${it.path}" },
                                                contentType = { "folder" }
                                            ) { folder ->
                                                FolderRow(
                                                    folder = folder,
                                                    strings = strings,
                                                    onClick = { currentFolderPath = folder.path },
                                                    onLongClick = {
                                                        toggleFolderSelection(folder.path)
                                                    }
                                                )
                                            }
                                            items(
                                                directFolderVideos,
                                                key = { "video:${it.uri}" },
                                                contentType = { "video" }
                                            ) { item ->
                                                VideoRow(
                                                    item = item,
                                                    isFavorite = item.uri in favoriteUris,
                                                    isNew = item.uri in newVideoUris,
                                                    resumeMs = resumePositions[item.uri] ?: 0L,
                                                    strings = strings,
                                                    onClick = {
                                                        handleVideoClick(
                                                            item,
                                                            directFolderVideos,
                                                            directFolderVideos.indexOf(item)
                                                        )
                                                    },
                                                    onToggleFavorite = { toggleFavorite(item) },
                                                    onAddToPlaylist = { addToPlaylistFor = item },
                                                    onStartOver = { startOver(item) },
                                                    selectionMode = selectedUris.isNotEmpty(),
                                                    selected = item.uri in selectedUris,
                                                    onLongClick = { toggleVideoSelection(item) },
                                                    onSelect = { selectedUris = selectedUris + item.uri },
                                                    onDetails = { openDetails(listOf(item)) },
                                                    onDelete = { openDelete(listOf(item)) },
                                                    onMove = { openMove(listOf(item)) }
                                                )
                                            }
                                        }
                                    }
                                } else if (filteredVideos.isEmpty()) {
                                    CenterMessage(
                                        icon = Icons.Filled.Movie,
                                        text = if (search.isNotBlank()) {
                                            strings.noVideoWithName
                                        } else {
                                            strings.noVideos
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    VideoListOrGrid(filteredVideos, Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Tab.FAVORITES -> {
                        if (favorites.isEmpty()) {
                            CenterMessage(Icons.Filled.FavoriteBorder, strings.favoritesEmpty)
                        } else {
                            VideoListOrGrid(favorites, Modifier.fillMaxSize())
                        }
                    }

                    Tab.PLAYLISTS -> {
                        val openIdx = openPlaylistIdx

                        BackHandler(
                            enabled = selectedUris.isEmpty() &&
                                currentTab == Tab.PLAYLISTS && openIdx != null
                        ) {
                            openPlaylistIdx = null
                        }

                        if (openIdx != null && openIdx in playlists.indices) {
                            val playlist = playlists[openIdx]
                            Column(Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { openPlaylistIdx = null }) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = strings.back,
                                            tint = palette.text
                                        )
                                    }
                                    Text(
                                        playlist.name,
                                        color = palette.text,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (playlist.items.isNotEmpty()) {
                                        Button(onClick = { play(playlist.items.toList(), 0) }) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.playAll)
                                        }
                                    }
                                }

                                if (playlist.items.isEmpty()) {
                                    CenterMessage(Icons.AutoMirrored.Filled.QueueMusic, strings.playlistEmpty)
                                } else {
                                    VideoListOrGrid(
                                        playlist.items.toList(),
                                        Modifier.weight(1f),
                                        onRemove = { item ->
                                            val all = store.playlists()
                                            if (openIdx in all.indices) {
                                                all[openIdx].items.removeAll {
                                                    it.uri == item.uri
                                                }
                                                store.savePlaylists(all)
                                                refreshKey++
                                            }
                                        }
                                    )
                                }
                            }
                        } else {
                            Column(Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        strings.playlists,
                                        color = palette.text,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = { showCreatePlaylist = true }) {
                                        Icon(Icons.Filled.Add, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.newPlaylist)
                                    }
                                }

                                if (playlists.isEmpty()) {
                                    CenterMessage(Icons.AutoMirrored.Filled.QueueMusic, strings.noPlaylists)
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        items(
                                            playlists.indices.toList(),
                                            key = { it },
                                            contentType = { "playlist" }
                                        ) { idx ->
                                            val playlist = playlists[idx]
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { openPlaylistIdx = idx },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = palette.surface
                                                ),
                                                shape = RoundedCornerShape(16.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(16.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.AutoMirrored.Filled.QueueMusic,
                                                        contentDescription = null,
                                                        tint = palette.accent,
                                                        modifier = Modifier.size(32.dp)
                                                    )
                                                    Spacer(Modifier.width(12.dp))
                                                    Column(Modifier.weight(1f)) {
                                                        Text(
                                                            playlist.name,
                                                            color = palette.text,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 16.sp
                                                        )
                                                        Text(
                                                            strings.videoCount.format(
                                                                playlist.items.size
                                                            ),
                                                            color = palette.muted,
                                                            fontSize = 13.sp
                                                        )
                                                    }
                                                    IconButton(onClick = {
                                                        val all = store.playlists()
                                                        if (idx in all.indices) {
                                                            all.removeAt(idx)
                                                            store.savePlaylists(all)
                                                            refreshKey++
                                                        }
                                                    }) {
                                                        Icon(
                                                            Icons.Filled.Delete,
                                                            contentDescription = strings.deletePlaylist,
                                                            tint = palette.muted
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Tab.HISTORY -> {
                        Column(Modifier.fillMaxSize()) {
                            if (history.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        strings.lastWatched,
                                        color = palette.text,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = {
                                        store.clearHistory()
                                        refreshKey++
                                    }) {
                                        Text(strings.clearHistory)
                                    }
                                }
                            }

                            if (history.isEmpty()) {
                                CenterMessage(Icons.Filled.History, strings.historyEmpty)
                            } else {
                                VideoListOrGrid(history, Modifier.weight(1f))
                            }
                        }
                    }

                    Tab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        strings = strings,
                        onSettingsChanged = onSettingsChanged,
                        currentVersionName = UpdateRepository.currentVersionName,
                        checkingForUpdates = checkingForUpdates,
                        onCheckForUpdates = { checkForUpdates(manual = true) }
                    )
                }
                }
            }
        }
    }

    availableUpdate?.let { update ->
        fun dismissUpdate() {
            if (!update.mandatory) {
                UpdateRepository.dismissVersion(context, update.versionCode)
            }
            availableUpdate = null
        }
        AlertDialog(
            onDismissRequest = { dismissUpdate() },
            title = { Text(strings.updateAvailableTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        strings.updateAvailableBody.format(
                            UpdateRepository.currentVersionName,
                            update.versionName
                        )
                    )
                    if (update.releaseNotes.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        ReleaseNotesText(update.releaseNotes)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { startUpdateDownload(update) }) {
                    Text(strings.updateNow)
                }
            },
            dismissButton = {
                TextButton(onClick = { dismissUpdate() }) {
                    Text(strings.later)
                }
            }
        )
    }

    if (downloadingUpdate) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text(strings.downloadingUpdate) },
            text = {
                Column {
                    val progress = updateDownloadProgress
                    if (progress == null) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(
                            progress = { progress / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(strings.downloadProgress.format(progress))
                    }
                }
            },
            confirmButton = { },
            dismissButton = {
                TextButton(onClick = { cancelUpdateDownload = true }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showInstallPermissionDialog) {
        AlertDialog(
            onDismissRequest = {
                showInstallPermissionDialog = false
                showUpdateReadyDialog = downloadedUpdateFile != null
            },
            title = { Text(strings.installPermissionTitle) },
            text = { Text(strings.installPermissionBody) },
            confirmButton = {
                Button(onClick = {
                    try {
                        installPermissionLauncher.launch(
                            UpdateRepository.installPermissionSettingsIntent(context)
                        )
                    } catch (e: Exception) {
                        showInstallPermissionDialog = false
                        showUpdateReadyDialog = downloadedUpdateFile != null
                    }
                }) {
                    Text(strings.openInstallSettings)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showInstallPermissionDialog = false
                    showUpdateReadyDialog = downloadedUpdateFile != null
                }) {
                    Text(strings.later)
                }
            }
        )
    }

    if (showUpdateReadyDialog && downloadedUpdateFile != null) {
        AlertDialog(
            onDismissRequest = { showUpdateReadyDialog = false },
            title = { Text(strings.updateReadyTitle) },
            text = { Text(strings.updateReadyBody) },
            confirmButton = {
                Button(onClick = {
                    val file = downloadedUpdateFile ?: return@Button
                    showUpdateReadyDialog = false
                    continueWithDownloadedUpdate(file)
                }) {
                    Text(strings.installUpdate)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateReadyDialog = false }) {
                    Text(strings.later)
                }
            }
        )
    }

    if (showLatestVersionDialog) {
        AlertDialog(
            onDismissRequest = { showLatestVersionDialog = false },
            title = { Text(strings.latestVersionTitle) },
            text = {
                Text(strings.latestVersionBody.format(UpdateRepository.currentVersionName))
            },
            confirmButton = {
                Button(onClick = { showLatestVersionDialog = false }) {
                    Text(strings.done)
                }
            }
        )
    }

    updateMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { updateMessage = null },
            title = { Text(strings.updates) },
            text = { Text(message) },
            confirmButton = {
                Button(onClick = { updateMessage = null }) {
                    Text(strings.done)
                }
            }
        )
    }

    if (showDetailsDialog && dialogItems.isNotEmpty()) {
        VideoDetailsDialog(
            items = dialogItems,
            strings = strings,
            language = settings.language,
            onDismiss = { showDetailsDialog = false }
        )
    }

    if (showDeleteDialog && dialogItems.isNotEmpty()) {
        val totalSize = dialogItems.sumOf { it.sizeBytes }
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(strings.deleteVideosTitle) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(strings.deleteVideosBody.format(dialogItems.size), color = palette.text)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "${strings.totalSize}: ${formatSize(totalSize).ifBlank { strings.unknown }}",
                        color = palette.muted,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (dialogItems.any { !MediaFileActions.isMediaStoreVideo(it.uri) }) {
                        Spacer(Modifier.height(8.dp))
                        Text(strings.deleteUnsupported, color = palette.muted)
                    }
                    Spacer(Modifier.height(12.dp))
                    dialogItems.take(12).forEach { item ->
                        Text(
                            "• ${item.title}",
                            color = palette.muted,
                            maxLines = 1
                        )
                    }
                    if (dialogItems.size > 12) {
                        Text("… +${dialogItems.size - 12}", color = palette.muted)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val items = dialogItems
                        showDeleteDialog = false
                        startDelete(items)
                    },
                    enabled = !operationBusy
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showMoveDialog && dialogItems.isNotEmpty()) {
        val normalizedDestination = normalizeMoveDestination(moveDestination)
        val destinationValid = isValidMoveDestination(moveDestination)
        AlertDialog(
            onDismissRequest = { showMoveDialog = false },
            title = { Text(strings.moveToFolder) },
            text = {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        strings.selectedCount.format(dialogItems.size),
                        color = palette.muted,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (dialogItems.any { !MediaFileActions.canMove(it) }) {
                        Spacer(Modifier.height(6.dp))
                        Text(strings.moveUnsupported, color = palette.muted)
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = moveDestination,
                        onValueChange = { moveDestination = it },
                        label = { Text(strings.destinationFolder) },
                        placeholder = { Text(strings.destinationHint) },
                        singleLine = true,
                        isError = moveDestination.isNotBlank() && !destinationValid,
                        supportingText = {
                            if (moveDestination.isNotBlank() && !destinationValid) {
                                Text(strings.invalidFolder)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (existingFolders.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            strings.existingFolders,
                            color = palette.text,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 230.dp)
                        ) {
                            items(existingFolders, key = { it }) { folder ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { moveDestination = folder }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.Folder,
                                        contentDescription = null,
                                        tint = palette.accent
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        folder,
                                        color = palette.text,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                    if (normalizedDestination == folder) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = palette.accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val items = dialogItems
                        showMoveDialog = false
                        startMove(items, normalizedDestination)
                    },
                    enabled = destinationValid && !operationBusy
                ) {
                    Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(strings.move)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMoveDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    operationMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { operationMessage = null },
            title = { Text(strings.done) },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { operationMessage = null }) {
                    Text(strings.close)
                }
            }
        )
    }

    if (showUrlDialog) {
        var url by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            title = { Text(strings.linkTitle) },
            text = {
                Column {
                    Text(strings.linkBody, color = palette.muted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        placeholder = { Text("https://...") },
                        singleLine = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = url.trim()
                        if (clean.isNotBlank()) {
                            val title = Uri.parse(clean).lastPathSegment
                                ?.substringAfterLast('/')
                                ?.takeIf { it.isNotBlank() }
                                ?: strings.videoFromLink
                            showUrlDialog = false
                            play(listOf(VideoItem(uri = clean, title = title)), 0)
                        }
                    },
                    enabled = url.isNotBlank()
                ) {
                    Text(strings.play)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUrlDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showCreatePlaylist) {
        var name by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCreatePlaylist = false },
            title = { Text(strings.newPlaylist) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text(strings.playlistName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            val all = store.playlists()
                            all.add(Playlist(name.trim()))
                            store.savePlaylists(all)
                            showCreatePlaylist = false
                            refreshKey++
                        }
                    },
                    enabled = name.isNotBlank()
                ) {
                    Text(strings.create)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylist = false }) { Text(strings.cancel) }
            }
        )
    }

    addToPlaylistFor?.let { item ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { addToPlaylistFor = null },
            title = { Text(strings.addToPlaylist) },
            text = {
                Column {
                    if (playlists.isEmpty()) {
                        Text(strings.noPlaylistsYet, color = palette.muted)
                    }
                    playlists.forEachIndexed { idx, playlist ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val all = store.playlists()
                                    if (idx in all.indices &&
                                        all[idx].items.none { it.uri == item.uri }
                                    ) {
                                        all[idx].items.add(item)
                                        store.savePlaylists(all)
                                    }
                                    addToPlaylistFor = null
                                    refreshKey++
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = null,
                                tint = palette.accent
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(playlist.name, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(8.dp))
                            Text("(${playlist.items.size})", color = palette.muted)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { addToPlaylistFor = null }) { Text(strings.close) }
            }
        )
    }
}

@Composable
private fun VideoDetailsDialog(
    items: List<VideoItem>,
    strings: AppStrings,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    val palette = LocalStarPalette.current
    val totalSize = items.sumOf { it.sizeBytes }
    val totalDuration = items.sumOf { it.durationMs }
    val locale = if (language == AppLanguage.AR_EG) {
        Locale("ar", "EG")
    } else {
        Locale.US
    }
    val dateFormat = remember(locale) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", locale)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.videoDetails) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    DetailRow(
                        label = strings.selectedCount.format(items.size),
                        value = ""
                    )
                    DetailRow(
                        label = strings.totalSize,
                        value = formatSize(totalSize).ifBlank { strings.unknown }
                    )
                    DetailRow(
                        label = strings.totalDuration,
                        value = formatDuration(totalDuration)
                    )
                }

                items(items, key = { it.uri }) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.surfaceVariant, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            item.title,
                            color = palette.text,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        DetailRow(
                            label = strings.folder,
                            value = item.folderPath.ifBlank { strings.unknown }
                        )
                        DetailRow(
                            label = strings.size,
                            value = formatSize(item.sizeBytes).ifBlank { strings.unknown }
                        )
                        DetailRow(
                            label = strings.duration,
                            value = formatDuration(item.durationMs)
                        )
                        DetailRow(
                            label = strings.resolution,
                            value = if (item.displayWidth > 0 && item.displayHeight > 0) {
                                "${item.displayWidth} × ${item.displayHeight}"
                            } else {
                                strings.unknown
                            }
                        )
                        DetailRow(
                            label = strings.dateAdded,
                            value = if (item.dateAddedSec > 0) {
                                dateFormat.format(Date(item.dateAddedSec * 1000L))
                            } else {
                                strings.unknown
                            }
                        )
                        DetailRow(
                            label = strings.location,
                            value = item.uri
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(strings.close) }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    val palette = LocalStarPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            color = palette.muted,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(0.42f)
        )
        if (value.isNotBlank()) {
            Text(
                value,
                color = palette.text,
                modifier = Modifier.weight(0.58f)
            )
        }
    }
}

@Composable
private fun Breadcrumb(
    currentPath: String,
    strings: AppStrings,
    onNavigate: (String) -> Unit
) {
    val palette = LocalStarPalette.current
    val segments = folderSegments(currentPath)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = { onNavigate("") }) {
            Text(
                strings.home,
                color = if (segments.isEmpty()) palette.accent else palette.muted,
                fontWeight = if (segments.isEmpty()) FontWeight.ExtraBold else FontWeight.SemiBold
            )
        }
        segments.forEachIndexed { index, segment ->
            Text("/", color = palette.muted)
            val path = segments.take(index + 1).joinToString("/")
            val isCurrent = index == segments.lastIndex
            TextButton(onClick = { onNavigate(path) }) {
                Text(
                    segment,
                    color = if (isCurrent) palette.accent else palette.muted,
                    fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

private fun sortLabel(mode: SortMode, strings: AppStrings): String = when (mode) {
    SortMode.NEWEST -> strings.sortNewest
    SortMode.NAME -> strings.sortName
    SortMode.DURATION -> strings.sortDuration
    SortMode.SIZE -> strings.sortSize
    SortMode.RECENTLY_WATCHED -> strings.sortRecentlyWatched
}

private const val LIBRARY_CACHE_MS = 30_000L
private const val MEDIASTORE_DEBOUNCE_MS = 750L
