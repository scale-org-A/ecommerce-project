# Docker ile çalıştırma

Bu repoda **yalnızca MySQL 8** `docker compose` ile ayağa kalkar. Spring Boot backend Docker’da tanımlı değildir; API’yi yerelde `./mvnw spring-boot:run` ile çalıştırın. Veritabanı ilk kurulumda `database/init.sql` ile doldurulur.

## Gereksinimler

- [Docker Engine](https://docs.docker.com/engine/install/) ve Docker Compose eklentisi (genelde Docker Desktop ile gelir)
- İlk `mysql` ayağa kalkışında dump büyükse **birkaç dakika** sürebilir; sabırlı olun

### Linux: `permission denied` … `docker.sock`

Kullanıcınız Docker soketine yazamıyorsa iki yoldan biri:

1. **Kalıcı (önerilen):** kullanıcıyı `docker` grubuna ekleyin, sonra oturumu yenileyin (çıkış/giriş veya yeniden başlatma):

   ```bash
   sudo usermod -aG docker "$USER"
   newgrp docker
   ```

   Ardından `docker compose up --build` tekrar deneyin.

2. **Geçici:** aynı komutu `sudo` ile çalıştırın: `sudo docker compose up --build`

## MySQL

Repoyu klonladıktan sonra proje kökünde:

```bash
docker compose up --build
```

- MySQL’i host’tan bağlamak için varsayılan port **`localhost:3307`** (yerel MySQL genelde 3306’yı tuttuğu için compose böyle ayarlı). İsterseniz proje kökünde `.env` ile `MYSQL_PUBLISHED_PORT=3306` verebilirsiniz (host’ta 3306 boş olmalı). Kullanıcı `root`, şifre `1234`, veritabanı `ecommerce_db`.

Arka planda çalıştırmak için:

```bash
docker compose up --build -d
```

Logları izlemek:

```bash
docker compose logs -f mysql
```

Durdurmak:

```bash
docker compose down
```

Veritabanını da silerek sıfırlamak (dump’ı yeniden yüklemek için):

```bash
docker compose down -v
```

## Backend (yerel Maven)

Docker yalnızca MySQL içindir. API:

```bash
cd backend
./mvnw spring-boot:run
```

Compose varsayılanında MySQL host portu **3307** olduğundan, Spring’in JDBC adresinin buna uyduğundan emin olun (ör. `application-mysql.properties` veya ortam değişkeni `SPRING_DATASOURCE_URL` ile `localhost:3307`).

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/docs`

## Stripe ve gizli anahtarlar

İsteğe bağlı proje kökünde `.env` veya `backend` içinde Spring’in okuduğu yapılandırma ile `STRIPE_SECRET_KEY` vb. tanımlayın.

`application-secret.properties` (Google OAuth vb.) repoda yoktur; ihtiyaç varsa kendi makinenizde oluşturur veya ilgili özellikleri devre dışı bırakırsınız.

## GitHub’a koyup arkadaşına vermek

1. Repoyu GitHub’a push’layın (`database/init.sql` dahil tüm dosyalar).
2. Arkadaşınıza repo linkini verin.
3. Arkadaş:

   ```bash
   git clone <repo-url>
   cd ecommerce-project
   docker compose up --build
   cd backend && ./mvnw spring-boot:run
   ```

İlk seferde image build + MySQL import nedeniyle süre uzun olabilir; sonraki açılışlar daha hızlıdır (`mysql` volume’u silmediğiniz sürece import tekrarlanmaz).
