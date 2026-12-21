package com.star.player.core.localization

import androidx.compose.runtime.staticCompositionLocalOf
import com.star.player.core.settings.AppLanguage

/**
 * كل نصوص الواجهة في مكان واحد. العربية هنا عامية مصرية مقصودة،
 * مش ترجمة حرفية من الإنجليزية أو العربية الفصحى.
 *
 * النصوص متقسمة مجموعات صغيرة قصداً: لو كلها في constructor واحد
 * عدد الباراميترات بيعدي حد الـ DEX (255)، وR8 بيطلع bytecode
 * الموبايل يرفضه بـ VerifyError والتطبيق يكراش أول ما يفتح.
 * ما تجمعهاش في كلاس واحد تاني، وزود أي نص جديد جوه مجموعة.
 */
class AppStringsPart1(
    val library: String,
    val favorites: String,
    val playlists: String,
    val history: String,
    val settings: String,
    val allVideos: String,
    val folders: String,
    val home: String,
    val searchHint: String,
    val sort: String,
    val sortNewest: String,
    val sortName: String,
    val sortDuration: String,
    val sortSize: String,
    val sortRecentlyWatched: String,
    val playFromLink: String,
    val openFile: String,
    val refresh: String,
    val loadingVideos: String,
    val permissionTitle: String,
    val permissionBody: String,
    val allowAccess: String,
    val openAppSettings: String,
    val permissionDeniedBody: String,
    val noVideoWithName: String,
    val noVideos: String,
    val newBadge: String,
    val markAllWatched: String,
    val videoCount: String,
    val newCount: String,
    val folderEmpty: String,
    val favoritesEmpty: String,
    val newPlaylist: String,
    val playAll: String,
    val playlistEmpty: String,
    val noPlaylists: String,
    val playlistName: String,
    val create: String,
    val cancel: String,
    val close: String,
    val addToPlaylist: String,
    val noPlaylistsYet: String,
    val removeFromPlaylist: String,
    val play: String,
    val favorite: String
)

class AppStringsPart2(
    val options: String,
    val startOver: String,
    val stoppedAt: String,
    val lastWatched: String,
    val clearHistory: String,
    val historyEmpty: String,
    val back: String,
    val deletePlaylist: String,
    val linkTitle: String,
    val linkBody: String,
    val videoFromLink: String,
    val video: String,
    val appearance: String,
    val appearanceHint: String,
    val themeSystem: String,
    val themeLight: String,
    val themeDark: String,
    val language: String,
    val arabicEgyptian: String,
    val english: String,
    val font: String,
    val fontDefault: String,
    val fontNotoSans: String,
    val fontKufi: String,
    val fontNaskh: String,
    val fontNastaliq: String,
    val fontMono: String,
    val fontWeight: String,
    val fontWeightAuto: String,
    val fontWeightLight: String,
    val fontWeightRegular: String,
    val fontWeightMedium: String,
    val fontWeightSemiBold: String,
    val fontWeightBold: String,
    val fontWeightExtraBold: String,
    val fontSize: String,
    val fontPreview: String,
    val playerSettings: String,
    val seekSeconds: String,
    val seconds: String,
    val normalSpeed: String,
    val normalSpeedHint: String,
    val holdSpeed: String,
    val holdSpeedHint: String,
    val holdSpeedActive: String
)

class AppStringsPart3(
    val orientation: String,
    val orientationAuto: String,
    val orientationPortrait: String,
    val orientationLandscape: String,
    val orientationHint: String,
    val imageSettings: String,
    val imageHint: String,
    val resetImage: String,
    val brightness: String,
    val contrast: String,
    val saturation: String,
    val warmth: String,
    val tint: String,
    val pip: String,
    val lockScreen: String,
    val unlockScreen: String,
    val moreOptions: String,
    val previous: String,
    val next: String,
    val pause: String,
    val rotateScreen: String,
    val portrait: String,
    val landscape: String,
    val speedTitle: String,
    val subtitlesAndAudio: String,
    val aspect: String,
    val externalSubtitle: String,
    val screenLocked: String,
    val volume: String,
    val screenBrightness: String,
    val seekForward: String,
    val seekBack: String,
    val resumedFrom: String,
    val sleepStopped: String,
    val subtitleLoaded: String,
    val playerError: String,
    val errorUnsupportedFormat: String,
    val errorUnknownContainer: String,
    val errorMalformedContainer: String,
    val errorUnsupportedCodec: String,
    val errorNetwork: String,
    val errorFileNotFound: String,
    val errorNoPermission: String,
    val errorDrm: String,
    val retry: String
)

class AppStringsPart4(
    val setPointA: String,
    val setPointB: String,
    val cancelAb: String,
    val pointASet: String,
    val abWillRepeat: String,
    val abInvalid: String,
    val sleepTimer: String,
    val off: String,
    val minutesShort: String,
    val sleepCancelled: String,
    val sleepWillStop: String,
    val aspectFit: String,
    val aspectFill: String,
    val aspectZoom: String,
    val audioTrack: String,
    val noSeparateAudio: String,
    val subtitles: String,
    val disableSubtitles: String,
    val noEmbeddedSubtitles: String,
    val loadSubtitleFile: String,
    val serviceError: String,
    val playbackProblem: String,
    val selectedCount: String,
    val selectAll: String,
    val clearSelection: String,
    val selectVideo: String,
    val videoDetails: String,
    val details: String,
    val deleteVideos: String,
    val deleteVideosTitle: String,
    val deleteVideosBody: String,
    val delete: String,
    val moveVideos: String,
    val moveToFolder: String,
    val destinationFolder: String,
    val destinationHint: String,
    val existingFolders: String,
    val move: String,
    val totalSize: String,
    val totalDuration: String,
    val fileName: String,
    val folder: String,
    val duration: String,
    val size: String,
    val resolution: String
)

class AppStringsPart5(
    val dateAdded: String,
    val location: String,
    val unknown: String,
    val deletedCount: String,
    val movedCount: String,
    val someItemsFailed: String,
    val deleteUnsupported: String,
    val moveUnsupported: String,
    val invalidFolder: String,
    val operationCancelled: String,
    val longPressHint: String,
    val updates: String,
    val currentVersion: String,
    val checkForUpdates: String,
    val checkingForUpdates: String,
    val autoCheckUpdates: String,
    val autoCheckUpdatesHint: String,
    val updateAvailableTitle: String,
    val updateAvailableBody: String,
    val updateNow: String,
    val later: String,
    val latestVersionTitle: String,
    val latestVersionBody: String,
    val updateCheckFailed: String,
    val updateNotConfigured: String,
    val downloadingUpdate: String,
    val downloadProgress: String,
    val updateDownloadFailed: String,
    val updateNetworkFailed: String,
    val updateShaMismatch: String,
    val updateVersionMismatch: String,
    val updateSignatureMismatch: String,
    val updateStorageFailed: String,
    val installPermissionTitle: String,
    val installPermissionBody: String,
    val openInstallSettings: String,
    val installUpdate: String,
    val updateReadyTitle: String,
    val updateReadyBody: String,
    val done: String,
    val subtitleSync: String,
    val subtitleDelay: String,
    val subtitleEarlier: String,
    val subtitleLater: String,
    val subtitleDelayReset: String
)

class AppStringsPart6(
    val subtitleSize: String,
    val subtitleColor: String,
    val subtitleBackground: String,
    val backgroundNone: String,
    val backgroundTranslucent: String,
    val backgroundBlack: String,
    val colorWhite: String,
    val colorYellow: String,
    val colorCyan: String,
    val colorGreen: String,
    val subtitleSyncHint: String,
    val bookmarks: String,
    val addBookmark: String,
    val bookmarkName: String,
    val noBookmarks: String,
    val bookmarkAdded: String,
    val repeatOff: String,
    val repeatAll: String,
    val repeatOne: String,
    val shuffleOn: String,
    val shuffleOff: String,
    val openInOtherPlayer: String,
    val noOtherPlayer: String,
    val screenshot: String,
    val screenshotSaved: String,
    val screenshotFailed: String,
    val gridView: String,
    val listView: String,
    val zoomReset: String,
    val deleteBookmark: String,
    val backgroundPlayback: String,
    val backgroundPlaybackHint: String,
    val appTheme: String,
    val appThemeHint: String,
    val themeStar: String,
    val themeOcean: String,
    val themeForest: String,
    val themeRose: String,
    val themeViolet: String,
    val themeMono: String,
    val accentColor: String,
    val accentThemeDefault: String,
    val cornerRadius: String,
    val cornerSharp: String,
    val cornerSoft: String,
    val cornerRound: String,
    val cornerExtraRound: String,
    val controlsHideAfter: String,
    val neverHide: String,
    val secondsShort: String,
    val swipeSeekAmount: String,
    val swipeSeekHint: String,
    val gestureHorizontalSeek: String,
    val gestureVertical: String,
    val doubleTapCenter: String,
    val systemBarsWithControls: String,
    val systemBarsHint: String,
    val animations: String,
    val animationsHint: String,
    val customize: String,
    val defaultPlaybackSpeed: String,
    val subtitleSettings: String,
    val aspectDefault: String,
    val repeatDefault: String,
    val shuffleDefault: String,
    val playbackSection: String,
    val gesturesSection: String,
    val themeModeLabel: String
)

class AppStrings(
    private val part1: AppStringsPart1,
    private val part2: AppStringsPart2,
    private val part3: AppStringsPart3,
    private val part4: AppStringsPart4,
    private val part5: AppStringsPart5,
    private val part6: AppStringsPart6
) {
    val library: String get() = part1.library
    val favorites: String get() = part1.favorites
    val playlists: String get() = part1.playlists
    val history: String get() = part1.history
    val settings: String get() = part1.settings
    val allVideos: String get() = part1.allVideos
    val folders: String get() = part1.folders
    val home: String get() = part1.home
    val searchHint: String get() = part1.searchHint
    val sort: String get() = part1.sort
    val sortNewest: String get() = part1.sortNewest
    val sortName: String get() = part1.sortName
    val sortDuration: String get() = part1.sortDuration
    val sortSize: String get() = part1.sortSize
    val sortRecentlyWatched: String get() = part1.sortRecentlyWatched
    val playFromLink: String get() = part1.playFromLink
    val openFile: String get() = part1.openFile
    val refresh: String get() = part1.refresh
    val loadingVideos: String get() = part1.loadingVideos
    val permissionTitle: String get() = part1.permissionTitle
    val permissionBody: String get() = part1.permissionBody
    val allowAccess: String get() = part1.allowAccess
    val openAppSettings: String get() = part1.openAppSettings
    val permissionDeniedBody: String get() = part1.permissionDeniedBody
    val noVideoWithName: String get() = part1.noVideoWithName
    val noVideos: String get() = part1.noVideos
    val newBadge: String get() = part1.newBadge
    val markAllWatched: String get() = part1.markAllWatched
    val videoCount: String get() = part1.videoCount
    val newCount: String get() = part1.newCount
    val folderEmpty: String get() = part1.folderEmpty
    val favoritesEmpty: String get() = part1.favoritesEmpty
    val newPlaylist: String get() = part1.newPlaylist
    val playAll: String get() = part1.playAll
    val playlistEmpty: String get() = part1.playlistEmpty
    val noPlaylists: String get() = part1.noPlaylists
    val playlistName: String get() = part1.playlistName
    val create: String get() = part1.create
    val cancel: String get() = part1.cancel
    val close: String get() = part1.close
    val addToPlaylist: String get() = part1.addToPlaylist
    val noPlaylistsYet: String get() = part1.noPlaylistsYet
    val removeFromPlaylist: String get() = part1.removeFromPlaylist
    val play: String get() = part1.play
    val favorite: String get() = part1.favorite
    val options: String get() = part2.options
    val startOver: String get() = part2.startOver
    val stoppedAt: String get() = part2.stoppedAt
    val lastWatched: String get() = part2.lastWatched
    val clearHistory: String get() = part2.clearHistory
    val historyEmpty: String get() = part2.historyEmpty
    val back: String get() = part2.back
    val deletePlaylist: String get() = part2.deletePlaylist
    val linkTitle: String get() = part2.linkTitle
    val linkBody: String get() = part2.linkBody
    val videoFromLink: String get() = part2.videoFromLink
    val video: String get() = part2.video
    val appearance: String get() = part2.appearance
    val appearanceHint: String get() = part2.appearanceHint
    val themeSystem: String get() = part2.themeSystem
    val themeLight: String get() = part2.themeLight
    val themeDark: String get() = part2.themeDark
    val language: String get() = part2.language
    val arabicEgyptian: String get() = part2.arabicEgyptian
    val english: String get() = part2.english
    val font: String get() = part2.font
    val fontDefault: String get() = part2.fontDefault
    val fontNotoSans: String get() = part2.fontNotoSans
    val fontKufi: String get() = part2.fontKufi
    val fontNaskh: String get() = part2.fontNaskh
    val fontNastaliq: String get() = part2.fontNastaliq
    val fontMono: String get() = part2.fontMono
    val fontWeight: String get() = part2.fontWeight
    val fontWeightAuto: String get() = part2.fontWeightAuto
    val fontWeightLight: String get() = part2.fontWeightLight
    val fontWeightRegular: String get() = part2.fontWeightRegular
    val fontWeightMedium: String get() = part2.fontWeightMedium
    val fontWeightSemiBold: String get() = part2.fontWeightSemiBold
    val fontWeightBold: String get() = part2.fontWeightBold
    val fontWeightExtraBold: String get() = part2.fontWeightExtraBold
    val fontSize: String get() = part2.fontSize
    val fontPreview: String get() = part2.fontPreview
    val playerSettings: String get() = part2.playerSettings
    val seekSeconds: String get() = part2.seekSeconds
    val seconds: String get() = part2.seconds
    val normalSpeed: String get() = part2.normalSpeed
    val normalSpeedHint: String get() = part2.normalSpeedHint
    val holdSpeed: String get() = part2.holdSpeed
    val holdSpeedHint: String get() = part2.holdSpeedHint
    val holdSpeedActive: String get() = part2.holdSpeedActive
    val orientation: String get() = part3.orientation
    val orientationAuto: String get() = part3.orientationAuto
    val orientationPortrait: String get() = part3.orientationPortrait
    val orientationLandscape: String get() = part3.orientationLandscape
    val orientationHint: String get() = part3.orientationHint
    val imageSettings: String get() = part3.imageSettings
    val imageHint: String get() = part3.imageHint
    val resetImage: String get() = part3.resetImage
    val brightness: String get() = part3.brightness
    val contrast: String get() = part3.contrast
    val saturation: String get() = part3.saturation
    val warmth: String get() = part3.warmth
    val tint: String get() = part3.tint
    val pip: String get() = part3.pip
    val lockScreen: String get() = part3.lockScreen
    val unlockScreen: String get() = part3.unlockScreen
    val moreOptions: String get() = part3.moreOptions
    val previous: String get() = part3.previous
    val next: String get() = part3.next
    val pause: String get() = part3.pause
    val rotateScreen: String get() = part3.rotateScreen
    val portrait: String get() = part3.portrait
    val landscape: String get() = part3.landscape
    val speedTitle: String get() = part3.speedTitle
    val subtitlesAndAudio: String get() = part3.subtitlesAndAudio
    val aspect: String get() = part3.aspect
    val externalSubtitle: String get() = part3.externalSubtitle
    val screenLocked: String get() = part3.screenLocked
    val volume: String get() = part3.volume
    val screenBrightness: String get() = part3.screenBrightness
    val seekForward: String get() = part3.seekForward
    val seekBack: String get() = part3.seekBack
    val resumedFrom: String get() = part3.resumedFrom
    val sleepStopped: String get() = part3.sleepStopped
    val subtitleLoaded: String get() = part3.subtitleLoaded
    val playerError: String get() = part3.playerError
    val errorUnsupportedFormat: String get() = part3.errorUnsupportedFormat
    val errorUnknownContainer: String get() = part3.errorUnknownContainer
    val errorMalformedContainer: String get() = part3.errorMalformedContainer
    val errorUnsupportedCodec: String get() = part3.errorUnsupportedCodec
    val errorNetwork: String get() = part3.errorNetwork
    val errorFileNotFound: String get() = part3.errorFileNotFound
    val errorNoPermission: String get() = part3.errorNoPermission
    val errorDrm: String get() = part3.errorDrm
    val retry: String get() = part3.retry
    val setPointA: String get() = part4.setPointA
    val setPointB: String get() = part4.setPointB
    val cancelAb: String get() = part4.cancelAb
    val pointASet: String get() = part4.pointASet
    val abWillRepeat: String get() = part4.abWillRepeat
    val abInvalid: String get() = part4.abInvalid
    val sleepTimer: String get() = part4.sleepTimer
    val off: String get() = part4.off
    val minutesShort: String get() = part4.minutesShort
    val sleepCancelled: String get() = part4.sleepCancelled
    val sleepWillStop: String get() = part4.sleepWillStop
    val aspectFit: String get() = part4.aspectFit
    val aspectFill: String get() = part4.aspectFill
    val aspectZoom: String get() = part4.aspectZoom
    val audioTrack: String get() = part4.audioTrack
    val noSeparateAudio: String get() = part4.noSeparateAudio
    val subtitles: String get() = part4.subtitles
    val disableSubtitles: String get() = part4.disableSubtitles
    val noEmbeddedSubtitles: String get() = part4.noEmbeddedSubtitles
    val loadSubtitleFile: String get() = part4.loadSubtitleFile
    val serviceError: String get() = part4.serviceError
    val playbackProblem: String get() = part4.playbackProblem
    val selectedCount: String get() = part4.selectedCount
    val selectAll: String get() = part4.selectAll
    val clearSelection: String get() = part4.clearSelection
    val selectVideo: String get() = part4.selectVideo
    val videoDetails: String get() = part4.videoDetails
    val details: String get() = part4.details
    val deleteVideos: String get() = part4.deleteVideos
    val deleteVideosTitle: String get() = part4.deleteVideosTitle
    val deleteVideosBody: String get() = part4.deleteVideosBody
    val delete: String get() = part4.delete
    val moveVideos: String get() = part4.moveVideos
    val moveToFolder: String get() = part4.moveToFolder
    val destinationFolder: String get() = part4.destinationFolder
    val destinationHint: String get() = part4.destinationHint
    val existingFolders: String get() = part4.existingFolders
    val move: String get() = part4.move
    val totalSize: String get() = part4.totalSize
    val totalDuration: String get() = part4.totalDuration
    val fileName: String get() = part4.fileName
    val folder: String get() = part4.folder
    val duration: String get() = part4.duration
    val size: String get() = part4.size
    val resolution: String get() = part4.resolution
    val dateAdded: String get() = part5.dateAdded
    val location: String get() = part5.location
    val unknown: String get() = part5.unknown
    val deletedCount: String get() = part5.deletedCount
    val movedCount: String get() = part5.movedCount
    val someItemsFailed: String get() = part5.someItemsFailed
    val deleteUnsupported: String get() = part5.deleteUnsupported
    val moveUnsupported: String get() = part5.moveUnsupported
    val invalidFolder: String get() = part5.invalidFolder
    val operationCancelled: String get() = part5.operationCancelled
    val longPressHint: String get() = part5.longPressHint
    val updates: String get() = part5.updates
    val currentVersion: String get() = part5.currentVersion
    val checkForUpdates: String get() = part5.checkForUpdates
    val checkingForUpdates: String get() = part5.checkingForUpdates
    val autoCheckUpdates: String get() = part5.autoCheckUpdates
    val autoCheckUpdatesHint: String get() = part5.autoCheckUpdatesHint
    val updateAvailableTitle: String get() = part5.updateAvailableTitle
    val updateAvailableBody: String get() = part5.updateAvailableBody
    val updateNow: String get() = part5.updateNow
    val later: String get() = part5.later
    val latestVersionTitle: String get() = part5.latestVersionTitle
    val latestVersionBody: String get() = part5.latestVersionBody
    val updateCheckFailed: String get() = part5.updateCheckFailed
    val updateNotConfigured: String get() = part5.updateNotConfigured
    val downloadingUpdate: String get() = part5.downloadingUpdate
    val downloadProgress: String get() = part5.downloadProgress
    val updateDownloadFailed: String get() = part5.updateDownloadFailed
    val updateNetworkFailed: String get() = part5.updateNetworkFailed
    val updateShaMismatch: String get() = part5.updateShaMismatch
    val updateVersionMismatch: String get() = part5.updateVersionMismatch
    val updateSignatureMismatch: String get() = part5.updateSignatureMismatch
    val updateStorageFailed: String get() = part5.updateStorageFailed
    val installPermissionTitle: String get() = part5.installPermissionTitle
    val installPermissionBody: String get() = part5.installPermissionBody
    val openInstallSettings: String get() = part5.openInstallSettings
    val installUpdate: String get() = part5.installUpdate
    val updateReadyTitle: String get() = part5.updateReadyTitle
    val updateReadyBody: String get() = part5.updateReadyBody
    val done: String get() = part5.done
    val subtitleSync: String get() = part5.subtitleSync
    val subtitleDelay: String get() = part5.subtitleDelay
    val subtitleEarlier: String get() = part5.subtitleEarlier
    val subtitleLater: String get() = part5.subtitleLater
    val subtitleDelayReset: String get() = part5.subtitleDelayReset
    val subtitleSize: String get() = part6.subtitleSize
    val subtitleColor: String get() = part6.subtitleColor
    val subtitleBackground: String get() = part6.subtitleBackground
    val backgroundNone: String get() = part6.backgroundNone
    val backgroundTranslucent: String get() = part6.backgroundTranslucent
    val backgroundBlack: String get() = part6.backgroundBlack
    val colorWhite: String get() = part6.colorWhite
    val colorYellow: String get() = part6.colorYellow
    val colorCyan: String get() = part6.colorCyan
    val colorGreen: String get() = part6.colorGreen
    val subtitleSyncHint: String get() = part6.subtitleSyncHint
    val bookmarks: String get() = part6.bookmarks
    val addBookmark: String get() = part6.addBookmark
    val bookmarkName: String get() = part6.bookmarkName
    val noBookmarks: String get() = part6.noBookmarks
    val bookmarkAdded: String get() = part6.bookmarkAdded
    val repeatOff: String get() = part6.repeatOff
    val repeatAll: String get() = part6.repeatAll
    val repeatOne: String get() = part6.repeatOne
    val shuffleOn: String get() = part6.shuffleOn
    val shuffleOff: String get() = part6.shuffleOff
    val openInOtherPlayer: String get() = part6.openInOtherPlayer
    val noOtherPlayer: String get() = part6.noOtherPlayer
    val screenshot: String get() = part6.screenshot
    val screenshotSaved: String get() = part6.screenshotSaved
    val screenshotFailed: String get() = part6.screenshotFailed
    val gridView: String get() = part6.gridView
    val listView: String get() = part6.listView
    val zoomReset: String get() = part6.zoomReset
    val deleteBookmark: String get() = part6.deleteBookmark
    val backgroundPlayback: String get() = part6.backgroundPlayback
    val backgroundPlaybackHint: String get() = part6.backgroundPlaybackHint
    val appTheme: String get() = part6.appTheme
    val appThemeHint: String get() = part6.appThemeHint
    val themeStar: String get() = part6.themeStar
    val themeOcean: String get() = part6.themeOcean
    val themeForest: String get() = part6.themeForest
    val themeRose: String get() = part6.themeRose
    val themeViolet: String get() = part6.themeViolet
    val themeMono: String get() = part6.themeMono
    val accentColor: String get() = part6.accentColor
    val accentThemeDefault: String get() = part6.accentThemeDefault
    val cornerRadius: String get() = part6.cornerRadius
    val cornerSharp: String get() = part6.cornerSharp
    val cornerSoft: String get() = part6.cornerSoft
    val cornerRound: String get() = part6.cornerRound
    val cornerExtraRound: String get() = part6.cornerExtraRound
    val controlsHideAfter: String get() = part6.controlsHideAfter
    val neverHide: String get() = part6.neverHide
    val secondsShort: String get() = part6.secondsShort
    val swipeSeekAmount: String get() = part6.swipeSeekAmount
    val swipeSeekHint: String get() = part6.swipeSeekHint
    val gestureHorizontalSeek: String get() = part6.gestureHorizontalSeek
    val gestureVertical: String get() = part6.gestureVertical
    val doubleTapCenter: String get() = part6.doubleTapCenter
    val systemBarsWithControls: String get() = part6.systemBarsWithControls
    val systemBarsHint: String get() = part6.systemBarsHint
    val animations: String get() = part6.animations
    val animationsHint: String get() = part6.animationsHint
    val customize: String get() = part6.customize
    val defaultPlaybackSpeed: String get() = part6.defaultPlaybackSpeed
    val subtitleSettings: String get() = part6.subtitleSettings
    val aspectDefault: String get() = part6.aspectDefault
    val repeatDefault: String get() = part6.repeatDefault
    val shuffleDefault: String get() = part6.shuffleDefault
    val playbackSection: String get() = part6.playbackSection
    val gesturesSection: String get() = part6.gesturesSection
    val themeModeLabel: String get() = part6.themeModeLabel
}

val ArabicStrings = AppStrings(
    AppStringsPart1(
        library = "المكتبة",
        favorites = "المفضلة",
        playlists = "القوائم",
        history = "السجل",
        settings = "الإعدادات",
        allVideos = "كل الفيديوهات",
        folders = "المجلدات",
        home = "الرئيسية",
        searchHint = "دوّر على فيديو...",
        sort = "الترتيب",
        sortNewest = "الأحدث",
        sortName = "الاسم",
        sortDuration = "المدة",
        sortSize = "الحجم",
        sortRecentlyWatched = "آخر مشاهدة",
        playFromLink = "تشغيل من رابط",
        openFile = "فتح ملف",
        refresh = "تحديث المكتبة",
        loadingVideos = "بنجيب فيديوهاتك...",
        permissionTitle = "محتاجين صلاحية الوصول للفيديوهات",
        permissionBody = "من غيرها مش هنقدر نعرض فيديوهات موبايلك. تقدر برضه تفتح ملف بنفسك أو تشغّل من رابط من فوق.",
        allowAccess = "اسمح بالوصول",
        openAppSettings = "افتح إعدادات التطبيق",
        permissionDeniedBody = "الصلاحية مقفولة من إعدادات الجهاز. افتح إعدادات التطبيق وفعّل صلاحية الفيديوهات، أو كمّل عادي وافتح ملف بنفسك أو شغّل من رابط.",
        noVideoWithName = "مفيش فيديو بالاسم ده",
        noVideos = "مفيش فيديوهات على الجهاز",
        newBadge = "جديد",
        markAllWatched = "تحديد الكل كمشاهد",
        videoCount = "%d فيديو",
        newCount = "%d جديد",
        folderEmpty = "المجلد ده فاضي",
        favoritesEmpty = "لسه مفيش مفضلة — دوس القلب على أي فيديو",
        newPlaylist = "قائمة جديدة",
        playAll = "شغّل الكل",
        playlistEmpty = "القائمة فاضية — ضيف فيديوهات من المكتبة",
        noPlaylists = "لسه معملتش قوائم تشغيل",
        playlistName = "اسم القائمة",
        create = "إنشاء",
        cancel = "إلغاء",
        close = "إغلاق",
        addToPlaylist = "إضافة لقائمة تشغيل",
        noPlaylistsYet = "مفيش قوائم لسه — اعمل واحدة الأول من تبويب القوائم",
        removeFromPlaylist = "إزالة من القائمة",
        play = "تشغيل",
        favorite = "مفضلة"
    ),
    AppStringsPart2(
        options = "خيارات",
        startOver = "ابدأ من الأول",
        stoppedAt = "وقفت عند %s",
        lastWatched = "آخر ما شفت",
        clearHistory = "مسح السجل",
        historyEmpty = "لسه مشفتش حاجة",
        back = "رجوع",
        deletePlaylist = "حذف القائمة",
        linkTitle = "تشغيل من رابط",
        linkBody = "الصق رابط فيديو مباشر (MP4 أو HLS أو DASH)",
        videoFromLink = "فيديو من رابط",
        video = "فيديو",
        appearance = "الشكل",
        appearanceHint = "اختار شكل التطبيق اللي يريح عينك.",
        themeSystem = "حسب الجهاز",
        themeLight = "فاتح",
        themeDark = "غامق",
        language = "اللغة",
        arabicEgyptian = "عربي مصري",
        english = "English",
        font = "الخط",
        fontDefault = "الافتراضي",
        fontNotoSans = "عصري واضح",
        fontKufi = "كوفي هندسي",
        fontNaskh = "نسخ كلاسيك",
        fontNastaliq = "نستعليق مزخرف",
        fontMono = "ثابت العرض",
        fontWeight = "سمك الخط",
        fontWeightAuto = "تلقائي",
        fontWeightLight = "خفيف",
        fontWeightRegular = "عادي",
        fontWeightMedium = "متوسط",
        fontWeightSemiBold = "نص تقيل",
        fontWeightBold = "تقيل",
        fontWeightExtraBold = "تقيل قوي",
        fontSize = "حجم الخط",
        fontPreview = "كده شكل الخط هيبان في التطبيق",
        playerSettings = "إعدادات المشغل",
        seekSeconds = "ثواني التقديم والتأخير",
        seconds = "%d ثانية",
        normalSpeed = "سرعة التشغيل العادية",
        normalSpeedHint = "دي السرعة اللي الفيديو هيمشي بيها على طول لحد ما تغيّرها.",
        holdSpeed = "سرعة الضغط المطوّل",
        holdSpeedHint = "افضل دايس على الفيديو عشان يمشي بالسرعة دي، وأول ما تشيل صباعك هيرجع لسرعته العادية.",
        holdSpeedActive = "سرعة مؤقتة"
    ),
    AppStringsPart3(
        orientation = "اتجاه الشاشة الافتراضي",
        orientationAuto = "حسب الفيديو",
        orientationPortrait = "رأسي دايماً",
        orientationLandscape = "أفقي دايماً",
        orientationHint = "في الوضع التلقائي التطبيق بيقرأ أبعاد الفيديو نفسه: الأفقي يفتح أفقي، والرأسي يفتح رأسي. وتقدر تلف الشاشة يدوياً من زرار التدوير جوه المشغل.",
        imageSettings = "شكل الصورة",
        imageHint = "التعديلات دي بتتحفظ وبتتطبق على الفيديو وانت بتتفرج.",
        resetImage = "رجّع الصورة زي ما كانت",
        brightness = "الإضاءة",
        contrast = "التباين",
        saturation = "تشبع الألوان",
        warmth = "حرارة اللون",
        tint = "درجة اللون",
        pip = "نافذة عايمة PiP",
        lockScreen = "قفل الشاشة",
        unlockScreen = "فتح القفل",
        moreOptions = "خيارات أكتر",
        previous = "السابق",
        next = "التالي",
        pause = "إيقاف",
        rotateScreen = "تدوير الشاشة",
        portrait = "رأسي",
        landscape = "أفقي",
        speedTitle = "سرعة التشغيل",
        subtitlesAndAudio = "الترجمة والصوت",
        aspect = "أبعاد العرض",
        externalSubtitle = "ملف ترجمة خارجي",
        screenLocked = "الشاشة مقفولة — دوس القفل للفتح",
        volume = "الصوت %d%%",
        screenBrightness = "إضاءة الشاشة %d%%",
        seekForward = "قدّام %s",
        seekBack = "ورا %s",
        resumedFrom = "كملنا من %s",
        sleepStopped = "مؤقّت النوم وقّف التشغيل",
        subtitleLoaded = "اتحمّلت الترجمة: %s",
        playerError = "مش قادر أشغّل الفيديو ده.\n\nرمز الخطأ: %s",
        errorUnsupportedFormat = "صيغة %s مش مدعومة في المشغل ده. جرّب تشغّله في VLC أو حوّله لـ MP4.",
        errorUnknownContainer = "مش قادر أتعرف على صيغة الملف ده. ممكن يكون نزل ناقص أو بايظ، أو صيغته مش مدعومة. جرّب تنزّله من جديد، أو شغّله في VLC عشان تتأكد إنه سليم.",
        errorMalformedContainer = "الملف ده شكله بايظ أو نزل ناقص، فالمشغل مش قادر يقراه. نزّله من جديد وجرّب تاني.",
        errorUnsupportedCodec = "صيغة الفيديو معروفة، بس الكودك اللي جواه مش مدعوم على موبايلك. جرّب VLC أو حوّل الفيديو لـ MP4.",
        errorNetwork = "مش قادر أوصل للفيديو. اتأكد من النت وحاول تاني.",
        errorFileNotFound = "مش لاقي الملف ده. ممكن يكون اتنقل أو اتمسح من الجهاز.",
        errorNoPermission = "معنديش صلاحية أفتح الملف ده. افتحه من المكتبة أو من اختيار ملف من جديد.",
        errorDrm = "الفيديو ده محمي (DRM) ومش هيشتغل بره التطبيق بتاعه.",
        retry = "حاول تاني"
    ),
    AppStringsPart4(
        setPointA = "تعيين نقطة A (بداية التكرار)",
        setPointB = "تعيين نقطة B (نهاية التكرار)",
        cancelAb = "إلغاء تكرار A-B",
        pointASet = "اتعينت نقطة A عند %s",
        abWillRepeat = "هيتكرر المقطع A-B",
        abInvalid = "نقطة B لازم تكون بعد نقطة A",
        sleepTimer = "مؤقّت النوم",
        off = "إيقاف",
        minutesShort = "%d د",
        sleepCancelled = "اتلغى مؤقّت النوم",
        sleepWillStop = "هيقف بعد %d دقيقة",
        aspectFit = "احتواء",
        aspectFill = "ملء الشاشة",
        aspectZoom = "تكبير (قص)",
        audioTrack = "تراك الصوت",
        noSeparateAudio = "مفيش تراكات صوت منفصلة",
        subtitles = "الترجمة",
        disableSubtitles = "إيقاف الترجمة",
        noEmbeddedSubtitles = "مفيش ترجمة جوه الفيديو — حمّل ملف خارجي",
        loadSubtitleFile = "تحميل ملف ترجمة SRT/VTT",
        serviceError = "مش قادر أوصل لخدمة التشغيل",
        playbackProblem = "مشكلة في التشغيل",
        selectedCount = "تم تحديد %d",
        selectAll = "تحديد الكل",
        clearSelection = "إلغاء التحديد",
        selectVideo = "تحديد الفيديو",
        videoDetails = "تفاصيل الفيديو",
        details = "التفاصيل",
        deleteVideos = "حذف الفيديوهات",
        deleteVideosTitle = "حذف من الجهاز؟",
        deleteVideosBody = "هيتم حذف %d فيديو من الجهاز نهائياً، ومش هتقدر ترجعهم من التطبيق.",
        delete = "حذف",
        moveVideos = "نقل الفيديوهات",
        moveToFolder = "نقل لمجلد",
        destinationFolder = "مسار المجلد",
        destinationHint = "مثال: Movies/Series أو اكتب اسم مجلد جديد",
        existingFolders = "مجلدات موجودة",
        move = "نقل",
        totalSize = "الحجم الكلي",
        totalDuration = "المدة الكلية",
        fileName = "اسم الملف",
        folder = "المجلد",
        duration = "المدة",
        size = "الحجم",
        resolution = "الأبعاد"
    ),
    AppStringsPart5(
        dateAdded = "تاريخ الإضافة",
        location = "المكان",
        unknown = "غير معروف",
        deletedCount = "اتحذف %d فيديو",
        movedCount = "اتنقل %d فيديو",
        someItemsFailed = "ومقدرناش نكمل %d فيديو",
        deleteUnsupported = "في فيديوهات مش هينفع تتحذف من هنا لأنها روابط أو ملفات من مصدر خارجي.",
        moveUnsupported = "النقل متاح لفيديوهات الجهاز بس، ومش متاح للروابط أو الملفات الخارجية.",
        invalidFolder = "اكتب مسار مجلد صحيح من غير .. أو رموز ممنوعة.",
        operationCancelled = "اتلغت العملية",
        longPressHint = "دوس مطولاً على أي فيديو عشان تحدده",
        updates = "تحديثات التطبيق",
        currentVersion = "النسخة الحالية: %s",
        checkForUpdates = "اتأكد إنك على آخر نسخة",
        checkingForUpdates = "بنتأكد من التحديثات...",
        autoCheckUpdates = "دور على تحديث تلقائياً",
        autoCheckUpdatesHint = "لما تفتح التطبيق، لو في نسخة أحدث هنعرضها عليك وانت تختار تحدّث أو تلغي.",
        updateAvailableTitle = "في تحديث جديد",
        updateAvailableBody = "نسختك الحالية %s، والنسخة الجديدة %s.",
        updateNow = "تحديث",
        later = "إلغاء",
        latestVersionTitle = "انت على آخر نسخة",
        latestVersionBody = "مفيش تحديث أحدث من نسختك الحالية %s.",
        updateCheckFailed = "مقدرناش نتأكد من التحديثات. شوف النت وحاول تاني.",
        updateNotConfigured = "رابط التحديثات لسه مش متظبط في النسخة دي.",
        downloadingUpdate = "بننزّل التحديث",
        downloadProgress = "اتنزّل %d%%",
        updateDownloadFailed = "مقدرناش ننزّل التحديث أو نتأكد إنه سليم. حاول تاني.",
        updateNetworkFailed = "التنزيل مكملش. شوف النت وحاول تاني.",
        updateShaMismatch = "الملف اللي اتنزّل مش مطابق لبصمة التحديث، فوقفنا التثبيت. غالباً نسخة الـAPK على السيرفر اتغيرت بعد نشر بيانات التحديث.",
        updateVersionMismatch = "نسخة الملف اللي اتنزّل مش هي النسخة المعلنة في بيانات التحديث، فوقفنا التثبيت.",
        updateSignatureMismatch = "توقيع النسخة الجديدة مختلف عن توقيع النسخة المثبتة، فأندرويد مش هيقدر يحدّث فوقها.",
        updateStorageFailed = "مفيش مساحة كفاية أو مقدرناش نحفظ ملف التحديث على الجهاز.",
        installPermissionTitle = "محتاجين إذن تثبيت التحديث",
        installPermissionBody = "أندرويد محتاج تسمح لـ STAR Player إنه يثبّت التحديثات. فعّل الإذن وارجع، وهنكمل التثبيت على طول.",
        openInstallSettings = "افتح إعدادات التثبيت",
        installUpdate = "ثبّت التحديث",
        updateReadyTitle = "التحديث جاهز",
        updateReadyBody = "نزّلنا النسخة الجديدة واتأكدنا منها. دوس تثبيت وكمّل خطوات أندرويد.",
        done = "تم",
        subtitleSync = "مزامنة الترجمة وشكلها",
        subtitleDelay = "تأخير الترجمة",
        subtitleEarlier = "تقديم",
        subtitleLater = "تأخير",
        subtitleDelayReset = "تصفير"
    ),
    AppStringsPart6(
        subtitleSize = "حجم الترجمة",
        subtitleColor = "لون الترجمة",
        subtitleBackground = "خلفية الترجمة",
        backgroundNone = "من غير",
        backgroundTranslucent = "شفافة",
        backgroundBlack = "سودا",
        colorWhite = "أبيض",
        colorYellow = "أصفر",
        colorCyan = "سماوي",
        colorGreen = "أخضر",
        subtitleSyncHint = "تقديم الترجمة بيشتغل بالكامل مع ملف ترجمة خارجي، أما الترجمة اللي جوه الفيديو نفسه فتقدر تأخرها بس.",
        bookmarks = "العلامات المرجعية",
        addBookmark = "احفظ علامة هنا",
        bookmarkName = "اسم العلامة",
        noBookmarks = "لسه ما حفظتش علامات في الفيديو ده",
        bookmarkAdded = "اتحفظت العلامة",
        repeatOff = "التكرار مقفول",
        repeatAll = "تكرار الكل",
        repeatOne = "تكرار الفيديو ده",
        shuffleOn = "التشغيل العشوائي شغال",
        shuffleOff = "التشغيل العشوائي مقفول",
        openInOtherPlayer = "افتح بمشغل تاني",
        noOtherPlayer = "مفيش مشغل تاني على الجهاز يقدر يفتح الملف ده",
        screenshot = "لقطة من الفيديو",
        screenshotSaved = "اتحفظت اللقطة في المعرض",
        screenshotFailed = "معرفتش أحفظ اللقطة",
        gridView = "عرض شبكي",
        listView = "عرض قائمة",
        zoomReset = "رجّع الزوم",
        deleteBookmark = "احذف العلامة",
        backgroundPlayback = "التشغيل في الخلفية",
        backgroundPlaybackHint = "لو قفلته، الفيديو هيقف أول ما تخرج من التطبيق، ووضع PiP هيتقفل كمان.",
        appTheme = "ثيم التطبيق",
        appThemeHint = "اختار ألوان التطبيق، وبتتطبق على طول من غير ما تقفل وتفتح.",
        themeStar = "النجمة الدهبي",
        themeOcean = "المحيط",
        themeForest = "الغابة",
        themeRose = "الوردي",
        themeViolet = "البنفسجي",
        themeMono = "أبيض وأسود",
        accentColor = "اللون المميز",
        accentThemeDefault = "لون الثيم",
        cornerRadius = "استدارة الحواف",
        cornerSharp = "حادة",
        cornerSoft = "خفيفة",
        cornerRound = "مدورة",
        cornerExtraRound = "مدورة قوي",
        controlsHideAfter = "اختفاء عناصر التحكم",
        neverHide = "ما تختفيش",
        secondsShort = "%d ثانية",
        swipeSeekAmount = "السحب يمين وشمال",
        swipeSeekHint = "سحبة بعرض الشاشة كله تقدّم أو تأخّر بالمقدار ده.",
        gestureHorizontalSeek = "السحب يمين وشمال للتقديم والتأخير",
        gestureVertical = "السحب لفوق وتحت للصوت والإضاءة",
        doubleTapCenter = "دوس مرتين في النص للتشغيل والإيقاف",
        systemBarsWithControls = "أزرار الموبايل مع عناصر التحكم",
        systemBarsHint = "أزرار الخروج والهوم تظهر عايمة فوق الفيديو لما تدوس عليه.",
        animations = "الأنيميشن",
        animationsHint = "حركة ناعمة عند ظهور واختفاء عناصر التحكم.",
        customize = "التخصيص",
        defaultPlaybackSpeed = "سرعة التشغيل الافتراضية",
        subtitleSettings = "إعدادات الترجمة",
        aspectDefault = "أبعاد العرض الافتراضية",
        repeatDefault = "التكرار",
        shuffleDefault = "التشغيل العشوائي",
        playbackSection = "التشغيل",
        gesturesSection = "الإيماءات والتحكم",
        themeModeLabel = "وضع الثيم"
    )
)

val EnglishStrings = AppStrings(
    AppStringsPart1(
        library = "Library",
        favorites = "Favorites",
        playlists = "Playlists",
        history = "History",
        settings = "Settings",
        allVideos = "All videos",
        folders = "Folders",
        home = "Home",
        searchHint = "Search for a video...",
        sort = "Sort",
        sortNewest = "Newest",
        sortName = "Name",
        sortDuration = "Duration",
        sortSize = "Size",
        sortRecentlyWatched = "Recently watched",
        playFromLink = "Play from link",
        openFile = "Open file",
        refresh = "Refresh library",
        loadingVideos = "Loading your videos...",
        permissionTitle = "Video access permission needed",
        permissionBody = "Without it, your phone videos cannot be shown. You can still open a file manually or play from a link above.",
        allowAccess = "Allow access",
        openAppSettings = "Open app settings",
        permissionDeniedBody = "This permission is blocked in device settings. Open app settings and allow video access, or continue by opening a file manually or playing from a link.",
        noVideoWithName = "No video with that name",
        noVideos = "No videos on this device",
        newBadge = "New",
        markAllWatched = "Mark all as watched",
        videoCount = "%d videos",
        newCount = "%d new",
        folderEmpty = "This folder is empty",
        favoritesEmpty = "No favorites yet — tap the heart on any video",
        newPlaylist = "New playlist",
        playAll = "Play all",
        playlistEmpty = "This playlist is empty — add videos from the library",
        noPlaylists = "You have not created any playlists yet",
        playlistName = "Playlist name",
        create = "Create",
        cancel = "Cancel",
        close = "Close",
        addToPlaylist = "Add to playlist",
        noPlaylistsYet = "No playlists yet — create one first from the Playlists tab",
        removeFromPlaylist = "Remove from playlist",
        play = "Play",
        favorite = "Favorite"
    ),
    AppStringsPart2(
        options = "Options",
        startOver = "Start over",
        stoppedAt = "Stopped at %s",
        lastWatched = "Recently watched",
        clearHistory = "Clear history",
        historyEmpty = "You have not watched anything yet",
        back = "Back",
        deletePlaylist = "Delete playlist",
        linkTitle = "Play from link",
        linkBody = "Paste a direct video link (MP4, HLS, or DASH)",
        videoFromLink = "Video from link",
        video = "Video",
        appearance = "Appearance",
        appearanceHint = "Choose the look that is easiest on your eyes.",
        themeSystem = "System default",
        themeLight = "Light",
        themeDark = "Dark",
        language = "Language",
        arabicEgyptian = "Egyptian Arabic",
        english = "English",
        font = "Font",
        fontDefault = "Default",
        fontNotoSans = "Modern Arabic",
        fontKufi = "Kufi",
        fontNaskh = "Naskh",
        fontNastaliq = "Nastaliq",
        fontMono = "Monospace",
        fontWeight = "Font weight",
        fontWeightAuto = "Auto",
        fontWeightLight = "Light",
        fontWeightRegular = "Regular",
        fontWeightMedium = "Medium",
        fontWeightSemiBold = "Semi-bold",
        fontWeightBold = "Bold",
        fontWeightExtraBold = "Extra bold",
        fontSize = "Font size",
        fontPreview = "This is how the app font will look",
        playerSettings = "Player settings",
        seekSeconds = "Seek forward/back seconds",
        seconds = "%d seconds",
        normalSpeed = "Normal playback speed",
        normalSpeedHint = "The video keeps playing at this speed until you change it.",
        holdSpeed = "Press-and-hold speed",
        holdSpeedHint = "Keep your finger on the video to play at this speed. Release it to return to the normal speed.",
        holdSpeedActive = "Temporary speed"
    ),
    AppStringsPart3(
        orientation = "Default screen orientation",
        orientationAuto = "Based on video",
        orientationPortrait = "Always portrait",
        orientationLandscape = "Always landscape",
        orientationHint = "In automatic mode, the app reads the video dimensions: landscape videos open in landscape and portrait videos open in portrait. You can still rotate manually in the player.",
        imageSettings = "Picture appearance",
        imageHint = "These adjustments are saved and applied while you watch.",
        resetImage = "Reset picture",
        brightness = "Brightness",
        contrast = "Contrast",
        saturation = "Saturation",
        warmth = "Color warmth",
        tint = "Color tint",
        pip = "Picture-in-Picture",
        lockScreen = "Lock screen",
        unlockScreen = "Unlock",
        moreOptions = "More options",
        previous = "Previous",
        next = "Next",
        pause = "Pause",
        rotateScreen = "Rotate screen",
        portrait = "Portrait",
        landscape = "Landscape",
        speedTitle = "Playback speed",
        subtitlesAndAudio = "Subtitles and audio",
        aspect = "Aspect ratio",
        externalSubtitle = "External subtitle file",
        screenLocked = "Screen locked — tap the lock to unlock",
        volume = "Volume %d%%",
        screenBrightness = "Screen brightness %d%%",
        seekForward = "Forward %s",
        seekBack = "Back %s",
        resumedFrom = "Resumed from %s",
        sleepStopped = "Sleep timer paused playback",
        subtitleLoaded = "Subtitle loaded: %s",
        playerError = "This video could not be played.\n\nError code: %s",
        errorUnsupportedFormat = "The %s format is not supported in this player. Try VLC or convert the video to MP4.",
        errorUnknownContainer = "Could not recognize this file's format. It may be an incomplete or corrupted download, or an unsupported format. Download it again, or try it in VLC to check the file.",
        errorMalformedContainer = "This file looks corrupted or incompletely downloaded, so the player cannot read it. Download it again and retry.",
        errorUnsupportedCodec = "The container is recognized, but the codec inside is not supported on your phone. Try VLC or convert the video to MP4.",
        errorNetwork = "Could not reach the video. Check your connection and try again.",
        errorFileNotFound = "This file could not be found. It may have been moved or deleted.",
        errorNoPermission = "No permission to open this file. Open it from the library or pick the file again.",
        errorDrm = "This video is DRM-protected and will not play outside its own app.",
        retry = "Try again"
    ),
    AppStringsPart4(
        setPointA = "Set point A (repeat start)",
        setPointB = "Set point B (repeat end)",
        cancelAb = "Cancel A-B repeat",
        pointASet = "Point A set at %s",
        abWillRepeat = "The A-B section will repeat",
        abInvalid = "Point B must be after point A",
        sleepTimer = "Sleep timer",
        off = "Off",
        minutesShort = "%d min",
        sleepCancelled = "Sleep timer cancelled",
        sleepWillStop = "Will pause in %d minutes",
        aspectFit = "Fit",
        aspectFill = "Fill screen",
        aspectZoom = "Zoom (crop)",
        audioTrack = "Audio track",
        noSeparateAudio = "No separate audio tracks",
        subtitles = "Subtitles",
        disableSubtitles = "Turn subtitles off",
        noEmbeddedSubtitles = "No embedded subtitles — load an external file",
        loadSubtitleFile = "Load SRT/VTT subtitle file",
        serviceError = "Could not connect to the playback service",
        playbackProblem = "Playback problem",
        selectedCount = "%d selected",
        selectAll = "Select all",
        clearSelection = "Clear selection",
        selectVideo = "Select video",
        videoDetails = "Video details",
        details = "Details",
        deleteVideos = "Delete videos",
        deleteVideosTitle = "Delete from device?",
        deleteVideosBody = "%d videos will be permanently deleted from this device and cannot be restored from the app.",
        delete = "Delete",
        moveVideos = "Move videos",
        moveToFolder = "Move to folder",
        destinationFolder = "Folder path",
        destinationHint = "Example: Movies/Series, or type a new folder name",
        existingFolders = "Existing folders",
        move = "Move",
        totalSize = "Total size",
        totalDuration = "Total duration",
        fileName = "File name",
        folder = "Folder",
        duration = "Duration",
        size = "Size",
        resolution = "Resolution"
    ),
    AppStringsPart5(
        dateAdded = "Date added",
        location = "Location",
        unknown = "Unknown",
        deletedCount = "Deleted %d videos",
        movedCount = "Moved %d videos",
        someItemsFailed = "Could not finish %d videos",
        deleteUnsupported = "Some videos cannot be deleted here because they are links or files from an external source.",
        moveUnsupported = "Moving is available for device videos only, not links or external files.",
        invalidFolder = "Enter a valid folder path without .. or forbidden symbols.",
        operationCancelled = "Operation cancelled",
        longPressHint = "Long-press any video to select it",
        updates = "App updates",
        currentVersion = "Current version: %s",
        checkForUpdates = "Check for updates",
        checkingForUpdates = "Checking for updates...",
        autoCheckUpdates = "Check automatically",
        autoCheckUpdatesHint = "When you open the app, we will show a newer version if one is available and let you update or cancel.",
        updateAvailableTitle = "Update available",
        updateAvailableBody = "Your current version is %s. The new version is %s.",
        updateNow = "Update",
        later = "Cancel",
        latestVersionTitle = "You are up to date",
        latestVersionBody = "There is no update newer than your current version %s.",
        updateCheckFailed = "Could not check for updates. Check your connection and try again.",
        updateNotConfigured = "The update source is not configured in this build yet.",
        downloadingUpdate = "Downloading update",
        downloadProgress = "Downloaded %d%%",
        updateDownloadFailed = "Could not download or verify the update. Please try again.",
        updateNetworkFailed = "The download did not finish. Check your connection and try again.",
        updateShaMismatch = "The downloaded file does not match the update fingerprint, so installation was stopped. The APK on the server probably changed after the update data was published.",
        updateVersionMismatch = "The downloaded file is not the version declared in the update data, so installation was stopped.",
        updateSignatureMismatch = "The new version is signed differently from the installed version, so Android cannot update over it.",
        updateStorageFailed = "There is not enough space, or the update file could not be saved on this device.",
        installPermissionTitle = "Allow update installation",
        installPermissionBody = "Android needs you to allow STAR Player to install updates. Turn it on and come back; installation will continue automatically.",
        openInstallSettings = "Open install settings",
        installUpdate = "Install update",
        updateReadyTitle = "Update ready",
        updateReadyBody = "The new version was downloaded and verified. Tap Install and follow Android's steps.",
        done = "Done",
        subtitleSync = "Subtitle sync & style",
        subtitleDelay = "Subtitle delay",
        subtitleEarlier = "Earlier",
        subtitleLater = "Later",
        subtitleDelayReset = "Reset"
    ),
    AppStringsPart6(
        subtitleSize = "Subtitle size",
        subtitleColor = "Subtitle color",
        subtitleBackground = "Subtitle background",
        backgroundNone = "None",
        backgroundTranslucent = "Translucent",
        backgroundBlack = "Black",
        colorWhite = "White",
        colorYellow = "Yellow",
        colorCyan = "Cyan",
        colorGreen = "Green",
        subtitleSyncHint = "Moving subtitles earlier works fully with an external subtitle file; subtitles built into the video can only be delayed.",
        bookmarks = "Bookmarks",
        addBookmark = "Bookmark this spot",
        bookmarkName = "Bookmark name",
        noBookmarks = "No bookmarks saved in this video yet",
        bookmarkAdded = "Bookmark saved",
        repeatOff = "Repeat off",
        repeatAll = "Repeat all",
        repeatOne = "Repeat this video",
        shuffleOn = "Shuffle on",
        shuffleOff = "Shuffle off",
        openInOtherPlayer = "Open in another player",
        noOtherPlayer = "No other player on this device can open this file",
        screenshot = "Screenshot from video",
        screenshotSaved = "Screenshot saved to gallery",
        screenshotFailed = "Could not save the screenshot",
        gridView = "Grid view",
        listView = "List view",
        zoomReset = "Reset zoom",
        deleteBookmark = "Delete bookmark",
        backgroundPlayback = "Background playback",
        backgroundPlaybackHint = "When off, the video pauses as soon as you leave the app, and PiP is disabled too.",
        appTheme = "App theme",
        appThemeHint = "Pick the app colors. They apply right away.",
        themeStar = "Golden star",
        themeOcean = "Ocean",
        themeForest = "Forest",
        themeRose = "Rose",
        themeViolet = "Violet",
        themeMono = "Black and white",
        accentColor = "Accent color",
        accentThemeDefault = "Theme color",
        cornerRadius = "Corner roundness",
        cornerSharp = "Sharp",
        cornerSoft = "Soft",
        cornerRound = "Round",
        cornerExtraRound = "Extra round",
        controlsHideAfter = "Hide controls after",
        neverHide = "Never",
        secondsShort = "%d sec",
        swipeSeekAmount = "Left/right swipe",
        swipeSeekHint = "A full-width swipe seeks by this amount.",
        gestureHorizontalSeek = "Swipe left/right to seek",
        gestureVertical = "Swipe up/down for volume and brightness",
        doubleTapCenter = "Double-tap center to play/pause",
        systemBarsWithControls = "Phone buttons with controls",
        systemBarsHint = "Exit and home buttons float over the video when you tap it.",
        animations = "Animations",
        animationsHint = "Smooth motion when controls show and hide.",
        customize = "Customize",
        defaultPlaybackSpeed = "Default playback speed",
        subtitleSettings = "Subtitle settings",
        aspectDefault = "Default aspect ratio",
        repeatDefault = "Repeat",
        shuffleDefault = "Shuffle",
        playbackSection = "Playback",
        gesturesSection = "Gestures & controls",
        themeModeLabel = "Theme mode"
    )
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.AR_EG -> ArabicStrings
    AppLanguage.EN -> EnglishStrings
}

val LocalAppStrings = staticCompositionLocalOf { ArabicStrings }
