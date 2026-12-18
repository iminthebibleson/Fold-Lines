package com.foldlines.ui;

import com.foldlines.Main;

// "Effects" tab: touch, depth, look, night and power settings.
public class EffectsTab {
  private EffectsTab() {
  }

  public static void build(Main main) {
    Ui ui = main.ui;

    ui.section("Touch");
    ui.demo(3, "Tap the home screen and a ripple spreads through the lines.");
    Controls.toggle(ui, "tap", "Ripple where you tap", true);
    Controls.slider(ui, "ripple");

    ui.section("Depth");
    ui.demo(2, "Tilt the phone and the lines slide a little, like looking into a window.");
    Controls.toggle(ui, "tilt", "Tilt parallax", false);
    Controls.slider(ui, "tiltAmt");
    Controls.slider(ui, "halo");
    Controls.slider(ui, "vig");

    ui.section("Look");
    Controls.toggle(ui, "mirror", "Mirror across the crease", false);
    Controls.toggle(ui, "dtap", "Double tap to shuffle the pattern", true);
    for (String k : new String[] { "terrain", "grain", "dash" })
      Controls.slider(ui, k);

    ui.section("Night");
    Controls.toggle(ui, "night", "Dim between 10pm and 6am", false);
    Controls.slider(ui, "nightDim");

    ui.section("Power");
    ui.demo(5, "The bright lines breathe softly while the phone charges.");
    Controls.toggle(ui, "charge", "Pulse while charging", false);
    Controls.toggle(ui, "saver", "Ease off in Battery Saver", true);
  }
}
