package it.fluenticons.pack;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.TreeSet;

public class MainActivity extends Activity {
    private int background, surface, foreground, secondary, outline, accent;
    private TextView status, activityList;
    private Button show;
    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
    private GradientDrawable shape(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private TextView label(String value, int size, int color, boolean medium) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    private void add(LinearLayout parent, View child, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(top);
        parent.addView(child, p);
    }
    private LinearLayout card() {
        LinearLayout l = column();
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        l.setBackground(shape(surface, 12, outline));
        return l;
    }
    private Button action(String title, boolean primary) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setTextColor(primary ? Color.WHITE : foreground);
        b.setMinHeight(dp(48));
        b.setMinimumHeight(dp(48));
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22888888),
                shape(primary ? accent : surface, 6, primary ? 0 : outline), null));
        b.setStateListAnimator(null);
        return b;
    }
    private TreeSet<String> installedActivities() {
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        TreeSet<String> result = new TreeSet<>();
        for (ResolveInfo r : getPackageManager().queryIntentActivities(i, 0)) {
            if (r.activityInfo != null) {
                result.add(r.activityInfo.packageName + "/" + r.activityInfo.name);
            }
        }
        return result;
    }
    private void refresh(boolean copy) {
        TreeSet<String> items = installedActivities();
        String value = String.join("\n", items);
        activityList.setText(value.isEmpty() ? "Nessuna Activity disponibile." : value);
        if (copy && !items.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null) {
                clipboard.setPrimaryClip(ClipData.newPlainText("Activities", value));
                status.setText(items.size() + " Activity copiate negli appunti.");
                return;
            }
        }
        status.setText(items.size() + " Activity disponibili.");
    }
    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        background = dark ? 0xff18191c : 0xfff3f5f8;
        surface = dark ? 0xff24262b : 0xffffffff;
        foreground = dark ? 0xfff4f4f6 : 0xff20242c;
        secondary = dark ? 0xffb7bec9 : 0xff555e6d;
        outline = dark ? 0xff3d4149 : 0xffdce1e8;
        accent = dark ? 0xff1766b0 : 0xff0967b5;

        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) {
            int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            controller.setSystemBarsAppearance(dark ? 0 : mask, mask);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(background);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        LinearLayout root = column();
        root.setPadding(dp(20), dp(20), dp(20), dp(28));
        scroll.addView(root, new ScrollView.LayoutParams(-1, -2));

        LinearLayout brand = new LinearLayout(this);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.fluent_app);
        logo.setContentDescription("Fluent Icons");
        brand.addView(logo, new LinearLayout.LayoutParams(dp(54), dp(54)));
        TextView title = label("Fluent Icons", 30, foreground, true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1);
        titleParams.leftMargin = dp(12);
        brand.addView(title, titleParams);
        add(root, brand, 0);

        add(root, label("Activity delle app", 22, foreground, true), 26);
        LinearLayout requests = card();
        add(requests, label("Richiedi nuove icone", 17, foreground, true), 0);
        add(requests, label("Copia le Activity installate e condividi l'elenco per associare le icone alle app.", 14, secondary, false), 6);
        Button copy = action("Copia Activity installate", true);
        add(requests, copy, 16);
        show = action("Mostra elenco", false);
        add(requests, show, 8);
        status = label("", 13, secondary, false);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(requests, status, 10);
        activityList = label("", 12, foreground, false);
        activityList.setTypeface(Typeface.MONOSPACE);
        activityList.setTextIsSelectable(true);
        activityList.setVisibility(View.GONE);
        activityList.setPadding(dp(10), dp(10), dp(10), dp(10));
        activityList.setBackground(shape(background, 6, outline));
        add(requests, activityList, 10);
        copy.setOnClickListener(v -> refresh(true));
        show.setOnClickListener(v -> {
            boolean open = activityList.getVisibility() != View.VISIBLE;
            if (open) refresh(false);
            activityList.setVisibility(open ? View.VISIBLE : View.GONE);
            show.setText(open ? "Nascondi elenco" : "Mostra elenco");
        });
        refresh(false);
        add(root, requests, 12);

        String[] names = getResources().getStringArray(R.array.icons);
        add(root, label("Catalogo icone", 22, foreground, true), 26);
        LinearLayout catalogue = card();
        add(catalogue, label(names.length + " icone disponibili", 14, secondary, false), 0);
        int columns = Math.max(3, Math.min(7, getResources().getConfiguration().screenWidthDp / 85));
        for (int position = 0; position < names.length; position += columns) {
            LinearLayout row = new LinearLayout(this);
            for (int c = 0; c < columns; c++) {
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(68), 1);
                if (position + c >= names.length) {
                    row.addView(new View(this), p);
                    continue;
                }
                String name = names[position + c];
                ImageView im = new ImageView(this);
                im.setPadding(dp(8), dp(6), dp(8), dp(6));
                im.setScaleType(ImageView.ScaleType.FIT_CENTER);
                im.setImageResource(getResources().getIdentifier(name, "drawable", getPackageName()));
                im.setContentDescription(name.replace("fluent_", "").replace('_', ' '));
                row.addView(im, p);
            }
            add(catalogue, row, 4);
        }
        add(root, catalogue, 12);
        add(root, label("Microsoft Launcher: Impostazioni > Aspetto > Pacchetto icone", 13, secondary, false), 18);
        setContentView(scroll);
    }
}
