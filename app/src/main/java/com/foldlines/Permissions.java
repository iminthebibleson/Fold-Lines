package com.foldlines;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.PowerManager;
import android.widget.TextView;
import com.foldlines.ui.Ui;
import java.util.HashSet;
import java.util.Set;

// Explains and asks for the three permissions the wallpaper can use.
public class Permissions {
  public static final String[][] WHY = { { "Audio recording",
      "Lets the bass shake hear the music your phone plays. Nothing is saved or sent anywhere." },
      { "Music access",
          "Lets album colors see which song and cover are playing. Fold Lines never reads your notifications." },
      { "Run in background",
          "Keeps bass shake, tilt and hinge blur working while you use other apps." } };

  private static final Set<Integer> asked = new HashSet<Integer>();

  private Permissions() {
  }

  public static boolean missing(Main m, int step) {
    if (step == 0)
      return m.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != 0;
    if (step == 1)
      return com.foldlines.color.Music.status(m).endsWith("OFF");
    return !((PowerManager) m.getSystemService(Main.POWER_SERVICE))
        .isIgnoringBatteryOptimizations(m.getPackageName());
  }

  public static void ask(final Main m, int step) {
    if (step == 0) {
      askAudio(m);
      return;
    }
    final Intent i = step == 1
        ? new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
        : new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
            Uri.parse("package:" + m.getPackageName()));
    new AlertDialog.Builder(m).setTitle(WHY[step][0]).setMessage(WHY[step][1] + (step == 1
        ? "\n\nIf the switch is greyed out: Settings, Apps, Fold Lines, menu, Allow restricted settings."
        : "")).setPositiveButton("Continue", new DialogInterface.OnClickListener() {
          public void onClick(DialogInterface d, int w) {
            m.startActivity(i);
          }
        }).setNegativeButton("Not now", null).show();
  }

  public static void askNext(Main m) {
    for (int step = 0; step < 3; step++) {
      if (asked.contains(step) || !missing(m, step))
        continue;
      asked.add(step);
      ask(m, step);
      return;
    }
  }

  public static void askAudio(Main m) {
    if (m.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != 0)
      m.requestPermissions(new String[] { android.Manifest.permission.RECORD_AUDIO }, 1);
  }

  // Shows a checklist of permissions inside the current card.
  public static void rows(Ui ui, final Main m) {
    for (int i = 0; i < 3; i++) {
      final int step = i;
      boolean ok = !missing(m, i);
      TextView t = ui.label((ok ? "\u2713  " : "\u2717  ") + WHY[i][0], 16, ok ? ui.primary : ui.text);
      t.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
      ui.card.addView(t);
      ui.card.addView(ui.label(WHY[i][1], 13, ui.outline));
      if (!ok)
        ui.card.addView(ui.pill("Allow", false, new Runnable() {
          public void run() {
            ask(m, step);
          }
        }));
      if (i < 2)
        ui.divider();
    }
  }
}
