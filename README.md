# Kalender Indonesia — APK Aja

Aplikasi Android offline buatan [APK Aja](https://apkaja.com/apk/kalender-indonesia/). Data libur bersumber dari SKB 3 Menteri (Kemensetneg RI). Cuti bersama bagi pegawai swasta mengikuti kebijakan perusahaan; tanggal Hijriyah adalah perkiraan. Tanpa iklan, tanpa pelacakan.

## Fitur

- **Kalender Indonesia 2026 dan 2027 lengkap** dengan **17 + 18 hari libur nasional** dan **8 + 8 hari cuti bersama** sesuai SKB 3 Menteri (Nomor 1497/2/5 Tahun 2025 untuk 2026 dan Nomor 1205/3/2 Tahun 2026 untuk 2027).
- **Grid bulan interaktif**: tanggal merah (libur nasional) ditandai merah, cuti bersama kuning, hari Minggu merah, Sabtu biru; ketuk tanggal untuk melihat status, nama libur, dan tanggal Hijriyah (perkiraan).
- **Daftar libur per bulan** dan **daftar libur panjang (long weekend)** yang otomatis dirangkai dari libur nasional + cuti bersama + akhir pekan.
- **Cek tanggal**: masukkan tanggal (dd-mm-yyyy) untuk tahu apakah itu libur nasional, cuti bersama, akhir pekan, atau hari kerja.
- **Hitung hari kerja** antara dua tanggal (mengecualikan Sabtu, Minggu, libur nasional, dan cuti bersama) — berguna untuk tenggat kantor, sekolah, atau proyek.
- Seluruh data tertanam di aplikasi; **tanpa iklan, tanpa izin, tanpa internet**.

## Patokan perhitungan

| Bagian | Patokan |
|---|---|
| Libur nasional 2026 | 17 hari; cuti bersama 8 hari — SKB 1497/2025, 2/2025, 5/2025 |
| Libur nasional 2027 | 18 hari; cuti bersama 8 hari — SKB 1205/2026, 3/2026, 2/2026 |
| Hari kerja | Senin–Jumat yang bukan libur nasional dan bukan cuti bersama |
| Libur panjang | deretan hari libur/akhir pekan/cuti bersama berurutan ≥ 3 hari yang memuat minimal satu libur atau cuti bersama |
| Hijriyah | perkiraan dengan konversi Hijriyah tabular (metode Kuwaiti); bisa beda 1 hari dari keputusan pemerintah |

## Unduh

APK resmi hanya dirilis lewat **GitHub Releases** repositori ini:

- [Rilis terbaru](../../releases/latest) — `apkaja-kalender-1.0.0.apk` + `.sha256`
- Halaman informasi & tautan: https://apkaja.com/apk/kalender-indonesia/

Verifikasi file setelah diunduh:

```bash
sha256sum apkaja-kalender-1.0.0.apk
```

Bandingkan dengan isi `apkaja-kalender-1.0.0.apk.sha256` di halaman rilis.

## Kompatibilitas

| | |
|---|---|
| Paket | `com.apkaja.kalender` |
| Versi | 1.0.0 (versionCode 1) |
| Android minimal | 7.0 (API 24) |
| Target SDK | 35 (Android 15) |
| Lisensi | MIT |
| Izin | tidak ada |
| Ukuran APK | lihat aset rilis |

## Privasi

Semua data hari libur tertanam di dalam aplikasi (tanpa internet). Pilihan tahun/bulan tersimpan lokal memakai `SharedPreferences`. Aplikasi tidak punya izin apa pun.

## Struktur proyek

```
AndroidManifest.xml          manifest
app.json                     metadata build (versionCode/versionName/minSdk/targetSdk)
res/values/strings.xml       nama aplikasi
res/mipmap-*/ic_launcher.png ikon peluncur
src/com/apkaja/kalender/MainActivity.java
```

Aplikasi ini ditulis dengan **Java 8 murni + Android framework** (tanpa AndroidX, tanpa Gradle) agar mudah diaudit dan APK-nya kecil. UI disusun programatik di `MainActivity.java`.

## Cara build

Prasyarat: JDK 17, Android SDK build-tools 35.0.0 + platform `android-35`. Skrip yang dipakai APK Aja ada di `tools/build_apk.py` (aapt2 → javac → d8 → zipalign → apksigner):

```bash
python build_apk.py path/ke/proyek-ini
# hasil: dist/kalender-1.0.0.apk + dist/kalender-1.0.0.apk.sha256
```

APK publik ditandatangani dengan kunci rilis APK Aja (bukan kunci debug). Jika kamu build sendiri, tanda tangan akan berbeda sehingga harus uninstall dulu sebelum memasang build lain.

## English

**Indonesian Calendar 2026 & 2027** — offline Android app with official national holidays and joint leave (SKB 3 Menteri), interactive month grid, Hijri date estimate, long-weekend finder, date status checker and working-days counter. No ads, no permissions, no internet. MIT.

## Lisensi

[MIT](LICENSE) © 2026 APK Aja (apkaja.com)
