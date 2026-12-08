# TernakKU — Aplikasi Manajemen Peternakan (UCP 2 PAM 2026)

Ekosistem manajemen peternakan full-stack **TernakKU** yang mengintegrasikan **Aplikasi Mobile Android (Kotlin + Jetpack Compose + MVVM + Navigation Compose)** dengan **RESTful API (Node.js/Express + MySQL + Sequelize + JWT)**.

---

## Fitur Utama

1. **Keamanan 2 Layer (JWT Authentication & Authorization)**
   - **Authentication**: Registrasi & Login pengguna menggunakan password ter-hash `bcrypt`, menghasilkan **JSON Web Token (JWT)** yang disimpan di Jetpack DataStore (`SessionManager`).
   - **Authorization**: `AuthInterceptor` (OkHttp) secara otomatis menyisipkan header `Authorization: Bearer <token>` pada setiap request terproteksi. Middleware JWT di backend memvalidasi token dan menolak akses tanpa token (`401`) atau token tidak valid/kadaluarsa (`403`), sementara aplikasi Android otomatis membersihkan sesi dan mengarahkan pengguna kembali ke halaman Login.
2. **CRUDS Katalog Hewan Ternak**
   - **Create**: Tambah hewan baru lengkap dengan pilihan jenis cepat, pratinjau format Rupiah, `DatePickerDialog` untuk tanggal lahir (`YYYY-MM-DD`), dan status (`tersedia`/`terjual`).
   - **Read**: Daftar katalog hewan dengan kartu ringkasan statistik (`Total`, `Tersedia`, `Terjual`), pull-to-refresh, serta halaman Detail Hewan.
   - **Update**: Perbarui seluruh atribut hewan dari halaman Detail.
   - **Delete**: Hapus data hewan dengan dialog konfirmasi.
   - **Search & Filter**: Pencarian real-time (debounce 350ms) berdasarkan nama/jenis dan filter status (`Semua`, `Tersedia`, `Terjual`) yang terhubung langsung ke backend API (`GET /api/v1/hewan?search=...&status=...`).

---

## Arsitektur Android (MVVM + Navigation Compose)

```text
com.example.ucp2pam_0122/
├── AppContainer.kt                 # Manual DI container (SessionManager, ApiService, Repositories)
├── MainActivity.kt                 # Entry point Compose
├── data/
│   ├── local/SessionManager.kt     # Jetpack DataStore untuk sesi JWT
│   ├── model/                      # AuthDto.kt, HewanDto.kt
│   ├── remote/                     # ApiConfig.kt, ApiService.kt, AuthInterceptor.kt, RetrofitClient.kt
│   └── repository/                 # AuthRepository.kt, HewanRepository.kt
├── ui/
│   ├── auth/                       # AuthViewModel.kt, LoginScreen.kt, RegisterScreen.kt
│   ├── hewan/                      # HewanViewModel.kt, HomeScreen.kt, HewanDetailScreen.kt, HewanFormScreen.kt
│   ├── components/                 # Komponen UI reusable (BrandHeader, StatusBadge, FeedbackBanner, dll.)
│   ├── navigation/                 # Screen.kt, TernakKuNavGraph.kt (Navigation Compose + Auth Guard)
│   └── theme/                      # Material 3 Emerald Agritech Theme (Light & Dark)
└── util/                           # Resource.kt (ApiResult), FormatUtils.kt
```

---

## Struktur Branch GitHub

- **`main`**: Source code **Kotlin Mobile App (Android Studio)**.
- **`backend`**: Source code **RESTful API Backend (Node.js/Express + Sequelize + MySQL)**.

---

## Cara Menjalankan Proyek (100% dari Android Studio)

1. **Nyalakan MySQL di XAMPP**
   - Buka **XAMPP Control Panel** → klik **Start** pada modul **MySQL** (pastikan database `ternak` tersedia).
2. **Jalankan Backend API lewat Terminal bawaan Android Studio (`Alt + F12`)**
   ```powershell
   cd ternak-be
   npm install
   npm start
   ```
   Verifikasi server aktif di `http://localhost:3000/health` (`"status": "UP"`).
3. **Jalankan Aplikasi Android**
   - Pastikan emulator (misal `Pixel_4`) aktif.
   - Klik **Run (▶)** di Android Studio.
   - Base URL default emulator: `http://10.0.2.2:3000/api/v1/` (dapat diubah di `ApiConfig.kt` jika menggunakan perangkat fisik).

---

## Pengujian Unit Test

Jalankan unit test langsung dari Terminal Android Studio:
```powershell
.\gradlew.bat :app:testDebugUnitTest
```
