package com.foldlines.audio;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.IBinder;
import android.util.Log;
import com.foldlines.Config;
import com.foldlines.Main;

// Android only lets an app hear audio in the background while a service like this is running.
public class BassService extends Service {
  public static void sync(Context c) {
    Intent i = new Intent(c, BassService.class);
    boolean on = (Config.p(c).getBoolean("shake", false)
        || Config.p(c).getBoolean("hinge", true)
        || Config.p(c).getBoolean("tilt", false))
        && c.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == 0;
    try {
      if (on)
        c.startForegroundService(i);
      else
        c.stopService(i);
    } catch (RuntimeException e) {
      Log.w("FoldLines", "bass service", e);
    }
  }

  @Override
  public int onStartCommand(Intent intent, int flags, int id) {
    NotificationManager nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(
        new NotificationChannel("bass", "Bass shake", NotificationManager.IMPORTANCE_LOW));
    PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, Main.class),
        PendingIntent.FLAG_IMMUTABLE);
    Notification n = new Notification.Builder(this, "bass")
        .setSmallIcon(android.R.drawable.ic_media_play)
        .setContentTitle("Fold Lines is running")
        .setContentText("Tap to change settings")
        .setContentIntent(open)
        .setOngoing(true)
        .build();
    try {
      startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
    } catch (RuntimeException e) {
      Log.w("FoldLines", "bass service", e);
      stopSelf();
    }
    return START_NOT_STICKY;
  }

  @Override
  public IBinder onBind(Intent i) {
    return null;
  }
}
