package com.foldlines.color;

import hct.Hct;
import palettes.TonalPalette;
import temperature.TemperatureCache;
import dislike.DislikeAnalyzer;
import utils.MathUtils;

// Palette styles modeled on Material 3 scheme variants.
public class Styles {
  static final double[] EX = { 0, 21, 51, 121, 151, 191, 271, 321, 360 };
  static final double[] EX2 = { 45, 95, 45, 20, 45, 90, 45, 45, 45 },
      EX3 = { 120, 120, 20, 45, 20, 15, 20, 120, 120 };

  static int t(double hue, double chroma, int tone) {
    return TonalPalette.fromHueAndChroma((hue + 360) % 360, chroma).tone(tone);
  }

  // Brightest color first, then the cover's other colors, all softened to pastel.
  public static int[] soft(double[] h, double[] c, int found) {
    if (found == 0)
      return new int[] { t(0, 0, 6), t(0, 0, 95), t(0, 0, 65), t(0, 0, 80), t(0, 0, 90) };
    double[] s = new double[3];
    for (int i = 0; i < 3; i++)
      s[i] = Math.max(30, Math.min(46, c[i] * 0.5));
    return new int[] { t(h[0], 5, 6), t(h[0], s[0], 82), t(h[1], s[1], 74), t(h[2], s[2], 84),
        t(h[1], s[1], 78) };
  }

  static final double[] VH = { 0, 41, 61, 101, 131, 181, 251, 301, 360 };
  static final double[] VS = { 18, 15, 10, 12, 15, 18, 15, 12, 12 },
      VT = { 35, 30, 20, 25, 30, 35, 30, 25, 25 };

  static double rotate(double hue, double[] hues, double[] turns) {
    hue = MathUtils.sanitizeDegreesDouble(hue);
    for (int i = 0; i < hues.length - 1; i++)
      if (hue >= hues[i] && hue < hues[i + 1])
        return MathUtils.sanitizeDegreesDouble(hue + turns[i]);
    return hue;
  }

  // Material color utilities 2025 recipes (same as Metrolist for these styles, phone dark).
  static final double[] TS_H = { 0, 20, 71, 161, 333, 360 },
      TS_T = { -40, 48, -32, 40, -32 };
  static final double[] V2_H = { 0, 38, 105, 140, 333, 360 },
      V2_S = { -14, 10, -14, 10, -14 };
  static final double[] V3_H = { 0, 38, 71, 105, 140, 161, 253, 333, 360 },
      V3_T = { -72, 35, 24, -24, 62, 50, 62, -72 };
  static final double[] EX4_H = { 0, 105, 140, 204, 253, 278, 300, 333, 360 },
      EX4_S = { -160, 155, -100, 96, -96, -156, -165, -160 },
      EX4_T = { -165, 160, -105, 101, -101, -160, -170, -165 };
  static final double[] EXN_H = { 0, 71, 124, 253, 278, 300, 360 },
      EXN_T = { 10, 0, 10, 0, 10, 0 };
  static final double[] N3_H = { 0, 38, 105, 161, 204, 278, 333, 360 },
      N3_T = { -32, 26, 10, -39, 24, -15, -32 };

  // Same palette recipes as Metrolist / MaterialKolor 6, read off the dark scheme:
  // style 0 Tonal spot, 1 Vibrant, 2 Expressive, 6 Neutral use the 2025 spec;
  // 3 Rainbow, 4 Fruit salad, 5 Monochrome, 7 Content use the 2021 spec.
  public static int[] generate(int style, double h, double c, int seed, double contrast,
      boolean black) {
    TonalPalette p, s, t, n;
    switch (style) {
      case 1: // Vibrant
        p = TonalPalette.fromHueAndChroma(h, 74);
        s = TonalPalette.fromHueAndChroma(rotate(h, V2_H, V2_S), 56);
        t = TonalPalette.fromHueAndChroma(rotate(h, V3_H, V3_T), 56);
        n = TonalPalette.fromHueAndChroma(rotate(h, V2_H, V2_S), 28);
        break;
      case 2: // Expressive
        p = TonalPalette.fromHueAndChroma(h, 36);
        s = TonalPalette.fromHueAndChroma(rotate(h, EX4_H, EX4_S), 16);
        t = TonalPalette.fromHueAndChroma(rotate(h, EX4_H, EX4_T), 48);
        double nh = rotate(h, EXN_H, EXN_T);
        n = TonalPalette.fromHueAndChroma(nh, Hct.isYellow(nh) ? 6 : 14);
        break;
      case 3: // Rainbow
        p = TonalPalette.fromHueAndChroma(h, 48);
        s = TonalPalette.fromHueAndChroma(h, 16);
        t = TonalPalette.fromHueAndChroma(h + 60, 24);
        n = TonalPalette.fromHueAndChroma(h, 0);
        break;
      case 4: // Fruit salad
        p = TonalPalette.fromHueAndChroma(h - 50, 48);
        s = TonalPalette.fromHueAndChroma(h - 50, 36);
        t = TonalPalette.fromHueAndChroma(h, 36);
        n = TonalPalette.fromHueAndChroma(h, 10);
        break;
      case 5: // Monochrome
        p = s = t = n = TonalPalette.fromHueAndChroma(h, 0);
        break;
      case 6: // Neutral
        p = TonalPalette.fromHueAndChroma(h, Hct.isBlue(h) ? 12 : 8);
        s = TonalPalette.fromHueAndChroma(h, Hct.isBlue(h) ? 6 : 4);
        t = TonalPalette.fromHueAndChroma(rotate(h, N3_H, N3_T), 20);
        n = TonalPalette.fromHueAndChroma(h, 1.4);
        break;
      case 7: // Content
        p = TonalPalette.fromHueAndChroma(h, c);
        s = TonalPalette.fromHueAndChroma(h, Math.max(c - 32, c * 0.5));
        t = TonalPalette.fromHct(DislikeAnalyzer.fixIfDisliked(
            new TemperatureCache(Hct.fromInt(seed)).getAnalogousColors(3, 6).get(2)));
        n = TonalPalette.fromHueAndChroma(h, c / 8);
        break;
      default: // Tonal spot
        p = TonalPalette.fromHueAndChroma(h, 26);
        s = TonalPalette.fromHueAndChroma(h, 16);
        t = TonalPalette.fromHueAndChroma(rotate(h, TS_H, TS_T), 28);
        n = TonalPalette.fromHueAndChroma(h, 5);
    }
    int up = (int) Math.round(12 * contrast); // more contrast: lighter lines on a darker background
    int bg = black ? 0 : n.tone(Math.max(2, 4 - (int) Math.round(4 * contrast)));
    return new int[] { bg, p.tone(80 + up), s.tone(80 + up), t.tone(80 + up), t.tone(70 + up) };
  }

  // Same idea as the Essentials dynamic island media player: the album's vibrant
  // color becomes the main line color, with related hues for the other lines.
  public static int[] island(double h, double c, double contrast, boolean black) {
    int up = (int) Math.round(12 * contrast);
    double chroma = Math.max(20, Math.min(c, 90));
    int bg = black ? 0
        : t(h, Math.min(14, chroma * 0.2), Math.max(2, 6 - (int) Math.round(4 * contrast)));
    return new int[] { bg, t(h, chroma, 80 + up),
        t(h + 45, Math.min(70, chroma * 0.8), 80 + up),
        t(h + 80, Math.min(80, chroma * 0.9), 80 + up),
        t(h + 20, chroma, 70 + up) };
  }

  public static int[] make(int style, double[] h, double[] c, int found) {
    double s = h[0], sc = found == 0 ? 0 : c[0];
    if (found == 0 || style == 6)
      return new int[] { t(0, 0, 6), t(0, 0, 95), t(0, 0, 65), t(0, 0, 80), t(0, 0, 90) };
    switch (style) {
      case 1: { // Expressive
        int i = 0;
        while (i < 7 && s >= EX[i + 1])
          i++;
        return new int[] { t(s + 15, 8, 6), t(s + 240, 48, 75), t(s + EX2[i], 36, 68),
            t(s + EX3[i], 48, 80), t(s + EX3[i], 48, 72) };
      }
      case 2:
        return new int[] { t(s, sc / 8, 6), t(s, sc, 75),
            t(s, Math.max(sc - 32, sc / 2), 65), t(s + 60, sc * 0.7, 80),
            t(s + 30, sc, 70) };
      case 3:
        return new int[] { t(s, 6, 6), t(s, 36, 80), t(s, 16, 70), t(s + 60, 24, 80),
            t(s, 36, 70) };
      case 4:
        return new int[] { t(s, 10, 6), t(s, 130, 70), t(s + 15, 40, 68), t(s + 30, 56, 80),
            t(s + 30, 90, 70) };
      case 5:
        return new int[] { t(s, 10, 6), t(s - 50, 60, 75), t(s - 50, 40, 65), t(s, 48, 80),
            t(s, 60, 70) };
      default: // Vivid: the cover's own colors
        return new int[] { t(s, Math.min(c[0], 10), 6), t(s, c[0], 70), t(h[1], c[1], 68),
            t(h[2], c[2], 80), t(h[2], c[2], 72) };
    }
  }
}
