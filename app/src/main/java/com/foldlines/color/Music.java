package com.foldlines.color;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.SystemClock;
import android.util.Log;
import com.foldlines.Config;
import hct.Hct;
import score.Score;
import java.util.Arrays;

// Turns the playing album art into the wallpaper colors and fades between them.
public class Music {
  static final long LINGER = 4000; // ms to keep album colors after music stops
  static final float FADE = 0.6f; // bigger = slower color transition
  static final int[] DEFAULT = { 0x111318, 0xA8C7FA, 0xBEC6DC, 0xDEBCDF, 0xA8C7FA };

  public final float[] now = rgb(DEFAULT); // 5 colors, then "lift" (extra brightness)
  private float[] target = rgb(DEFAULT), album;
  private long lastPoll = -10000, lastPlaying = -100000, lastStep;
  private int artHash, style;
  private Context ctx;

  static float[] rgb(int[] c) {
    float[] f = new float[16];
    for (int i = 0; i < 5; i++) {
      f[i * 3] = ((c[i] >> 16) & 255) / 255f;
      f[i * 3 + 1] = ((c[i] >> 8) & 255) / 255f;
      f[i * 3 + 2] = (c[i] & 255) / 255f;
    }
    return f;
  }

  public synchronized boolean fading() {
    for (int i = 0; i < 16; i++)
      if (Math.abs(target[i] - now[i]) > 0.004f)
        return true;
    return false;
  }

  public synchronized void step(Context c) {
    long t = SystemClock.elapsedRealtime();
    float[] base = rgb(Config.idle(c));
    if (t - lastPoll > 700) {
      lastPoll = t;
      poll(c, t, base);
    }
    if (t - lastPlaying > (long) (Config.f(c, "linger") * 1000))
      target = base;
    float k = 1f
        - (float) Math.exp(-Math.min(0.1f, (t - lastStep) / 1000f) / Config.f(c, "fade"));
    lastStep = t;
    for (int i = 0; i < 16; i++)
      now[i] += (target[i] - now[i]) * k;
  }

  private void poll(Context c, long t, float[] base) {
    ctx = c;
    style = Config.style(c);
    boolean playing = false;
    try {
      MediaSessionManager m = (MediaSessionManager) c.getSystemService(
          Context.MEDIA_SESSION_SERVICE);
      for (MediaController s : m.getActiveSessions(new ComponentName(c, Listen.class))) {
        PlaybackState st = s.getPlaybackState();
        if (st == null || st.getState() != PlaybackState.STATE_PLAYING)
          continue;
        playing = true;
        MediaMetadata d = s.getMetadata();
        if (d == null)
          break;
        Bitmap art = d.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (art == null)
          art = d.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if (art == null)
          art = d.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        if (art != null && Config.p(c).getBoolean("album", true))
          read(art);
        else {
          album = null;
          artHash = 0;
        }
        break;
      }
    } catch (SecurityException e) {
      // Notification access not granted yet: keep the default colors.
    } catch (RuntimeException e) {
      Log.w("FoldLines", "music", e);
    }
    if (playing) {
      lastPlaying = t;
      target = album != null ? album : base;
    }
  }

  // Plain-words report for the app's settings screen, so problems are easy to spot.
  public static String status(Context c) {
    try {
      MediaSessionManager m = (MediaSessionManager) c.getSystemService(
          Context.MEDIA_SESSION_SERVICE);
      for (MediaController s : m.getActiveSessions(new ComponentName(c, Listen.class))) {
        PlaybackState st = s.getPlaybackState();
        if (st == null || st.getState() != PlaybackState.STATE_PLAYING)
          continue;
        MediaMetadata d = s.getMetadata();
        boolean art = d != null
            && (d.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART) != null
                || d.getBitmap(MediaMetadata.METADATA_KEY_ART) != null
                || d.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON) != null);
        return "Music access: on\nPlaying in: " + s.getPackageName()
            + "\nAlbum art shared: " + (art ? "yes" : "no");
      }
      return "Music access: on\nNothing is playing right now.";
    } catch (SecurityException e) {
      return "Music access: OFF";
    }
  }

  private void read(Bitmap art) {
    // Same sampling as Metrolist: up to 128x128 pixels, nearest neighbor,
    // skip see-through pixels, exact colors.
    Bitmap soft = art.copy(Bitmap.Config.ARGB_8888, false);
    int w = soft.getWidth(), h = soft.getHeight(), sw = Math.min(w, 128),
        sh = Math.min(h, 128), n = 0;
    int[] all = new int[sw * sh];
    for (int i = 0; i < all.length; i++) {
      int p = soft.getPixel((i % sw) * w / sw, (i / sw) * h / sh);
      if ((p >>> 24) >= 128)
        all[n++] = p | 0xFF000000;
    }
    int[] px = Arrays.copyOf(all, n);
    float contrast = Config.f(ctx, "contrast");
    boolean pure = Config.p(ctx).getBoolean("ppure", false);
    int hash = Arrays.hashCode(px) * 31 + style * 7
        + Float.floatToIntBits(contrast) * 13 + (pure ? 1 : 0);
    if (hash == artHash && album != null)
      return;
    artHash = hash;
    if (n == 0) {
      album = null;
      return;
    }

    if (style <= 7) { // Metrolist: Score on the exact color counts, then a palette style
      java.util.Map<Integer, Integer> counts = new java.util.HashMap<Integer, Integer>();
      for (int p : px) {
        Integer old = counts.get(p);
        counts.put(p, old == null ? 1 : old + 1);
      }
      int seed = Score.score(counts, 4, 0xFF4285F4, true).get(0);
      Hct sc = Hct.fromInt(seed);
      album = rgb(Styles.generate(style, sc.getHue(), sc.getChroma(), seed, contrast, pure));
    } else if (style == 9) { // Island accent: softened vibrant color from the art
      int accent = ArtAccent.from(art);
      if (accent == 0) {
        album = null;
        return;
      }
      Hct sc = Hct.fromInt(accent);
      album = rgb(Styles.island(sc.getHue(), sc.getChroma(), contrast, pure));
    } else { // Soft vivid: brightest colors, softened
      double[] weight = new double[36], sum = new double[36];
      for (int p : px) {
        Hct q = Hct.fromInt(p);
        if (q.getChroma() < 20 || q.getTone() < 20 || q.getTone() > 95)
          continue;
        int bin = (int) (q.getHue() / 10) % 36;
        double v = Math.pow(q.getChroma() - 12, 2) * (0.5 + q.getTone() / 100.0);
        weight[bin] += v;
        sum[bin] += v * q.getChroma();
      }
      double[] hue = new double[3], chroma = new double[3];
      int found = 0;
      boolean[] used = new boolean[36];
      while (found < 3) {
        int best = -1;
        double most = px.length * (found == 0 ? 3.0 : 0.6);
        for (int i = 0; i < 36; i++) {
          double v = weight[i] + weight[(i + 1) % 36] + weight[(i + 35) % 36];
          if (!used[i] && weight[i] > 0 && v > most) {
            most = v;
            best = i;
          }
        }
        if (best < 0)
          break;
        hue[found] = best * 10 + 5;
        chroma[found++] = Math.max(70, sum[best] / weight[best]);
        for (int d = -4; d <= 4; d++)
          used[(best + d + 36) % 36] = true;
      }
      for (int i = Math.max(found, 1); i < 3 && found > 0; i++) {
        hue[i] = (hue[0] + (i == 1 ? 40 : 320)) % 360;
        chroma[i] = chroma[0];
      }
      album = rgb(Styles.soft(hue, chroma, found));
      if (pure)
        album[0] = album[1] = album[2] = 0;
    }
    album[15] = 1;
  }
}
