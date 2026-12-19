package it.fluenticons.pack;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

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

        TextView catalogTitle = new TextView(this);
        catalogTitle.setText("Catalogo icone");
        catalogTitle.setTextSize(18);
        catalogTitle.setPadding(0, dp(18), 0, dp(4));
        catalogTitle.setTextColor(Color.rgb(243, 243, 243));
        catalogTitle.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(catalogTitle);

        root.addView(IconCatalog.create(this), new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(container);
    }

}
