package com.star.player.data.library

import android.app.RecoverableSecurityException
import android.content.ContentValues
import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import com.star.player.data.model.VideoItem
import com.star.player.data.model.normalizeFolderPath

enum class FileConsentAction {
    /** أندرويد نفسه حذف الملفات بعد موافقة المستخدم. */
    DELETE_REQUEST,

    /** الموافقة فتحت صلاحية الحذف، ولسه لازم ننفذ الحذف بنفسنا. */
    RECOVERABLE_DELETE,

    /** الموافقة فتحت صلاحية الكتابة، ولسه لازم ننفذ النقل بنفسنا. */
    WRITE_REQUEST,

    /** موافقة كتابة لعنصر واحد على أندرويد 10. */
    RECOVERABLE_WRITE
}

data class FileOperationResult(
    val successUris: Set<String> = emptySet(),
    val failedUris: Set<String> = emptySet(),
    val skippedUris: Set<String> = emptySet(),
    val consentIntentSender: IntentSender? = null,
    val consentAction: FileConsentAction? = null,
    val consentUris: Set<String> = emptySet(),
    val deferredUris: Set<String> = emptySet()
) {
    val needsConsent: Boolean
        get() = consentIntentSender != null && consentAction != null
}

/**
 * حذف ونقل ملفات الفيديو الفعلية.
 *
 * فيديوهات MediaStore على أندرويد 11+ تحتاج موافقة نظام صريحة للحذف أو الكتابة
 * لو التطبيق مش مالك الملف، فالدوال دي ترجع IntentSender للواجهة تعرضه بدل ما تفشل بصمت.
 */
object MediaFileActions {

    fun isMediaStoreVideo(uriString: String): Boolean {
        val uri = Uri.parse(uriString)
        return uri.scheme == "content" && uri.authority == MediaStore.AUTHORITY
    }

    fun canMove(item: VideoItem): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && isMediaStoreVideo(item.uri)

    fun deleteVideos(
        context: Context,
        items: List<VideoItem>,
        alreadyGrantedUris: Set<String> = emptySet()
    ): FileOperationResult {
        val uniqueItems = items.distinctBy { it.uri }
        val mediaItems = uniqueItems.filter { isMediaStoreVideo(it.uri) }
        val otherItems = uniqueItems.filterNot { isMediaStoreVideo(it.uri) }

        // أندرويد 11+: نافذة موافقة واحدة لحذف كل فيديوهات MediaStore المحددة.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && mediaItems.isNotEmpty()) {
            return try {
                val sender = MediaStore.createDeleteRequest(
                    context.contentResolver,
                    mediaItems.map { Uri.parse(it.uri) }
                ).intentSender
                FileOperationResult(
                    consentIntentSender = sender,
                    consentAction = FileConsentAction.DELETE_REQUEST,
                    consentUris = mediaItems.mapTo(mutableSetOf()) { it.uri },
                    deferredUris = otherItems.mapTo(mutableSetOf()) { it.uri }
                )
            } catch (e: Exception) {
                FileOperationResult(
                    failedUris = uniqueItems.mapTo(mutableSetOf()) { it.uri }
                )
            }
        }

        val success = mutableSetOf<String>()
        val failed = mutableSetOf<String>()

        for ((index, item) in uniqueItems.withIndex()) {
            try {
                if (deleteOne(context, item)) {
                    success.add(item.uri)
                } else {
                    failed.add(item.uri)
                }
            } catch (e: SecurityException) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    e is RecoverableSecurityException &&
                    item.uri !in alreadyGrantedUris
                ) {
                    return FileOperationResult(
                        successUris = success,
                        failedUris = failed,
                        consentIntentSender = e.userAction.actionIntent.intentSender,
                        consentAction = FileConsentAction.RECOVERABLE_DELETE,
                        consentUris = setOf(item.uri),
                        deferredUris = uniqueItems.drop(index + 1)
                            .mapTo(mutableSetOf()) { it.uri }
                    )
                }
                failed.add(item.uri)
            } catch (e: Exception) {
                failed.add(item.uri)
            }
        }

        return FileOperationResult(successUris = success, failedUris = failed)
    }

    fun moveVideos(
        context: Context,
        items: List<VideoItem>,
        destinationFolder: String,
        alreadyGrantedUris: Set<String> = emptySet(),
        useConsentRequest: Boolean = true
    ): FileOperationResult {
        val destination = normalizeFolderPath(destinationFolder)
        val uniqueItems = items.distinctBy { it.uri }
        val skipped = uniqueItems
            .filter { it.folderPath == destination }
            .mapTo(mutableSetOf()) { it.uri }
        val movableItems = uniqueItems.filter { it.uri !in skipped && canMove(it) }
        val failed = uniqueItems
            .filter { it.uri !in skipped && !canMove(it) }
            .mapTo(mutableSetOf()) { it.uri }

        if (movableItems.isEmpty()) {
            return FileOperationResult(failedUris = failed, skippedUris = skipped)
        }

        // أندرويد 11+: موافقة كتابة واحدة لكل الملفات قبل تعديل RELATIVE_PATH.
        if (useConsentRequest && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return try {
                val sender = MediaStore.createWriteRequest(
                    context.contentResolver,
                    movableItems.map { Uri.parse(it.uri) }
                ).intentSender
                FileOperationResult(
                    failedUris = failed,
                    skippedUris = skipped,
                    consentIntentSender = sender,
                    consentAction = FileConsentAction.WRITE_REQUEST,
                    consentUris = movableItems.mapTo(mutableSetOf()) { it.uri }
                )
            } catch (e: Exception) {
                FileOperationResult(
                    failedUris = failed + movableItems.map { it.uri },
                    skippedUris = skipped
                )
            }
        }

        val success = mutableSetOf<String>()

        for ((index, item) in movableItems.withIndex()) {
            try {
                if (moveOne(context, item, destination)) {
                    success.add(item.uri)
                } else {
                    failed.add(item.uri)
                }
            } catch (e: SecurityException) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    e is RecoverableSecurityException &&
                    item.uri !in alreadyGrantedUris
                ) {
                    return FileOperationResult(
                        successUris = success,
                        failedUris = failed,
                        skippedUris = skipped,
                        consentIntentSender = e.userAction.actionIntent.intentSender,
                        consentAction = FileConsentAction.RECOVERABLE_WRITE,
                        consentUris = setOf(item.uri),
                        deferredUris = movableItems.drop(index + 1)
                            .mapTo(mutableSetOf()) { it.uri }
                    )
                }
                failed.add(item.uri)
            } catch (e: Exception) {
                failed.add(item.uri)
            }
        }

        return FileOperationResult(
            successUris = success,
            failedUris = failed,
            skippedUris = skipped
        )
    }

    private fun deleteOne(context: Context, item: VideoItem): Boolean {
        val uri = Uri.parse(item.uri)
        return when {
            isMediaStoreVideo(item.uri) ->
                context.contentResolver.delete(uri, null, null) > 0

            DocumentsContract.isDocumentUri(context, uri) ->
                DocumentsContract.deleteDocument(context.contentResolver, uri)

            else -> false
        }
    }

    private fun moveOne(context: Context, item: VideoItem, destination: String): Boolean {
        if (!canMove(item)) return false
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.RELATIVE_PATH, "$destination/")
        }
        return context.contentResolver.update(Uri.parse(item.uri), values, null, null) > 0
    }
}
