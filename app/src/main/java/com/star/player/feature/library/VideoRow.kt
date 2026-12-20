package com.star.player.feature.library

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.star.player.core.localization.AppStrings
import com.star.player.core.theme.LocalStarCornerRadius
import com.star.player.core.theme.LocalStarPalette
import com.star.player.data.library.Thumbnails
import com.star.player.data.model.FolderEntry
import com.star.player.data.model.VideoItem
import com.star.player.shared.formatDuration
import com.star.player.shared.formatSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalFoundationApi::class)
/**
 * صف فيديو واحد. الحالة الجاهزة (مفضلة/جديد/مكان الوقوف) بتيجي من الشاشة الأم،
 * فالصف نفسه ما يقراش قاعدة الحفظ مع كل إعادة رسم.
 */
@Composable
fun VideoRow(
    item: VideoItem,
    isFavorite: Boolean,
    isNew: Boolean,
    resumeMs: Long,
    strings: AppStrings,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onStartOver: () -> Unit,
    onRemove: (() -> Unit)? = null,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onSelect: (() -> Unit)? = null,
    onDetails: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    onMove: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val palette = LocalStarPalette.current
    var thumb by remember(item.uri) { mutableStateOf<Bitmap?>(null) }
    var menuOpen by remember(item.uri) { mutableStateOf(false) }

    LaunchedEffect(item.uri) {
        thumb = withContext(Dispatchers.IO) {
            Thumbnails.load(context.contentResolver, item.uri)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) palette.surfaceVariant else palette.surface
        ),
        border = if (selected) BorderStroke(2.dp, palette.accent) else null,
        shape = RoundedCornerShape(LocalStarCornerRadius.current)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 118.dp, height = 68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val bitmap = thumb
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Filled.Movie,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(32.dp)
                    )
                }

                if (selectionMode) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(4.dp)
                            .size(24.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) palette.accent else Color.Black.copy(alpha = 0.45f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = strings.selectedCount.format(1),
                                tint = palette.onAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (isNew) {
                    Text(
                        strings.newBadge,
                        color = palette.onAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.accent)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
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

                if (resumeMs > 0 && item.durationMs > 0) {
                    LinearProgressIndicator(
                        progress = { (resumeMs.toFloat() / item.durationMs).coerceIn(0f, 1f) },
                        color = palette.accent,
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
                    color = palette.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                val meta = listOf(
                    item.folderPath,
                    formatSize(item.sizeBytes),
                    if (resumeMs > 0) {
                        strings.stoppedAt.format(formatDuration(resumeMs))
                    } else {
                        ""
                    }
                ).filter { it.isNotBlank() }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        meta,
                        color = palette.muted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!selectionMode) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = strings.favorite,
                        tint = if (isFavorite) Color(0xFFFF5A76) else palette.muted
                    )
                }

                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, strings.options, tint = palette.muted)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text(strings.play) },
                            leadingIcon = { Icon(Icons.Filled.PlayArrow, null) },
                            onClick = {
                                menuOpen = false
                                onClick()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(strings.addToPlaylist) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null) },
                            onClick = {
                                menuOpen = false
                                onAddToPlaylist()
                            }
                        )
                        if (resumeMs > 0) {
                            DropdownMenuItem(
                                text = { Text(strings.startOver) },
                                leadingIcon = { Icon(Icons.Filled.RestartAlt, null) },
                                onClick = {
                                    menuOpen = false
                                    onStartOver()
                                }
                            )
                        }
                        if (onSelect != null) {
                            DropdownMenuItem(
                                text = { Text(strings.selectVideo) },
                                leadingIcon = { Icon(Icons.Filled.Check, null) },
                                onClick = {
                                    menuOpen = false
                                    onSelect()
                                }
                            )
                        }
                        if (onDetails != null) {
                            DropdownMenuItem(
                                text = { Text(strings.videoDetails) },
                                leadingIcon = { Icon(Icons.Filled.Info, null) },
                                onClick = {
                                    menuOpen = false
                                    onDetails()
                                }
                            )
                        }
                        if (onMove != null) {
                            DropdownMenuItem(
                                text = { Text(strings.moveToFolder) },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.DriveFileMove, null) },
                                onClick = {
                                    menuOpen = false
                                    onMove()
                                }
                            )
                        }
                        if (onDelete != null) {
                            DropdownMenuItem(
                                text = { Text(strings.delete) },
                                leadingIcon = { Icon(Icons.Filled.Delete, null) },
                                onClick = {
                                    menuOpen = false
                                    onDelete()
                                }
                            )
                        }
                        if (onRemove != null) {
                            DropdownMenuItem(
                                text = { Text(strings.removeFromPlaylist) },
                                leadingIcon = { Icon(Icons.Filled.Delete, null) },
                                onClick = {
                                    menuOpen = false
                                    onRemove()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
/**
 * كارت فيديو في العرض الشبكي: صورة مصغرة عريضة فوق والعنوان تحتها.
 * نفس حالة الصف (مفضلة/جديد/مكان الوقوف/تحديد) بس من غير أزرار وقوائم،
 * فالتشغيل بالدوس والتحديد بالدوس المطول بيشتغلوا زي القائمة بالظبط.
 */
@Composable
fun VideoGridItem(
    item: VideoItem,
    isFavorite: Boolean,
    isNew: Boolean,
    resumeMs: Long,
    strings: AppStrings,
    onClick: () -> Unit,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onSelect: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val palette = LocalStarPalette.current
    var thumb by remember(item.uri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(item.uri) {
        thumb = withContext(Dispatchers.IO) {
            Thumbnails.load(context.contentResolver, item.uri)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick ?: onSelect
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) palette.surfaceVariant else palette.surface
        ),
        border = if (selected) BorderStroke(2.dp, palette.accent) else null,
        shape = RoundedCornerShape(LocalStarCornerRadius.current)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(palette.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val bitmap = thumb
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Filled.Movie,
                        contentDescription = null,
                        tint = palette.muted,
                        modifier = Modifier.size(36.dp)
                    )
                }

                if (selectionMode) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .size(24.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) palette.accent else Color.Black.copy(alpha = 0.45f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = strings.selectedCount.format(1),
                                tint = palette.onAccent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                if (isNew) {
                    Text(
                        strings.newBadge,
                        color = palette.onAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.accent)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (item.durationMs > 0) {
                    Text(
                        formatDuration(item.durationMs),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.7f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }

                if (isFavorite) {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = strings.favorite,
                        tint = Color(0xFFFF5A76),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(18.dp)
                    )
                }

                if (resumeMs > 0 && item.durationMs > 0) {
                    LinearProgressIndicator(
                        progress = { (resumeMs.toFloat() / item.durationMs).coerceIn(0f, 1f) },
                        color = palette.accent,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp)
                    )
                }
            }

            Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                    item.title,
                    color = palette.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    // ارتفاع ثابت لسطرين عشان الكروت اللي جنب بعض تبقى متساوية
                    modifier = Modifier.heightIn(min = 38.dp)
                )
                Spacer(Modifier.height(2.dp))
                val meta = listOf(
                    formatSize(item.sizeBytes),
                    item.folderPath
                ).filter { it.isNotBlank() }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        meta,
                        color = palette.muted,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderRow(
    folder: FolderEntry,
    strings: AppStrings,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val palette = LocalStarPalette.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        shape = RoundedCornerShape(LocalStarCornerRadius.current)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Folder,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(28.dp)
                )
                if (folder.newCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFFF5A76))
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    folder.name,
                    color = palette.text,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val details = buildList {
                    add(strings.videoCount.format(folder.videoCount))
                    if (folder.newCount > 0) add(strings.newCount.format(folder.newCount))
                }.joinToString(" • ")
                Text(details, color = palette.muted, fontSize = 12.sp)
            }

            if (folder.newCount > 0) {
                Text(
                    strings.newBadge,
                    color = palette.onAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.accent)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Spacer(Modifier.width(6.dp))
            }

            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = palette.muted
            )
        }
    }
}
