package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The launcher's only use of the network: fetches the pictures apps publish for continue_row. HTTPS only, nothing is
 * sent beyond the request itself, and each picture is kept on disk so it is fetched once.
 */
final class Thumbs {
    private static final int MAX_BYTES = 4 << 20, KEEP = 40;
    private static final ExecutorService POOL = Executors.newFixedThreadPool(2);

    private Thumbs() {
    }

    static boolean allowed(String url) {
        return url != null && url.regionMatches(true, 0, "https://", 0, 8);
    }

    static void into(ImageView view, String url, int width, int height, Runnable shown) {
        if (!allowed(url)) return;
        view.setTag(url);
        File dir = new File(view.getContext().getApplicationContext().getCacheDir(), "thumbs");
        POOL.execute(() -> {
            Bitmap bitmap = null;
            try {
                File file = new File(dir, Integer.toHexString(url.hashCode()) + "-" + url.length());
                byte[] bytes = file.isFile() ? Files.readAllBytes(file.toPath()) : null;
                if (bytes == null) {
                    bytes = fetch(url);
                    dir.mkdirs();
                    try (FileOutputStream out = new FileOutputStream(file)) {
                        out.write(bytes);
                    }
                    trim(dir);
                }
                bitmap = decode(bytes, width, height);
                if (bitmap == null) file.delete();
            } catch (IOException | RuntimeException ignored) {
                // No picture: the card keeps its plain look.
            }
            Bitmap ready = bitmap;
            if (ready != null) new Handler(Looper.getMainLooper()).post(() -> {
                if (!url.equals(view.getTag())) return;
                view.setImageBitmap(ready);
                shown.run();
            });
        });
    }

    private static byte[] fetch(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        try (InputStream in = c.getInputStream()) {
            if (!"https".equals(c.getURL().getProtocol())) throw new IOException("left https");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            for (int n; (n = in.read(buffer)) > 0; ) {
                out.write(buffer, 0, n);
                if (out.size() > MAX_BYTES) throw new IOException("too large");
            }
            return out.toByteArray();
        } finally {
            c.disconnect();
        }
    }

    private static Bitmap decode(byte[] bytes, int width, int height) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, o);
        o.inSampleSize = sample(o.outWidth, o.outHeight, width, height);
        o.inJustDecodeBounds = false;
        o.inPreferredConfig = Bitmap.Config.RGB_565;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, o);
    }

    static int sample(int w, int h, int width, int height) {
        int s = 1;
        while (w / (s * 2) >= width && h / (s * 2) >= height) s *= 2;
        return s;
    }

    private static void trim(File dir) {
        File[] files = dir.listFiles();
        if (files == null || files.length <= KEEP) return;
        Arrays.sort(files, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));
        for (int i = 0; i < files.length - KEEP; i++) files[i].delete();
    }
}
