# 🎬 Movie Reservation System

REST API backend untuk browsing film, booking jadwal tayang (showtime),
dan reservasi kursi secara real-time — dibangun dengan **Spring Boot**,
**PostgreSQL**, dan **Redis**. Penguncian kursi menggunakan distributed
lock Redis sehingga dua pengguna tidak akan pernah bisa memesan kursi
yang sama secara bersamaan (double booking), dan reservasi yang belum
dibayar akan otomatis kedaluwarsa serta melepas kursinya setelah batas
waktu tertentu.

> ⚠️ Proyek ini masih dalam pengembangan aktif. Beberapa
> endpoint/behavior yang didokumentasikan di bawah mengikuti kondisi
> codebase saat ini dan bisa berubah sewaktu-waktu.

> 📄 **Kontrak API lengkap ada di [`openapi.yaml`](./openapi.yaml)**
> di root repo ini (format OpenAPI 3.0) — berisi seluruh endpoint,
> schema request/response, role yang dibutuhkan, dan contoh error per
> endpoint. Import file ini ke Postman/Insomnia atau buka di
> [Swagger Editor](https://editor.swagger.io/) untuk eksplorasi API
> secara interaktif tanpa perlu jalanin server dulu.

---

## Daftar Isi

- [Fitur](#fitur)
- [Tech Stack](#tech-stack)
- [Sorotan Arsitektur](#sorotan-arsitektur)
- [Struktur Project](#struktur-project)
- [Memulai](#memulai)
  - [Prasyarat](#prasyarat)
  - [Environment Variables](#environment-variables)
  - [Menjalankan dengan Docker Compose](#menjalankan-dengan-docker-compose)
  - [Menjalankan Aplikasi](#menjalankan-aplikasi)
- [Dokumentasi API](#dokumentasi-api)
  - [Autentikasi](#autentikasi)
  - [Role & Access Control](#role--access-control)
  - [Ringkasan Endpoint](#ringkasan-endpoint)
  - [Format Error Response](#format-error-response)
- [Alur Reservasi](#alur-reservasi)
- [Testing](#testing)
- [Kekurangan / Roadmap](#kekurangan--roadmap)
- [Lisensi](#lisensi)

---

## Fitur

- 🔐 Autentikasi JWT (RS256, access + refresh token) dengan role-based
  access control (`USER`, `ADMIN`, `SUPER_ADMIN`)
- 🎞️ Katalog film dengan pencarian/filter berdasarkan judul, genre, dan
  bahasa
- 🏟️ Manajemen theater & kursi (layout baris/kolom, harga per tipe
  kursi)
- 🕐 Penjadwalan showtime dengan deteksi konflik jadwal per theater
- 🎟️ Reservasi kursi dengan Redis lock berumur pendek untuk mencegah
  double booking, dan reservasi yang belum dibayar akan otomatis
  kedaluwarsa
- 💳 Alur pembayaran yang terhubung dengan status reservasi
- 📊 Dashboard admin: analitik pendapatan, okupansi, dan film terlaris
- 🌱 Otomatis membuat akun `SUPER_ADMIN` saat pertama kali dijalankan

## Tech Stack

| Layer | Teknologi |
|---|---|
| Bahasa / Runtime | Java 21 |
| Framework | Spring Boot 4.0.6 (Web MVC, Validation, Security, Data JPA) |
| Database | PostgreSQL 17 |
| Cache / Distributed Lock | Redis |
| Auth | JJWT 0.12.6 (JWT ditandatangani RSA), Spring Security |
| Dokumentasi API | springdoc-openapi (OpenAPI 3 / Swagger UI) |
| Build Tool | Maven (via `mvnw`) |
| ORM | Hibernate / Spring Data JPA |

## Sorotan Arsitektur

- **Penguncian kursi (seat locking)** — `ReservationSeatLockService`
  memakai `SETNX key value EX <ttl>` di Redis untuk mengambil lock per
  kursi (`reservation-seat-lock:{showtimeId}:{seatId}`) selama **15
  menit**, dan melepasnya lewat Lua script atomic `GET`+`DEL` supaya
  lock hanya bisa dilepas oleh user yang memegangnya.
- **Kedaluwarsa reservasi** — `ReservationExpirationScheduler` berjalan
  setiap 60 detik, mencari reservasi berstatus `PENDING` yang sudah
  melewati `expiresAt`, menandainya `EXPIRED`, melepas lock Redis
  terkait, lalu mem-publish event `SEAT_RELEASED` supaya kursi otomatis
  bisa dipesan lagi — tanpa perlu pembersihan manual.
- **JWT dengan RSA key pair** — access/refresh token ditandatangani
  dengan RSA private key dan diverifikasi dengan public key yang
  berpasangan (`src/main/resources/keys/local-only/*.pem`), bukan
  memakai shared secret HMAC.
- **Super admin otomatis (bootstrapped)** — `SuperAdminBootstrapRunner`
  membuat akun `SUPER_ADMIN` awal dari environment variable saat
  aplikasi startup, jadi selalu ada jalan masuk ke admin API tanpa
  perlu insert manual ke database.
- **Penanganan error terpusat** — `GlobalExceptionHandler` +
  `BusinessException` + `ErrorCode` menghasilkan bentuk JSON error yang
  konsisten (`code`, `message`, `status`, `timestamp`) di seluruh
  API — lihat [Format Error Response](#format-error-response).

## Struktur Project

```
src/main/java/Zedd/movie/
├── CommandLineRunner/     # Tugas saat startup (bootstrap super admin)
├── common/                # Response wrapper bersama, paging, dll.
├── config/                # Konfigurasi Spring (Redis, OpenAPI, dll.)
├── enums/                 # Enum domain (Role, MovieGenre, SeatType, ...)
├── exception/             # GlobalExceptionHandler, ErrorCode, BusinessException
├── models/
│   ├── auth/              # Login, register, refresh
│   ├── dashboard/         # Analitik admin
│   ├── movie/             # CRUD + pencarian film
│   ├── payment/           # Pembuatan & pemrosesan payment
│   ├── reservation/       # Reservasi, seat locking, event kedaluwarsa
│   ├── seat/               # CRUD kursi per theater
│   ├── showtimes/         # CRUD + query showtime
│   ├── theater/           # CRUD theater
│   └── user/               # Profil, password, aktivasi akun
├── scheduler/             # ReservationExpirationScheduler
├── security/               # JwtService, JwtFilter, SecurityConfig, KeyUtils
└── validation/             # Bean validation custom (mis. deteksi email disposable)
```

Setiap package domain di bawah `models/` mengikuti pola yang sama:
`Controller → Service (interface) → ServiceImpl (impl/) → Repository`,
dengan DTO request/response dipisah ke subfolder `req/` dan `res/`.

## Memulai

### Prasyarat

- Java 21+
- Maven (atau pakai `./mvnw` yang sudah tersedia)
- Docker & Docker Compose (untuk PostgreSQL + Redis)

### Environment Variables

Aplikasi membaca konfigurasi dari environment variable (opsional lewat
file `.env` di root project — lihat `spring.config.import` di
`application.yaml`). Buat file `.env` dengan isi:

```env
# Database
DB_URL=localhost
DB_PORT=5432
DB_NAME=movie_app
DB_USERNAME=username
DB_PASSWORD=password

# Redis
REDIS_URL=localhost
REDIS_PORT=6379

# Akun SUPER_ADMIN yang dibuat otomatis saat pertama kali startup
SUPER_ADMIN_EMAIL=admin@mail.com
SUPER_ADMIN_PASSWORD=ChangeMe1!_
SUPER_ADMIN_FIRST_NAME=Super
SUPER_ADMIN_LAST_NAME=Admin
SUPER_ADMIN_PHONE=+6281234567890
```

> 🗄️ **Skema database dibuat otomatis oleh Hibernate.** Konfigurasi
> `spring.jpa.hibernate.ddl-auto: update` di `application.yaml`
> membuat Hibernate otomatis membuat/menyesuaikan tabel berdasarkan
> entity JPA saat aplikasi startup — jadi **tidak perlu menjalankan
> migration/DDL manual** untuk mulai development. Cukup pastikan
> database `movie_app` sudah ada (dibuat otomatis oleh
> `docker-compose.yml` lewat `POSTGRES_DB`), lalu tabel-tabelnya akan
> muncul sendiri saat aplikasi pertama kali dijalankan.
>
> ⚠️ Mode `update` ini nyaman untuk local development, tapi **tidak
> disarankan untuk production** — Hibernate bisa membuat perubahan
> skema yang tidak terduga/destruktif. Untuk production, sebaiknya
> ganti ke `ddl-auto: validate` dan kelola perubahan skema lewat tool
> migration terpisah (mis. Flyway atau Liquibase).

> 🔑 Key JWT dibaca dari
> `src/main/resources/keys/local-only/private_key.pem` dan
> `public_key.pem`. Key yang disertakan di repo ini **hanya untuk
> local development** — generate dan ganti dengan RSA key pair milik
> sendiri sebelum deploy ke environment lain, dan jangan pernah commit
> key asli ke repo.

> ⏱️ TTL access/refresh token dikonfigurasi di `application.yaml` pada
> `app.security.jwt` (default: 24 jam access / 7 hari refresh untuk
> local testing — komentar di config-nya sendiri merekomendasikan
> ~15 menit untuk production).

### Menjalankan dengan Docker Compose

Jalankan PostgreSQL dan Redis:

```bash
docker compose up -d
```

Ini akan menyalakan:
- `postgres` di `localhost:5432` (database: `movie_app`)
- `redis` di `localhost:6379`

### Menjalankan Aplikasi

```bash
./mvnw spring-boot:run
```

API akan tersedia di `http://localhost:8080`. Saat startup, Hibernate
akan otomatis membuat seluruh tabel yang dibutuhkan di database
`movie_app` (lihat catatan `ddl-auto: update` di atas).

## Dokumentasi API

Kontrak API lengkap dijelaskan di [`openapi.yaml`](./openapi.yaml)
(OpenAPI 3.0). Jika `springdoc-openapi` aktif, Swagger UI interaktif
juga tersedia setelah aplikasi berjalan, biasanya di:

```
http://localhost:8080/swagger-ui.html
```

### Autentikasi

1. `POST /api/v1/auth/register` — membuat akun `USER` (publik, tidak
   perlu token).
2. `POST /api/v1/auth/login` — menukar email/password dengan
   `access_token` + `refresh_token` (publik, tidak perlu token).
3. Kirim access token di request selanjutnya:
   ```
   Authorization: Bearer <access_token>
   ```
4. `POST /api/v1/auth/refresh` — menukar refresh token dengan access
   token baru setelah expired (publik, tidak perlu bearer token —
   refresh token itu sendiri adalah kredensialnya).

Akun `SUPER_ADMIN` pertama dibuat otomatis saat startup dari
environment variable `SUPER_ADMIN_*` — tidak perlu registrasi manual.

### Role & Access Control

| Role | Deskripsi |
|---|---|
| `USER` | Role default saat registrasi. Bisa browsing film/showtime, mengelola profil sendiri, membuat reservasi & pembayaran. |
| `ADMIN` | Bisa mengelola theater, kursi, showtime, dan film (create/update/delete), serta melihat data reservasi & dashboard admin. |
| `SUPER_ADMIN` | Semua yang bisa dilakukan `ADMIN`, ditambah bisa membuat akun `ADMIN`/`SUPER_ADMIN` lain lewat `POST /api/v1/auth/register-admin`. |

Endpoint yang tidak punya catatan role di spec hanya butuh access
token yang valid (role apa pun yang sudah login).

### Ringkasan Endpoint

| Resource | Method & Path | Akses |
|---|---|---|
| **Auth** | `POST /api/v1/auth/register` | Publik |
| | `POST /api/v1/auth/register-admin` | `SUPER_ADMIN` |
| | `POST /api/v1/auth/login` | Publik |
| | `POST /api/v1/auth/refresh` | Publik (refresh token) |
| **User** | `PATCH /api/v1/users/me` | Login |
| | `DELETE /api/v1/users/me` | Login |
| | `POST /api/v1/users/me/password` | Login |
| | `PATCH /api/v1/users/me/deactivate` \| `/reactivate` | Login |
| **Movie** | `GET /api/v1/movies` | Login |
| | `GET /api/v1/movies/{id}` | Login |
| | `GET /api/v1/movies/admin` | Login¹ |
| | `POST` \| `PATCH` \| `DELETE /api/v1/movies...` | `ADMIN`/`SUPER_ADMIN` |
| **Theater** | `GET /api/v1/theaters`, `GET /api/v1/theaters/{id}` | Login |
| | `POST` \| `PATCH` \| `DELETE /api/v1/theaters...` | `ADMIN`/`SUPER_ADMIN` |
| **Seat** | `GET /api/v1/theaters/{id}/seats...` | Login |
| | `POST` \| `PATCH` \| `DELETE .../seats...` | `ADMIN`/`SUPER_ADMIN` |
| **Showtime** | `GET /api/v1/showtimes...` (list, by id, by theater/movie, upcoming) | Login |
| | `POST` \| `PATCH` \| `DELETE /api/v1/showtimes...` | `ADMIN`/`SUPER_ADMIN` |
| **Reservation** | `GET` \| `POST /api/v1/reservations` | Login |
| | `GET` \| `DELETE /api/v1/reservations/{id}` | Pemilik reservasi atau `ADMIN`/`SUPER_ADMIN` |
| | `GET /api/v1/admin/reservations` | `ADMIN`/`SUPER_ADMIN` |
| **Payment** | `POST /api/v1/payments` | Login |
| | `POST /api/v1/payments/{id}/pay` | Login |
| **Dashboard** | `GET /api/v1/admin/dashboard/summary` | `ADMIN`/`SUPER_ADMIN` |

¹ `GET /api/v1/movies/admin` saat ini **belum** dibatasi role di level
kode meskipun path-nya `/admin` — lihat
[Kekurangan / Roadmap](#kekurangan--roadmap).

Untuk skema request/response lengkap, query parameter, dan contoh
error per-endpoint, lihat [`openapi.yaml`](./openapi.yaml).

### Format Error Response

Semua error punya bentuk yang konsisten:

```json
{
  "code": "FORBIDDEN",
  "message": "Access Denied",
  "status": 403,
  "timestamp": "2026-08-25T17:52:25.0244281"
}
```

Error validasi field (misal form registrasi) memakai bentuk yang
diperluas dengan map `errors`:

```json
{
  "code": "VALIDATION_ERROR",
  "status": 400,
  "timestamp": "2026-08-25T10:15:30",
  "errors": {
    "email": ["must not be blank"],
    "password": ["size must be between 8 and 72"]
  }
}
```

## Alur Reservasi

```
User memilih kursi
        │
        ▼
POST /reservations ──► Redis SETNX lock per kursi (TTL 15 menit)
        │                       │
        ▼                       │
  Reservasi: PENDING            │
        │                       │
        ├── User bayar tepat waktu ─┼──► POST /payments/{id}/pay ──► Reservasi: CONFIRMED
        │                       │
        └── 15 menit berlalu ───┴──► Scheduler (tiap 60 detik) menandai EXPIRED,
                                       melepas lock Redis, mem-publish
                                       SEAT_RELEASED — kursi bisa dipesan lagi
```

## Testing

```bash
./mvnw test
```

> Test suite saat ini masih minim (smoke test context-load). Kontribusi
> menambah unit/integration test untuk logika seat-locking dan
> reservation-expiration sangat diterima.

## Kekurangan / Roadmap

Dicatat dari review kontrak API — lihat
[`openapi.yaml`](./openapi.yaml) untuk behavior terbaru yang sudah
didokumentasikan:

- [ ] `GET /api/v1/movies/admin` belum benar-benar dibatasi role di
      level kode meskipun path-nya begitu — perlu konfirmasi apakah
      ini disengaja.
- [ ] Belum ada `GET /api/v1/users/me` untuk melihat profil sendiri.
- [ ] Belum ada endpoint logout / revoke refresh token.
- [ ] Belum ada flow "lupa password" (yang ada cuma ganti password
      saat sudah login, yang mengharuskan tahu password lama).
- [ ] Belum ada endpoint admin untuk list/kelola user yang sudah ada,
      selain bikin admin baru.
- [ ] Query parameter pagination `size` belum punya batas maksimum.

## Lisensi

Belum ada file lisensi di repo ini. Tambahkan file `LICENSE` (mis. MIT,
Apache 2.0) untuk memperjelas bagaimana orang lain boleh menggunakan
kode ini.
