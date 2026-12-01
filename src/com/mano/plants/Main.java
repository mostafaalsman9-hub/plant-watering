package com.mano.plants;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#07140B"), CARD = Color.parseColor("#12291A"), ACC = Color.parseColor("#4ADE80"),
            TXT = Color.parseColor("#ECFDF3"), SUB = Color.parseColor("#8DB59B"), AMB = Color.parseColor("#FBBF24"), RD = Color.parseColor("#F87171"), BLU = Color.parseColor("#60A5FA"), DEEP = Color.parseColor("#12452A");
    static final long DAY = 86400000L;
    SharedPreferences sp; JSONArray ps; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    void save() { sp.edit().putString("p", ps.toString()).apply(); render(); }
    long di(long t) { Calendar c = Calendar.getInstance(); c.setTimeInMillis(t); return (t + c.getTimeZone().getOffset(t)) / DAY; }
    int untilWater(JSONObject o) { return (int) (di(o.optLong("w")) + o.optInt("i") - di(System.currentTimeMillis())); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { ps = new JSONArray(sp.getString("p", "[]")); } catch (Exception e) { ps = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🪴 نباتاتي", 30, ACC, true));
        c.addView(tv("متى سقيت كل نبتة ومتى دورها الجاي", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    @Override protected void onResume() { super.onResume(); if (body != null) render(); }

    void render() {
        body.removeAllViews();
        List<Integer> idx = new ArrayList<>(); for (int i = 0; i < ps.length(); i++) idx.add(i);
        Collections.sort(idx, (a, b) -> Integer.compare(untilWater(ps.optJSONObject(a)), untilWater(ps.optJSONObject(b))));
        int thirsty = 0; for (int i : idx) if (untilWater(ps.optJSONObject(i)) <= 0) thirsty++;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv(ps.length() + " نبتة", 22, TXT, true));
        s.addView(tv(thirsty > 0 ? "💧 " + thirsty + " محتاجة سقي النهارده" : ps.length() > 0 ? "كلها مرتاحة 👌" : "ابدأ بإضافة أول نبتة", 14, thirsty > 0 ? BLU : ACC, true), lp(4));
        body.addView(s);
        TextView add = tv("＋ نبتة", 16, Color.BLACK, true); add.setGravity(Gravity.CENTER); add.setPadding(dp(14), dp(14), dp(14), dp(14)); add.setBackground(bg(ACC, 16)); add.setOnClickListener(v -> addPlant()); body.addView(add, lp(12));
        for (final int i : idx) {
            final JSONObject o = ps.optJSONObject(i); int u = untilWater(o);
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(12), dp(14), dp(12)); c.setBackground(bg(CARD, 14));
            c.addView(tv("🌿 " + o.optString("n") + "   •   كل " + o.optInt("i") + " يوم", 16, TXT, true));
            c.addView(tv(u < 0 ? "💧 متأخرة " + (-u) + " يوم عن السقي" : u == 0 ? "💧 اسقيها النهارده" : "السقي بعد " + u + " يوم", 14, u < 0 ? RD : u == 0 ? BLU : u <= 1 ? AMB : ACC, true), lp(3));
            TextView done = tv("💦 سقيتها دلوقتي", 13, TXT, true); done.setGravity(Gravity.CENTER); done.setPadding(dp(10), dp(9), dp(10), dp(9)); done.setBackground(bg(Color.parseColor("#1E4A31"), 10));
            done.setOnClickListener(v -> { try { o.put("w", System.currentTimeMillis()); } catch (Exception e) {} save(); }); c.addView(done, lp(8));
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف النبتة؟").setPositiveButton("حذف", (y, w) -> { ps.remove(i); save(); }).setNegativeButton("إلغاء", null).show(); return true; });
            body.addView(c, lp(8));
        }
        body.addView(tv("الترتيب حسب الأقرب سقياً. زر السقي يبدأ العد من اليوم. ضغطة طويلة تحذف النبتة. مفيش تنبيهات، افتح التطبيق للمتابعة.", 12, SUB, false), lp(14));
    }

    void addPlant() {
        final EditText n = new EditText(this); n.setHint("اسم النبتة (مثال: صبار، نعناع)"); n.setSingleLine(true);
        final EditText iv = new EditText(this); iv.setHint("تتسقي كل كام يوم؟ (مثال 3)"); iv.setInputType(InputType.TYPE_CLASS_NUMBER); iv.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); f.addView(n); f.addView(iv);
        new AlertDialog.Builder(this).setTitle("نبتة جديدة").setView(f).setPositiveButton("حفظ", (x, w) -> {
            int d; try { d = Integer.parseInt(iv.getText().toString().trim()); } catch (Exception e) { d = 0; }
            String s = n.getText().toString().trim();
            if (s.isEmpty() || d < 1 || d > 365) { Toast.makeText(this, "اكتب الاسم وعدد أيام من ١ إلى ٣٦٥", Toast.LENGTH_SHORT).show(); return; }
            try { JSONObject o = new JSONObject(); o.put("n", s); o.put("i", d); o.put("w", System.currentTimeMillis()); ps.put(o); save(); } catch (Exception e) {}
        }).setNegativeButton("إلغاء", null).show();
    }
}
