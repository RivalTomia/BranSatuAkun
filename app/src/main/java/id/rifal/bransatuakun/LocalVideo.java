package id.rifal.bransatuakun;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.view.Surface;

import java.io.File;
import java.nio.ByteBuffer;
import java.util.List;

/**
 * Video kecil lokal di HP: animasi/slideshow teks ungu Bran SatuAkun
 * dirender MediaCodec ke MP4 (AVC). Bukan video sinematik model AI;
 * isinya naskah/caption hasil tugas pegawai.
 */
public final class LocalVideo {
    private LocalVideo() {}

    public static File renderMp4(File out, String maker, String title,
                                 List<String> slides) throws Exception {
        final int width = 540;
        final int height = 960;
        final int fps = 12;
        final int seconds = 5;
        MediaFormat format = MediaFormat.createVideoFormat(
                MediaFormat.MIMETYPE_VIDEO_AVC, width, height);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
        format.setInteger(MediaFormat.KEY_BIT_RATE, 900_000);
        format.setInteger(MediaFormat.KEY_FRAME_RATE, fps);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2);
        MediaCodec codec = MediaCodec.createEncoderByType(
                MediaFormat.MIMETYPE_VIDEO_AVC);
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
        Surface surface = codec.createInputSurface();
        codec.start();
        MediaMuxer muxer = new MediaMuxer(out.getAbsolutePath(),
                MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
        int track = -1;
        boolean muxerStarted = false;
        MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
        try {
            int frames = fps * seconds;
            for (int frame = 0; frame <= frames; frame++) {
                boolean last = frame == frames;
                if (!last) {
                    Canvas canvas = surface.lockCanvas(null);
                    try {
                        drawFrame(canvas, width, height, maker, title,
                                slides, frame, frames);
                    } finally {
                        surface.unlockCanvasAndPost(canvas);
                    }
                } else {
                    codec.signalEndOfInputStream();
                }
                // Drain encoder.
                while (true) {
                    int index = codec.dequeueOutputBuffer(info, 10_000);
                    if (index == MediaCodec.INFO_TRY_AGAIN_LATER) break;
                    if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (muxerStarted)
                            throw new IllegalStateException("format berubah dua kali");
                        track = muxer.addTrack(codec.getOutputFormat());
                        muxer.start();
                        muxerStarted = true;
                        continue;
                    }
                    if (index < 0) continue;
                    ByteBuffer buffer = codec.getOutputBuffer(index);
                    if (buffer != null && info.size > 0 && muxerStarted
                            && (info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                        buffer.position(info.offset);
                        buffer.limit(info.offset + info.size);
                        muxer.writeSampleData(track, buffer, info);
                    }
                    codec.releaseOutputBuffer(index, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0)
                        break;
                }
                if (last) break;
                Thread.sleep(1000L / fps / 4);
            }
        } finally {
            try { codec.stop(); } catch (Exception ignored) {}
            codec.release();
            surface.release();
            if (muxerStarted) {
                try { muxer.stop(); } catch (Exception ignored) {}
            }
            muxer.release();
        }
        if (!out.exists() || out.length() < 1024)
            throw new IllegalStateException("video lokal gagal dibuat");
        return out;
    }

    private static void drawFrame(Canvas canvas, int width, int height,
                                  String maker, String title,
                                  List<String> slides, int frame,
                                  int totalFrames) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new LinearGradient(0, 0, width, height,
                Color.rgb(24, 10, 64), Color.rgb(88, 28, 180),
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, width, height, paint);
        paint.setShader(null);
        float progress = totalFrames == 0 ? 0 : (float) frame / totalFrames;
        // Bulan/matahari neon bergerak + bintang.
        paint.setColor(Color.argb(70, 167, 139, 250));
        canvas.drawCircle(width * (0.78f - 0.1f * progress),
                height * 0.16f, 92, paint);
        paint.setColor(Color.rgb(237, 233, 254));
        canvas.drawCircle(width * (0.78f - 0.1f * progress),
                height * 0.16f, 62, paint);
        paint.setColor(Color.WHITE);
        for (int i = 0; i < 36; i++) {
            float x = (i * 137 % width);
            float y = (i * 89 % (height / 2));
            canvas.drawCircle(x, y, i % 3 + 1.5f, paint);
        }
        // Kartu kaca.
        paint.setColor(Color.argb(205, 20, 16, 58));
        canvas.drawRoundRect(new RectF(36, 250, width - 36, height - 190),
                42, 42, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3);
        paint.setColor(Color.rgb(167, 139, 250));
        canvas.drawRoundRect(new RectF(36, 250, width - 36, height - 190),
                42, 42, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(34);
        drawWrapped(canvas, paint, "🎬 " + safe(title, "Video Bran"),
                64, 330, width - 128, 42, 3);
        int slideIndex = slides == null || slides.isEmpty() ? 0
                : Math.min(slides.size() - 1,
                        (int) (progress * slides.size()));
        String slide = slides == null || slides.isEmpty()
                ? "Video animasi lokal dari tugas grup."
                : slides.get(slideIndex);
        float fade = 1f;
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(31);
        paint.setColor(Color.argb((int) (255 * fade), 237, 233, 254));
        drawWrapped(canvas, paint, slide, 64, 500, width - 128, 42, 7);
        paint.setTextSize(25);
        paint.setColor(Color.rgb(196, 181, 253));
        canvas.drawText("🤖 " + safe(maker, "Pegawai AI"), 64, height - 245, paint);
        paint.setColor(Color.rgb(251, 191, 36));
        canvas.drawText("Bran SatuAkun • video animasi lokal", 64,
                height - 205, paint);
        // Progress bar putih.
        paint.setColor(Color.argb(90, 255, 255, 255));
        canvas.drawRoundRect(new RectF(36, height - 120, width - 36,
                height - 104), 8, 8, paint);
        paint.setColor(Color.WHITE);
        canvas.drawRoundRect(new RectF(36, height - 120,
                36 + (width - 72) * progress, height - 104), 8, 8, paint);
    }

    private static String safe(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private static void drawWrapped(Canvas canvas, Paint paint, String text,
                                    float x, float y, float maxWidth,
                                    float lineHeight, int maxLines) {
        String[] words = safe(text, "").replace("\n", " \n ").split("\\s+");
        StringBuilder line = new StringBuilder();
        int lines = 0;
        for (String word : words) {
            if (lines >= maxLines) break;
            if (word.equals("\n")) {
                canvas.drawText(line.toString(), x, y + lines * lineHeight, paint);
                lines++;
                line.setLength(0);
                continue;
            }
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (paint.measureText(candidate) > maxWidth && line.length() > 0) {
                canvas.drawText(line.toString(), x, y + lines * lineHeight, paint);
                lines++;
                line.setLength(0);
                line.append(word);
            } else {
                line.setLength(0);
                line.append(candidate);
            }
        }
        if (lines < maxLines && line.length() > 0)
            canvas.drawText(line.toString(), x, y + lines * lineHeight, paint);
    }
}
