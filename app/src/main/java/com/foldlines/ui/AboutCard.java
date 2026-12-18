package com.foldlines.ui;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.foldlines.Config;
import com.foldlines.Main;
import com.foldlines.audio.BassService;

// "About" card: app banner, links and reset button.
public class AboutCard {
  private AboutCard() {
  }

  public static void add(final Ui ui, final Main main) {
    // Hero banner with topographic contour lines, icon and title.
    FrameLayout hero = new FrameLayout(main);
    hero.setBackground(ui.roundStroke(ui.surfaceHigh, 22, ui.withAlpha(ui.outline, 32), 1));
    hero.setClipToOutline(true);

    View topoLines = new View(main) {
      final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
      final Path path = new Path();

      @Override
      protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        paint.setStyle(Paint.Style.STROKE);
        for (int i = 0; i < 6; i++) {
          float yBase = h * (0.12f + i * 0.16f);
          paint.setColor(ui.withAlpha(ui.primary, i % 2 == 0 ? 55 : 28));
          paint.setStrokeWidth(ui.dp(i % 2 == 0 ? 2 : 1));
          path.reset();
          path.moveTo(0, yBase);
          for (float x = 0; x <= w; x += w / 24f) {
            float wave = (float) Math.sin(x * 0.015f + i * 0.85f) * ui.dp(12)
                + (float) Math.cos(x * 0.008f - i * 0.5f) * ui.dp(8);
            path.lineTo(x, yBase + wave);
          }
          c.drawPath(path, paint);
        }
      }
    };
    hero.addView(topoLines, new FrameLayout.LayoutParams(-1, -1));

    LinearLayout heroRow = new LinearLayout(main);
    heroRow.setOrientation(LinearLayout.HORIZONTAL);
    heroRow.setGravity(Gravity.CENTER_VERTICAL);
    heroRow.setPadding(ui.dp(18), ui.dp(20), ui.dp(18), ui.dp(20));

    ImageView appIcon = new ImageView(main);
    try {
      appIcon.setImageDrawable(main.getPackageManager().getApplicationIcon(main.getPackageName()));
    } catch (Exception ignored) {
    }
    appIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
    appIcon.setBackground(ui.round(ui.container, 40));
    appIcon.setClipToOutline(true);
    LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(ui.dp(58), ui.dp(58));
    ip.rightMargin = ui.dp(16);
    heroRow.addView(appIcon, ip);

    LinearLayout meta = new LinearLayout(main);
    meta.setOrientation(LinearLayout.VERTICAL);

    TextView appName = ui.label("Fold Lines", 24, ui.text);
    appName.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    appName.setLetterSpacing(-0.02f);
    appName.setPadding(0, 0, 0, 0);
    meta.addView(appName);

    LinearLayout badgeRow = new LinearLayout(main);
    badgeRow.setOrientation(LinearLayout.HORIZONTAL);
    badgeRow.setGravity(Gravity.CENTER_VERTICAL);
    badgeRow.setPadding(0, ui.dp(4), 0, ui.dp(2));

    String version = "7.1";
    try {
      version = main.getPackageManager().getPackageInfo(main.getPackageName(), 0).versionName;
    } catch (Exception ignored) {
    }
    TextView verPill = ui.label("v" + version, 11, ui.onPrimary);
    verPill.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    verPill.setPadding(ui.dp(9), ui.dp(3), ui.dp(9), ui.dp(3));
    verPill.setBackground(ui.round(ui.primary, 12));
    LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-2, -2);
    vp.rightMargin = ui.dp(8);
    badgeRow.addView(verPill, vp);

    TextView remake = ui.label("Material 3 Expressive", 13, ui.outline);
    remake.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    remake.setPadding(0, 0, 0, 0);
    badgeRow.addView(remake);
    meta.addView(badgeRow);

    TextView author = ui.label("Made by iminthebibleson", 13, ui.withAlpha(ui.text, 190));
    author.setPadding(0, ui.dp(2), 0, 0);
    meta.addView(author);

    heroRow.addView(meta, new LinearLayout.LayoutParams(0, -2, 1));
    hero.addView(heroRow, new FrameLayout.LayoutParams(-1, -2));

    LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
    hp.bottomMargin = ui.dp(12);
    ui.card.addView(hero, hp);

    Controls.groupButtons(ui, new String[] { "GitHub page", "Portfolio" }, new Runnable[] {
        new Runnable() {
          public void run() {
            main.startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://github.com/iminthebibleson")));
          }
        }, new Runnable() {
          public void run() {
            main.startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://iminthebibleson.vercel.app/")));
          }
        } });

    ui.divider();

    TextView resetBtn = ui.pill("Reset everything", false, new Runnable() {
      public void run() {
        Config.p(main).edit().clear().apply();
        BassService.sync(main);
        main.recreate();
      }
    }, true);
    LinearLayout.LayoutParams rbp = new LinearLayout.LayoutParams(-1, -2);
    rbp.topMargin = ui.dp(4);
    ui.card.addView(resetBtn, rbp);
  }
}
