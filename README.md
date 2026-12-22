# Akademi Garuda Muda — Football Academy Management System

Aplikasi Android native (**Java + XML + Material Design 3**) terintegrasi dengan **Firebase Authentication**, **Cloud Firestore**, dan **MPAndroidChart**.

## 1. Setup Firebase (Wajib Sebelum Menjalankan)

1. Buka [Firebase Console](https://console.firebase.google.com/) dan buat proyek baru (mis. `akademi-garuda-muda`).
2. Tambahkan aplikasi Android dengan **Package Name**: `id.akademigaruda.app`.
3. Unduh file `google-services.json`, lalu letakkan di folder:
   ```
   AkademiGarudaMuda/app/google-services.json
   ```
   *(Plugin `com.google.gms.google-services` di `app/build.gradle` akan aktif otomatis saat file ini tersedia.)*
4. Aktifkan **Authentication → Sign-in method → Email/Password**.
5. Aktifkan **Cloud Firestore** (mode production atau test).
6. Unggah aturan keamanan dari file [`firestore.rules`](./firestore.rules) ke tab **Firestore Database → Rules**.

## 2. Contoh Akun & Seed Data Awal Firestore

Buat akun di **Firebase Authentication → Users**, lalu gunakan **UID** akun tersebut sebagai **Document ID** di collection `users`:

| Collection | Contoh Field |
|---|---|
| `users/{uid_admin}` | `id`, `email`, `nama: "Admin Akademi"`, `role: "admin"` |
| `users/{uid_pelatih}` | `id`, `email`, `nama: "Coach Budi Santoso"`, `role: "pelatih"` |
| `users/{uid_pemain}` | `id`, `email`, `nama: "Rizky Pratama"`, `role: "pemain"` |
| `users/{uid_ortu}` | `id`, `email`, `nama: "Hendra Pratama"`, `role: "ortu"` |
| `pelatih/{pelatih_id}` | `id`, `user_id: uid_pelatih`, `no_hp: "081234567890"`, `lisensi: "AFC B"` |
| `tim/{tim_id}` | `id`, `pelatih_id`, `nama_tim: "Garuda Muda U-13"`, `kelompok_umur: "U-13"` |
| `pemain/{pemain_id}` | `id`, `user_id: uid_pemain`, `ortu_id: uid_ortu`, `tim_id`, `tgl_lahir: "2013-05-14"`, `posisi: "Penyerang"`, `no_punggung: 10` |
| `jadwal/{jadwal_id}` | `id`, `tim_id`, `jenis: "Latihan"`, `tanggal: "2026-12-26"`, `jam: "16:00"`, `lokasi: "Lapangan A, Komplek Senayan"` |
| `penilaian/{penilaian_id}` | `id`, `pemain_id`, `pelatih_id`, `jadwal_id`, `tanggal: "2026-12-20"`, `teknik: 84`, `fisik: 78`, `disiplin: 92`, `catatan: "..."` |

> **Catatan:** Saat Admin menambah pemain/pelatih baru dari aplikasi, dokumen di collection `users` dan `pemain`/`pelatih` otomatis tersimpan di Firestore. Untuk mengizinkan login pemain/pelatih baru tersebut, daftarkan email & password yang sama di Firebase Authentication (atau gunakan Firebase Cloud Functions / Admin SDK pada lingkungan produksi).

## 3. Cara Membuka di Android Studio

1. Buka **Android Studio**.
2. Pilih **Open** dan arahkan ke folder:
   `C:\Users\lab\.gemini\antigravity\scratch\AkademiGarudaMuda`
3. Tunggu **Gradle Sync** selesai (pastikan internet aktif untuk mengunduh dependensi Firebase & MPAndroidChart dari JitPack).
4. Jalankan pada emulator atau perangkat Android (minSdk 24 / Android 7.0+).

## 4. Daftar Layar (12 Layar Lengkap)

| No | Layar | Role |
|---|---|---|
| 1 | `LoginActivity` | Semua |
| 2 | `DashboardAdminActivity` | Admin |
| 3 | `DaftarPemainActivity` | Admin |
| 4 | `FormPemainActivity` | Admin |
| 5 | `KelolaPelatihActivity` | Admin |
| 6 | `KelolaTimActivity` | Admin |
| 7 | `DaftarJadwalActivity` | Admin & Pelatih |
| 8 | `FormJadwalActivity` | Admin & Pelatih |
| 9 | `DashboardPelatihActivity` | Pelatih |
| 10 | `InputPenilaianActivity` | Pelatih |
| 11 | `BerandaPemainOrtuActivity` | Pemain & Orang Tua |
| 12 | `PerkembanganPemainActivity` | Pemain & Orang Tua |
