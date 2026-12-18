package com.foldlines.ui;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;
import com.foldlines.Main;

// Startup animation: the app icon tile pops in, the lines draw themselves, then the title appears.
public class Splash extends View {
  static long lastShown;

  final Ui ui;
  final Runnable done;
  final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Path[] paths = new Path[3];
  final PathMeasure measure = new PathMeasure();
  final Path part = new Path();
  final RectF tile = new RectF();
  ValueAnimator anim;
  float progress;

  public static boolean shouldShow() {
    return SystemClock.uptimeMillis() - lastShown > 2500;
  }

  public Splash(Main main, Ui ui, Runnable done) {
    super(main);
    this.ui = ui;
    this.done = done;
    paint.setStrokeCap(Paint.Cap.ROUND);
    line.setStyle(Paint.Style.STROKE);
    line.setStrokeCap(Paint.Cap.ROUND);
    line.setStrokeJoin(Paint.Join.ROUND);
    title.setTextAlign(Paint.Align.CENTER);
    title.setTypeface(Typeface.create("google-sans", Typeface.BOLD));

    paths[0] = new Path();
    paths[0].moveTo(27, 44);
    paths[0].cubicTo(40, 28, 50, 54, 63, 42);
    paths[0].cubicTo(76, 30, 78, 32, 82, 38);
    paths[1] = new Path();
    paths[1].moveTo(26, 58);
    paths[1].cubicTo(39, 42, 50, 68, 63, 56);
    paths[1].cubicTo(76, 44, 78, 46, 82, 52);
    paths[2] = new Path();
    paths[2].moveTo(29, 71);
    paths[2].cubicTo(41, 57, 51, 80, 64, 69);
    paths[2].cubicTo(77, 58, 76, 61, 79, 65);

    anim = ValueAnimator.ofFloat(0f, 1f);
    anim.setDuration(1650);
    anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
      public void onAnimationUpdate(ValueAnimator v) {
        progress = (Float) v.getAnimatedValue();
        invalidate();
      }
    });
  }

  @Override
  protected void onAttachedToWindow() {
    super.onAttachedToWindow();
    lastShown = SystemClock.uptimeMillis();
    anim.addListener(new android.animation.AnimatorListenerAdapter() {
      boolean canceled;

      @Override
      public void onAnimationCancel(android.animation.Animator a) {
        canceled = true;
      }

      @Override
      public void onAnimationEnd(android.animation.Animator a) {
        if (!canceled && done != null)
          done.run();
      }
    });
    anim.start();
  }

  @Override
  protected void onDetachedFromWindow() {
    anim.cancel();
    super.onDetachedFromWindow();
  }

  static float clamp(float v) {
    return Math.max(0f, Math.min(1f, v));
  }

  static float outCubic(float t) {
    t = clamp(t);
    float u = 1f - t;
    return 1f - u * u * u;
  }

  // Overshoot ease, for the pop-in of the icon tile.
  static float backOut(float t) {
    t = clamp(t);
    float u = t - 1f;
    return 1f + 2.70158f * u * u * u + 1.70158f * u * u;
  }

  @Override
  protected void onDraw(Canvas c) {
    float w = getWidth(), h = getHeight();
    if (w <= 0 || h <= 0)
      return;
    float p = progress;
    c.drawColor(ui.bg);

    float cx = w / 2f, cy = h * 0.42f;
    float size = ui.dp(126);
    float pop = backOut(clamp((p - 0.04f) / 0.42f));
    float scale = 0.62f + 0.38f * pop;
    float appear = outCubic(clamp((p - 0.04f) / 0.28f));
    float half = size * scale / 2f;

    // Soft glow behind the icon, breathing slowly.
    float pulse = 0.85f + 0.15f * (float) Math.sin(p * Math.PI * 2.2f);
    glow.setShader(new RadialGradient(cx, cy, ui.dp(190) * pulse,
        ui.withAlpha(ui.primary, (int) (72 * appear * pulse)), 0x00000000,
        Shader.TileMode.CLAMP));
    c.drawCircle(cx, cy, ui.dp(190), glow);

    // Rounded icon tile.
    tile.set(cx - half, cy - half, cx + half, cy + half);
    float radius = half * 0.46f;
    paint.setShader(new LinearGradient(cx - half, cy - half, cx + half, cy + half,
        ui.surfaceHigh, ui.container, Shader.TileMode.CLAMP));
    paint.setAlpha((int) (255 * appear));
    c.drawRoundRect(tile, radius, radius, paint);
    paint.setShader(null);
    paint.setStyle(Paint.Style.STROKE);
    paint.setStrokeWidth(ui.dp(1));
    paint.setColor(ui.withAlpha(ui.outline, (int) (70 * appear)));
    c.drawRoundRect(tile, radius, radius, paint);
    paint.setStyle(Paint.Style.FILL);

    // Three flowing lines, drawn one after another like the app icon.
    float unit = (size * scale * 0.84f) / 108f;
    int[] colors = { ui.primary, ui.tertiary, ui.secondary };
    float[] widths = { 3.4f, 3.4f, 2.2f };
    for (int i = 0; i < 3; i++) {
      float t = outCubic(clamp((p - 0.22f - i * 0.13f) / 0.46f));
      if (t <= 0f)
        continue;
      measure.setPath(paths[i], false);
      part.reset();
      measure.getSegment(0, measure.getLength() * t, part, true);
      line.setColor(colors[i]);
      line.setAlpha((int) (255 * appear));
      line.setStrokeWidth(widths[i] * unit);
      c.save();
      c.translate(cx - 54 * unit, cy - 54 * unit);
      c.scale(unit, unit);
      c.drawPath(part, line);
      c.restore();
    }

    // Title and small tagline slide up after the lines finish.
    float ta = outCubic(clamp((p - 0.66f) / 0.24f));
    title.setColor(ui.text);
    title.setAlpha((int) (255 * ta));
    title.setTextSize(ui.dp(29));
    c.drawText("Fold Lines", cx, cy + half + ui.dp(72) + ui.dp(14) * (1f - ta), title);

    title.setTypeface(Typeface.create("google-sans", Typeface.NORMAL));
    title.setColor(ui.outline);
    title.setAlpha((int) (210 * ta));
    title.setTextSize(ui.dp(14));
    c.drawText("Flow with your music", cx, cy + half + ui.dp(98) + ui.dp(14) * (1f - ta), title);
  }
}
