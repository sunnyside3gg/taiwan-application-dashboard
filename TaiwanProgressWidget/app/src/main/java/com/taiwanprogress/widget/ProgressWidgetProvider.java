package com.taiwanprogress.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.RemoteViews;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProgressWidgetProvider extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.taiwanprogress.widget.REFRESH";
    private static final String CSV_URL = "https://docs.google.com/spreadsheets/d/e/2PACX-1vSdPAarcK0j5YbWgu8fVvT6N6LWLGCTweTWigTrUUIIOPtSKLWL31CVF77OIdfWqg/pub?gid=1088506791&single=true&output=csv";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) showLoading(context, manager, id);
        refreshAll(context);
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_REFRESH.equals(intent.getAction())) refreshAll(context);
    }

    private void refreshAll(Context context) {
        EXECUTOR.execute(() -> {
            Map<String, String> data;
            try { data = fetchFeed(); }
            catch (Exception e) {
                AppWidgetManager manager = AppWidgetManager.getInstance(context);
                int[] ids = manager.getAppWidgetIds(new ComponentName(context, ProgressWidgetProvider.class));
                for (int id : ids) renderError(context, manager, id);
                return;
            }
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, ProgressWidgetProvider.class));
            for (int id : ids) render(context, manager, id, data);
        });
    }

    private Map<String, String> fetchFeed() throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(CSV_URL).openConnection();
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(12000);
        connection.setRequestProperty("Cache-Control", "no-cache");
        try {
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
            StringBuilder csv = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) csv.append(line).append('\n');
            }
            Map<String, String> values = new HashMap<>();
            String[] lines = csv.toString().replace("\r", "").split("\n");
            for (int i = 1; i < lines.length; i++) {
                if (lines[i].trim().isEmpty()) continue;
                int comma = lines[i].indexOf(',');
                if (comma < 0) continue;
                String key = unquote(lines[i].substring(0, comma).trim());
                String value = unquote(lines[i].substring(comma + 1).trim());
                values.put(key, value);
            }
            if (!values.containsKey("progress")) throw new Exception("Missing progress metric");
            return values;
        } finally { connection.disconnect(); }
    }

    private String unquote(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\""))
            return value.substring(1, value.length() - 1).replace("\"\"", "\"");
        return value;
    }

    private void showLoading(Context c, AppWidgetManager m, int id) {
        RemoteViews v = base(c);
        v.setTextViewText(R.id.status, "Updating…");
        v.setTextViewText(R.id.next_task, "Loading your next task…");
        m.updateAppWidget(id, v);
    }

    private void render(Context c, AppWidgetManager m, int id, Map<String, String> d) {
        RemoteViews v = base(c);
        double raw = number(d.get("progress"), 0);
        int percent = (int)Math.round(Math.max(0, Math.min(1, raw)) * 100.0);
        String completed = d.getOrDefault("completed", "0");
        String total = d.getOrDefault("total", "0");
        v.setTextViewText(R.id.progress_percent, percent + "%");
        v.setTextViewText(R.id.completed_count, completed + " / " + total + " done");
        v.setProgressBar(R.id.progress_bar, 100, percent, false);
        v.setTextViewText(R.id.status_counts, "Completed " + completed + "   In progress " + d.getOrDefault("in_progress", "0") + "   Not started " + d.getOrDefault("not_started", "0"));
        v.setTextViewText(R.id.next_task, d.getOrDefault("next_task", "No next milestone set"));
        v.setTextViewText(R.id.next_date, d.getOrDefault("next_date", ""));
        v.setTextViewText(R.id.status, "Synced");
        m.updateAppWidget(id, v);
    }

    private void renderError(Context c, AppWidgetManager m, int id) {
        RemoteViews v = base(c);
        v.setTextViewText(R.id.status, "Offline / error");
        v.setTextViewText(R.id.next_task, "Couldn't load the sheet. Tap Refresh to retry.");
        m.updateAppWidget(id, v);
    }

    private RemoteViews base(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.progress_widget);
        Intent refresh = new Intent(c, ProgressWidgetProvider.class).setAction(ACTION_REFRESH);
        PendingIntent pi = PendingIntent.getBroadcast(c, 100, refresh, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.refresh, pi);
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(c, 101, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.progress_percent, openPi);
        return v;
    }

    private double number(String value, double fallback) {
        try { return Double.parseDouble(value); } catch (Exception e) { return fallback; }
    }
}
