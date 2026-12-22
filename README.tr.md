# The Library System (BookHub)

[English](README.md) · **Türkçe**

Kullanıcıların kitap kiralayabildiği, satın alabildiği, satabildiği, bağışlayabildiği, yorum yapabildiği ve uygulama içi cüzdanını yönetebildiği bir tam yığın (full-stack) kütüphane yönetim platformu. Kütüphaneciler ve yöneticiler için içerik moderasyonu, bağış takibi ve platform istatistiklerini görüntüleme amaçlı özel panolar bulunur.

![Okuyucunun ana sayfası](docs/images/home.jpg)

| Cüzdan | Yönetici paneli |
|---|---|
| ![Cüzdan sayfası](docs/images/wallet.png) | ![Yönetici paneli](docs/images/admin.png) |

## Teknoloji Yığını

**Backend**
- Java 21, Spring Boot 3.4 (Web, Data JPA, Security, Validation)
- MySQL 8
- JWT tabanlı kimlik doğrulama (`jjwt`)
- Maven

**Frontend**
- React + TypeScript, Vite ile derlenir
- React Router
- Radix UI bileşenleri + Tailwind (`class-variance-authority`, `tailwind-merge` üzerinden)
- Axios, React Hook Form, Recharts

**Altyapı**
- Docker Compose (MySQL + backend + frontend konteynerleri)

## Proje Yapısı

```
TheLibrarySystem/
├── backend/         # Spring Boot REST API
├── frontend/        # React + Vite tek sayfa uygulaması
├── mock.py          # Başlangıç verisini üretir (backend/src/main/resources/data.sql)
├── .env.example     # Gerekli ortam değişkenlerinin şablonu (.env olarak kopyalayın)
└── docker-compose.yml
```

## Ön Koşullar

- Java 21+ ve Maven (veya depodaki `mvnw`)
- Node.js 18+ ve npm
- Docker ve Docker Compose (konteynerli kurulum için)

## Başlarken

### 1. Gizli bilgileri yapılandırın

```bash
git clone https://github.com/erol-celik/TheLibrarySystem.git
cd TheLibrarySystem
```

`.env.example` dosyasını `.env` olarak kopyalayın ve `DB_PASSWORD` ile `JWT_SECRET` alanlarını kendi değerlerinizle doldurun:

```bash
cp .env.example .env
```

Bu değerler hem `docker-compose.yml` hem de backend (`application.properties`) tarafından ortam değişkeni olarak okunur — aşağıdaki [Yapılandırma](#yapılandırma) bölümüne bakın.

### 2. Seçenek A: Docker Compose (önerilen)

```bash
docker compose up --build
```

Bu komut MySQL'i, backend API'yi (port `8080`) ve frontend geliştirme sunucusunu (port `3000`) `.env`'deki değerlerle başlatır.

### 2. Seçenek B: Servisleri yerel olarak çalıştırma

**Backend** (yerel bir MySQL 8 gerekir; veritabanı ilk açılışta oluşur)

```bash
cd backend
export DB_PASSWORD=...  JWT_SECRET=...     # MySQL root parolası ve kendi imza anahtarınız
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/library_db_v2?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC"
./mvnw spring-boot:run                     # Windows: .\mvnw.cmd spring-boot:run
```

PowerShell'de aynı değişkenleri `$env:DB_PASSWORD = "..."` biçiminde verin. Adres gerekli, çünkü varsayılan adres Docker konteynerini gösteriyor.

**Frontend**

```bash
cd frontend
npm install
npm run dev
```

Uygulama `http://localhost:3000` adresinde çalışacaktır.

## Kullanılabilir Komutlar (frontend)

| Komut | Açıklama |
|---|---|
| `npm run dev` | Vite geliştirme sunucusunu başlatır |
| `npm run build` | Üretim (production) derlemesi oluşturur |
| `npm run lint` | ESLint çalıştırır |
| `npm run preview` | Üretim derlemesini yerel olarak önizler |

## Testler

```bash
cd backend
./mvnw test        # aynı değişkenler ve çalışan bir MySQL gerekir
```

## Yapılandırma

`DB_PASSWORD` ve `JWT_SECRET` hem `docker-compose.yml` hem de `application.properties` tarafından ortam değişkeninden okunur. Docker Compose bunları commit edilmeyen `.env` dosyasından alır; örnek için `.env.example`.

## Lisans

Tüm hakları saklıdır.
