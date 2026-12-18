package com.foldlines.wall;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import com.foldlines.color.Music;

// Live wallpaper service: reads the hinge and tilt sensors and owns the render engine.
public class Wall extends WallpaperService implements SensorEventListener {
  static final int HINGE = 36; // Sensor.TYPE_HINGE_ANGLE
  static final long WINDOW = 2500, ANIM = 1400;

  volatile long hingeMoved = -100000;
  volatile float angle = Float.NaN;
  float ref = Float.NaN;
  SensorManager sensors;
  final Music music = new Music();

  volatile float tiltX, tiltY, tapX, tapY;
  volatile long tapAt = -100000;

  @Override
  public void onCreate() {
    super.onCreate();
    sensors = (SensorManager) getSystemService(SENSOR_SERVICE);
    Sensor s = sensors.getDefaultSensor(HINGE);
    if (s == null)
      s = sensors.getDefaultSensor(HINGE, true);
    if (s != null)
      sensors.registerListener(this, s, SensorManager.SENSOR_DELAY_GAME);
  }

  @Override
  public void onDestroy() {
    sensors.unregisterListener(this);
    super.onDestroy();
  }

  @Override
  public void onSensorChanged(SensorEvent e) {
    if (e.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
      tiltX += (e.values[0] / 9.8f - tiltX) * 0.08f;
      tiltY += (e.values[1] / 9.8f - tiltY) * 0.08f;
      return;
    }
    float a = e.values[0];
    angle = a;
    // Compare with a reference so that slow folds count too.
    if (Float.isNaN(ref))
      ref = a;
    else if (Math.abs(a - ref) > 2f) {
      hingeMoved = SystemClock.elapsedRealtime();
      ref = a;
    }
  }

  @Override
  public void onAccuracyChanged(Sensor s, int a) {
  }

  @Override
  public Engine onCreateEngine() {
    return new WallEngine(this);
  }
}
