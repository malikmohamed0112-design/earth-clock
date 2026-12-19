package com.example.earthclock;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
public class ClockWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new E(); }
    class E extends Engine {
        WebView wv; boolean vis; String cfg = "";
        final Handler h = new Handler(Looper.getMainLooper());
        final Runnable loop = new Runnable() { public void run() { drawFrame(); if (vis) h.postDelayed(this, 50); } };
        String url() {
            cfg = SettingsActivity.config(ClockWallpaperService.this);
            return "file:///android_asset/index2d.html#" + cfg;
        }
        @Override public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            wv = new WebView(ClockWallpaperService.this);
            wv.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            wv.setBackgroundColor(Color.parseColor("#050a1e"));
            WebSettings s = wv.getSettings();
            s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true);
            s.setMediaPlaybackRequiresUserGesture(false);
            wv.loadUrl(url());
        }
        @Override public void onSurfaceChanged(SurfaceHolder holder, int f, int w, int ht) {
            wv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(ht, View.MeasureSpec.EXACTLY));
            wv.layout(0, 0, w, ht);
        }
        @Override public void onVisibilityChanged(boolean v) {
            vis = v; h.removeCallbacks(loop);
            if (v) {
                if (!SettingsActivity.config(ClockWallpaperService.this).equals(cfg)) wv.loadUrl(url());
                wv.onResume(); h.post(loop);
            } else wv.onPause();
        }
        void drawFrame() {
            SurfaceHolder sh = getSurfaceHolder(); Canvas c = null;
            try { c = sh.lockCanvas(); if (c != null) wv.draw(c); }
            catch (Exception e) { }
            finally { if (c != null) sh.unlockCanvasAndPost(c); }
        }
        @Override public void onDestroy() { vis = false; h.removeCallbacks(loop); if (wv != null) wv.destroy(); super.onDestroy(); }
    }
}
