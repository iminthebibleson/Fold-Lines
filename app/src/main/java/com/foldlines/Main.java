package com.foldlines;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.view.animation.DecelerateInterpolator;
import com.foldlines.audio.Bass;
import com.foldlines.audio.BassService;
import com.foldlines.ui.AppTab;
import com.foldlines.ui.ColorsTab;
import com.foldlines.ui.EffectsTab;
import com.foldlines.ui.LinesTab;
import com.foldlines.ui.Meter;
import com.foldlines.ui.MotionTab;
import com.foldlines.ui.Onboarding;
import com.foldlines.ui.Splash;
import com.foldlines.ui.Ui;
import com.foldlines.wall.Wall;

// Settings screen: builds the page frame, tabs and lifecycle.
public class Main extends Activity {
  public static final String[] TABS = { "Colors", "Lines", "Motion", "Effects" };

  public static int tab;
  public Ui ui;
  public LinearLayout page;
  public ScrollView scrollView;

  public Meter meter;
  public final Bass meterBass = new Bass();
  public SensorManager sm;
  public TextView hingeView;
  Onboarding onboarding;

  final Handler runner = new Handler();
  final Runnable tick = new Runnable() {
    public void run() {
      if (meter != null && tab == 2 && !Permissions.missing(Main.this, 0))
        meter.set(meterBass.update(Main.this));
      runner.postDelayed(this, 50);
    }
  };

  public final SensorEventListener hingeListener = new SensorEventListener() {
    public void onSensorChanged(SensorEvent e) {
      if (hingeView != null)
        hingeView.setText("Hinge sensor: " + Math.round(e.values[0])
            + "\u00b0  (180\u00b0 = flat open, 0\u00b0 = closed)");
    }

    public void onAccuracyChanged(android.hardware.Sensor s, int a) {
    }
  };

  public void setWallpaper() {
    startActivity(new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
        WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, new ComponentName(this, Wall.class)));
  }

  // Material 3 Expressive connected button group for the tabs.
  LinearLayout buildTabGroup() {
    LinearLayout group = new LinearLayout(this);
    group.setOrientation(LinearLayout.HORIZONTAL);
    group.setGravity(Gravity.CENTER_VERTICAL);

    int outerR = 24;
    int innerR = 6;
    int activeR = 24;

    for (int i = 0; i < TABS.length; i++) {
      final int n = i;
      boolean active = (i == tab);
      boolean first = (i == 0);
      boolean last = (i == TABS.length - 1);

      int tl = active ? activeR : (first ? outerR : innerR);
      int bl = active ? activeR : (first ? outerR : innerR);
      int tr = active ? activeR : (last ? outerR : innerR);
      int br = active ? activeR : (last ? outerR : innerR);

      TextView btn = ui.label(TABS[i], 13, active ? ui.onPrimary : ui.text);
      btn.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
      btn.setGravity(Gravity.CENTER);
      btn.setSingleLine(true);
      btn.setPadding(ui.dp(8), ui.dp(13), ui.dp(8), ui.dp(13));
      btn.setBackground(active ? ui.roundCorners(ui.primary, tl, tr, br, bl, 0, 0)
          : ui.roundCorners(ui.surfaceHigh, tl, tr, br, bl, ui.withAlpha(ui.outline, 34), 1));

      ui.addSpringOnly(btn, 0.94f);
      btn.setOnClickListener(new View.OnClickListener() {
        public void onClick(View v) {
          tab = n;
          build();
          scrollView.scrollTo(0, 0);
        }
      });

      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, active ? 1.15f : 1f);
      if (!first)
        lp.leftMargin = ui.dp(3);
      group.addView(btn, lp);
    }

    LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, -2);
    gp.topMargin = ui.dp(12);
    gp.bottomMargin = ui.dp(2);
    group.setLayoutParams(gp);
    return group;
  }

  // Rounded title pill + settings circle button.
  void buildHeader() {
    LinearLayout header = new LinearLayout(this);
    header.setOrientation(LinearLayout.HORIZONTAL);
    header.setGravity(Gravity.CENTER_VERTICAL);

    TextView title = ui.label("Fold Lines", 20, ui.text);
    title.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    title.setPadding(ui.dp(22), ui.dp(14), ui.dp(22), ui.dp(14));
    title.setBackground(ui.roundStroke(ui.surfaceHigh, 32, ui.withAlpha(ui.outline, 34), 1));
    header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));

    header.addView(ui.circle("\u2699", 52, 26, tab == 4 ? ui.primary : ui.surfaceHigh,
        tab == 4 ? ui.onPrimary : ui.text, new Runnable() {
          public void run() {
            tab = (tab == 4) ? 0 : 4;
            build();
            scrollView.scrollTo(0, 0);
          }
        }));

    page.addView(header, new LinearLayout.LayoutParams(-1, -2));
  }

  public void build() {
    page.removeAllViews();
    meter = null;

    buildHeader();
    page.addView(buildTabGroup());

    if (tab == 0)
      ColorsTab.build(this);
    else if (tab == 1)
      LinesTab.build(this);
    else if (tab == 2)
      MotionTab.build(this);
    else if (tab == 3)
      EffectsTab.build(this);
    else
      AppTab.build(this);
    animateContent();
  }

  // Cards and section titles fade and slide up one after another.
  void animateContent() {
    int start = 2;
    for (int i = start; i < page.getChildCount(); i++) {
      View v = page.getChildAt(i);
      v.setAlpha(0f);
      v.setTranslationY(ui.dp(18));
      v.animate().alpha(1f).translationY(0f)
          .setStartDelay((long) (i - start) * 45)
          .setDuration(320)
          .setInterpolator(new DecelerateInterpolator(1.5f))
          .start();
    }
  }

  public void finishOnboarding() {
    Config.p(this).edit().putBoolean("onboarded", true).apply();
    onboarding = null;
    recreate();
  }

  @Override
  protected void onCreate(Bundle b) {
    super.onCreate(b);
    sm = (SensorManager) getSystemService(SENSOR_SERVICE);

    page = new LinearLayout(this);
    page.setOrientation(LinearLayout.VERTICAL);
    ui = new Ui(this, page);
    page.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(116));

    final View content;
    if (!Config.p(this).getBoolean("onboarded", false)) {
      onboarding = new Onboarding(this, ui);
      content = onboarding.view();
    } else {
      content = buildSettingsShell();
    }

    if (!Splash.shouldShow()) {
      setContentView(content);
      return;
    }
    final FrameLayout host = new FrameLayout(this);
    host.addView(content, new FrameLayout.LayoutParams(-1, -1));
    final Splash[] splash = new Splash[1];
    splash[0] = new Splash(this, ui, new Runnable() {
      public void run() {
        splash[0].animate().alpha(0f).scaleX(1.05f).scaleY(1.05f)
            .setDuration(360).setInterpolator(new DecelerateInterpolator(1.5f))
            .withEndAction(new Runnable() {
              public void run() {
                host.removeView(splash[0]);
              }
            }).start();
      }
    });
    host.addView(splash[0], new FrameLayout.LayoutParams(-1, -1));
    setContentView(host);
  }

  View buildSettingsShell() {
    scrollView = new ScrollView(this);
    scrollView.setVerticalScrollBarEnabled(false);
    scrollView.addView(page);

    FrameLayout content = new FrameLayout(this);
    content.addView(scrollView, new FrameLayout.LayoutParams(-1, -1));

    // Floating bottom dock pill with the main action.
    LinearLayout dockRow = new LinearLayout(this);
    dockRow.setOrientation(LinearLayout.HORIZONTAL);
    dockRow.setGravity(Gravity.CENTER);

    LinearLayout dockPill = new LinearLayout(this);
    dockPill.setOrientation(LinearLayout.HORIZONTAL);
    dockPill.setGravity(Gravity.CENTER_VERTICAL);
    dockPill.setBackground(
        ui.roundStroke(ui.withAlpha(ui.surfaceHigh, 235), 34, ui.withAlpha(ui.outline, 45), 1));
    dockPill.setPadding(ui.dp(6), ui.dp(6), ui.dp(6), ui.dp(6));
    dockPill.setElevation(ui.dp(12));

    TextView wallBtn = ui.label("Set wallpaper", 15, ui.onPrimary);
    wallBtn.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    wallBtn.setGravity(Gravity.CENTER);
    wallBtn.setPadding(ui.dp(26), ui.dp(14), ui.dp(26), ui.dp(14));
    GradientDrawable wallBg = ui.round(ui.primary, 28);
    wallBtn.setBackground(wallBg);
    ui.addPressEffect(wallBtn, wallBg, 28, 14, 0.94f);
    wallBtn.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        setWallpaper();
      }
    });
    dockPill.addView(wallBtn);

    dockRow.addView(dockPill);

    FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
    bp.setMargins(ui.dp(16), 0, ui.dp(16), ui.dp(20));
    content.addView(dockRow, bp);

    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setBackgroundColor(ui.bg);
    root.setFitsSystemWindows(true);
    root.addView(content, new LinearLayout.LayoutParams(-1, -1));
    return root;
  }

  @Override
  protected void onResume() {
    super.onResume();
    if (onboarding != null) {
      onboarding.refreshPermissions();
      return;
    }
    runner.post(tick);
    build();
    BassService.sync(this);
  }

  @Override
  protected void onPause() {
    super.onPause();
    runner.removeCallbacks(tick);
    meterBass.close();
    if (sm != null)
      sm.unregisterListener(hingeListener);
  }

  @Override
  public void onRequestPermissionsResult(int c, String[] p, int[] r) {
    BassService.sync(this);
    if (onboarding != null)
      onboarding.refreshPermissions();
  }
}
