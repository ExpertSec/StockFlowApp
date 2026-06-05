# 📦 StockFlow — Warehouse Management System

<div align="center">

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.7.x-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material Design 3](https://img.shields.io/badge/Material%20Design-3-757575?style=for-the-badge&logo=materialdesign&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-orange?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-In%20Development-blue?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

<br/>

**Aplikasi manajemen gudang berbasis Android dengan UI modern menggunakan Jetpack Compose dan Material Design 3.**

Kelola stok, transaksi, purchase order, dan analitik gudang dalam satu aplikasi — dengan sistem autentikasi berbasis role, data real-time dari cloud, dan kemampuan kerja offline.

[Fitur](#-fitur) · [Arsitektur](#-arsitektur) · [Instalasi](#-instalasi) · [Struktur Proyek](#-struktur-proyek) · [Tech Stack](#-tech-stack) · [Roadmap](#-roadmap)

</div>

---

## ✨ Fitur

### 🔐 Autentikasi & Role
- Login dengan email dan password
- Sistem role: **Admin**, **Operator**, **Viewer**
- Session management dengan token (DataStore)
- Registrasi akun baru khusus oleh Admin

### 🏠 Dashboard
- Statistik real-time: total produk, unit stok, transaksi hari ini
- Banner peringatan otomatis untuk stok kritis (rendah / habis)
- Aksi cepat: terima barang, keluarkan, transfer, buat PO
- Feed transaksi terbaru

### 📦 Manajemen Inventori
- Daftar produk lengkap dengan filter kategori dan status stok
- Pencarian real-time berdasarkan nama atau kode SKU
- Progress bar visualisasi level stok per produk
- Upload foto produk via Cloudinary
- Expand card untuk detail lokasi, minimum stok, dan aksi

### 🔄 Transaksi Stok

| Tipe | Keterangan |
|------|-----------|
| 📥 Penerimaan | Barang masuk dari supplier / PO |
| 📤 Pengeluaran | Barang keluar ke produksi / pengiriman |
| 🔄 Transfer | Perpindahan antar lokasi gudang |
| ✏️ Penyesuaian | Koreksi stok fisik |
| ↩️ Retur | Pengembalian barang |

### 📋 Purchase Order
- Manajemen status PO: Pending → Disetujui → Diterima
- Detail item PO beserta harga satuan dan total
- Aksi approve / receive / tolak sesuai role

### 📊 Laporan & Analitik
- Bar chart distribusi stok per kategori
- Volume transaksi 7 hari (masuk vs keluar)
- Utilisasi kapasitas per lokasi gudang
- Export laporan ke PDF / Excel

---

## 🏗 Arsitektur

Proyek ini menggunakan **Clean Architecture** + **MVVM** untuk memisahkan tanggung jawab tiap layer secara jelas.

```
Firebase / REST API / Cloudinary
        ↓
   RemoteDataSource        ← data/remote/
        ↓
  RepositoryImpl           ← data/repository/
  (+ cache ke Room)        ← data/local/
        ↓
    UseCase                ← domain/usecase/
  (validasi & logika)
        ↓
    ViewModel              ← ui/screens/*/
  (StateFlow / UiState)
        ↓
  Composable Screen        ← ui/screens/*/
```

### Kenapa Clean Architecture?

| Layer | Tanggung Jawab |
|---|---|
| **data/** | Ambil & simpan data (Firebase, API, Room) |
| **domain/** | Logika bisnis murni, tidak tahu Android |
| **ui/** | Tampilkan data, terima input user |

Setiap layer hanya berkomunikasi dengan layer di bawahnya — UI tidak pernah langsung menyentuh database.

---

## 🚀 Instalasi

### Prasyarat

| Alat | Versi Minimum |
|------|--------------|
| Android Studio | Ladybug (2024.2.1) atau lebih baru |
| JDK | 17 |
| Android SDK | API 35 |
| Kotlin | 1.9.x |
| Gradle | 8.x |

### Langkah Instalasi

**1. Clone repository**
```bash
git clone https://github.com/username/stockflow-android.git
cd stockflow-android
```

**2. Setup Firebase**
- Buat project di [Firebase Console](https://console.firebase.google.com)
- Aktifkan **Authentication** (Email/Password) dan **Firestore**
- Download `google-services.json` → taruh di folder `app/`

**3. Setup Cloudinary** *(opsional, untuk upload foto produk)*
```kotlin
// core/constants/Constants.kt
object Constants {
    const val CLOUDINARY_CLOUD_NAME = "your_cloud_name"
    const val CLOUDINARY_API_KEY    = "your_api_key"
}
```

**4. Buka di Android Studio & Sync Gradle**
```
File → Sync Project with Gradle Files
```

**5. Jalankan aplikasi**
```
Run → Run 'app'  (Shift + F10)
```

> **Catatan:** Tanpa konfigurasi Firebase, aplikasi tetap berjalan menggunakan data dummy lokal (mode demo).

---

## 🗂 Struktur Proyek

```
com.wms.app/
│
├── MainActivity.kt
│
├── core/                              # Utility & shared
│   ├── constants/
│   │   └── Constants.kt              # Base URL, Firebase config, dll
│   ├── utils/
│   │   ├── Resource.kt               # Sealed class: Loading, Success, Error
│   │   ├── UiState.kt                # State wrapper untuk UI
│   │   └── Extensions.kt            # Extension functions
│   └── di/
│       └── AppModule.kt              # Hilt dependency injection
│
├── data/                              # Layer data
│   ├── model/
│   │   ├── request/                  # Body untuk API POST/PUT
│   │   │   ├── LoginRequest.kt
│   │   │   ├── TransactionRequest.kt
│   │   │   └── ProductRequest.kt
│   │   └── response/                 # Response dari API/Firebase
│   │       ├── LoginResponse.kt
│   │       ├── ProductResponse.kt
│   │       └── StockResponse.kt
│   ├── local/                        # Room Database (cache offline)
│   │   ├── dao/
│   │   │   ├── ProductDao.kt
│   │   │   ├── StockDao.kt
│   │   │   └── TransactionDao.kt
│   │   ├── entity/
│   │   │   ├── ProductEntity.kt
│   │   │   └── StockEntity.kt
│   │   └── WMSDatabase.kt
│   ├── remote/                       # Sumber data dari server
│   │   ├── api/                      # REST API (VPS)
│   │   │   ├── AuthApiService.kt
│   │   │   ├── ProductApiService.kt
│   │   │   └── TransactionApiService.kt
│   │   └── firebase/                 # Firebase
│   │       ├── FirestoreService.kt
│   │       ├── FirebaseAuthService.kt
│   │       └── CloudinaryService.kt
│   ├── mapper/
│   │   ├── ProductMapper.kt
│   │   └── UserMapper.kt
│   └── repository/
│       ├── AuthRepositoryImpl.kt
│       ├── ProductRepositoryImpl.kt
│       ├── StockRepositoryImpl.kt
│       └── TransactionRepositoryImpl.kt
│
├── domain/                            # Business logic murni
│   ├── model/
│   │   ├── User.kt
│   │   ├── Product.kt
│   │   ├── StockItem.kt
│   │   └── Transaction.kt
│   ├── repository/                   # Interface (kontrak)
│   │   ├── AuthRepository.kt
│   │   ├── ProductRepository.kt
│   │   ├── StockRepository.kt
│   │   └── TransactionRepository.kt
│   └── usecase/
│       ├── auth/
│       │   ├── LoginUseCase.kt
│       │   ├── LogoutUseCase.kt
│       │   └── GetCurrentUserUseCase.kt
│       ├── product/
│       │   ├── GetProductsUseCase.kt
│       │   ├── AddProductUseCase.kt
│       │   └── UpdateProductUseCase.kt
│       ├── stock/
│       │   ├── GetStockUseCase.kt
│       │   └── UpdateStockUseCase.kt
│       └── transaction/
│           ├── CreateTransactionUseCase.kt
│           └── GetTransactionHistoryUseCase.kt
│
└── ui/                                # Layer tampilan
    ├── theme/
    │   └── Theme.kt
    ├── components/
    │   └── Components.kt
    ├── navigation/
    │   └── Navigation.kt
    └── screens/
        ├── splash/
        │   ├── SplashScreen.kt
        │   └── SplashViewModel.kt
        ├── auth/
        │   ├── LoginScreen.kt
        │   ├── LoginViewModel.kt
        │   ├── RegisterScreen.kt
        │   └── RegisterViewModel.kt
        ├── dashboard/
        │   ├── DashboardScreen.kt
        │   └── DashboardViewModel.kt
        ├── inventory/
        │   ├── InventoryScreen.kt
        │   └── InventoryViewModel.kt
        ├── transaction/
        │   ├── TransactionScreen.kt
        │   └── TransactionViewModel.kt
        ├── purchaseorder/
        │   ├── PurchaseOrderScreen.kt
        │   └── PurchaseOrderViewModel.kt
        └── report/
            ├── ReportScreen.kt
            └── ReportViewModel.kt
```

---

## 🛠 Tech Stack

### Saat Ini (v1.x)

| Layer | Library | Versi |
|-------|---------|-------|
| UI Framework | Jetpack Compose | 1.7.x |
| Design System | Material Design 3 | — |
| Navigation | Navigation Compose | 2.8.x |
| State Management | `remember` + `mutableStateOf` | — |
| Animasi | `AnimatedVisibility`, `fadeIn/Out` | — |
| Bahasa | Kotlin | 1.9.x |

### Target (v2.x — v3.x)

| Kebutuhan | Library |
|---|---|
| Arsitektur MVVM | `lifecycle-viewmodel-compose` |
| Dependency Injection | `Hilt` |
| Cache offline | `Room` |
| Session / token | `DataStore Preferences` |
| REST API (VPS) | `Retrofit` + `OkHttp` |
| Firebase Auth | `firebase-auth-ktx` |
| Firebase Database | `firebase-firestore-ktx` |
| Upload gambar | `Cloudinary Android SDK` |
| Scan barcode | `CameraX` + `ML Kit` |
| Background sync | `WorkManager` |
| Serialisasi JSON | `Kotlinx Serialization` |

---

## 🗺 Roadmap

### ✅ Versi 1.0 — UI Foundation (Selesai)
- [x] Dashboard dengan statistik & stat cards
- [x] Manajemen inventori dengan filter & search
- [x] Riwayat transaksi stok (5 tipe)
- [x] Manajemen purchase order
- [x] Laporan & chart analitik
- [x] Dark mode / light mode
- [x] Animasi transisi antar layar
- [x] Data dummy lokal untuk demo

### 🔨 Versi 2.0 — Auth & Local Database
- [ ] SplashScreen dengan pengecekan session
- [ ] Login & register screen
- [ ] Sistem role: Admin, Operator, Viewer
- [ ] Room Database untuk penyimpanan lokal
- [ ] ViewModel + StateFlow (MVVM penuh)
- [ ] Hilt dependency injection
- [ ] DataStore untuk session token

### 🚀 Versi 3.0 — Cloud & Fitur Lanjutan
- [ ] Integrasi Firebase Auth & Firestore
- [ ] Dukungan REST API (VPS sendiri)
- [ ] Upload foto produk via Cloudinary
- [ ] Scan barcode & QR code (CameraX + ML Kit)
- [ ] Sinkronisasi background (WorkManager)
- [ ] Export laporan ke PDF & Excel
- [ ] Notifikasi push stok kritis

---

## 🤝 Kontribusi

**1. Fork repository ini**

**2. Buat branch fitur baru**
```bash
git checkout -b feature/nama-fitur
```

**3. Commit dengan pesan yang jelas**
```bash
git commit -m "feat: tambah login screen"
```

**4. Push & buat Pull Request**
```bash
git push origin feature/nama-fitur
```

### Konvensi Commit

| Prefix | Keterangan |
|--------|-----------|
| `feat:` | Fitur baru |
| `fix:` | Perbaikan bug |
| `docs:` | Perubahan dokumentasi |
| `refactor:` | Refactoring kode |
| `chore:` | Update dependency / konfigurasi |

---

## 📄 Lisensi

```
MIT License — Copyright (c) 2026 Anwar Murtado
```

---

## 👨‍💻 Developer

<div align="center">

**Anwar Murtado**
*Electronics Engineer & Software Developer*

[![GitHub](https://img.shields.io/badge/GitHub-@anwarmurtado-181717?style=flat-square&logo=github)](https://github.com/anwarmurtado)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Anwar%20Murtado-0A66C2?style=flat-square&logo=linkedin)](https://linkedin.com/in/anwarmurtado)

*Universitas Pamulang — Sistem Informasi*

</div>

---

<div align="center">

Dibuat dengan ❤️ menggunakan Jetpack Compose

⭐ Berikan bintang jika proyek ini membantu!

</div>
