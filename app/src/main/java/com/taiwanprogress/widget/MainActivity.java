package com.taiwanprogress.widget;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(32, 48, 32, 32);
        TextView title = new TextView(this);
        title.setText("Taiwan Progress Widget");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        TextView body = new TextView(this);
        body.setText("Your home-screen widget is ready.\n\nTo add it: long-press an empty area on your home screen, tap Widgets, find Taiwan Progress, then drag the widget onto your screen.\n\nTap Refresh on the widget to fetch the latest Google Sheets data.");
        body.setTextSize(16);
        body.setPadding(0, 24, 0, 0);
        box.addView(title);
        box.addView(body);
        setContentView(box);
    }
}
