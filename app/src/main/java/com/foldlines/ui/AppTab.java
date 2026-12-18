package com.foldlines.ui;

import com.foldlines.Config;
import com.foldlines.Main;
import com.foldlines.Permissions;

// Settings tab: app color, app look, permissions and about.
public class AppTab {
  private AppTab() {
  }

  public static void build(Main main) {
    Ui ui = main.ui;

    ui.section("App color", "Material You", null);
    Controls.themePicker(ui, "ui_accent", Config.UI_ACCENTS, Config.UI_SEEDS);
    android.widget.TextView note = ui.label(
        "System uses the real colors from your phone's Wallpaper & style, including your chosen color style. Each preset builds a full Material You palette for cards, text, buttons and controls.",
        13, ui.outline);
    note.setPadding(0, ui.dp(12), 0, ui.dp(4));
    note.setLineSpacing(ui.dp(2), 1f);
    ui.card.addView(note);

    ui.section("App look", "Material 3 Expressive", null);
    Controls.toggle(ui, "amoled", "Pure black background", false);
    Controls.toggle(ui, "compact", "Compact cards", false);
    Controls.slider(ui, "ui_round");
    Controls.slider(ui, "ui_text");

    ui.section("Permissions");
    Permissions.rows(ui, main);

    ui.section("About");
    AboutCard.add(ui, main);
  }
}
