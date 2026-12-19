package it.fluenticons.pack;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

final class IconCatalog {
    private static final String[] LABELS = {
        "app=Fluent Icons", "authenticator=Authenticator", "azure=Azure", "bing=Bing",
        "calculator=Calcolatrice", "camera=Fotocamera", "claude=Claude", "clock=Orologio",
        "copilot=Copilot", "edge=Edge", "excel=Excel", "explorer=Esplora file",
        "figma=Figma", "forms=Forms", "maps=Mappe", "messages=Messaggi", "msn=MSN",
        "onedrive=OneDrive", "onenote=OneNote", "outlook=Outlook", "paypal=PayPal",
        "people=Contatti", "phone=Telefono", "photos=Foto", "player=Media Player",
        "powerautomate=Power Automate", "powerpoint=PowerPoint", "recorder=Registratore",
        "settings=Impostazioni", "sharepoint=SharePoint", "solitaire=Solitaire",
        "store=Store", "teams=Teams", "telegram=Telegram", "translator=Translator",
        "weather=Meteo", "word=Word", "xbox=Xbox", "youtube=YouTube"
    };
    private static String label(String drawable) {
        String key = drawable.startsWith("fluent_") ? drawable.substring(7) : drawable;
        for (String entry : LABELS) {
            if (entry.startsWith(key + "=")) return entry.substring(key.length() + 1);
        }
        String text = key.replace('_', ' ');
        return text.isEmpty() ? drawable : text.substring(0, 1).toUpperCase(Locale.ITALIAN) + text.substring(1);
    }
    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
    private static final class Row {
        final String letter;
        final List<String> icons;
        Row(String letter, List<String> icons) { this.letter = letter; this.icons = icons; }
    }

    static ListView create(Context context) {
        String[] drawables = context.getResources().getStringArray(R.array.icons);
        Collator order = Collator.getInstance(Locale.ITALIAN);
        order.setStrength(Collator.PRIMARY);
        Arrays.sort(drawables, (a, b) -> order.compare(label(a), label(b)));
        int width = context.getResources().getConfiguration().screenWidthDp;
        int columns = Math.max(2, Math.min(7, (width - 52) / 82));
        List<Row> rows = new ArrayList<>();
        String last = "";
        List<String> current = null;
        for (String drawable : drawables) {
            String name = label(drawable);
            String letter = name.substring(0, 1).toUpperCase(Locale.ITALIAN);
            if (!letter.equals(last)) {
                rows.add(new Row(letter, null));
                last = letter;
                current = null;
            }
            if (current == null || current.size() == columns) {
                current = new ArrayList<>();
                rows.add(new Row(null, current));
            }
            current.add(drawable);
        }

        ListView list = new ListView(context);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setVerticalScrollBarEnabled(false);
        list.setContentDescription("Catalogo icone in ordine alfabetico");
        list.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return rows.size(); }
            @Override public Object getItem(int position) { return rows.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override public boolean areAllItemsEnabled() { return false; }
            @Override public boolean isEnabled(int position) { return false; }
            @Override public int getViewTypeCount() { return 2; }
            @Override public int getItemViewType(int position) { return rows.get(position).letter == null ? 1 : 0; }
            @Override public View getView(int position, View recycled, ViewGroup parent) {
                Row item = rows.get(position);
                if (item.letter != null) {
                    TextView heading = new TextView(context);
                    heading.setText(item.letter);
                    heading.setTextSize(20);
                    heading.setTextColor(Color.rgb(96, 205, 255));
                    heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
                    heading.setPadding(0, dp(context, 14), 0, dp(context, 5));
                    heading.setAccessibilityHeading(true);
                    heading.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
                    return heading;
                }
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
                for (int c = 0; c < columns; c++) {
                    if (c >= item.icons.size()) {
                        row.addView(new View(context), new LinearLayout.LayoutParams(0, dp(context, 92), 1));
                        continue;
                    }
                    String name = item.icons.get(c);
                    LinearLayout cell = new LinearLayout(context);
                    cell.setOrientation(LinearLayout.VERTICAL);
                    cell.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                    cell.setPadding(dp(context, 3), dp(context, 4), dp(context, 3), dp(context, 6));
                    ImageView icon = new ImageView(context);
                    icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    icon.setPadding(dp(context, 4), dp(context, 4), dp(context, 4), dp(context, 4));
                    int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
                    if (id != 0) icon.setImageResource(id);
                    icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    cell.addView(icon, new LinearLayout.LayoutParams(-1, dp(context, 58)));
                    TextView text = new TextView(context);
                    text.setText(label(name));
                    text.setTextColor(Color.rgb(243, 243, 243));
                    text.setTextSize(12);
                    text.setGravity(Gravity.CENTER_HORIZONTAL);
                    text.setMaxLines(2);
                    text.setEllipsize(TextUtils.TruncateAt.END);
                    cell.addView(text, new LinearLayout.LayoutParams(-1, -2));
                    row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
                }
                return row;
            }
        });
        return list;
    }
}
