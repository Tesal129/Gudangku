# 📦 GudangKu - Aplikasi Inventaris Gudang

Aplikasi web inventaris gudang berbasis **Spring Boot + MySQL + Thymeleaf**.

---

## 🚀 Cara Menjalankan

### 1. Prasyarat
- Java 17+
- Maven 3.8+
- MySQL 8.0+

### 2. Setup Database

Buat database di MySQL:
```sql
CREATE DATABASE gudangku_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Konfigurasi
Edit file `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=PASSWORD_MYSQL_ANDA
```

### 4. Jalankan Aplikasi
```bash
mvn spring-boot:run
```

Akses di: **http://localhost:8080**

---

## 🔐 Login Default
| Username | Password | Role    |
|----------|----------|---------|
| admin    | admin123 | ADMIN   |

> ⚠️ Segera ganti password setelah login pertama!

---

## ✨ Fitur

| Fitur                | Deskripsi                                      |
|----------------------|------------------------------------------------|
| 🔐 Login & Auth      | Autentikasi dengan Spring Security + BCrypt    |
| 📦 Manajemen Barang  | CRUD barang dengan pencarian & paginasi        |
| ↕️ Stok Masuk/Keluar | Catat pergerakan stok dengan riwayat           |
| 📊 Laporan           | Laporan transaksi dengan filter tanggal        |
| ⚠️ Stok Rendah      | Peringatan otomatis jika stok di bawah minimum |
| 👥 Multi Role        | Admin, Manager, User dengan hak akses berbeda  |

---

## 🗂️ Struktur Project

```
gudangku/
├── src/main/java/com/gudangku/
│   ├── GudangKuApplication.java
│   ├── controller/
│   │   ├── DashboardController.java
│   │   ├── BarangController.java
│   │   └── LaporanController.java
│   ├── model/
│   │   ├── User.java
│   │   ├── Barang.java
│   │   ├── Kategori.java
│   │   └── TransaksiStok.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── BarangRepository.java
│   │   ├── KategoriRepository.java
│   │   └── TransaksiStokRepository.java
│   ├── service/
│   │   └── BarangService.java
│   └── security/
│       ├── SecurityConfig.java
│       ├── CustomUserDetailsService.java
│       └── DataInitializer.java
├── src/main/resources/
│   ├── templates/
│   │   ├── layout/base.html
│   │   ├── login.html
│   │   └── dashboard.html
│   ├── static/
│   │   ├── css/style.css
│   │   └── js/app.js
│   └── application.properties
└── pom.xml
```

---

## 🛠️ Tech Stack
- **Backend:** Spring Boot 3.2, Spring Security, Spring Data JPA
- **Frontend:** Thymeleaf, Bootstrap 5, Bootstrap Icons
- **Database:** MySQL 8
- **Build:** Maven
