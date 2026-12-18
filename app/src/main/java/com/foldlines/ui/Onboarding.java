package com.foldlines.ui;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.foldlines.Main;
import com.foldlines.Permissions;

// First-launch flow: welcome, what the app does, then permissions.
public class Onboarding {
  final Main main;
  final Ui ui;
  final FrameLayout root;
  final ScrollView scroll;
  final LinearLayout page;
  final ProgressDots dots;
  TextView back, next;
  LinearLayout permBox;
  View currentContent;
  int step = 0;
  boolean transitioning;

  public Onboarding(final Main main, Ui ui) {
    this.main = main;
    this.ui = ui;
    root = new FrameLayout(main);
    root.setBackgroundColor(ui.bg);
    root.addView(new FlowBackground(main, ui), new FrameLayout.LayoutParams(-1, -1));

    LinearLayout layout = new LinearLayout(main);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(ui.dp(22), ui.dp(16), ui.dp(22), ui.dp(22));

    dots = new ProgressDots(main, ui);
    LinearLayout top = new LinearLayout(main);
    top.setGravity(Gravity.CENTER);
    top.addView(dots, new LinearLayout.LayoutParams(ui.dp(72), ui.dp(16)));
    layout.addView(top, new LinearLayout.LayoutParams(-1, -2));

    scroll = new ScrollView(main);
    scroll.setVerticalScrollBarEnabled(false);
    scroll.setFillViewport(true);
    scroll.setClipToPadding(false);
    page = new LinearLayout(main);
    page.setOrientation(LinearLayout.VERTICAL);
    page.setGravity(Gravity.CENTER);
    scroll.addView(page,
        new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT));
    layout.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

    LinearLayout nav = new LinearLayout(main);
    nav.setOrientation(LinearLayout.HORIZONTAL);
    nav.setGravity(Gravity.CENTER_VERTICAL);
    nav.setPadding(0, ui.dp(14), 0, 0);

    back = navButton("Back", false);
    next = navButton("Get started", true);
    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, ui.dp(54), 1f);
    bp.rightMargin = ui.dp(10);
    nav.addView(back, bp);
    nav.addView(next, new LinearLayout.LayoutParams(0, ui.dp(54), 2f));
    layout.addView(nav, new LinearLayout.LayoutParams(-1, -2));

    back.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        if (step > 0)
          goTo(step - 1, -1);
      }
    });
    next.setOnClickListener(new View.OnClickListener() {
      public void onClick(View v) {
        if (step < 2)
          goTo(step + 1, 1);
        else
          main.finishOnboarding();
      }
    });

    root.addView(layout, new FrameLayout.LayoutParams(-1, -1));
    showStep(0, 1);
  }

  public View view() {
    return root;
  }

  // Called by Main when the screen resumes or a permission answer arrives.
  public void refreshPermissions() {
    if (step != 2 || permBox == null)
      return;
    buildPermissionRows(true);
  }

  TextView navButton(String text, boolean primary) {
    TextView t = ui.label(text, 16, primary ? ui.onPrimary : ui.text);
    t.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    t.setGravity(Gravity.CENTER);
    t.setPadding(ui.dp(18), ui.dp(14), ui.dp(18), ui.dp(14));
    final GradientDrawable g = primary ? ui.round(ui.primary, 27)
        : ui.roundStroke(ui.container, 27, ui.withAlpha(ui.outline, 34), 1);
    t.setBackground(g);
    ui.addPressEffect(t, g, 27, 16, 0.95f);
    return t;
  }

  TextView heading(String s, int size) {
    TextView t = ui.label(s, size, ui.text);
    t.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    t.setGravity(Gravity.CENTER);
    t.setPadding(0, ui.dp(4), 0, ui.dp(8));
    return t;
  }

  TextView body(String s, int size) {
    TextView t = ui.label(s, size, ui.outline);
    t.setGravity(Gravity.CENTER);
    t.setLineSpacing(ui.dp(3), 1f);
    t.setPadding(ui.dp(4), 0, ui.dp(4), ui.dp(10));
    return t;
  }

  LinearLayout column() {
    LinearLayout c = new LinearLayout(main);
    c.setOrientation(LinearLayout.VERTICAL);
    c.setGravity(Gravity.CENTER_HORIZONTAL);
    return c;
  }

  void goTo(final int target, final int dir) {
    if (transitioning || target < 0 || target > 2 || target == step)
      return;
    transitioning = true;
    final View old = currentContent;
    if (old != null) {
      old.animate().alpha(0f).translationX(-dir * ui.dp(44))
          .setDuration(160).setInterpolator(new DecelerateInterpolator())
          .withEndAction(new Runnable() {
            public void run() {
              showStep(target, dir);
            }
          }).start();
    } else {
      showStep(target, dir);
    }
  }

  void showStep(int target, int dir) {
    transitioning = false;
    step = target;
    dots.animateTo(target);
    next.setText(step == 0 ? "Get started" : step == 1 ? "Next" : "Start using Fold Lines");
    back.setVisibility(step > 0 ? View.VISIBLE : View.GONE);
    page.removeAllViews();
    permBox = null;
    View content = buildStep(step);
    currentContent = content;
    page.addView(content, new LinearLayout.LayoutParams(-1, -2));
    scroll.scrollTo(0, 0);

    content.setAlpha(0f);
    content.setTranslationX(dir * ui.dp(48));
    content.animate().alpha(1f).translationX(0f)
        .setDuration(300).setInterpolator(new DecelerateInterpolator(1.7f)).start();
    if (content instanceof ViewGroup)
      stagger((ViewGroup) content, 90);
  }

  void stagger(ViewGroup parent, long baseDelay) {
    for (int i = 0; i < parent.getChildCount(); i++) {
      View v = parent.getChildAt(i);
      v.setAlpha(0f);
      v.setTranslationY(ui.dp(16));
      v.animate().alpha(1f).translationY(0f)
          .setStartDelay(baseDelay + i * 70L)
          .setDuration(360).setInterpolator(new DecelerateInterpolator(1.6f)).start();
    }
  }

  View buildStep(int which) {
    if (which == 0)
      return welcomeStep();
    if (which == 1)
      return featuresStep();
    return permissionsStep();
  }

  View welcomeStep() {
    LinearLayout box = column();

    FrameLayout hero = new FrameLayout(main);
    hero.setBackground(ui.roundStroke(ui.surfaceHigh, 48, ui.withAlpha(ui.outline, 36), 1));
    hero.setClipToOutline(true);
    hero.setPadding(ui.dp(18), ui.dp(18), ui.dp(18), ui.dp(18));
    hero.addView(new Demo(main, 6, ui),
        new FrameLayout.LayoutParams(-1, -1));
    LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(ui.dp(172), ui.dp(172));
    hp.bottomMargin = ui.dp(24);
    box.addView(hero, hp);

    TextView eyebrow = ui.label("WELCOME", 12, ui.primary);
    eyebrow.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    eyebrow.setLetterSpacing(0.16f);
    eyebrow.setGravity(Gravity.CENTER);
    eyebrow.setPadding(0, 0, 0, ui.dp(2));
    box.addView(eyebrow);

    box.addView(heading("Fold Lines", 34));
    box.addView(body(
        "A living wallpaper for your foldable.\nLines flow, bend and breathe with your phone.",
        15));

    TextView hint = ui.label("3 quick steps", 12,
        ui.withAlpha(ui.text, 170));
    hint.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    hint.setGravity(Gravity.CENTER);
    hint.setPadding(ui.dp(14), ui.dp(6), ui.dp(14), ui.dp(6));
    hint.setBackground(ui.roundStroke(ui.container, 16, ui.withAlpha(ui.outline, 30), 1));
    LinearLayout.LayoutParams hintP = new LinearLayout.LayoutParams(-2, -2);
    hintP.topMargin = ui.dp(12);
    box.addView(hint, hintP);
    return box;
  }

  View featuresStep() {
    LinearLayout box = column();
    box.addView(heading("What it does", 28));
    box.addView(body("Everything runs on your phone. Nothing is sent anywhere.", 14));

    box.addView(feature(6, "Album colors",
        "Lines take their colors from the cover of the song that is playing."));
    addGap(box);
    box.addView(feature(1, "Bass shake",
        "Bright lines jiggle a little when the bass hits."));
    addGap(box);
    box.addView(feature(4, "Fold and unfold",
        "When the phone folds or opens, the lines sweep out from the crease."));

    TextView note = body("You can change every setting later.", 13);
    note.setPadding(0, ui.dp(12), 0, 0);
    box.addView(note);
    return box;
  }

  void addGap(LinearLayout box) {
    View gap = new View(main);
    box.addView(gap, new LinearLayout.LayoutParams(-1, ui.dp(10)));
  }

  View feature(int type, String name, String desc) {
    LinearLayout card = new LinearLayout(main);
    card.setOrientation(LinearLayout.HORIZONTAL);
    card.setGravity(Gravity.CENTER_VERTICAL);
    card.setBackground(ui.roundStroke(ui.surface, 24, ui.withAlpha(ui.outline, 36), 1));
    card.setPadding(ui.dp(12), ui.dp(12), ui.dp(14), ui.dp(12));

    FrameLayout art = new FrameLayout(main);
    art.setBackground(ui.round(ui.container, 18));
    art.setPadding(ui.dp(6), ui.dp(6), ui.dp(6), ui.dp(6));
    art.addView(new Demo(main, type, ui),
        new FrameLayout.LayoutParams(-1, -1));
    LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(ui.dp(88), ui.dp(66));
    alp.rightMargin = ui.dp(12);
    card.addView(art, alp);

    LinearLayout texts = new LinearLayout(main);
    texts.setOrientation(LinearLayout.VERTICAL);
    TextView n = ui.label(name, 16, ui.text);
    n.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    n.setPadding(0, 0, 0, ui.dp(2));
    TextView d = ui.label(desc, 13, ui.outline);
    d.setPadding(0, 0, 0, 0);
    d.setLineSpacing(ui.dp(2), 1f);
    texts.addView(n);
    texts.addView(d);
    card.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
    return card;
  }

  View permissionsStep() {
    LinearLayout box = column();
    box.addView(heading("Permissions", 28));
    box.addView(body(
        "Fold Lines only asks for what it uses. Tap Allow to turn each one on. You can change these later in Settings.",
        14));
    permBox = column();
    box.addView(permBox, new LinearLayout.LayoutParams(-1, -2));
    buildPermissionRows(false);
    return box;
  }

  void buildPermissionRows(boolean animate) {
    permBox.removeAllViews();
    int ready = 0;
    for (int i = 0; i < 3; i++)
      if (!Permissions.missing(main, i))
        ready++;
    TextView summary = ui.label(ready + " of 3 ready", 13, ui.primary);
    summary.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    summary.setPadding(0, 0, 0, ui.dp(10));
    permBox.addView(summary);
    for (int i = 0; i < 3; i++) {
      View card = permissionCard(i, !Permissions.missing(main, i));
      LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
      p.bottomMargin = ui.dp(10);
      permBox.addView(card, p);
    }
    if (animate)
      stagger(permBox, 0);
  }

  View permissionCard(final int step, boolean ok) {
    LinearLayout card = new LinearLayout(main);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setBackground(ui.roundStroke(ui.surface, 22, ui.withAlpha(ui.outline, 36), 1));
    card.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(14));

    LinearLayout head = new LinearLayout(main);
    head.setOrientation(LinearLayout.HORIZONTAL);
    head.setGravity(Gravity.CENTER_VERTICAL);

    TextView mark = ui.label(ok ? "\u2713" : "\u2717", 18, ok ? ui.primary : ui.outline);
    mark.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    mark.setGravity(Gravity.CENTER);
    mark.setPadding(0, 0, ui.dp(10), 0);
    head.addView(mark);

    TextView name = ui.label(Permissions.WHY[step][0], 16, ui.text);
    name.setTypeface(Typeface.create("google-sans", Typeface.BOLD));
    name.setPadding(0, 0, 0, 0);
    head.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
    card.addView(head);

    TextView desc = ui.label(Permissions.WHY[step][1], 13, ui.outline);
    desc.setPadding(ui.dp(28), ui.dp(2), 0, ok ? 0 : ui.dp(8));
    card.addView(desc);

    if (!ok) {
      card.addView(ui.pill("Allow", false, new Runnable() {
        public void run() {
          Permissions.ask(main, step);
        }
      }));
    }
    return card;
  }

  // Soft moving contour lines and glow behind the onboarding content.
  static class FlowBackground extends View {
    final Ui ui;
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path = new Path();
    final ValueAnimator anim;
    float time;
    int lastW, lastH;

    FlowBackground(Main main, Ui ui) {
      super(main);
      this.ui = ui;
      anim = ValueAnimator.ofFloat(0f, 1f);
      anim.setDuration(12000);
      anim.setRepeatCount(ValueAnimator.INFINITE);
      anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
        public void onAnimationUpdate(ValueAnimator v) {
          time = (Float) v.getAnimatedValue();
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

    @Override
    protected void onDraw(Canvas c) {
      float w = getWidth(), h = getHeight();
      if (w <= 0 || h <= 0)
        return;
      c.drawColor(ui.bg);
      if (glow.getShader() == null || lastW != w || lastH != h) {
        lastW = (int) w;
        lastH = (int) h;
        glow.setShader(new RadialGradient(w * 0.8f, h * 0.16f, Math.max(w, h) * 0.6f,
            ui.withAlpha(ui.primary, 60), 0x00000000, Shader.TileMode.CLAMP));
      }
      c.drawRect(0, 0, w, h, glow);

      float phase = time * (float) (Math.PI * 2);
      paint.setStyle(Paint.Style.STROKE);
      for (int i = 0; i < 8; i++) {
        path.reset();
        float base = h * (0.1f + i * 0.115f);
        for (float x = -20; x <= w + 20; x += 12) {
          float wave = (float) Math.sin(x * 0.008f + phase + i * 0.75f) * ui.dp(24)
              + (float) Math.cos(x * 0.0045f - phase * 0.7f + i * 0.5f) * ui.dp(14);
          float y = base + wave;
          if (x == -20)
            path.moveTo(x, y);
          else
            path.lineTo(x, y);
        }
        paint.setColor(ui.withAlpha(ui.primary, i % 2 == 0 ? 34 : 18));
        paint.setStrokeWidth(ui.dp(i % 2 == 0 ? 2 : 1));
        c.drawPath(path, paint);
      }
    }
  }

  // Three dots that slide and stretch to show the current step.
  static class ProgressDots extends View {
    final Ui ui;
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    float pos;
    ValueAnimator anim;

    ProgressDots(Main main, Ui ui) {
      super(main);
      this.ui = ui;
    }

    void animateTo(float target) {
      if (target == pos)
        return;
      if (anim != null)
        anim.cancel();
      anim = ValueAnimator.ofFloat(pos, target);
      anim.setDuration(320);
      anim.setInterpolator(new DecelerateInterpolator(1.6f));
      anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
        public void onAnimationUpdate(ValueAnimator v) {
          pos = (Float) v.getAnimatedValue();
          invalidate();
        }
      });
      anim.start();
    }

    int blend(int a, int b, float t) {
      t = Math.max(0, Math.min(1, t));
      int aa = a >>> 24, ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
      int ba = b >>> 24, br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
      return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
          | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    @Override
    protected void onDraw(Canvas c) {
      float cy = getHeight() / 2f;
      float spacing = ui.dp(24);
      float startX = getWidth() / 2f - spacing;
      float h = ui.dp(8);
      for (int i = 0; i < 3; i++) {
        float active = Math.max(0, 1 - Math.abs(i - pos));
        float w = ui.dp(8) + ui.dp(16) * active;
        paint.setColor(blend(ui.withAlpha(ui.outline, 90), ui.primary, active));
        float x = startX + i * spacing;
        c.drawRoundRect(x - w / 2f, cy - h / 2f, x + w / 2f, cy + h / 2f, h / 2f, h / 2f, paint);
      }
    }
  }
}
