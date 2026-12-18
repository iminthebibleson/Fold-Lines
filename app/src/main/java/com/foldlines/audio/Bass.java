package com.foldlines.audio;

import android.content.Context;
import android.media.AudioManager;
import android.media.audiofx.Visualizer;
import android.os.SystemClock;
import android.util.Log;
import com.foldlines.Config;

// Listens to the phone's audio output and measures only the bass.
public class Bass {
  Visualizer viz;
  byte[] fft;
  long openedAt, heardAt;
  boolean wasPlaying;
  float level, avg, peak = 60;

  public void close() {
    if (viz != null) {
      try { viz.setEnabled(false); } catch (RuntimeException ignored) {}
      viz.release();
    }
    viz = null;
    level = 0;
  }

  private static float band(byte[] f, int lo, int hi) { // average strength between two bins
    float sum = 0;
    for (int k = lo; k <= hi; k++) {
      float m = (float) Math.hypot(f[2 * k], f[2 * k + 1]);
      sum += m * m;
    }
    return (float) Math.sqrt(sum / (hi - lo + 1));
  }

  // Returns a smoothed 0..1 bass level.
  public float update(Context c) {
    long t = SystemClock.elapsedRealtime();
    boolean playing = ((AudioManager) c.getSystemService(Context.AUDIO_SERVICE)).isMusicActive();
    if (viz != null && playing && t - openedAt > 2000 && (!wasPlaying || t - heardAt > 1500))
      close(); // reconnect
    wasPlaying = playing;
    float target = 0;
    try {
      if (viz == null) {
        viz = new Visualizer(0);
        if (!viz.getEnabled())
          viz.setCaptureSize(Visualizer.getCaptureSizeRange()[1]);
        viz.setEnabled(true);
        fft = new byte[viz.getCaptureSize()];
        openedAt = heardAt = t;
      } else if (playing && viz.getFft(fft) == Visualizer.SUCCESS) {
        for (byte x : fft)
          if (Math.abs(x) > 1) {
            heardAt = t;
            break;
          }
        float hz = viz.getSamplingRate() / 1000f / fft.length;
        int top = fft.length / 2 - 1;
        int lo = Math.max(1, Math.round(Config.f(c, "bassLo") / hz));
        int hi = Math.min(top,
            Math.max(lo, Math.round(Config.f(c, "bassHi") / hz)));
        float bass = band(fft, lo, hi);
        float mid = band(fft, Math.min(top, Math.round(300 / hz)),
            Math.min(top, Math.max(Math.round(300 / hz), Math.round(2500 / hz))));
        // Pickiness: how much louder the bass must be than voices and cymbals.
        float gate = Config.f(c, "bassGate") <= 0 ? 1
            : Math.max(0, Math.min(1,
                (bass / (mid + 1) - Config.f(c, "bassGate") * 0.5f) / 0.4f));
        peak = Math.max(bass, peak * 0.995f);
        float floor = Config.f(c, "bassFloor");
        float scale = Config.p(c).getBoolean("bassAuto", true) ? Math.max(peak, 40) : 90;
        float raw = Math.max(0, Math.min(1, (bass - floor) / Math.max(10, scale - floor)));
        if (Config.p(c).getBoolean("bassKick", false)) { // react only to sudden hits
          float s = Config.f(c, "bassKickSens");
          raw = Math.max(0, Math.min(1, (bass - avg * s) / (avg * s + 15) * 2));
        }
        avg += (bass - avg) * 0.03f;
        target = raw * gate;
      }
    } catch (RuntimeException e) {
      Log.w("FoldLines", "bass", e);
      close();
    }
    level += (target - level)
        * (target > level ? Config.f(c, "bassAttack") : Config.f(c, "bassRelease"));
    return level;
  }
}
