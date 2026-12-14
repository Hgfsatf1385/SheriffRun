package com.example.westerngame;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.app.Activity;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        setContentView(new Game(this));
    }

    static class Game extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();
        final Random r = new Random();
        final ArrayList<float[]> obs = new ArrayList<>(); // {x, نوع, رنگ}
        final float[] OW = {28, 34, 38, 22, 22}, OH = {60, 40, 26, 88, 88};
        final int[] SH = {0xFFB5651D, 0xFF6A1B9A, 0xFF2E7D32, 0xFF1565C0};
        final int[] HT = {0xFF3E2723, 0xFF6D4C41, 0xFF455A64, 0xFF8D6E63};
        float u, gy, sx, jy, jv, ph, t, d, nextAt;
        int hi;
        boolean over;
        long last = System.nanoTime();

        Game(Context c) {
            super(c);
            hi = c.getSharedPreferences("game", Context.MODE_PRIVATE).getInt("hi", 0);
        }

        void reset() {
            obs.clear(); jy = 0; jv = 0; t = 0; d = 0; nextAt = 300 * u; over = false;
        }

        int score() { return (int) (d / (10 * u)); }

        // ---------- ابزار نقاشی (مختصات واحدی، پا روی نقطه‌ی 0,0) ----------
        void R(Canvas c, float x, float y, float w, float h, int col) {
            p.setColor(col);
            c.drawRect(x, y, x + w, y + h, p);
        }

        void poly(Canvas c, int col, float... v) {
            path.reset();
            path.moveTo(v[0], v[1]);
            for (int i = 2; i < v.length; i += 2) path.lineTo(v[i], v[i + 1]);
            path.close();
            p.setColor(col);
            c.drawPath(path, p);
        }

        void horse(Canvas c, boolean air) {
            float[][] legs = {{-36, 0}, {-26, 3.14f}, {16, 3.14f}, {26, 0}};
            for (float[] l : legs) {
                float s = air ? (l[0] < 0 ? -9 : 9) : (float) Math.sin(ph + l[1]) * 9;
                R(c, l[0] + s * 0.6f, -36, 8, 36, 0xFF5E3718);
                R(c, l[0] + s * 0.6f, -6, 8, 6, 0xFF222222);
            }
            R(c, -54, -62, 12, 6, 0xFF2A1A0E);
            R(c, -58, -58, 8, 22, 0xFF2A1A0E);
            R(c, -42, -70, 76, 34, 0xFF7A4A24);
            poly(c, 0xFF7A4A24, 28, -70, 44, -100, 56, -94, 40, -64);
            R(c, 46, -104, 24, 12, 0xFF7A4A24);
            R(c, 32, -102, 6, 28, 0xFF2A1A0E);
            p.setColor(0xFF000000);
            c.drawCircle(60, -99, 2, p);
            R(c, -14, -76, 26, 8, 0xFFA02020);
        }

        void sheriff(Canvas c) {
            R(c, -6, -104, 16, 30, 0xFF2D4A7A);
            p.setColor(0xFFE0B48A);
            c.drawCircle(2, -114, 8, p);
            R(c, -12, -123, 28, 4, 0xFF4A2C12);
            R(c, -6, -135, 16, 13, 0xFF4A2C12);
            R(c, 2, -96, 5, 5, 0xFFFFD54F);
            R(c, 10, -98, 18, 5, 0xFF2D4A7A);
            R(c, 26, -100, 10, 4, 0xFF222222);
        }

        void person(Canvas c, int shirt, int hat, boolean mask) {
            R(c, -8, -26, 7, 26, 0xFF3A3A4A);
            R(c, 1, -26, 7, 26, 0xFF3A3A4A);
            R(c, -10, -56, 20, 32, shirt);
            p.setColor(0xFFE0B48A);
            c.drawCircle(0, -65, 9, p);
            if (mask) R(c, -9, -63, 18, 6, 0xFFA02020);
            R(c, -15, -75, 30, 4, hat);
            R(c, -9, -87, 18, 13, hat);
        }

        void obstacle(Canvas c, int k, int v) {
            if (k == 0) {
                int g = 0xFF2E7D32;
                R(c, -5, -60, 10, 60, g); R(c, -20, -42, 15, 6, g); R(c, -20, -54, 6, 18, g);
                R(c, 5, -34, 15, 6, g); R(c, 14, -48, 6, 20, g);
            } else if (k == 1) {
                R(c, -16, -40, 32, 40, 0xFF8B5A2B);
                R(c, -16, -30, 32, 4, 0xFF444444);
                R(c, -16, -12, 32, 4, 0xFF444444);
            } else if (k == 2) {
                poly(c, 0xFF8D8D8D, -19, 0, -14, -20, 0, -26, 14, -20, 19, 0);
            } else if (k == 3) {
                person(c, 0xFF5D4037, 0xFF111111, true);
            } else {
                person(c, SH[v], HT[v], false);
            }
        }

        // ---------- منطق ----------
        void step(float dt) {
            if (over) return;
            int w = getWidth();
            t += dt;
            float sp = Math.min(280 + t * 6, 560) * u;
            d += sp * dt;
            ph += dt * 14;

            if (jy > 0 || jv > 0) {
                jv -= 2200 * u * dt;
                jy += jv * dt;
                if (jy < 0) { jy = 0; jv = 0; }
            }
            if (d >= nextAt) {
                obs.add(new float[]{w + 60 * u, r.nextInt(5), r.nextInt(4)});
                nextAt = d + sp * (0.9f + r.nextFloat() * 0.9f);
            }
            for (int i = obs.size() - 1; i >= 0; i--) {
                float[] o = obs.get(i);
                o[0] -= sp * dt;
                if (o[0] < -80 * u) { obs.remove(i); continue; }
                int k = (int) o[1];
                float hw = OW[k] * u / 2;
                if (sx + 40 * u > o[0] - hw + 4 * u && sx - 30 * u < o[0] + hw - 4 * u
                        && jy < OH[k] * u - 6 * u) {
                    over = true;
                    hi = Math.max(hi, score());
                    getContext().getSharedPreferences("game", Context.MODE_PRIVATE).edit().putInt("hi", hi).apply();
                }
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                if (over) reset();
                else if (jy == 0) jv = 820 * u;
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            if (u == 0) { u = h / 480f; gy = h * 0.78f; sx = w * 0.2f; reset(); }
            long now = System.nanoTime();
            step(Math.min((now - last) / 1e9f, 0.05f));
            last = now;

            c.drawColor(0xFFF2D6A0);
            p.setColor(0xFFFFF1B8);
            c.drawCircle(w * 0.78f, gy * 0.4f, 45 * u, p);

            // کوه‌ها
            float period = 360 * u, off = (d * 0.15f) % period;
            path.reset();
            for (float x = -off - period; x < w + period; x += period) {
                path.moveTo(x, gy);
                path.lineTo(x + period / 2, gy - 120 * u);
                path.lineTo(x + period, gy);
            }
            p.setColor(0xFF9A5B3C);
            c.drawPath(path, p);

            // زمین
            p.setColor(0xFFD9B26F);
            c.drawRect(0, gy, w, h, p);
            p.setColor(0xFFB8935A);
            c.drawRect(0, gy, w, gy + 4 * u, p);

            // مانع‌ها
            for (float[] o : obs) {
                c.save();
                c.translate(o[0], gy);
                c.scale(u, u);
                obstacle(c, (int) o[1], (int) o[2]);
                c.restore();
            }

            // کلانتر و اسب
            c.save();
            c.translate(sx, gy - jy);
            c.scale(u, u);
            horse(c, jy > 0);
            sheriff(c);
            c.restore();

            // نوشته‌ها
            p.setColor(0xFF3E2723);
            p.setTextSize(24 * u);
            p.setTextAlign(Paint.Align.RIGHT);
            c.drawText("امتیاز: " + score() + "    رکورد: " + hi, w - 20 * u, 40 * u, p);

            if (over) {
                p.setColor(0x99000000);
                c.drawRect(0, 0, w, h, p);
                p.setColor(0xFFFFFFFF);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTextSize(42 * u);
                c.drawText("بازی تمام شد", w / 2f, h * 0.42f, p);
                p.setTextSize(24 * u);
                c.drawText("امتیاز: " + score(), w / 2f, h * 0.54f, p);
                c.drawText("برای شروع دوباره لمس کن", w / 2f, h * 0.66f, p);
            }
            postInvalidateOnAnimation();
        }
    }
}