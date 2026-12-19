package com.example.earthclock;
import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.net.URLEncoder;
import java.util.ArrayList;
public class SettingsActivity extends Activity {
    static final String DEF = "New York,London,Paris,Dubai,Mumbai,Singapore,Tokyo,Sydney";
    static final String[][] CITIES = {
        {"New York","America/New_York","40.7","-74"},{"Los Angeles","America/Los_Angeles","34","-118.2"},{"Chicago","America/Chicago","41.9","-87.6"},
        {"Toronto","America/Toronto","43.7","-79.4"},{"Mexico City","America/Mexico_City","19.4","-99.1"},{"São Paulo","America/Sao_Paulo","-23.5","-46.6"},
        {"Buenos Aires","America/Argentina/Buenos_Aires","-34.6","-58.4"},{"Bogotá","America/Bogota","4.7","-74.1"},{"Lima","America/Lima","-12","-77"},
        {"Honolulu","Pacific/Honolulu","21.3","-157.9"},{"Anchorage","America/Anchorage","61.2","-149.9"},{"Reykjavik","Atlantic/Reykjavik","64.1","-21.9"},
        {"London","Europe/London","51.5","-0.1"},{"Paris","Europe/Paris","48.9","2.4"},{"Berlin","Europe/Berlin","52.5","13.4"},
        {"Madrid","Europe/Madrid","40.4","-3.7"},{"Rome","Europe/Rome","41.9","12.5"},{"Amsterdam","Europe/Amsterdam","52.4","4.9"},
        {"Istanbul","Europe/Istanbul","41","28.9"},{"Moscow","Europe/Moscow","55.8","37.6"},{"Cairo","Africa/Cairo","30","31.2"},
        {"Lagos","Africa/Lagos","6.5","3.4"},{"Nairobi","Africa/Nairobi","-1.3","36.8"},{"Johannesburg","Africa/Johannesburg","-26.2","28"},
        {"Casablanca","Africa/Casablanca","33.6","-7.6"},{"Riyadh","Asia/Riyadh","24.7","46.7"},{"Jeddah","Asia/Riyadh","21.5","39.2"},
        {"Doha","Asia/Qatar","25.3","51.5"},{"Dubai","Asia/Dubai","25.2","55.3"},{"Tehran","Asia/Tehran","35.7","51.4"},
        {"Karachi","Asia/Karachi","24.9","67"},{"Lahore","Asia/Karachi","31.5","74.3"},{"Delhi","Asia/Kolkata","28.6","77.2"},
        {"Mumbai","Asia/Kolkata","19.1","72.9"},{"Colombo","Asia/Colombo","6.9","79.9"},{"Dhaka","Asia/Dhaka","23.8","90.4"},
        {"Kathmandu","Asia/Kathmandu","27.7","85.3"},{"Bangkok","Asia/Bangkok","13.8","100.5"},{"Jakarta","Asia/Jakarta","-6.2","106.8"},
        {"Singapore","Asia/Singapore","1.35","103.8"},{"Kuala Lumpur","Asia/Kuala_Lumpur","3.1","101.7"},{"Manila","Asia/Manila","14.6","121"},
        {"Hong Kong","Asia/Hong_Kong","22.3","114.2"},{"Shanghai","Asia/Shanghai","31.2","121.5"},{"Beijing","Asia/Shanghai","39.9","116.4"},
        {"Seoul","Asia/Seoul","37.6","127"},{"Tokyo","Asia/Tokyo","35.7","139.7"},{"Sydney","Australia/Sydney","-33.9","151.2"},
        {"Melbourne","Australia/Melbourne","-37.8","145"},{"Perth","Australia/Perth","-32","115.9"},{"Auckland","Pacific/Auckland","-36.8","174.8"}
    };
    static String config(Context c) {
        SharedPreferences sp = c.getSharedPreferences("cfg", Context.MODE_PRIVATE);
        String sel = "," + sp.getString("cities", DEF) + ",";
        StringBuilder sb = new StringBuilder("{\"c\":[");
        boolean first = true;
        for (String[] x : CITIES) {
            if (sel.contains("," + x[0] + ",")) {
                if (!first) sb.append(",");
                first = false;
                sb.append("[\"").append(x[0]).append("\",\"").append(x[1]).append("\",").append(x[2]).append(",").append(x[3]).append("]");
            }
        }
        sb.append("],\"tour\":").append(sp.getBoolean("tour", true)).append(",\"h24\":").append(sp.getBoolean("h24", false)).append("}");
        try { return URLEncoder.encode(sb.toString(), "UTF-8").replace("+", "%20"); } catch (Exception e) { return ""; }
    }
    CheckBox[] boxes; CheckBox tour, h24;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences sp = getSharedPreferences("cfg", MODE_PRIVATE);
        String sel = "," + sp.getString("cities", DEF) + ",";
        int p = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(p, p * 2, p, p);
        TextView t = new TextView(this);
        t.setText("Earth World Clock\nChoose the cities for your wallpaper");
        t.setTextSize(18);
        ll.addView(t);
        tour = new CheckBox(this); tour.setText("Auto tour (fly between cities every 7 seconds)"); tour.setChecked(sp.getBoolean("tour", true)); ll.addView(tour);
        h24 = new CheckBox(this); h24.setText("24-hour time"); h24.setChecked(sp.getBoolean("h24", false)); ll.addView(h24);
        boxes = new CheckBox[CITIES.length];
        for (int i = 0; i < CITIES.length; i++) {
            boxes[i] = new CheckBox(this);
            boxes[i].setText(CITIES[i][0]);
            boxes[i].setChecked(sel.contains("," + CITIES[i][0] + ","));
            ll.addView(boxes[i]);
        }
        Button save = new Button(this); save.setText("Save"); save.setOnClickListener(v -> save(false));
        Button set = new Button(this); set.setText("Save and set wallpaper"); set.setOnClickListener(v -> save(true));
        ll.addView(save); ll.addView(set);
        ScrollView sv = new ScrollView(this); sv.addView(ll); setContentView(sv);
    }
    void save(boolean apply) {
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < boxes.length; i++) if (boxes[i].isChecked()) names.add(CITIES[i][0]);
        if (names.isEmpty()) { Toast.makeText(this, "Pick at least one city", Toast.LENGTH_SHORT).show(); return; }
        getSharedPreferences("cfg", MODE_PRIVATE).edit().putString("cities", String.join(",", names)).putBoolean("tour", tour.isChecked()).putBoolean("h24", h24.isChecked()).apply();
        if (!apply) { Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show(); return; }
        Intent i = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
        i.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, new ComponentName(this, ClockWallpaperService.class));
        try { startActivity(i); } catch (Exception e) { startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)); }
    }
}
