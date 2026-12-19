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
        WebView wv; boolean vis;
        final Handler h = new Handler(Looper.getMainLooper());
        final Runnable loop = new Runnable() { public void run() { drawFrame(); if (vis) h.postDelayed(this, 33); } };
        @Override public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            wv = new WebView(ClockWallpaperService.this);
            wv.setBackgroundColor(Color.BLACK);
            WebSettings s = wv.getSettings();
            s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(true);
            s.setMediaPlaybackRequiresUserGesture(false);
            wv.loadUrl("file:///android_asset/index.html#wall");
        }
        @Override public void onSurfaceChanged(SurfaceHolder holder, int f, int w, int ht) {
            wv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(ht, View.MeasureSpec.EXACTLY));
            wv.layout(0, 0, w, ht);
        }
        @Override public void onVisibilityChanged(boolean v) {
            vis = v; h.removeCallbacks(loop);
            if (v) { wv.onResume(); h.post(loop); } else wv.onPause();
        }
        void drawFrame() {
            SurfaceHolder sh = getSurfaceHolder(); Canvas c = null;
            try { c = sh.getSurface().lockHardwareCanvas(); if (c != null) wv.draw(c); }
            catch (Exception e) { }
            finally { if (c != null) sh.getSurface().unlockCanvasAndPost(c); }
        }
        @Override public void onDestroy() { vis = false; h.removeCallbacks(loop); if (wv != null) wv.destroy(); super.onDestroy(); }
    }
}
