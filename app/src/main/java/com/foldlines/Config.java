package com.foldlines;

import android.content.Context;
import android.content.SharedPreferences;
import com.foldlines.color.Styles;

// Saved preferences, slider definitions and color presets.
public class Config {
  // Key, label, min, max, default.
  public static final Object[][] SLIDERS = {
      { "speed", "Flow speed", 0f, 0.15f, 0.045f }, { "zoom", "Zoom", 1f, 4f, 2f },
      { "count", "Line count", 6f, 30f, 16f }, { "every", "Bold line every", 2f, 8f, 4f },
      { "bold", "Bold thickness", 2f, 10f, 5f }, { "thin", "Thin thickness", 1f, 6f, 2.6f },
      { "boldA", "Bold brightness", 0.2f, 1f, 0.9f }, { "thinA", "Thin brightness", 0.1f, 1f, 0.45f },
      { "glow", "Album brightness boost", 0f, 1f, 1f },
      { "fade", "Color fade (seconds)", 0.2f, 3f, 0.6f },
      { "linger", "Keep colors after stop (seconds)", 0f, 15f, 4f },
      { "anim", "Fold sweep (seconds)", 0f, 3f, 1.4f },
      { "blur", "Hinge blur strength", 0f, 2f, 1f },
      { "shakeAmt", "Shake size", 0f, 10f, 3.5f }, { "shakeSpeed", "Shake speed", 5f, 40f, 18f },
      { "warp", "Twistiness", 0f, 4f, 1.8f },
      { "angle", "Flow direction (degrees)", 0f, 360f, 27f },
      { "halo", "Neon glow", 0f, 1f, 0f }, { "vig", "Edge fade", 0f, 1f, 0f },
      { "ripple", "Ripple strength", 0.2f, 2f, 0.8f },
      { "tiltAmt", "Tilt depth", 0.2f, 3f, 1f },
      { "fps", "Frame rate when calm", 15f, 60f, 24f },
      { "bassLo", "Lowest pitch (Hz)", 30f, 120f, 40f },
      { "bassHi", "Highest pitch (Hz)", 60f, 300f, 140f },
      { "bassGate", "Ignore voices and cymbals", 0f, 2f, 0.7f },
      { "bassFloor", "Quiet cutoff", 0f, 100f, 30f },
      { "bassAttack", "Reaction speed", 0.05f, 1f, 0.5f },
      { "bassRelease", "Fall speed", 0.02f, 0.5f, 0.12f },
      { "bassKickSens", "Hit sensitivity", 1f, 3f, 1.4f },
      { "bassPump", "Thickness pump", 0f, 1f, 0f },
      { "bassZoom", "Zoom punch", 0f, 0.3f, 0f },
      { "bassGlow", "Bass glow flash", 0f, 1f, 0f },
      { "terrain", "Terrain shading", 0f, 1f, 0f }, { "grain", "Film grain", 0f, 1f, 0f },
      { "dash", "Dashed lines", 0f, 1f, 0f },
      { "nightDim", "Night dimming", 0f, 0.8f, 0.35f },
      { "contrast", "Contrast", 0f, 1f, 0f },
      { "ui_round", "Corner roundness", 0f, 1.5f, 1f },
      { "ui_text", "Text size", 0.8f, 1.3f, 1f } };
  public static final String[] STYLES = { "Tonal spot", "Vibrant", "Expressive", "Rainbow",
      "Fruit salad", "Monochrome", "Neutral", "Content", "Soft vivid", "Island accent" };
  public static final String[] UI_ACCENTS = { "System", "Blue", "Pink", "Green", "Orange",
      "Purple" };
  public static final int[] UI_SEEDS = { 0, 0xFF4285F4, 0xFFE91E63, 0xFF4CAF50, 0xFFFF9800,
      0xFF9C27B0 };
  public static final String[] SEED_NAMES = { "Purple", "Indigo", "Blue", "Teal", "Green", "Lime",
      "Amber", "Orange", "Red", "Pink" };
  public static final int[] SEEDS = { 0x6750A4, 0x3F51B5, 0x1A73E8, 0x009688, 0x2E7D32, 0x9E9D24,
      0xFFA000, 0xE65100, 0xD32F2F, 0xD81B60 };
  public static final String[] IDLE = { "Original", "System theme", "My colors", "Preset color" };
  public static final String[] NAMES = { "Background", "Primary", "Secondary", "Tertiary" };
  public static final int[] ORIGINAL = { 0x111318, 0xA8C7FA, 0xBEC6DC, 0xDEBCDF };

  private Config() {
  }

  public static SharedPreferences p(Context c) {
    return c.getSharedPreferences("cfg", 0);
  }

  public static float f(Context c, String key) {
    for (Object[] s : SLIDERS)
      if (s[0].equals(key))
        return p(c).getFloat(key, (Float) s[4]);
    return 0;
  }

  // Saved palette style. Old values past the end of the list fall back to the last style.
  public static int style(Context c) {
    return Math.max(0, Math.min(STYLES.length - 1, p(c).getInt("style4", 0)));
  }

  public static int[] idle(Context c) {
    int mode = p(c).getInt("idle", 0);
    int[] o = new int[5];
    String[] sys = { "system_neutral1_900", "system_accent1_200", "system_accent2_200",
        "system_accent3_200" };
    for (int i = 0; i < 4; i++) {
      if (mode == 1)
        o[i] = c.getColor(c.getResources().getIdentifier(sys[i], "color", "android"));
      else
        o[i] = mode == 2 ? p(c).getInt("c" + i, ORIGINAL[i]) : ORIGINAL[i];
    }
    o[4] = o[1];
    if (mode == 3) { // Generate from a preset seed color, in the chosen palette style.
      int seed = 0xFF000000
          | SEEDS[Math.max(0, Math.min(SEEDS.length - 1, p(c).getInt("idleSeed", 0)))];
      hct.Hct h = hct.Hct.fromInt(seed);
      int style = style(c);
      o = Styles.generate(style <= 7 ? style : 0, h.getHue(), h.getChroma(), seed,
          f(c, "contrast"), p(c).getBoolean("ppure", false));
    } else if (p(c).getBoolean("ppure", false))
      o[0] = 0;
    return o;
  }
}
