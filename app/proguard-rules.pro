# STAR Player ProGuard rules
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**
-keepattributes Signature
-keepattributes *Annotation*

# مفكك FFmpeg بيتحمل بالانعكاس (reflection) وقت التشغيل، فمن غير القواعد
# دي R8 ممكن يشيله من نسخة الريليز وصوت AC3/DTS يبطل يشتغل.
-keep class androidx.media3.decoder.ffmpeg.** { *; }
-keep class androidx.media3.decoder.** { *; }
