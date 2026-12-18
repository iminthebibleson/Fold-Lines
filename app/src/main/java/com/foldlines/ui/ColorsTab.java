package com.foldlines.ui;

import android.content.Intent;
import com.foldlines.Config;
import com.foldlines.Main;
import com.foldlines.color.Music;

// "Colors" tab: album art colors and idle colors.
public class ColorsTab {
  private ColorsTab() {
  }

  public static void build(final Main main) {
    final Ui ui = main.ui;

    ui.section("Album colors", "", new Runnable() {
      public void run() {
        main.startActivity(
            new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
      }
    });
    ui.demo(6, "Colors from the song cover now playing fade into the lines.");
    Controls.toggle(ui, "album", "Use album art colors", true);
    Controls.chips(ui, "style4", Config.STYLES);
    Controls.slider(ui, "contrast");
    Controls.toggle(ui, "ppure", "Pure black background", false);
    ui.divider();
    ui.card.addView(ui.label(Music.status(main), 13, ui.outline));
    ui.card.addView(ui.pill("Music access", false, new Runnable() {
      public void run() {
        main.startActivity(
            new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
      }
    }));
    Controls.slider(ui, "glow");
    Controls.slider(ui, "fade");
    Controls.slider(ui, "linger");

    ui.section("When nothing plays");
    Controls.chips(ui, "idle", Config.IDLE);
    if (Config.p(main).getInt("idle", 0) == 2)
      for (int i = 0; i < 4; i++)
        ui.hex(i);
    if (Config.p(main).getInt("idle", 0) == 3)
      Controls.chips(ui, "idleSeed", Config.SEED_NAMES);
  }
}
