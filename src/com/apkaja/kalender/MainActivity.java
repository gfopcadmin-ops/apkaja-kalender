package com.apkaja.kalender;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

/**
 * Kalender Indonesia 2026 & 2027 - APK Aja (com.apkaja.kalender)
 * Libur nasional + cuti bersama resmi SKB 3 Menteri, grid bulanan, cek tanggal,
 * pendeteksi libur panjang, dan hitung hari kerja. Tanpa internet, tanpa izin.
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF170A0C;
    private static final int CARD = 0xFF2E1318;
    private static final int ROW_BG = 0xFF3A181E;
    private static final int GOLD = 0xFFFFD278;
    private static final int TEXT = 0xFFFDF3EE;
    private static final int MUTED = 0xFFD3A79E;
    private static final int RED = 0xFFFF7A7A;
    private static final int DARK = 0xFF3A0D10;
    private static final int YELLOW = 0xFFF5CD69;
    private static final int BLUE = 0xFF8FC7FF;

    private static final String[] DAYS = {"Minggu", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu"};
    private static final String[] DAYS_SHORT = {"Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab"};
    private static final String[] MONTHS = {"Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"};
    private static final String[] HIJRI = {"Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir", "Jumadil Awal",
            "Jumadil Akhir", "Rajab", "Syaban", "Ramadhan", "Syawal", "Dzulqadah", "Dzulhijjah"};

    /** Libur nasional 2026 - SKB 3 Menteri No. 1497/2025, 2/2025, 5/2025 (17 hari) */
    private static final String[] LIBUR_RAW = {
            "20260101|Tahun Baru 2026 Masehi",
            "20260116|Isra Mikraj Nabi Muhammad saw.",
            "20260217|Tahun Baru Imlek 2577 Kongzili",
            "20260319|Hari Suci Nyepi (Tahun Baru Saka 1948)",
            "20260321|Idulfitri 1447 H",
            "20260322|Idulfitri 1447 H",
            "20260403|Wafat Yesus Kristus",
            "20260405|Kebangkitan Yesus Kristus (Paskah)",
            "20260501|Hari Buruh Internasional",
            "20260514|Kenaikan Yesus Kristus",
            "20260527|Iduladha 1447 H",
            "20260531|Hari Raya Waisak 2570 BE",
            "20260601|Hari Lahir Pancasila",
            "20260616|1 Muharam Tahun Baru Islam 1448 H",
            "20260817|Proklamasi Kemerdekaan",
            "20260825|Maulid Nabi Muhammad saw.",
            "20261225|Kelahiran Yesus Kristus",
            // 2027 - SKB 3 Menteri No. 1205/2026, 3/2026, 2/2026 (18 hari)
            "20270101|Tahun Baru 2027 Masehi",
            "20270105|Isra Mikraj Nabi Muhammad saw.",
            "20270206|Tahun Baru Imlek 2578 Kongzili",
            "20270308|Hari Suci Nyepi (Tahun Baru Saka 1949)",
            "20270310|Idulfitri 1448 Hijriah",
            "20270311|Idulfitri 1448 Hijriah",
            "20270326|Wafat Yesus Kristus",
            "20270328|Hari Kebangkitan Yesus Kristus (Paskah)",
            "20270501|Hari Buruh Internasional",
            "20270506|Kenaikan Yesus Kristus",
            "20270517|Iduladha 1448 Hijriah",
            "20270520|Hari Raya Waisak 2571 BE",
            "20270601|Hari Lahir Pancasila",
            "20270606|1 Muharam Tahun Baru Islam 1449 Hijriah",
            "20270815|Maulid Nabi Muhammad SAW",
            "20270817|Proklamasi Kemerdekaan",
            "20271225|Kelahiran Yesus Kristus (Natal)",
            "20271226|Isra Mikraj Nabi Muhammad saw."
    };

    /** Cuti bersama 2026 (8 hari) & 2027 (8 hari) */
    private static final String[] CUTI_RAW = {
            "20260216|Tahun Baru Imlek 2577 Kongzili",
            "20260318|Hari Suci Nyepi",
            "20260320|Idulfitri 1447 H",
            "20260323|Idulfitri 1447 H",
            "20260324|Idulfitri 1447 H",
            "20260515|Kenaikan Yesus Kristus",
            "20260528|Iduladha 1447 H",
            "20261224|Kelahiran Yesus Kristus",
            // 2027
            "20270205|Tahun Baru Imlek 2578 Kongzili",
            "20270309|Idulfitri 1448 Hijriah",
            "20270312|Idulfitri 1448 Hijriah",
            "20270315|Idulfitri 1448 Hijriah",
            "20270325|Wafat Yesus Kristus",
            "20270518|Iduladha 1448 H",
            "20270519|Hari Raya Waisak 2571 BE",
            "20271224|Kelahiran Yesus Kristus (Natal)"
    };

    private static final HashMap<Integer, String> LIBUR = new HashMap<Integer, String>();
    private static final HashMap<Integer, String> CUTI = new HashMap<Integer, String>();

    static {
        for (String s : LIBUR_RAW) {
            String[] p = s.split("\\|");
            LIBUR.put(Integer.parseInt(p[0]), p[1]);
        }
        for (String s : CUTI_RAW) {
            String[] p = s.split("\\|");
            CUTI.put(Integer.parseInt(p[0]), p[1]);
        }
    }

    private SharedPreferences prefs;
    private int y = 2026, m = 0;
    private int selKey = 0;
    private TextView tvTitle, tvSelected, lbListTitle, tvWorkResult, tvCheckResult;
    private LinearLayout gridBox, lbListBox, longWeekendBox;
    private EditText etCheck, etFrom, etTo;

    // ---------- util ----------

    static int key(int y, int m0, int d) { return y * 10000 + (m0 + 1) * 100 + d; }

    static int keyOf(int y, int m0, int d) { return key(y, m0, d); }

    static Calendar cal(int y, int m0, int d) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(y, m0, d, 12, 0, 0);
        return c;
    }

    static int dow(int y, int m0, int d) { return cal(y, m0, d).get(Calendar.DAY_OF_WEEK) - 1; } // 0=Minggu

    static boolean isOff(int y, int m0, int d) {
        int w = dow(y, m0, d);
        return w == 0 || w == 6 || LIBUR.containsKey(key(y, m0, d)) || CUTI.containsKey(key(y, m0, d));
    }

    /** Konversi Hijriyah tabular (metode Kuwaiti) - perkiraan, bisa beda 1 hari dari keputusan pemerintah. */
    static int[] hijriYMD(int y, int m0, int d) {
        int yy = y, mm = m0 + 1;
        if (mm <= 2) { yy--; mm += 12; }
        int a = yy / 100;
        int b = 2 - a + a / 4;
        int jd = (int) Math.floor(365.25 * (yy + 4716)) + (int) Math.floor(30.6001 * (mm + 1)) + d + b - 1524;
        int l = jd - 1948440 + 10632;
        int n = (l - 1) / 10631;
        l = l - 10631 * n + 354;
        int j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238);
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29;
        int hm = (24 * l) / 709;
        int hd = l - (709 * hm) / 24;
        int hy = 30 * n + j - 30;
        return new int[]{hy, hm, hd};
    }

    static String hijri(int y, int m0, int d) {
        int[] h = hijriYMD(y, m0, d);
        int hm = h[1];
        if (hm < 1) hm = 1;
        if (hm > 12) hm = 12;
        return h[2] + " " + HIJRI[hm - 1] + " " + h[0];
    }

    // ---------- UI helpers ----------

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable round(int fill, int stroke, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (stroke != 0) g.setStroke(dp(1.2f), stroke);
        return g;
    }

    private TextView label(String s, int color, float size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(CARD, 0, 22));
        c.setPadding(dp(14), dp(14), dp(14), dp(16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        c.setLayoutParams(lp);
        return c;
    }

    private TextView button(String s) {
        TextView b = label(s, DARK, 15, true);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(YELLOW, 0, 14));
        b.setPadding(dp(8), dp(10), dp(8), dp(10));
        return b;
    }

    private EditText edit(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setTextSize(14);
        e.setSingleLine(true);
        e.setBackground(round(ROW_BG, 0x55FFD278, 12));
        e.setPadding(dp(10), dp(9), dp(10), dp(9));
        e.setInputType(InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_DATE);
        return e;
    }

    // ---------- lifecycle ----------

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("kalender", MODE_PRIVATE);
        Calendar now = Calendar.getInstance();
        y = now.get(Calendar.YEAR);
        m = now.get(Calendar.MONTH);
        if (y < 2026 || y > 2027) { y = 2026; m = 0; }
        if (prefs.contains("y")) { y = prefs.getInt("y", y); m = prefs.getInt("m", m); }
        if (y < 2026 || y > 2027) { y = 2026; m = 0; }
        selKey = prefs.getInt("sel", 0);

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(28), dp(16), dp(24));
        sv.addView(root);

        root.addView(label("Kalender Indonesia 2026 & 2027", GOLD, 22, true));
        root.addView(label("Libur nasional + cuti bersama resmi SKB 3 Menteri", MUTED, 12, false));

        // ---- Kartu kalender ----
        LinearLayout c1 = card();
        root.addView(c1);
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        c1.addView(nav);
        TextView prev = label("\u25C0", GOLD, 20, true);
        prev.setPadding(dp(12), dp(4), dp(12), dp(4));
        prev.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { geserBulan(-1); }
        });
        nav.addView(prev);
        tvTitle = label("", GOLD, 17, true);
        tvTitle.setGravity(Gravity.CENTER);
        nav.addView(tvTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView next = label("\u25B6", GOLD, 20, true);
        next.setPadding(dp(12), dp(4), dp(12), dp(4));
        next.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { geserBulan(1); }
        });
        nav.addView(next);

        // header hari
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp(8);
        c1.addView(head, hlp);
        for (int i = 0; i < 7; i++) {
            TextView h = label(DAYS_SHORT[i], i == 0 ? RED : MUTED, 12, true);
            h.setGravity(Gravity.CENTER);
            head.addView(h, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 14));
        }

        gridBox = new LinearLayout(this);
        gridBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp(4);
        c1.addView(gridBox, glp);

        tvSelected = label("", TEXT, 13, false);
        tvSelected.setPadding(dp(10), dp(10), dp(10), dp(10));
        tvSelected.setBackground(round(ROW_BG, 0, 12));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp(10);
        c1.addView(tvSelected, slp);

        // legenda
        TextView legend = label("\u25A0 merah = libur nasional   \u25A0 kuning = cuti bersama   Sabtu/Minggu = akhir pekan", MUTED, 11, false);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        llp.topMargin = dp(8);
        c1.addView(legend, llp);

        // ---- Daftar libur bulan ini ----
        LinearLayout c2 = card();
        root.addView(c2);
        lbListTitle = label("", GOLD, 15, true);
        c2.addView(lbListTitle);
        lbListBox = new LinearLayout(this);
        lbListBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lblp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lblp.topMargin = dp(6);
        c2.addView(lbListBox, lblp);

        // ---- Cek tanggal ----
        LinearLayout c3 = card();
        root.addView(c3);
        c3.addView(label("Cek tanggal", GOLD, 15, true));
        LinearLayout rowC = new LinearLayout(this);
        rowC.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rclp.topMargin = dp(8);
        c3.addView(rowC, rclp);
        etCheck = edit("hh-bb-tttt, mis. 17-08-2026");
        rowC.addView(etCheck, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView btnCheck = button("Cek");
        LinearLayout.LayoutParams bclp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bclp.leftMargin = dp(8);
        rowC.addView(btnCheck, bclp);
        tvCheckResult = label("", TEXT, 13, false);
        LinearLayout.LayoutParams rlp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp2.topMargin = dp(8);
        c3.addView(tvCheckResult, rlp2);
        btnCheck.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { cekTanggal(); }
        });

        // ---- Hitung hari kerja ----
        LinearLayout c4 = card();
        root.addView(c4);
        c4.addView(label("Hitung hari kerja", GOLD, 15, true));
        LinearLayout rowW = new LinearLayout(this);
        rowW.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rwlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rwlp.topMargin = dp(8);
        c4.addView(rowW, rwlp);
        etFrom = edit("Dari: hh-bb-tttt");
        rowW.addView(etFrom, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams gapp = new LinearLayout.LayoutParams(dp(8), 1);
        rowW.addView(new View(this), gapp);
        etTo = edit("Sampai: hh-bb-tttt");
        rowW.addView(etTo, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView btnWork = button("Hitung");
        LinearLayout.LayoutParams bwlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bwlp.topMargin = dp(10);
        c4.addView(btnWork, bwlp);
        tvWorkResult = label("", TEXT, 13, false);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.topMargin = dp(8);
        c4.addView(tvWorkResult, wlp);
        btnWork.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { hitungHariKerja(); }
        });

        // ---- Libur panjang ----
        LinearLayout c5 = card();
        root.addView(c5);
        c5.addView(label("Libur panjang (long weekend)", GOLD, 15, true));
        longWeekendBox = new LinearLayout(this);
        longWeekendBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lwlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lwlp.topMargin = dp(6);
        c5.addView(longWeekendBox, lwlp);

        TextView footer = label("APK Aja \u2022 apkaja.com \u2022 v1.0.0", 0xFF8A6A66, 11, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.topMargin = dp(18);
        root.addView(footer, flp);

        setContentView(sv);
        isiLiburPanjang();
        render();
    }

    private void geserBulan(int delta) {
        m += delta;
        if (m < 0) { m = 11; y--; }
        if (m > 11) { m = 0; y++; }
        if (y < 2026) { y = 2026; m = 0; }
        if (y > 2027) { y = 2027; m = 11; }
        prefs.edit().putInt("y", y).putInt("m", m).apply();
        render();
    }

    private void render() {
        tvTitle.setText(MONTHS[m] + " " + y);
        gridBox.removeAllViews();
        lbListBox.removeAllViews();

        Calendar c = cal(y, m, 1);
        int max = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        int firstCol = (dow(y, m, 1) + 6) % 7; // Senin = 0

        int day = 1;
        int totalCells = firstCol + max;
        int rows = (totalCells + 6) / 7;
        int idx = 0;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = dp(4);
            gridBox.addView(row, rlp);
            for (int col = 0; col < 7; col++) {
                final int cellDay = (idx >= firstCol && day <= max) ? day : 0;
                idx++;
                if (cellDay == 0) {
                    row.addView(new View(this), new LinearLayout.LayoutParams(0, dp(50), 1));
                    continue;
                }
                day++;
                final int dd = cellDay;
                int w = dow(y, m, dd);
                int k = key(y, m, dd);
                boolean isL = LIBUR.containsKey(k), isC = CUTI.containsKey(k);
                final boolean selected = (k == selKey);

                LinearLayout cell = new LinearLayout(this);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(0, dp(4), 0, dp(4));
                int fill = 0;
                if (isL) fill = 0xFF7A1F26;
                else if (isC) fill = 0xFF6B5216;
                else if (selected) fill = ROW_BG;
                cell.setBackground(round(fill, selected ? GOLD : 0, 10));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, dp(50), 1);
                clp.setMargins(dp(2), 0, dp(2), 0);
                row.addView(cell, clp);

                TextView num = label("" + dd, isL ? 0xFFFFFFFF : (isC ? YELLOW : (w == 0 ? RED : (w == 6 ? BLUE : TEXT))), 14, isL || isC || selected);
                num.setGravity(Gravity.CENTER);
                cell.addView(num);
                TextView tag = label(isL ? "libur" : (isC ? "cuti" : " "), isL ? 0xFFFFD9D9 : (isC ? YELLOW : MUTED), 9, false);
                tag.setGravity(Gravity.CENTER);
                cell.addView(tag);

                cell.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) {
                        selKey = key(y, m, dd);
                        prefs.edit().putInt("sel", selKey).apply();
                        render();
                    }
                });
            }
        }

        // info tanggal terpilih
        if (selKey == 0) {
            int ty = Calendar.getInstance().get(Calendar.YEAR);
            int tm = Calendar.getInstance().get(Calendar.MONTH);
            if (ty >= 2026 && ty <= 2027) {
                selKey = key(ty, tm, Math.min(Calendar.getInstance().get(Calendar.DAY_OF_MONTH), 28));
            } else {
                selKey = key(y, m, 1);
            }
        }
        int sy = selKey / 10000, sm0 = (selKey / 100) % 100 - 1, sd = selKey % 100;
        if (sm0 < 0 || sm0 > 11 || sd < 1 || sd > 31) { sy = y; sm0 = m; sd = 1; }
        tvSelected.setText(statusText(sy, sm0, sd));

        // daftar libur bulan yang ditampilkan
        lbListTitle.setText("Libur & cuti bersama " + MONTHS[m] + " " + y);
        int cnt = 0;
        for (int d = 1; d <= max; d++) {
            int k = key(y, m, d);
            String nm = LIBUR.get(k);
            boolean isL = nm != null;
            if (nm == null) nm = CUTI.get(k);
            if (nm == null) continue;
            cnt++;
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setPadding(0, dp(5), 0, dp(5));
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(dp(78), ViewGroup.LayoutParams.WRAP_CONTENT);
            String dtxt = DAYS_SHORT[dow(y, m, d)] + ", " + d + " " + shortMonth(m);
            r.addView(label(dtxt, isL ? 0xFFFFB3B3 : YELLOW, 12, true), lp1);
            TextView nmv = label((isL ? "Libur Nasional \u2022 " : "Cuti Bersama \u2022 ") + nm, TEXT, 12, false);
            r.addView(nmv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            lbListBox.addView(r);
        }
        if (cnt == 0) {
            lbListBox.addView(label("Tidak ada libur nasional maupun cuti bersama di bulan ini.", MUTED, 12, false));
        }
    }

    static String shortMonth(int m0) {
        String[] s = {"Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"};
        return s[m0];
    }

    static String statusText(int y, int m0, int d) {
        int w = dow(y, m0, d);
        int k = key(y, m0, d);
        String head = DAYS[w] + ", " + d + " " + MONTHS[m0] + " " + y;
        String st;
        if (LIBUR.containsKey(k)) st = "LIBUR NASIONAL \u2014 " + LIBUR.get(k);
        else if (CUTI.containsKey(k)) st = "CUTI BERSAMA \u2014 " + CUTI.get(k);
        else if (w == 0) st = "Hari Minggu (akhir pekan)";
        else if (w == 6) st = "Hari Sabtu (akhir pekan)";
        else st = "Hari kerja";
        return head + "\n" + st + "\n" + hijri(y, m0, d) + " H (perkiraan)";
    }

    /** kembalikan yyyymmdd atau -1 */
    static int parseDate(String s) {
        if (s == null) return -1;
        s = s.trim().replace('/', '-').replace('.', '-').replace(' ', '-');
        String[] p = s.split("-");
        if (p.length != 3) return -1;
        try {
            int a = Integer.parseInt(p[0].trim());
            int b = Integer.parseInt(p[1].trim());
            int c = Integer.parseInt(p[2].trim());
            int yy, mm, dd;
            if (p[0].trim().length() == 4) { yy = a; mm = b; dd = c; }
            else { dd = a; mm = b; yy = c; if (yy < 100) yy += 2000; }
            if (yy < 1900 || yy > 2100 || mm < 1 || mm > 12 || dd < 1 || dd > 31) return -1;
            Calendar cc = cal(yy, mm - 1, dd);
            if (cc.get(Calendar.YEAR) != yy || cc.get(Calendar.MONTH) != mm - 1 || cc.get(Calendar.DAY_OF_MONTH) != dd) return -1;
            return key(yy, mm - 1, dd);
        } catch (Exception e) {
            return -1;
        }
    }

    private void cekTanggal() {
        int k = parseDate(etCheck.getText().toString());
        if (k < 0) {
            tvCheckResult.setText("Format tanggal tidak dikenali. Gunakan hh-bb-tttt, contoh 17-08-2026 atau 25-12-2027.");
            return;
        }
        int yy = k / 10000, mm = (k / 100) % 100 - 1, dd = k % 100;
        String extra = "";
        if (yy < 2026 || yy > 2027) extra = "\nCatatan: data libur aplikasi ini hanya untuk tahun 2026 dan 2027.";
        tvCheckResult.setText(statusText(yy, mm, dd) + extra);
        if (yy == y || (yy == 2026 || yy == 2027)) {
            y = Math.max(2026, Math.min(2027, yy));
            m = mm;
            selKey = k;
            prefs.edit().putInt("y", y).putInt("m", m).putInt("sel", selKey).apply();
            render();
        }
    }

    private void hitungHariKerja() {
        int a = parseDate(etFrom.getText().toString());
        int b = parseDate(etTo.getText().toString());
        if (a < 0 || b < 0) {
            tvWorkResult.setText("Isi kedua tanggal dengan format hh-bb-tttt, contoh 01-12-2026 dan 31-12-2026.");
            return;
        }
        if (a > b) { int t = a; a = b; b = t; }
        Calendar ca = cal(a / 10000, (a / 100) % 100 - 1, a % 100);
        Calendar cb = cal(b / 10000, (b / 100) % 100 - 1, b % 100);
        if (ca.get(Calendar.YEAR) < 2026 || cb.get(Calendar.YEAR) > 2027) {
            tvWorkResult.setText("Rentang di luar 2026\u20132027. Data libur resmi di aplikasi ini hanya tersedia untuk 2026 dan 2027, jadi hitungan di luar itu tidak akurat.");
            return;
        }
        int kerja = 0, libur = 0, off = 0, total = 0;
        Calendar it = (Calendar) ca.clone();
        while (!it.after(cb) && total < 4000) {
            int yy = it.get(Calendar.YEAR), m0 = it.get(Calendar.MONTH), dd = it.get(Calendar.DAY_OF_MONTH);
            int w = it.get(Calendar.DAY_OF_WEEK) - 1;
            int k = key(yy, m0, dd);
            total++;
            if (LIBUR.containsKey(k) || CUTI.containsKey(k)) libur++;
            else if (w == 0 || w == 6) off++;
            else kerja++;
            it.add(Calendar.DAY_OF_MONTH, 1);
        }
        tvWorkResult.setText("Total " + total + " hari: " + kerja + " hari kerja, " + libur + " libur nasional/cuti bersama, " + off + " akhir pekan.");
    }

    private void isiLiburPanjang() {
        longWeekendBox.removeAllViews();
        List<int[]> runs = new ArrayList<>();
        Calendar it = cal(2026, 0, 1);
        Calendar end = cal(2027, 11, 31);
        int start = -1, last = -1, count = 0, cntL = 0;
        while (!it.after(end)) {
            int yy = it.get(Calendar.YEAR), m0 = it.get(Calendar.MONTH), dd = it.get(Calendar.DAY_OF_MONTH);
            int k = key(yy, m0, dd);
            boolean isH = LIBUR.containsKey(k) || CUTI.containsKey(k);
            boolean off = isH || it.get(Calendar.DAY_OF_WEEK) == 1 || it.get(Calendar.DAY_OF_WEEK) == 7;
            int cur = yy * 10000 + m0 * 100 + dd;
            if (off) {
                if (start < 0) { start = cur; count = 0; cntL = 0; }
                count++;
                if (isH) cntL++;
                last = cur;
            } else {
                if (start >= 0 && count >= 3 && cntL > 0) runs.add(new int[]{start, last, count});
                start = -1;
            }
            it.add(Calendar.DAY_OF_MONTH, 1);
        }
        if (start >= 0 && count >= 3 && cntL > 0) runs.add(new int[]{start, last, count});
        for (int[] r : runs) {
            int sy = r[0] / 10000, sm0 = (r[0] / 100) % 100, sd = r[0] % 100;
            int ey = r[1] / 10000, em0 = (r[1] / 100) % 100, ed = r[1] % 100;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dp(5), 0, dp(5));
            String range;
            if (sy == ey && sm0 == em0) range = sd + "\u2013" + ed + " " + shortMonth(sm0 - 1) + " " + sy;
            else if (sy == ey) range = sd + " " + shortMonth(sm0 - 1) + " \u2013 " + ed + " " + shortMonth(em0 - 1) + " " + sy;
            else range = sd + " " + shortMonth(sm0 - 1) + " " + sy + " \u2013 " + ed + " " + shortMonth(em0 - 1) + " " + ey;
            TextView dtx = label(range, GOLD, 12, true);
            dtx.setLayoutParams(new LinearLayout.LayoutParams(dp(118), ViewGroup.LayoutParams.WRAP_CONTENT));
            row.addView(dtx);
            // ambil alasan utama (libur nasional pertama di rentang)
            String reason = "";
            Calendar ci = cal(sy, sm0 - 1, sd);
            for (int i = 0; i < r[2]; i++) {
                String nm = LIBUR.get(key(ci.get(Calendar.YEAR), ci.get(Calendar.MONTH), ci.get(Calendar.DAY_OF_MONTH)));
                if (nm != null) {
                    if (!reason.isEmpty()) { if (r[2] >= 4) break; }
                    reason = reason.isEmpty() ? nm : reason + ", " + nm;
                }
                ci.add(Calendar.DAY_OF_MONTH, 1);
            }
            row.addView(label(r[2] + " hari \u2022 " + reason, TEXT, 12, false), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            longWeekendBox.addView(row);
        }
    }
}