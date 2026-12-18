package com.foldlines.ui;

import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import com.foldlines.Config;
import com.foldlines.Main;
import com.foldlines.Permissions;
import com.foldlines.audio.BassService;

// Reusable controls: button groups, chips, sliders and switches.
public class Controls {
  private Controls() {
  }

  // Connected group for horizontal preset buttons.
  public static void groupButtons(Ui ui, String[] names, final Runnable[] actions) {
    LinearLayout row = new LinearLayout(ui.main);
    row.setOrientation(LinearLayout.HORIZONTAL);
    int outerR = 22, innerR = 6;
    for (int i = 0; i < names.length; i++) {
      final int idx = i;
      boolean first = (i == 0), last = (i == names.length - 1);
      int tl = first ? outerR : innerR, bl = first ? outerR : innerR;
      int tr = last ? outerR : innerR, br = last ? outerR : innerR;

      TextView t = ui.label(names[i], 14, ui.text);
      t.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
      t.setGravity(Gravity.CENTER);
      t.setPadding(ui.dp(12), ui.dp(12), ui.dp(12), ui.dp(12));
      t.setBackground(ui.roundCorners(ui.container, tl, tr, br, bl,
          ui.withAlpha(ui.outline, 30), 1));
      ui.addSpringOnly(t, 0.93f);
      t.setOnClickListener(new View.OnClickListener() {
        public void onClick(View v) {
          actions[idx].run();
        }
      });

      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
      if (!first)
        lp.leftMargin = ui.dp(3);
      row.addView(t, lp);
    }
    LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
    rp.topMargin = ui.dp(4);
    rp.bottomMargin = ui.dp(6);
    ui.card.addView(row, rp);
  }

  // Connected Material 3 Expressive 2-column segmented chips.
  public static void chips(Ui ui, final String key, String[] names) {
    final Main main = ui.main;
    LinearLayout row = null;
    int chosen = Config.p(main).getInt(key, 0);
    int outerR = 18, innerR = 6, activeR = 22;

    for (int i = 0; i < names.length; i++) {
      final int n = i;
      boolean active = (i == chosen);
      boolean leftCol = (i % 2 == 0);
      boolean rightCol = (i % 2 == 1) || (i == names.length - 1);

      if (leftCol) {
        row = new LinearLayout(main);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = ui.dp(i == 0 ? 4 : 3);
        ui.card.addView(row, rp);
      }

      int tl = active ? activeR : (leftCol ? outerR : innerR);
      int bl = active ? activeR : (leftCol ? outerR : innerR);
      int tr = active ? activeR : (rightCol ? outerR : innerR);
      int br = active ? activeR : (rightCol ? outerR : innerR);

      TextView t = ui.label(names[i], 14, active ? ui.onPrimary : ui.text);
      t.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
      t.setGravity(Gravity.CENTER);
      t.setPadding(ui.dp(12), ui.dp(12), ui.dp(12), ui.dp(12));
      t.setBackground(active ? ui.roundCorners(ui.primary, tl, tr, br, bl, 0, 0)
          : ui.roundCorners(ui.container, tl, tr, br, bl, ui.withAlpha(ui.outline, 24), 1));
      ui.addSpringOnly(t, 0.94f);
      t.setOnClickListener(new View.OnClickListener() {
        public void onClick(View v) {
          Config.p(main).edit().putInt(key, n).apply();
          if (key.equals("ui_accent"))
            main.recreate();
          else
            main.build();
        }
      });

      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1f);
      if (!leftCol)
        p.leftMargin = ui.dp(3);
      row.addView(t, p);
    }
  }

  // Material You style preset picker: color swatch, name and a small preview of the
  // generated palette. Selected cards get a tinted fill and accent border.
  public static void themePicker(Ui ui, final String key, String[] names, int[] seeds) {
    final Main main = ui.main;
    final int chosen = Config.p(main).getInt(key, 0);
    LinearLayout row = null;
    for (int i = 0; i < names.length; i++) {
      final int n = i;
      boolean left = i % 2 == 0;
      if (left) {
        row = new LinearLayout(main);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = ui.dp(i == 0 ? 4 : 8);
        ui.card.addView(row, rp);
      }
      boolean active = i == chosen;
      LinearLayout tile = new LinearLayout(main);
      tile.setOrientation(LinearLayout.VERTICAL);
      tile.setPadding(ui.dp(12), ui.dp(12), ui.dp(12), ui.dp(12));
      tile.setBackground(ui.roundCorners(active ? ui.withAlpha(ui.primary, 34) : ui.container,
          24, 24, 24, 24, active ? ui.primary : ui.withAlpha(ui.outline, 24), active ? 2 : 1));
      ui.addSpringOnly(tile, 0.95f);

      LinearLayout top = new LinearLayout(main);
      top.setOrientation(LinearLayout.HORIZONTAL);
      top.setGravity(Gravity.CENTER_VERTICAL);

      // System shows the phone's real Material You colors, not the selected preset.
      int[] sc = i == 0 ? Ui.systemScheme(main) : Ui.scheme(seeds[i]);
      View dot = new View(main);
      GradientDrawable circle = new GradientDrawable();
      circle.setShape(GradientDrawable.OVAL);
      circle.setColor(sc[4]);
      circle.setStroke(ui.dp(1), ui.withAlpha(0xFFFFFFFF, 50));
      dot.setBackground(circle);
      LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(ui.dp(34), ui.dp(34));
      dp.rightMargin = ui.dp(10);
      top.addView(dot, dp);

      TextView name = ui.label(names[i], 14, ui.text);
      name.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
      name.setPadding(0, 0, 0, 0);
      top.addView(name, new LinearLayout.LayoutParams(0, -2, 1));

      if (active) {
        TextView mark = ui.label("\u2713", 16, ui.primary);
        mark.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
        mark.setPadding(0, 0, 0, 0);
        top.addView(mark);
      }
      tile.addView(top, new LinearLayout.LayoutParams(-1, -2));

      // Mini preview of background, raised surface, primary, secondary and tertiary.
      int[] picks = new int[] { sc[0], sc[2], sc[4], sc[8], sc[9] };
      LinearLayout strip = new LinearLayout(main);
      strip.setOrientation(LinearLayout.HORIZONTAL);
      for (int k = 0; k < picks.length; k++) {
        View bar = new View(main);
        bar.setBackground(ui.round(picks[k], 5));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, ui.dp(8), 1f);
        if (k > 0)
          bp.leftMargin = ui.dp(4);
        strip.addView(bar, bp);
      }
      LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
      sp.topMargin = ui.dp(10);
      tile.addView(strip, sp);

      tile.setOnClickListener(new View.OnClickListener() {
        public void onClick(View v) {
          Config.p(main).edit().putInt(key, n).apply();
          main.recreate();
        }
      });

      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
      if (!left)
        lp.leftMargin = ui.dp(8);
      row.addView(tile, lp);
      if (left && i == names.length - 1) {
        View spacer = new View(main);
        row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
      }
    }
  }

  public static void slider(Ui ui, String id) {
    final Main main = ui.main;
    Object[] found = null;
    for (Object[] o : Config.SLIDERS)
      if (o[0].equals(id))
        found = o;
    final String key = id, name = (String) found[1];
    final float min = (Float) found[2], max = (Float) found[3];
    final boolean whole = key.equals("count") || key.equals("every") || key.equals("fps")
        || key.equals("angle");
    float v = Config.f(main, key);
    final TextView t = ui.label(name + "  \u00b7  " + ui.fmt(v), 14, ui.text);
    t.setPadding(0, ui.dp(8), 0, ui.dp(2));

    SeekBar b = new SeekBar(main);
    LayerDrawable track = new LayerDrawable(new Drawable[] { ui.round(ui.container, 8),
        new ClipDrawable(ui.round(ui.primary, 8), Gravity.LEFT, ClipDrawable.HORIZONTAL) });
    track.setId(0, android.R.id.background);
    track.setId(1, android.R.id.progress);
    for (int i = 0; i < 2; i++) {
      track.setLayerHeight(i, ui.dp(16));
      track.setLayerGravity(i, Gravity.CENTER_VERTICAL | Gravity.FILL_HORIZONTAL);
    }
    GradientDrawable thumb = ui.round(ui.primary, 3);
    thumb.setSize(ui.dp(6), ui.dp(38));
    b.setProgressDrawable(track);
    b.setThumb(thumb);
    b.setSplitTrack(true);
    b.setMax(200);
    b.setProgress(Math.round((v - min) / (max - min) * 200));
    b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
      public void onProgressChanged(SeekBar bar, int p, boolean user) {
        if (!user)
          return;
        float x = min + (max - min) * p / 200f;
        if (whole)
          x = Math.round(x);
        Config.p(main).edit().putFloat(key, x).apply();
        t.setText(name + "  \u00b7  " + ui.fmt(x));
      }

      public void onStartTrackingTouch(SeekBar bar) {
      }

      public void onStopTrackingTouch(SeekBar bar) {
        if (key.startsWith("ui_"))
          main.recreate();
      }
    });
    ui.card.addView(t);
    ui.card.addView(b, new LinearLayout.LayoutParams(-1, ui.dp(46)));
  }

  static Drawable states(Ui ui, int onColor, int offColor, int w, int h, int inset) {
    StateListDrawable d = new StateListDrawable();
    for (int i = 0; i < 2; i++) {
      GradientDrawable g = ui.round(i == 0 ? onColor : offColor, 20);
      g.setSize(ui.dp(w), ui.dp(h));
      d.addState(i == 0 ? new int[] { android.R.attr.state_checked } : new int[] {},
          new InsetDrawable(g, ui.dp(inset)));
    }
    return d;
  }

  public static void toggle(Ui ui, final String key, String name, boolean def) {
    final Main main = ui.main;
    Switch s = new Switch(main);
    s.setText(name);
    s.setTextColor(ui.text);
    s.setTextSize(15 * Config.f(main, "ui_text"));
    s.setPadding(0, ui.dp(10), 0, ui.dp(10));
    s.setThumbDrawable(states(ui, ui.onPrimary, ui.outline, 28, 28, 4));
    s.setTrackDrawable(states(ui, ui.primary, ui.container, 56, 32, 0));
    s.setSwitchMinWidth(ui.dp(56));
    s.setChecked(Config.p(main).getBoolean(key, def));
    s.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
      public void onCheckedChanged(CompoundButton b, boolean on) {
        Config.p(main).edit().putBoolean(key, on).apply();
        if (key.equals("amoled") || key.equals("compact"))
          main.recreate();
        if (key.equals("shake")) {
          if (on)
            Permissions.askAudio(main);
          BassService.sync(main);
        }
      }
    });
    ui.card.addView(s);
  }
}
