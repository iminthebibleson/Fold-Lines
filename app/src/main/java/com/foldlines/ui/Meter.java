package com.foldlines.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

// Simple rounded level bar used for the live bass meter.
public class Meter extends View {
  final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
  final int on, off;
  float level;

  public Meter(Context c, int on, int off) {
    super(c);
    this.on = on;
    this.off = off;
  }

  public void set(float v) {
    level = v;
    invalidate();
  }

  @Override
  protected void onDraw(Canvas c) {
    float r = getHeight() / 2f;
    p.setColor(off);
    c.drawRoundRect(0, 0, getWidth(), getHeight(), r, r, p);
    p.setColor(on);
    c.drawRoundRect(0, 0, Math.max(getHeight(), getWidth() * level), getHeight(), r, r, p);
  }
}
