package com.foldlines.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.view.animation.LinearInterpolator;

// Small looping animation that shows what a setting does. Colors come from the
// current Material You theme.
public class Demo extends View {
  final Ui ui;
  final int type;
  final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  final Path path = new Path();
  final int[] colors;
  float t;
  ValueAnimator anim;

  public Demo(Context c, int type, Ui ui) {
    super(c);
    this.ui = ui;
    this.type = type;
    colors = new int[] { ui.primary, ui.outline, ui.secondary, ui.tertiary };
    anim = ValueAnimator.ofFloat(0, 1);
    anim.setDuration(2600);
    anim.setRepeatCount(ValueAnimator.INFINITE);
    anim.setInterpolator(new LinearInterpolator());
    anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
      public void onAnimationUpdate(ValueAnimator v) {
        t = (Float) v.getAnimatedValue();
        invalidate();
      }
    });
    anim.start();
  }

  @Override
  protected void onDetachedFromWindow() {
    anim.cancel();
    super.onDetachedFromWindow();
  }

  // Types: 0 hinge blur, 1 bass shake, 2 tilt, 3 tap ripple, 4 sweep, 5 charging pulse, 6 album colors.
  @Override
  protected void onDraw(Canvas c) {
    float w = getWidth(), h = getHeight(), s = (float) Math.sin(t * 2 * Math.PI),
        pulse = 0.5f + 0.5f * s;
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeCap(Paint.Cap.ROUND);
    for (int i = 0; i < 4; i++) {
      boolean bold = i % 2 == 1;
      float y0 = h * (0.2f + 0.2f * i);
      path.reset();
      for (float x = 0; x <= w; x += 8) {
        float y = y0 + h * 0.06f * (float) Math.sin(x / w * 9 + i);
        if (type == 1 && bold)
          y += (float) Math.sin(x * 0.3 + t * 90) * 3 * Math.max(0, (float) Math.sin(t * 6.28 * 2));
        if (type == 2)
          y += s * 5 * (i + 1) / 4f;
        if (type == 3) {
          float d = Math.abs(Math.abs(x - w / 2) - t * w / 2);
          y += d < 14 ? (14 - d) * (1 - t) * 0.6f : 0;
        }
        if (x == 0)
          path.moveTo(x, y);
        else
          path.lineTo(x, y);
      }
      int col = type == 6 ? colors[(int) ((t * 4 + i) % 4)] : colors[bold ? 0 : 1];
      float alpha = type == 5 && bold ? 0.45f + 0.55f * pulse : 1;
      if (type == 0) {
        for (int k = 3; k >= 1; k--) {
          p.setColor(col);
          p.setAlpha((int) (40 * pulse));
          p.setStrokeWidth(dp(bold ? 3 : 2) + k * dp(3) * pulse);
          c.drawPath(path, p);
        }
      }
      p.setColor(col);
      p.setAlpha((int) (255 * (type == 0 ? 1 - 0.5f * pulse : alpha)));
      p.setStrokeWidth(dp(bold ? 3 : 2));
      if (type == 4) {
        c.save();
        float r = Math.min(1, t * 1.5f) * w / 2;
        c.clipRect(w / 2 - r, 0, w / 2 + r, h);
        c.drawPath(path, p);
        c.restore();
      } else
        c.drawPath(path, p);
    }
    if (type == 0) {
      p.setColor(ui.withAlpha(ui.outline, 90));
      p.setStrokeWidth(dp(1));
      c.drawLine(w / 2, 0, w / 2, h, p);
    }
    if (type == 3) {
      p.setColor(colors[0]);
      p.setAlpha((int) (255 * (1 - t)));
      c.drawCircle(w / 2, h / 2, t * h / 2, p);
    }
  }

  float dp(int v) {
    return v * getResources().getDisplayMetrics().density;
  }
}
