---
name: graphify-first
description: WAJIB digunakan sebelum dan sesudah setiap perubahan fitur, refactor, atau debugging kode di proyek ini. Memastikan navigasi kode berbasis Graphify sebelum membuka atau mengubah file.
---

# Graphify-First Workflow (Wajib)

Ikuti langkah ini secara berurutan untuk setiap perubahan fitur, refactor, atau debugging:

1. **Mutakhirkan graph:**
   ```bash
   graphify update .
   ```
2. **Query konteks terlebih dahulu:**
   - Jalankan `graphify query "<pertanyaan>"`
   - Perdalam simbol terkait dengan `graphify explain "<Simbol>"` dan `graphify path "<Asal>" "<Tujuan>"`
3. **Laporkan analisis singkat sebelum mengedit:**
   - Simbol terdampak
   - Pemanggil (callers) / dependensi terkait
   - File yang akan diubah
4. **Buka hanya file yang relevan:**
   - Buka file sumber (`.kt`) yang ditunjuk graph.
   - Buka `AndroidManifest.xml`, resource XML, atau `.kts` secara langsung bila tidak tercakup penuh oleh AST graph.
5. **Ubah seminimal mungkin:** terapkan perubahan terkecil yang menyelesaikan tugas.
6. **Verifikasi dan sinkronkan ulang:**
   - Jalankan `graphify update .`
   - Build dan jalankan test (`./gradlew assembleDebug testDebugUnitTest`)
   - Cek ulang dampak simbol di graph.

## Aturan cadangan
Jika `graphify` gagal, hasilnya ambigu, atau simbol belum masuk graph: nyatakan secara terbuka penyebabnya dan perbaiki/update graph terlebih dahulu (`graphify extract . --code-only --force` bila perlu). Pencarian teks langsung (`rg`/`grep`) hanya dipakai sebagai cadangan dengan alasan yang disebutkan secara eksplisit.
