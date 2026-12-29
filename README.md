# DataPulse — E-Commerce Analytics Platform

Spring Boot 3.5 / Java 21 backend, Angular 19 frontend, MySQL veritabanı.

## Gereksinimler

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (Windows/Mac) veya Docker Engine (Linux)
- Git

## Docker Nedir?

Docker, uygulamaları "container" adı verilen izole ortamlarda çalıştırır. Kurulum yapmana gerek kalmadan Java, Node.js, MySQL gibi tüm bağımlılıklar otomatik indirilir ve çalışır.

## Kurulum

### 1. Docker Kur

**Windows/Mac:**
- https://www.docker.com/products/docker-desktop/ adresinden Docker Desktop'ı indir ve kur
- Kurulumdan sonra Docker Desktop'ı aç ve çalıştığından emin ol (sistem tepsisinde balina ikonu görünmeli)

**Linux (Ubuntu/Debian):**
```bash
sudo apt update
sudo apt install docker.io docker-compose-plugin -y
sudo usermod -aG docker $USER
# Oturumu kapat/aç
```

### 2. Repoyu Klonla

**Windows (PowerShell veya Git Bash):**
```powershell
git clone https://github.com/ravzagulsahin/ecommerce-project.git
cd ecommerce-project
```

**Linux/Mac:**
```bash
git clone https://github.com/ravzagulsahin/ecommerce-project.git
cd ecommerce-project
```

### 3. .env Dosyasını Oluştur

**Windows (PowerShell):**
```powershell
copy .env.example .env
notepad .env
```

**Linux/Mac:**
```bash
cp .env.example .env
nano .env
```

`.env` içinde Stripe key'ini ekle:Stripe key olmadan da sistem çalışır, sadece ödeme adımı hata verir.

### 4. Sistemi Başlat

**Windows ve Linux için aynı komut:**
```bash
docker compose up --build
```

İlk çalıştırmada Docker imajları indirilir (~5-10 dakika). Sonraki başlatmalarda çok daha hızlı olur.

### 5. Tarayıcıda Aç

- **Frontend:** http://localhost:4200
- **Backend API:** http://localhost:8080
- **Swagger Docs:** http://localhost:8080/docs

### 6. Veritabanını Doldur (Sadece İlk Kurulumda)

**Linux/Mac:**
```bash
pip install pandas sqlalchemy pymysql --break-system-packages
python3 etl.py
```

**Windows (PowerShell):**
```powershell
pip install pandas sqlalchemy pymysql
python etl.py
```

## Sistemi Durdur

```bash
docker compose down
```

## Sistemi Tekrar Başlat (Kod Değişikliği Olmadan)

```bash
docker compose up -d
```

## Sistemi Tekrar Başlat (Kod Değişikliğinden Sonra)

```bash
docker compose up --build
```

## Test Kullanıcıları (şifre: 123456)

| Rol | Email |
|-----|-------|
| Admin | admin@test.com |
| Corporate | tech@store.com |
| Corporate | fashion@store.com |
| Corporate | home@store.com |
| Corporate | sport@store.com |
| Corporate | book@store.com |
| Individual | customer101@ecommerce.com |

## Dataset Kaynakları

`amazon.csv`, `Train.csv` ve `E-commerce Customer Behavior - Sheet1.csv` dosyaları `datasets/` klasöründe mevcut.

Büyük dataset repoya dahil edilmemiştir, Kaggle'dan indir:
- [Amazon Reviews](https://www.kaggle.com/datasets/cynthiarempel/amazon-us-customer-reviews-dataset) → `datasets/amazon_reviews_us_Digital_Software_v1_00.tsv` olarak kaydet

## Sorun Giderme

**"Port already in use" hatası:**
```bash
# Linux
sudo fuser -k 8080/tcp
sudo fuser -k 4200/tcp
sudo fuser -k 3307/tcp

# Windows (PowerShell - Admin olarak)
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

**Docker daemon çalışmıyor:**
- Windows/Mac: Docker Desktop'ı aç
- Linux: `sudo systemctl start docker`

## GitHub

```bash
cd ecommerce-project
git add .
git commit -m "mesajınız"
git push
```
