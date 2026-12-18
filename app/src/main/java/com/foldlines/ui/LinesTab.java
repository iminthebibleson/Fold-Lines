package com.foldlines.ui;

import com.foldlines.Config;
import com.foldlines.Main;

// "Lines" tab: presets, shape and stroke settings.
public class LinesTab {
  private LinesTab() {
  }

  public static void build(final Main main) {
    final Ui ui = main.ui;

    ui.section("Presets", "", new Runnable() {
      public void run() {
        Config.p(main).edit().putInt("seed", (int) (Math.random() * 50)).apply();
      }
    });
    Controls.groupButtons(ui, new String[] { "Classic", "Calm", "Neon" }, new Runnable[] {
        new Runnable() {
          public void run() {
            preset(main, 2, 16, 5, 2.6f, 1.8f, 0, 0.045f);
          }
        }, new Runnable() {
          public void run() {
            preset(main, 1.4f, 10, 4, 2, 1.2f, 0, 0.02f);
          }
        }, new Runnable() {
          public void run() {
            preset(main, 1.8f, 12, 6, 2, 2, 0.8f, 0.05f);
          }
        } });
    ui.card.addView(ui.pill("Shuffle pattern", true, new Runnable() {
      public void run() {
        Config.p(main).edit().putInt("seed", (int) (Math.random() * 50)).apply();
      }
    }));

    ui.section("Shape");
    for (String k : new String[] { "zoom", "count", "every", "warp" })
      Controls.slider(ui, k);
    ui.section("Stroke");
    for (String k : new String[] { "bold", "thin", "boldA", "thinA" })
      Controls.slider(ui, k);
  }

  static void preset(Main main, float zoom, float count, float bold, float thin, float warp,
      float halo, float speed) {
    Config.p(main).edit().putFloat("zoom", zoom).putFloat("count", count).putFloat("bold", bold)
        .putFloat("thin", thin).putFloat("warp", warp).putFloat("halo", halo)
        .putFloat("speed", speed).apply();
    main.build();
  }
}
