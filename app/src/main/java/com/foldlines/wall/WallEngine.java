package com.foldlines.wall;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.opengl.EGL14;
import android.opengl.GLES20;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.PowerManager;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import com.foldlines.Config;
import com.foldlines.audio.Bass;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;

// Wallpaper engine: frame timing, sensor/input state and shader uniforms.
class WallEngine extends WallpaperService.Engine implements Choreographer.FrameCallback {
  final Wall wall;
  HandlerThread thread;
  Handler h;
  final Gl gl = new Gl();

  int w, ht;
  boolean visible, pending;
  long animStart = -100000, screenChanged, lastDraw, lastTap;
  float blur, beat;
  boolean charging;
  long nextDelay;
  final Bass an = new Bass();

  WallEngine(Wall wall) {
    wall.super();
    this.wall = wall;
  }

  boolean saver() {
    return Config.p(wall).getBoolean("saver", true)
        && ((PowerManager) wall.getSystemService(Context.POWER_SERVICE)).isPowerSaveMode();
  }

  @Override
  public void onTouchEvent(MotionEvent e) {
    if (e.getAction() == MotionEvent.ACTION_DOWN) {
      long n = SystemClock.elapsedRealtime();
      // Double-tap shuffles the pattern.
      if (Config.p(wall).getBoolean("dtap", true) && n - lastTap < 350)
        Config.p(wall).edit().putInt("seed", (int) (Math.random() * 50)).apply();
      lastTap = n;
      wall.tapX = e.getX();
      wall.tapY = e.getY();
      wall.tapAt = n;
    }
  }

  float bass() {
    boolean want = !saver() && Config.p(wall).getBoolean("shake", false)
        && wall.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == 0;
    if (!want) {
      an.close();
      return beat = 0;
    }
    return beat = an.update(wall);
  }

  void stopAudio() {
    an.close();
  }

  float smooth(float lo, float hi, float v) {
    float t = Math.max(0, Math.min(1, (v - lo) / (hi - lo)));
    return t * t * (3 - 2 * t);
  }

  @Override
  public void onCreate(SurfaceHolder holder) {
    super.onCreate(holder);
    setTouchEventsEnabled(true);
    thread = new HandlerThread("gl");
    thread.start();
    h = new Handler(thread.getLooper());
  }

  @Override
  public void onSurfaceChanged(final SurfaceHolder holder, int f, final int width,
      final int height) {
    h.post(new Runnable() {
      public void run() {
        w = width;
        ht = height;
        if (gl.surf == EGL14.EGL_NO_SURFACE)
          gl.init(holder.getSurface(), asset("lines.frag"));
        boolean inner = Math.min(w, ht) > 0.7f * Math.max(w, ht);
        SharedPreferences p = wall.getSharedPreferences("s", 0);
        if (p.contains("inner") && p.getBoolean("inner", false) != inner) {
          screenChanged = SystemClock.elapsedRealtime();
          pending = true;
        }
        p.edit().putBoolean("inner", inner).apply();
        restart();
      }
    });
  }

  @Override
  public void onVisibilityChanged(final boolean v) {
    h.post(new Runnable() {
      public void run() {
        visible = v;
        if (!v)
          stopAudio();
        restart();
      }
    });
    setTilt(v && Config.p(wall).getBoolean("tilt", false));
  }

  void setTilt(boolean on) {
    Sensor s = wall.sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    if (s == null)
      return;
    wall.sensors.unregisterListener(wall, s);
    if (on)
      wall.sensors.registerListener(wall, s, SensorManager.SENSOR_DELAY_GAME);
  }

  // Blocks until GL has let go of the surface.
  @Override
  public void onSurfaceDestroyed(SurfaceHolder holder) {
    final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
    h.post(new Runnable() {
      public void run() {
        Choreographer.getInstance().removeFrameCallback(WallEngine.this);
        stopAudio();
        gl.release();
        done.countDown();
      }
    });
    try {
      done.await();
    } catch (InterruptedException ignored) {
    }
  }

  @Override
  public void onDestroy() {
    thread.quitSafely();
    super.onDestroy();
  }

  void restart() {
    Choreographer c = Choreographer.getInstance();
    c.removeFrameCallback(this);
    if (visible && gl.surf != EGL14.EGL_NO_SURFACE)
      c.postFrameCallback(this);
  }

  String asset(String name) {
    try (InputStream in = wall.getAssets().open(name)) {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] b = new byte[4096];
      for (int n; (n = in.read(b)) > 0;)
        out.write(b, 0, n);
      return out.toString("UTF-8");
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public void doFrame(long nanos) {
    if (!visible || gl.surf == EGL14.EGL_NO_SURFACE)
      return;
    Choreographer.getInstance().postFrameCallbackDelayed(this, nextDelay);
    long now = SystemClock.elapsedRealtime();
    // Animate only if the screen swapped AND the hinge moved around the same time.
    if (pending && Math.abs(wall.hingeMoved - screenChanged) < Wall.WINDOW) {
      animStart = now;
      pending = false;
    }
    if (pending && now - screenChanged > Wall.WINDOW)
      pending = false;
    SharedPreferences cfg = Config.p(wall);
    float len = Config.f(wall, "anim") * 1000;
    float intro = cfg.getBoolean("sweep", true) && len > 0
        ? Math.min(1f, (now - animStart) / len) : 1f;
    // Blur follows the hinge angle while it moves, then clears once you hold still.
    float target = 0, a = wall.angle;
    if (!Float.isNaN(a) && now - wall.hingeMoved < 1200)
      target = Math.min(w, ht) > 0.7f * Math.max(w, ht)
          ? 1 - smooth(70, 172, a) : smooth(2, 70, a);
    boolean saving = saver();
    boolean calm = intro >= 1f && target == 0 && blur < 0.01f && !wall.music.fading()
        && beat < 0.02f && now - wall.tapAt > 1200
        && (saving || !cfg.getBoolean("tilt", false));
    // When nothing is animating, sleep between frames instead of waking every refresh.
    nextDelay = calm
        ? Math.max(0, (long) (1000 / (saving ? 15 : Config.f(wall, "fps"))) - 8) : 0;
    lastDraw = now;
    wall.music.step(wall);
    gl.begin(w, ht);
    GLES20.glUniform2f(gl.loc("resolution"), w, ht);
    GLES20.glUniform1f(gl.loc("time"), (now % 20000000L) / 1000f);
    GLES20.glUniform1f(gl.loc("intro"), intro);
    GLES20.glUniform1f(gl.loc("blur"),
        cfg.getBoolean("hinge", true) ? blur * Config.f(wall, "blur") : 0);
    for (String k : new String[] { "speed", "zoom", "count", "every", "bold", "thin", "boldA",
        "thinA", "glow" })
      GLES20.glUniform1f(gl.loc(k), Config.f(wall, k));
    String[] u = { "COLOR_BG", "COLOR_PRIMARY", "COLOR_SECONDARY", "COLOR_TERTIARY" };
    for (int i = 0; i < 4; i++)
      GLES20.glUniform3fv(gl.loc(u[i]), 1, wall.music.now, i * 3);
    GLES20.glUniform3fv(gl.loc("COLOR_ACCENT"), 1, wall.music.now, 12);
    GLES20.glUniform1f(gl.loc("lift"), wall.music.now[15]);
    for (String k : new String[] { "warp", "angle", "halo", "vig", "ripple" })
      GLES20.glUniform1f(gl.loc(k), Config.f(wall, k));
    float hit = bass();
    GLES20.glUniform1f(gl.loc("shake"), hit * Config.f(wall, "shakeAmt"));
    GLES20.glUniform1f(gl.loc("pump"), hit * Config.f(wall, "bassPump"));
    GLES20.glUniform1f(gl.loc("punch"), hit * Config.f(wall, "bassZoom"));
    GLES20.glUniform1f(gl.loc("bglow"), hit * Config.f(wall, "bassGlow"));
    GLES20.glUniform1f(gl.loc("who"), cfg.getInt("bassWho", 0));
    GLES20.glUniform1f(gl.loc("mirror"), cfg.getBoolean("mirror", false) ? 1 : 0);
    for (String k : new String[] { "terrain", "grain", "dash" })
      GLES20.glUniform1f(gl.loc(k), Config.f(wall, k));
    int hr = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
    GLES20.glUniform1f(gl.loc("night"),
        cfg.getBoolean("night", false) && (hr >= 22 || hr < 6)
            ? Config.f(wall, "nightDim") : 0);
    GLES20.glUniform1f(gl.loc("phase"),
        (float) ((now / 1000.0 * Config.f(wall, "shakeSpeed")) % (2 * Math.PI)));
    GLES20.glUniform1f(gl.loc("seed"), cfg.getInt("seed", 0));
    float age = cfg.getBoolean("tap", true) ? Math.min(1f, (now - wall.tapAt) / 1200f) : 1f;
    GLES20.glUniform3f(gl.loc("tap"), wall.tapX, ht - wall.tapY, age);
    boolean tilt = !saving && cfg.getBoolean("tilt", false);
    float depth = tilt ? 0.05f * Config.f(wall, "tiltAmt") : 0;
    GLES20.glUniform2f(gl.loc("shift"), wall.tiltX * depth, wall.tiltY * depth);
    if (now - batteryChecked > 2000) {
      batteryChecked = now;
      charging = ((BatteryManager) wall.getSystemService(Context.BATTERY_SERVICE)).isCharging();
    }
    float pulse = charging && cfg.getBoolean("charge", false)
        ? (float) (0.5 + 0.5 * Math.sin(now / 600.0)) : 0;
    GLES20.glUniform1f(gl.loc("pulse"), pulse);
    gl.draw();
  }

  long batteryChecked;
}
