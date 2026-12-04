---
name: coloros-check
description: Daftar periksa izin dan pembatasan latar belakang ColorOS 11.1 (OPPO A54 CPH2239, Android 11) serta skenario uji ketahanan service dan overlay.
---

# ColorOS 11.1 Check (OPPO A54 / CPH2239)

ColorOS 11.1 agresif menghentikan proses latar belakang. Gunakan daftar periksa ini saat verifikasi di perangkat asli.

## Daftar Periksa Pengaturan di HP
Verifikasi nama menu aktual di perangkat saat pengujian:
1. **Izinkan jalankan otomatis (Auto-launch):** Info Aplikasi -> Penggunaan baterai / Manajemen aplikasi -> Izinkan peluncuran otomatis (*Auto-launch*).
2. **Aktivitas latar belakang:** Info Aplikasi -> Penggunaan baterai -> Izinkan aktivitas latar belakang (*Allow background activity*).
3. **Optimasi baterai:** Pengaturan -> Baterai -> Pengoptimalan baterai -> pilih aplikasi -> **Jangan optimalkan** (*Don't optimize*).
4. **Jendela melayang (Overlay):** Pengaturan -> Manajemen Aplikasi -> Akses Aplikasi Khusus -> Tampilkan di atas aplikasi lain (*Display over other apps*) -> aktifkan.
5. **Kunci aplikasi di Recent Apps:** Buka layar Recent Apps -> ikon menu/kunci pada kartu aplikasi -> **Kunci** (*Lock*).
6. **Akses kebijakan Jangan Ganggu (hanya saat dibutuhkan):** Akses Jangan Ganggu (*Do Not Disturb access*) bila mengubah volume dering/notifikasi saat DND aktif.

## Skenario Uji Wajib
1. **Layar mati 10 menit:** aktifkan tombol melayang/service, matikan layar 10 menit, nyalakan kembali -> pastikan tombol melayang tetap ada dan responsif.
2. **Berpindah aplikasi:** buka beberapa aplikasi lain -> tombol melayang tetap tampil dan tidak memblokir sentuhan luar.
3. **"Hapus semua" di Recent Apps:** tekan tombol Clear All di Recent Apps -> catat apakah service tetap hidup (jika dikunci) atau dimatikan oleh ColorOS.
4. **Setelah reboot:** reboot HP dengan opsi auto-start aktif -> catat apakah service/overlay menyala ulang setelah `BOOT_COMPLETED` (dan apakah perlu buka kunci layar dulu).
5. **Cabut izin saat berjalan:** cabut izin overlay atau DND dari Settings saat aplikasi aktif -> pastikan tidak crash.

## Catatan Intent OPPO
Intent ke halaman pengaturan khusus ColorOS tidak resmi antar versi ROM: bungkus `startActivity` dalam `try/catch` (`ActivityNotFoundException` / `SecurityException`) dengan fallback ke `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`.
