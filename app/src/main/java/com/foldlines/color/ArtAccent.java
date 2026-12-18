package com.foldlines.color;

import android.graphics.Bitmap;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import quantize.QuantizerCelebi;

// Gets the main color from album art, using the same steps as sameerasw/essentials:
// quantize the art, pick the vibrant swatch (then light vibrant, dominant, muted),
// and soften it in HSV.
public class ArtAccent {
  private ArtAccent() {
  }

  static final class Swatch {
    final int rgb;
    final int population;
    final float[] hsl;

    Swatch(int rgb, int population) {
      this.rgb = rgb;
      this.population = population;
      hsl = rgbToHsl(rgb);
    }
  }

  // A color goal, like Palette.Target in AndroidX Palette.
  static final class Target {
    final float minSat, targetSat, maxSat;
    final float minLight, targetLight, maxLight;

    Target(float minSat, float targetSat, float maxSat,
        float minLight, float targetLight, float maxLight) {
      this.minSat = minSat;
      this.targetSat = targetSat;
      this.maxSat = maxSat;
      this.minLight = minLight;
      this.targetLight = targetLight;
      this.maxLight = maxLight;
    }

    boolean accepts(float[] hsl) {
      return hsl[1] >= minSat && hsl[1] <= maxSat
          && hsl[2] >= minLight && hsl[2] <= maxLight;
    }

    float score(Swatch swatch, int maxPopulation) {
      float sat = (1 - Math.abs(swatch.hsl[1] - targetSat)) * 0.24f;
      float luma = (1 - Math.abs(swatch.hsl[2] - targetLight)) * 0.52f;
      float pop = (swatch.population / (float) maxPopulation) * 0.24f;
      return sat + luma + pop;
    }
  }

  static final Target VIBRANT = new Target(0.35f, 1f, 1f, 0.30f, 0.50f, 0.70f);
  static final Target LIGHT_VIBRANT = new Target(0.35f, 1f, 1f, 0.55f, 0.74f, 1f);
  static final Target MUTED = new Target(0f, 0.30f, 0.40f, 0.30f, 0.50f, 0.70f);

  // Returns the softened accent color, or 0 if no color can be found.
  public static int from(Bitmap art) {
    if (art == null)
      return 0;
    try {
      // Sample a small copy, like Palette does.
      int w = art.getWidth(), h = art.getHeight();
      if (w <= 0 || h <= 0)
        return 0;
      int sw = Math.min(w, 112), sh = Math.min(h, 112);
      int[] all = new int[sw * sh];
      int n = 0;
      for (int i = 0; i < all.length; i++) {
        int p = art.getPixel((i % sw) * w / sw, (i / sw) * h / sh);
        if ((p >>> 24) < 128)
          continue;
        p |= 0xFF000000;
        float[] hsl = rgbToHsl(p);
        if (hsl[2] <= 0.05f || hsl[2] >= 0.95f) // skip near black and near white
          continue;
        all[n++] = p;
      }
      if (n == 0)
        return 0;

      int[] px = Arrays.copyOf(all, n);
      Map<Integer, Integer> quantized = QuantizerCelebi.quantize(px, 16);
      List<Swatch> swatches = new ArrayList<Swatch>();
      int maxPopulation = 0;
      for (Map.Entry<Integer, Integer> e : quantized.entrySet()) {
        if (e.getValue() <= 0)
          continue;
        Swatch s = new Swatch(e.getKey(), e.getValue());
        swatches.add(s);
        if (s.population > maxPopulation)
          maxPopulation = s.population;
      }
      if (swatches.isEmpty())
        return 0;

      Swatch vibrant = find(VIBRANT, swatches, maxPopulation);
      Swatch lightVibrant = find(LIGHT_VIBRANT, swatches, maxPopulation);
      Swatch dominant = dominant(swatches);
      Swatch muted = find(MUTED, swatches, maxPopulation);
      Swatch chosen = vibrant != null ? vibrant
          : lightVibrant != null ? lightVibrant
              : dominant != null ? dominant : muted;
      return chosen == null ? 0 : soften(chosen.rgb);
    } catch (RuntimeException e) {
      return 0;
    }
  }

  // Same soften step as essentials: lift brightness and tame saturation in HSV.
  public static int soften(int color) {
    float[] hsv = new float[3];
    Color.colorToHSV(color, hsv);
    hsv[1] = Math.max(0.25f, Math.min(0.90f, hsv[1] * 0.75f));
    hsv[2] = Math.max(0.85f, Math.min(1.0f, hsv[2] * 1.25f));
    return Color.HSVToColor(hsv);
  }

  static Swatch find(Target target, List<Swatch> swatches, int maxPopulation) {
    Swatch best = null;
    float bestScore = Float.MIN_VALUE;
    for (Swatch s : swatches) {
      if (!target.accepts(s.hsl))
        continue;
      float score = target.score(s, maxPopulation);
      if (score > bestScore) {
        bestScore = score;
        best = s;
      }
    }
    return best;
  }

  static Swatch dominant(List<Swatch> swatches) {
    Swatch best = null;
    for (Swatch s : swatches)
      if (best == null || s.population > best.population)
        best = s;
    return best;
  }

  // Hue in degrees, saturation and lightness in 0..1.
  static float[] rgbToHsl(int color) {
    float r = Color.red(color) / 255f;
    float g = Color.green(color) / 255f;
    float b = Color.blue(color) / 255f;
    float max = Math.max(r, Math.max(g, b));
    float min = Math.min(r, Math.min(g, b));
    float l = (max + min) / 2f;
    float s = 0f, h = 0f;
    if (max != min) {
      float d = max - min;
      s = l > 0.5f ? d / (2f - max - min) : d / (max + min);
      if (max == r)
        h = (g - b) / d + (g < b ? 6 : 0);
      else if (max == g)
        h = (b - r) / d + 2;
      else
        h = (r - g) / d + 4;
      h *= 60f;
    }
    return new float[] { h, s, l };
  }
}
