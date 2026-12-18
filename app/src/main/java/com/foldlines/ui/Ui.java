package com.foldlines.ui;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.foldlines.Config;
import com.foldlines.Main;
import hct.Hct;
import palettes.TonalPalette;

// Material theme colors, drawables and small building blocks for the settings screen.
// One style only: Material You colors with Material 3 and Material 3 Expressive
// components, shapes and motion.
public class Ui {
  public final Main main;
  public final LinearLayout page;
  public LinearLayout card;

  public int bg, surface, surfaceHigh, primary, onPrimary, text, outline, container, secondary,
      tertiary;
  public final int error = 0xFFFFB4AB, onError = 0xFF601410;

  public Ui(Main main, LinearLayout page) {
    this.main = main;
    this.page = page;

    int accent = Config.p(main).getInt("ui_accent", 0);
    if (accent > 0 && accent < Config.UI_SEEDS.length)
      apply(scheme(Config.UI_SEEDS[accent]));
    else
      apply(systemScheme(main));

    if (Config.p(main).getBoolean("amoled", false)) {
      bg = 0xFF000000;
      surface = 0xFF0D0D10;
      surfaceHigh = 0xFF16181D;
    }
  }

  void apply(int[] s) {
    bg = s[0];
    surface = s[1];
    surfaceHigh = s[2];
    container = s[3];
    primary = s[4];
    onPrimary = s[5];
    text = s[6];
    outline = s[7];
    secondary = s[8];
    tertiary = s[9];
  }

  // Material You dark scheme from one seed color: background, surface, raised surface,
  // container, primary, on-primary, text, outline, secondary, tertiary.
  public static int[] scheme(int seed) {
    Hct h = Hct.fromInt(seed);
    double hue = h.getHue(), chroma = h.getChroma();
    TonalPalette p = TonalPalette.fromHueAndChroma(hue, Math.max(36, Math.min(64, chroma)));
    TonalPalette s = TonalPalette.fromHueAndChroma(hue, 16);
    TonalPalette t = TonalPalette.fromHueAndChroma(hue + 60, 24);
    TonalPalette n = TonalPalette.fromHueAndChroma(hue, 6);
    TonalPalette nv = TonalPalette.fromHueAndChroma(hue, 8);
    return new int[] { n.tone(4), n.tone(10), n.tone(15), n.tone(22), p.tone(80), p.tone(20),
        n.tone(92), nv.tone(70), s.tone(80), t.tone(80) };
  }

  // The phone's actual Material You palette. Android builds these colors from the
  // wallpaper and the color style the user picked in Wallpaper & style.
  public static int[] systemScheme(Main main) {
    return new int[] { sys(main, "neutral1_900", 0xFF141218),
        sys(main, "neutral1_800", 0xFF1D1B20), sys(main, "neutral2_800", 0xFF211F26),
        sys(main, "neutral2_700", 0xFF2B2930), sys(main, "accent1_200", 0xFFD0BCFF),
        sys(main, "accent1_800", 0xFF381E72), sys(main, "neutral1_50", 0xFFE6E0E9),
        sys(main, "neutral2_400", 0xFF938F99), sys(main, "accent2_200", 0xFFCCC2DC),
        sys(main, "accent3_200", 0xFFEFB8C8) };
  }

  static int sys(Main main, String name, int fallback) {
    int id = main.getResources().getIdentifier("system_" + name, "color", "android");
    if (id == 0)
      return fallback;
    try {
      return main.getColor(id);
    } catch (RuntimeException e) {
      return fallback;
    }
  }

  public int dp(int v) {
    return (int) (v * main.getResources().getDisplayMetrics().density);
  }

  public int withAlpha(int color, int alpha) {
    return (color & 0x00FFFFFF) | (alpha << 24);
  }

  public GradientDrawable round(int color, int radius) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(color);
    g.setCornerRadius(dp(radius) * Config.f(main, "ui_round"));
    return g;
  }

  // Per-corner radius drawable for connected button groups.
  public GradientDrawable roundCorners(int color, int tl, int tr, int br, int bl,
      int strokeColor, int strokeDp) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(color);
    float s = Config.f(main, "ui_round");
    g.setCornerRadii(new float[] { dp(tl) * s, dp(tl) * s, dp(tr) * s, dp(tr) * s, dp(br) * s,
        dp(br) * s, dp(bl) * s, dp(bl) * s });
    if (strokeDp > 0)
      g.setStroke(dp(strokeDp), strokeColor);
    return g;
  }

  public GradientDrawable roundStroke(int color, int radius, int strokeColor, int strokeDp) {
    GradientDrawable g = round(color, radius);
    g.setStroke(dp(strokeDp), strokeColor);
    return g;
  }

  // Spring + corner morph feedback when a button is pressed (Material 3 Expressive).
  public void addPressEffect(View v, final GradientDrawable bgDrawable, final int restRadius,
      final int pressRadius, final float scale) {
    v.setOnTouchListener(new View.OnTouchListener() {
      public boolean onTouch(View view, MotionEvent e) {
        int action = e.getAction();
        boolean down = action == MotionEvent.ACTION_DOWN;
        if (down || action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
          if (bgDrawable != null)
            bgDrawable.setCornerRadius(
                dp(down ? pressRadius : restRadius) * Config.f(main, "ui_round"));
          view.animate().scaleX(down ? scale : 1f).scaleY(down ? scale : 1f)
              .setInterpolator(new OvershootInterpolator(2.8f)).setDuration(220).start();
        }
        return false;
      }
    });
  }

  // Spring feedback that keeps asymmetric corners intact.
  public void addSpringOnly(View v, final float scale) {
    v.setOnTouchListener(new View.OnTouchListener() {
      public boolean onTouch(View view, MotionEvent e) {
        int action = e.getAction();
        boolean down = action == MotionEvent.ACTION_DOWN;
        if (down || action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
          view.animate().scaleX(down ? scale : 1f).scaleY(down ? scale : 1f)
              .setInterpolator(new OvershootInterpolator(3.0f)).setDuration(200).start();
        }
        return false;
      }
    });
  }

  public TextView label(String s, int size, int color) {
    TextView t = new TextView(main);
    t.setText(s);
    t.setTextSize(size * Config.f(main, "ui_text"));
    t.setTextColor(color);
    t.setPadding(0, dp(4), 0, dp(4));
    return t;
  }

  public void divider() {
    View d = new View(main);
    d.setBackgroundColor(withAlpha(outline, 28));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(1));
    p.topMargin = dp(8);
    p.bottomMargin = dp(8);
    card.addView(d, p);
  }

  public TextView circle(String glyph, int sizeDp, int bgColor, int fgColor,
      final Runnable action) {
    return circle(glyph, sizeDp, 18, bgColor, fgColor, action);
  }

  public TextView circle(String glyph, int sizeDp, int iconSize, int bgColor, int fgColor,
      final Runnable action) {
    TextView t = label(glyph, iconSize, fgColor);
    t.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    t.setGravity(Gravity.CENTER);
    t.setPadding(0, 0, 0, 0);
    GradientDrawable g = roundStroke(bgColor, sizeDp / 2, withAlpha(outline, 38), 1);
    t.setBackground(g);
    addPressEffect(t, g, sizeDp / 2, 14, 0.90f);
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp));
    p.setMargins(dp(8), 0, 0, 0);
    t.setLayoutParams(p);
    t.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        action.run();
      }
    });
    return t;
  }

  // Expressive pill button: squashes and morphs corners when pressed.
  public TextView pill(String s, boolean on, final Runnable action) {
    return pill(s, on, action, false);
  }

  public TextView pill(String s, boolean on, final Runnable action, boolean danger) {
    int buttonColor = danger ? error : (on ? primary : container);
    int buttonText = danger ? onError : (on ? onPrimary : text);
    final int rest = on ? 16 : 24;

    TextView t = label(s, 14, buttonText);
    t.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    final GradientDrawable g = round(buttonColor, rest);
    t.setBackground(g);
    t.setGravity(Gravity.CENTER);
    t.setPadding(dp(18), dp(12), dp(18), dp(12));

    addPressEffect(t, g, rest, 10, 0.93f);

    t.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        action.run();
      }
    });

    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
    p.setMargins(0, dp(4), dp(8), dp(4));
    t.setLayoutParams(p);
    return t;
  }

  // Section title with an optional eyebrow and quick action.
  public void sectionHeader(String title, String eyebrow, final Runnable quickAction) {
    LinearLayout row = new LinearLayout(main);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setGravity(Gravity.CENTER_VERTICAL);

    LinearLayout titles = new LinearLayout(main);
    titles.setOrientation(LinearLayout.VERTICAL);
    if (eyebrow != null) {
      TextView eb = label(eyebrow.toUpperCase(), 11, outline);
      eb.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
      eb.setLetterSpacing(0.08f);
      eb.setPadding(0, 0, 0, 0);
      titles.addView(eb);
    }
    TextView h = label(title, 20, primary);
    h.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    h.setPadding(0, 0, 0, 0);
    titles.addView(h);

    row.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));

    if (quickAction != null)
      row.addView(circle("\u203a", 34, 20, primary, onPrimary, quickAction));

    LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
    rp.topMargin = dp(18);
    rp.bottomMargin = dp(8);
    rp.leftMargin = dp(4);
    rp.rightMargin = dp(4);
    page.addView(row, rp);
  }

  public void section(String title) {
    section(title, null, null);
  }

  public void section(String title, String eyebrow, Runnable quickAction) {
    sectionHeader(title, eyebrow, quickAction);
    card = new LinearLayout(main);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setBackground(roundStroke(surface, 30, withAlpha(outline, 26), 1));
    int pad = Config.p(main).getBoolean("compact", false) ? 10 : 18;
    card.setPadding(dp(18), dp(pad), dp(18), dp(pad));
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.bottomMargin = dp(6);
    page.addView(card, p);
  }

  public void demo(int type, String words) {
    card.addView(new Demo(main, type, this), new LinearLayout.LayoutParams(-1, dp(64)));
    TextView w = label(words, 13, outline);
    w.setPadding(0, dp(6), 0, dp(8));
    card.addView(w);
  }

  public void hex(final int i) {
    card.addView(label(Config.NAMES[i] + " (hex)", 14, text));
    final EditText e = new EditText(main);
    e.setSingleLine();
    e.setTextColor(text);
    e.setBackground(round(container, 14));
    e.setPadding(dp(14), dp(10), dp(14), dp(10));
    e.setText(String.format("%06X", Config.p(main).getInt("c" + i, Config.ORIGINAL[i])));
    e.addTextChangedListener(new TextWatcher() {
      public void afterTextChanged(Editable s) {
        String v = s.toString().replace("#", "").trim();
        if (v.matches("[0-9a-fA-F]{6}"))
          Config.p(main).edit().putInt("c" + i, Integer.parseInt(v, 16)).apply();
      }

      public void beforeTextChanged(CharSequence s, int a, int b, int c) {
      }

      public void onTextChanged(CharSequence s, int a, int b, int c) {
      }
    });
    LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, -2);
    ep.bottomMargin = dp(8);
    card.addView(e, ep);
  }

  public String fmt(float v) {
    return v < 0.2f ? String.format("%.3f", v) : String.format("%.1f", v);
  }
}
