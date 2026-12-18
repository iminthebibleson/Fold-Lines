package com.foldlines.ui;

import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.widget.LinearLayout;
import com.foldlines.Main;

// "Motion" tab: bass reactions, flow speed and folding effects.
public class MotionTab {
  private MotionTab() {
  }

  public static void build(final Main main) {
    final Ui ui = main.ui;

    ui.section("Bass shake", "", null);
    ui.demo(1, "Bright lines jiggle a tiny bit with the bass. Needs audio recording permission.");
    Controls.toggle(ui, "shake", "Shake bright lines with bass", false);
    ui.card.addView(ui.label("Live bass level (play music to test)", 13, ui.outline));
    main.meter = new Meter(main, ui.primary, ui.container);
    ui.card.addView(main.meter, new LinearLayout.LayoutParams(-1, ui.dp(14)));
    ui.card.addView(ui.label("Which lines shake", 13, ui.outline));
    Controls.chips(ui, "bassWho", new String[] { "Bright", "All", "Thin" });
    Controls.slider(ui, "shakeAmt");
    Controls.slider(ui, "shakeSpeed");

    ui.section("Bass detection");
    ui.card.addView(ui.label(
        "Fine tune what counts as bass. The meter above shows the result.", 13, ui.outline));
    Controls.toggle(ui, "bassAuto", "Auto volume match", true);
    Controls.toggle(ui, "bassKick", "Only react to hits (kick drums)", false);
    for (String k : new String[] { "bassLo", "bassHi", "bassGate", "bassFloor", "bassKickSens",
        "bassAttack", "bassRelease" })
      Controls.slider(ui, k);

    ui.section("More bass reactions");
    for (String k : new String[] { "bassPump", "bassZoom", "bassGlow" })
      Controls.slider(ui, k);

    ui.section("Flow");
    Controls.slider(ui, "speed");
    Controls.slider(ui, "angle");
    Controls.slider(ui, "fps");

    ui.section("Folding");
    ui.demo(4, "When you fold or unfold, the lines sweep out from the crease.");
    Controls.toggle(ui, "sweep", "Sweep animation", true);
    ui.divider();
    ui.demo(0, "The wallpaper softens while you bend the phone, then sharpens when you stop.");
    main.hingeView = ui.label("Hinge sensor: checking\u2026", 13, ui.outline);
    ui.card.addView(main.hingeView);
    Sensor hs = main.sm.getDefaultSensor(36);
    if (hs == null)
      hs = main.sm.getDefaultSensor(36, true);
    if (hs == null)
      main.hingeView.setText("Hinge sensor: not found on this phone");
    else
      main.sm.registerListener(main.hingeListener, hs, SensorManager.SENSOR_DELAY_UI);
    Controls.toggle(ui, "hinge", "Hinge blur", true);
    Controls.slider(ui, "anim");
    Controls.slider(ui, "blur");
  }
}
