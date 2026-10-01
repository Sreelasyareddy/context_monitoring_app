package com.lasya.contextmonitor

// Helper code is provided by course staff
// https://gist.github.com/animeshsingh75/f653f29a58e25bdde06cd01927cf06f3
// Algorithm are unchanged and Modified to open the video through its Uri
// Read the picked file via its URI, since the MediaStore DATA path is null on Android 10+, return 0 when too few frames are read
// Generative AI Used: Claude (Anthropic, September 2026) - helped with the Kotlin syntax for opening the Uri with a file descriptor (logic is my own)
// reference used: https://developer.android.com/training/data-storage/shared/documents-files

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

suspend fun heartRateCalculator(uri: Uri, contentResolver: ContentResolver): Int {
    return withContext(Dispatchers.IO) {
        val result: Int

        val retriever = MediaMetadataRetriever()
        val frameList = ArrayList<Bitmap>()
        try {
            // Open via file descriptor: the original MediaStore DATA path is null for picked files on Android 10+
            contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                retriever.setDataSource(pfd.fileDescriptor)
            }
            val duration =
                retriever.extractMetadata(
                    MediaMetadataRetriever.METADATA_KEY_VIDEO_FRAME_COUNT
                )
            val frameDuration = min(duration!!.toInt(), 425)
            var i = 10
            while (i < frameDuration) {
                val bitmap = retriever.getFrameAtIndex(i)
                bitmap?.let { frameList.add(it) }
                i += 15
            }
        } catch (e: Exception) {
            Log.d("MediaPath", "convertMediaUriToPath: ${e.stackTrace} ")
        } finally {
            retriever.release()
            // Too few frames to compute a rate: return 0 instead of crashing on an empty list
            if (frameList.size < 8) {
                result = 0
            } else {
                var redBucket: Long
                var pixelCount: Long = 0
                val a = mutableListOf<Long>()
                for (i in frameList) {
                    redBucket = 0
                    for (y in 350 until 450) {
                        for (x in 350 until 450) {
                            val c: Int = i.getPixel(x, y)
                            pixelCount++
                            redBucket += Color.red(c) + Color.blue(c) +
                                    Color.green(c)
                        }
                    }
                    a.add(redBucket)
                }
                val b = mutableListOf<Long>()
                for (i in 0 until a.lastIndex - 5) {
                    val temp =
                        (a.elementAt(i) + a.elementAt(i + 1) + a.elementAt(i + 2)
                                + a.elementAt(
                            i + 3
                        ) + a.elementAt(
                            i + 4
                        )) / 4
                    b.add(temp)
                }
                var x = b.elementAt(0)
                var count = 0
                for (i in 1 until b.lastIndex) {
                    val p = b.elementAt(i)
                    if ((p - x) > 3500) {
                        count += 1
                    }
                    x = b.elementAt(i)
                }
                val rate = ((count.toFloat()) * 60).toInt()
                result = (rate / 4)
            }
        }
        result
    }
}