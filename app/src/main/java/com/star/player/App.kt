package com.star.player

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.automirrored.filled.Sort

enum class Tab(val label: String) {
    LIBRARY("المكتبة"), FAVORITES("المفضلة"), PLAYLISTS("القوائم"), HISTORY("السجل")
}

enum class SortMode(val label: String) {
    NEWEST("الأحدث"), NAME("الاسم"), DURATION("المدة"), SIZE("الحجم")
}

@Composable
fun StarApp(activity: MainActivity) {
    val context = LocalContext.current
    val store = remember { Store(context) }
    val scope = rememberCoroutineScope()

    var tab by remember { mutableStateOf(Tab.LIBRARY) }
    var videos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var hasPermission by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(SortMode.NEWEST) }
    var folderFilter by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }

    var playerQueue by remember { mutableStateOf<List<VideoItem>?>(null) }
    var playerStart by remember { mutableIntStateOf(0) }

    var showUrlDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var addToPlaylistFor by remember { mutableStateOf<VideoItem?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var openPlaylistIdx by remember { mutableStateOf<Int?>(null) }

    val videoPermission = if (Build.VERSION.SDK_INT >= 33)
        Manifest.permission.READ_MEDIA_VIDEO
    else
        Manifest.permission.READ_EXTERNAL_STORAGE

    fun loadLibrary() {
        loading = true
        scope.launch {
            val list = withContext(Dispatchers.IO) { Library.queryVideos(context) }
            videos = list
            loading = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasPermission = result[videoPermission] == true ||
            ContextCompat.checkSelfPermission(context, videoPermission) ==
            PackageManager.PERMISSION_GRANTED
        if (hasPermission) loadLibrary() else loading = false
    }

    LaunchedEffect(Unit) {
        hasPermission = ContextCompat.checkSelfPermission(context, videoPermission) ==
            PackageManager.PERMISSION_GRANTED
        val perms = mutableListOf<String>()
        if (!hasPermission) perms.add(videoPermission)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) perms.add(Manifest.permission.POST_NOTIFICATIONS)
        if (perms.isNotEmpty()) {
            permissionLauncher.launch(perms.toTypedArray())
        } else {
            loadLibrary()
        }
    }

    // فيديو جاي من تطبيق تاني (فتح بـ STAR Player)
    LaunchedEffect(refreshKey) {
        val uri = PlayerHolder.pendingUri
        if (uri != null) {
            PlayerHolder.pendingUri = null
            val title = PlayerHolder.pendingTitle ?: "فيديو"
            PlayerHolder.pendingTitle = null
            playerQueue = listOf(VideoItem(uri = uri, title = title))
            playerStart = 0
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val items = uris.map { uri ->
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: Exception) { /* ignore */ }
                VideoItem(
                    uri = uri.toString(),
                    title = Library.displayName(context, uri),
                    sizeBytes = Library.sizeOf(context, uri)
                )
            }
            playerQueue = items
            playerStart = 0
        }
    }

    fun play(queue: List<VideoItem>, index: Int) {
        playerQueue = queue
        playerStart = index
    }

    // شاشة المشغل
    val queue = playerQueue
    if (queue != null) {
        BackHandler { playerQueue = null; refreshKey++ }
        PlayerScreen(
            activity = activity,
            queue = queue,
            startIndex = playerStart,
            store = store,
            onBack = { playerQueue = null; refreshKey++ }
        )
        return
    }

    val folders = remember(videos) {
        videos.map { it.folder }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val filtered = remember(videos, search, folderFilter, sortMode) {
        var list = videos
        if (folderFilter != null) list = list.filter { it.folder == folderFilter }
        if (search.isNotBlank()) list = list.filter {
            it.title.contains(search, ignoreCase = true)
        }
        when (sortMode) {
            SortMode.NEWEST -> list.sortedByDescending { it.dateAddedSec }
            SortMode.NAME -> list.sortedBy { it.title.lowercase() }
            SortMode.DURATION -> list.sortedByDescending { it.durationMs }
            SortMode.SIZE -> list.sortedByDescending { it.sizeBytes }
        }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StarBg)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, tint = StarGold, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "STAR Player",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = StarText,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showUrlDialog = true }) {
                        Icon(Icons.Filled.Link, "تشغيل من رابط", tint = StarText)
                    }
                    IconButton(onClick = { filePicker.launch(arrayOf("video/*")) }) {
                        Icon(Icons.Filled.FolderOpen, "فتح ملف", tint = StarText)
                    }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, "الترتيب", tint = StarText)
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortMode.entries.forEach { mode ->
                                DropdownMenuItem(
                                    text = { Text("ترتيب: ${mode.label}") },
                                    leadingIcon = {
                                        if (mode == sortMode)
                                            Icon(Icons.Filled.Check, null, tint = StarGold)
                                    },
                                    onClick = { sortMode = mode; showSortMenu = false }
                                )
                            }
                        }
                    }
                }
                if (tab == Tab.LIBRARY) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("دوّر على فيديو...") },
                        leadingIcon = { Icon(Icons.Filled.Search, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (folders.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = folderFilter == null,
                                onClick = { folderFilter = null },
                                label = { Text("الكل (${videos.size})") }
                            )
                            folders.forEach { folder ->
                                FilterChip(
                                    selected = folderFilter == folder,
                                    onClick = {
                                        folderFilter = if (folderFilter == folder) null else folder
                                    },
                                    label = {
                                        Text("$folder (${videos.count { it.folder == folder }})")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = StarSurface) {
                NavigationBarItem(
                    selected = tab == Tab.LIBRARY,
                    onClick = { tab = Tab.LIBRARY },
                    icon = { Icon(Icons.Filled.VideoLibrary, null) },
                    label = { Text(Tab.LIBRARY.label, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = tab == Tab.FAVORITES,
                    onClick = { tab = Tab.FAVORITES },
                    icon = { Icon(Icons.Filled.Favorite, null) },
                    label = { Text(Tab.FAVORITES.label, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = tab == Tab.PLAYLISTS,
                    onClick = { tab = Tab.PLAYLISTS },
                    icon = { Icon(Icons.AutoMirrored.Filled.QueueMusic, null) },
                    label = { Text(Tab.PLAYLISTS.label, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = tab == Tab.HISTORY,
                    onClick = { tab = Tab.HISTORY },
                    icon = { Icon(Icons.Filled.History, null) },
                    label = { Text(Tab.HISTORY.label, fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(StarBg)
        ) {
            when (tab) {
                Tab.LIBRARY -> {
                    when {
                        loading -> CenterMessage(null, "بنجيب فيديوهاتك...", showSpinner = true)
                        !hasPermission -> Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Filled.Lock, null, tint = StarGold,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "محتاجين صلاحية الوصول للفيديوهات",
                                fontWeight = FontWeight.ExtraBold, fontSize = 18.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "من غيرها مش هنقدر نعرض فيديوهات موبايلك. " +
                                    "تقدر برضه تفتح ملف يدوياً أو تشغّل من رابط من فوق.",
                                color = StarMuted
                            )
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = {
                                permissionLauncher.launch(arrayOf(videoPermission))
                            }) { Text("اسمح بالوصول") }
                        }
                        filtered.isEmpty() -> CenterMessage(
                            Icons.Filled.Movie,
                            if (search.isNotBlank()) "مفيش فيديو بالاسم ده"
                            else "مفيش فيديوهات على الجهاز"
                        )
                        else -> LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.uri }) { item ->
                                VideoRow(
                                    item = item,
                                    store = store,
                                    refreshKey = refreshKey,
                                    onClick = {
                                        play(filtered, filtered.indexOf(item))
                                    },
                                    onAddToPlaylist = { addToPlaylistFor = item },
                                    onFavoriteChanged = { refreshKey++ }
                                )
                            }
                        }
                    }
                }

                Tab.FAVORITES -> {
                    val favs = remember(refreshKey) { store.favorites() }
                    if (favs.isEmpty()) {
                        CenterMessage(Icons.Filled.FavoriteBorder, "لسه مفيش مفضلة — دوس القلب على أي فيديو")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(favs, key = { it.uri }) { item ->
                                VideoRow(
                                    item = item, store = store, refreshKey = refreshKey,
                                    onClick = { play(favs, favs.indexOf(item)) },
                                    onAddToPlaylist = { addToPlaylistFor = item },
                                    onFavoriteChanged = { refreshKey++ }
                                )
                            }
                        }
                    }
                }

                Tab.PLAYLISTS -> {
                    val playlists = remember(refreshKey) { store.playlists() }
                    val openIdx = openPlaylistIdx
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
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, "رجوع")
                                }
                                Text(
                                    playlist.name, fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp, modifier = Modifier.weight(1f)
                                )
                                if (playlist.items.isNotEmpty()) {
                                    Button(onClick = { play(playlist.items.toList(), 0) }) {
                                        Icon(Icons.Filled.PlayArrow, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("شغّل الكل")
                                    }
                                }
                            }
                            if (playlist.items.isEmpty()) {
                                CenterMessage(Icons.AutoMirrored.Filled.QueueMusic, "القائمة فاضية — ضيف فيديوهات من المكتبة")
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(playlist.items, key = { it.uri }) { item ->
                                        VideoRow(
                                            item = item, store = store, refreshKey = refreshKey,
                                            onClick = {
                                                play(
                                                    playlist.items.toList(),
                                                    playlist.items.indexOf(item)
                                                )
                                            },
                                            onAddToPlaylist = { addToPlaylistFor = item },
                                            onFavoriteChanged = { refreshKey++ },
                                            onRemove = {
                                                val all = store.playlists()
                                                all[openIdx].items.removeAll { it.uri == item.uri }
                                                store.savePlaylists(all)
                                                refreshKey++
                                            }
                                        )
                                    }
                                }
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
                                    "قوائم التشغيل", fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp, modifier = Modifier.weight(1f)
                                )
                                Button(onClick = { showCreatePlaylist = true }) {
                                    Icon(Icons.Filled.Add, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("قائمة جديدة")
                                }
                            }
                            if (playlists.isEmpty()) {
                                CenterMessage(Icons.AutoMirrored.Filled.QueueMusic, "لسه معملتش قوائم تشغيل")
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(playlists.indices.toList()) { idx ->
                                        val pl = playlists[idx]
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { openPlaylistIdx = idx },
                                            colors = CardDefaults.cardColors(
                                                containerColor = StarSurface
                                            ),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.QueueMusic, null, tint = StarGold,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column(Modifier.weight(1f)) {
                                                    Text(
                                                        pl.name, fontWeight = FontWeight.Bold,
                                                        fontSize = 16.sp
                                                    )
                                                    Text(
                                                        "${pl.items.size} فيديو", color = StarMuted,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                                IconButton(onClick = {
                                                    val all = store.playlists()
                                                    all.removeAt(idx)
                                                    store.savePlaylists(all)
                                                    refreshKey++
                                                }) {
                                                    Icon(
                                                        Icons.Filled.Delete, "حذف القائمة",
                                                        tint = StarMuted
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
                    val history = remember(refreshKey) { store.history() }
                    Column(Modifier.fillMaxSize()) {
                        if (history.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "آخر ما شفت", fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp, modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = {
                                    store.clearHistory()
                                    refreshKey++
                                }) { Text("مسح السجل") }
                            }
                        }
                        if (history.isEmpty()) {
                            CenterMessage(Icons.Filled.History, "لسه مشفتش حاجة")
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(history, key = { it.uri }) { item ->
                                    VideoRow(
                                        item = item, store = store, refreshKey = refreshKey,
                                        onClick = { play(history, history.indexOf(item)) },
                                        onAddToPlaylist = { addToPlaylistFor = item },
                                        onFavoriteChanged = { refreshKey++ }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- حوارات ---
    if (showUrlDialog) {
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            title = { Text("تشغيل من رابط") },
            text = {
                Column {
                    Text(
                        "الصق رابط فيديو مباشر (MP4 أو HLS أو DASH)",
                        color = StarMuted, fontSize = 13.sp
                    )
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
                                ?.substringAfterLast('/')?.ifBlank { null } ?: "فيديو من رابط"
                            showUrlDialog = false
                            play(listOf(VideoItem(uri = clean, title = title)), 0)
                        }
                    },
                    enabled = url.isNotBlank()
                ) { Text("شغّل") }
            },
            dismissButton = {
                TextButton(onClick = { showUrlDialog = false }) { Text("إلغاء") }
            }
        )
    }

    if (showCreatePlaylist) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylist = false },
            title = { Text("قائمة تشغيل جديدة") },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("اسم القائمة") },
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
                ) { Text("إنشاء") }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylist = false }) { Text("إلغاء") }
            }
        )
    }

    addToPlaylistFor?.let { item ->
        val playlists = remember(refreshKey) { store.playlists() }
        AlertDialog(
            onDismissRequest = { addToPlaylistFor = null },
            title = { Text("إضافة لقائمة") },
            text = {
                Column {
                    if (playlists.isEmpty()) {
                        Text("مفيش قوائم لسه — اعمل واحدة الأول من تبويب القوائم", color = StarMuted)
                    }
                    playlists.forEachIndexed { idx, pl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val all = store.playlists()
                                    if (all[idx].items.none { it.uri == item.uri }) {
                                        all[idx].items.add(item)
                                        store.savePlaylists(all)
                                    }
                                    addToPlaylistFor = null
                                    refreshKey++
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.QueueMusic, null, tint = StarGold)
                            Spacer(Modifier.width(12.dp))
                            Text(pl.name, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(8.dp))
                            Text("(${pl.items.size})", color = StarMuted)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { addToPlaylistFor = null }) { Text("إغلاق") }
            }
        )
    }
}

@Composable
private fun CenterMessage(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    text: String,
    showSpinner: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (showSpinner) {
            CircularProgressIndicator(color = StarGold)
            Spacer(Modifier.height(16.dp))
        } else if (icon != null) {
            Icon(icon, null, tint = StarMuted, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(16.dp))
        }
        Text(text, color = StarMuted, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
private fun VideoRow(
    item: VideoItem,
    store: Store,
    refreshKey: Int,
    onClick: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onFavoriteChanged: () -> Unit,
    onRemove: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var thumb by remember(item.uri) { mutableStateOf<Bitmap?>(null) }
    var isFav by remember(item.uri, refreshKey) { mutableStateOf(store.isFavorite(item.uri)) }
    var menuOpen by remember { mutableStateOf(false) }
    val resume = remember(item.uri, refreshKey) { store.resumePosition(item.uri) }

    LaunchedEffect(item.uri) {
        thumb = withContext(Dispatchers.IO) {
            Thumbnails.load(context.contentResolver, item.uri)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = StarSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 118.dp, height = 68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StarSurface2),
                contentAlignment = Alignment.Center
            ) {
                val bmp = thumb
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Filled.Movie, null, tint = StarMuted, modifier = Modifier.size(32.dp))
                }
                if (item.durationMs > 0) {
                    Text(
                        formatDuration(item.durationMs),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.7f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                if (resume > 0 && item.durationMs > 0) {
                    LinearProgressIndicator(
                        progress = { (resume.toFloat() / item.durationMs).coerceIn(0f, 1f) },
                        color = StarGold,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                val meta = listOf(
                    item.folder,
                    formatSize(item.sizeBytes),
                    if (resume > 0) "وقفت عند ${formatDuration(resume)}" else ""
                ).filter { it.isNotBlank() }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(meta, color = StarMuted, fontSize = 12.sp, maxLines = 1)
                }
            }
            IconButton(onClick = {
                isFav = store.toggleFavorite(item)
                onFavoriteChanged()
            }) {
                Icon(
                    if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "مفضلة",
                    tint = if (isFav) Color(0xFFFF5A76) else StarMuted
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, "خيارات", tint = StarMuted)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("تشغيل") },
                        leadingIcon = { Icon(Icons.Filled.PlayArrow, null) },
                        onClick = { menuOpen = false; onClick() }
                    )
                    DropdownMenuItem(
                        text = { Text("إضافة لقائمة تشغيل") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null) },
                        onClick = { menuOpen = false; onAddToPlaylist() }
                    )
                    if (resume > 0) {
                        DropdownMenuItem(
                            text = { Text("ابدأ من الأول") },
                            leadingIcon = { Icon(Icons.Filled.RestartAlt, null) },
                            onClick = {
                                menuOpen = false
                                store.clearResume(item.uri)
                                onFavoriteChanged()
                            }
                        )
                    }
                    if (onRemove != null) {
                        DropdownMenuItem(
                            text = { Text("إزالة من القائمة") },
                            leadingIcon = { Icon(Icons.Filled.Delete, null) },
                            onClick = { menuOpen = false; onRemove() }
                        )
                    }
                }
            }
        }
    }
}
