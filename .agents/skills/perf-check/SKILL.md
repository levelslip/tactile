---
name: perf-check
description: Mengukur metrik performa build release di perangkat: ukuran APK, cold start (am start -W), memori PSS (dumpsys meminfo), dan CPU idle, lalu mencatat ke docs/PERFORMA.md.
---

# Performance Check

Semua pengukuran performa dilakukan pada **build release** di perangkat target (bukan hanya debug/emulator).

## 1. Ukuran APK release (< 1 MB)
```bash
ls -lh app/build/outputs/apk/release/*.apk
stat -f "%z bytes" app/build/outputs/apk/release/*.apk
```
Opsional analisis isi APK: `android analyze app/build/outputs/apk/release/app-release.apk`

## 2. Cold start layar pengaturan (< 500 ms)
Pastikan proses mati sebelum mengukur:
```bash
adb -s <serial> shell am force-stop com.tactile.volume
adb -s <serial> shell am start -W -n com.tactile.volume/.MainActivity
```
Catat nilai `TotalTime` (ms) dari minimal 3 kali percobaan (ambil median dan rentang).

## 3. Memori PSS saat tombol melayang idle (< 30 MB)
Tutup Activity, biarkan overlay/service idle beberapa detik, lalu ukur:
```bash
adb -s <serial> shell dumpsys meminfo com.tactile.volume
```
Catat `TOTAL PSS` (dalam KB, konversi ke MB) serta rincian Dalvik/Native/Graphics.

## 4. CPU saat idle (~ 0%)
```bash
adb -s <serial> shell top -b -n 3 -d 2 -p "$(adb -s <serial> shell pidof -s com.tactile.volume)"
```
Pastikan tidak ada polling, timer berulang, atau wake lock aktif (`adb -s <serial> shell dumpsys power | grep -i tactile`).

## 5. Pelaporan
Simpan hasil pengukuran apa adanya (perangkat, versi Android, tanggal, angka mentah, dan kesimpulan lulus/tidak) ke `docs/PERFORMA.md`. Jangan mengubah target diam-diam bila ada metrik yang meleset.
