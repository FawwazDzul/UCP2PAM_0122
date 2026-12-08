# TernakKU Backend API (Node.js + Express + MySQL + Sequelize + JWT)

RESTful API untuk ekosistem manajemen peternakan **TernakKU** (UCP 2 PAM 2026).

## Menjalankan Server (via Terminal Android Studio)

1. Pastikan MySQL di XAMPP sudah berjalan dan database `ternak` sudah dibuat.
2. Salin `.env.example` menjadi `.env` (jika belum ada):
   ```powershell
   copy .env.example .env
   ```
3. Install dependencies & jalankan server:
   ```powershell
   cd ternak-be
   npm install
   npm start
   ```
4. Verifikasi server berjalan di `http://localhost:3000/health`.

## Endpoint Utama (`/api/v1`)

### Auth
- `POST /api/v1/auth/register` — Registrasi akun baru (`username`, `email`, `password`)
- `POST /api/v1/auth/login` — Login & mendapatkan JWT (`email`, `password`)
- `GET /api/v1/auth/me` — Profil pengguna terautentikasi (`Authorization: Bearer <token>`)

### Katalog Hewan (Wajib `Authorization: Bearer <token>`)
- `GET /api/v1/hewan` — Ambil semua data hewan (mendukung query `?search=` dan `?status=tersedia|terjual`)
- `GET /api/v1/hewan/:id` — Detail hewan berdasarkan ID
- `POST /api/v1/hewan` — Tambah hewan baru
- `PUT /api/v1/hewan/:id` — Perbarui data hewan
- `DELETE /api/v1/hewan/:id` — Hapus data hewan
