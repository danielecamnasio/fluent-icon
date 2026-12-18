package it.fluenticons.pack;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.TreeSet;

public class MainActivity extends Activity {
    private static final String TAG = "FluentIcons";
    private TextView status;

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        // Keep the native layout and GridView used by the working 1.2.2 build.
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setFitsSystemWindows(true);
        container.setBackgroundColor(Color.rgb(32, 32, 32));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(32), dp(28), dp(20), dp(16));
        root.setBackgroundColor(Color.rgb(32, 32, 32));
        container.addView(root, new LinearLayout.LayoutParams(-1, -1));

        TextView title = new TextView(this);
        title.setText("Fluent Icons");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(243, 243, 243));
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("Richiedi nuove icone");
        info.setTextSize(18);
        info.setTextColor(Color.rgb(243, 243, 243));
        info.setPadding(0, dp(18), 0, dp(4));
        root.addView(info);

        Button copy = new Button(this);
        copy.setAllCaps(false);
        copy.setText("Copia Activity installate");
        copy.setTextColor(Color.rgb(16, 35, 46));
        copy.setBackgroundTintList(ColorStateList.valueOf(Color.rgb(96, 205, 255)));
        root.addView(copy);
        copy.setOnClickListener(v -> scan(true));

        Button preview = new Button(this);
        preview.setAllCaps(false);
        preview.setText("Mostra elenco");
        preview.setTextColor(Color.rgb(243, 243, 243));
        preview.setBackgroundTintList(ColorStateList.valueOf(Color.rgb(58, 58, 58)));
        root.addView(preview);
        preview.setOnClickListener(v -> scan(false));

        status = new TextView(this);
        status.setTextColor(Color.rgb(189, 189, 189));
        status.setText("Seleziona un'azione per leggere le Activity.");
        status.setPadding(0, dp(6), 0, dp(12));
        root.addView(status);

        TextView catalogTitle = new TextView(this);
        catalogTitle.setText("Catalogo icone");
        catalogTitle.setTextSize(18);
        catalogTitle.setTextColor(Color.rgb(243, 243, 243));
        catalogTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(catalogTitle);

        GridView grid = new GridView(this);
        grid.setNumColumns(4);
        root.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));
        String[] names = getResources().getStringArray(R.array.icons);
        grid.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return names.length; }
            @Override public Object getItem(int position) { return names[position]; }
            @Override public long getItemId(int position) { return position; }
            @Override public View getView(int position, View old, ViewGroup parent) {
                ImageView im = old instanceof ImageView ? (ImageView) old : new ImageView(MainActivity.this);
                im.setPadding(dp(10), dp(10), dp(10), dp(10));
                im.setLayoutParams(new AbsListView.LayoutParams(-1, dp(68)));
                im.setScaleType(ImageView.ScaleType.FIT_CENTER);
                int resource = getResources().getIdentifier(names[position], "drawable", getPackageName());
                if (resource != 0) im.setImageResource(resource);
                im.setContentDescription(names[position]);
                return im;
            }
        });
        setContentView(container);
    }

    private void scan(boolean copy) {
        status.setText("Lettura in corso…");
        new Thread(() -> {
            try {
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
                TreeSet<String> activities = new TreeSet<>();
                for (ResolveInfo r : getPackageManager().queryIntentActivities(intent, 0)) {
                    if (r != null && r.activityInfo != null) {
                        activities.add(r.activityInfo.packageName + "/" + r.activityInfo.name);
                    }
                }
                String value = String.join("\n", activities);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    try {
                        if (copy && !activities.isEmpty()) {
                            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                            if (clipboard == null) throw new IllegalStateException("Clipboard unavailable");
                            clipboard.setPrimaryClip(ClipData.newPlainText("Activities", value));
                            status.setText(activities.size() + " Activity copiate negli appunti.");
                        } else {
                            status.setText(activities.size() + " Activity disponibili.");
                            if (!copy) new AlertDialog.Builder(this)
                                    .setTitle("Activity installate")
                                    .setMessage(value.isEmpty() ? "Nessuna Activity disponibile." : value)
                                    .setPositiveButton("Chiudi", null).show();
                        }
                    } catch (RuntimeException error) {
                        Log.e(TAG, "Activity result failed", error);
                        status.setText("Operazione non riuscita. Riprova.");
                    }
                });
            } catch (RuntimeException error) {
                Log.e(TAG, "Activity scan failed", error);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) status.setText("Lettura non riuscita. Riprova.");
                });
            }
        }, "fluent-scan").start();
    }
}
