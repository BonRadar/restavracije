# Restavracije

Mikrostoritev sistema BonRadar za restavracije, ki sprejemajo študentske bone. Podatke uvaža s spletne strani študentska prehrana, jih hrani v bazi PostgreSQL in ponuja prek REST API-ja:

- seznam vseh restavracij, po želji filtriran po mestu,
- najbližje restavracije okrog dane lokacije,
- podrobnosti posamezne restavracije,
- ročni in periodični uvoz podatkov.

Zgrajena je v Javi 25 in Quarkusu, razdeljena na module `api`, `services` in `persistence`.

## Predpogoji

- JDK 25 (Eclipse Temurin)
- Docker
- za Kubernetes še `kind` in `kubectl`

Mavena ni treba namestiti: `./mvnw` ob prvem zagonu sam prenese ustrezno različico.

## Razvojni način

```bash
./mvnw quarkus:dev
```

Docker mora teči, ker Quarkus bazo PostgreSQL zažene sam (Dev Services).
Ni ga potrebno ročno zaganjati, saj ga Quarkus zažene sam ob ./mvnw quarkus:dev ali ./mvnw verify. Shemo pripravi Liquibase ob zagonu.

Baza je na začetku prazna. Uvoz zaženeš ročno in preveriš njegovo stanje:

```bash
curl -X POST http://localhost:8080/v1/admin/sync
curl http://localhost:8080/v1/admin/sync/status
```

Dokler v bazi ni nobene restavracije, `/q/health/ready` vrača `503`.

## Testi

```bash
./mvnw verify
```

Za teste mora teči Docker.

## Docker Compose

```bash
cp .env.example .env    # v .env nastavi svoje geslo
docker compose up -d --build
```

Compose zažene bazo in storitev na vratih 8080. Periodični uvoz je vklopljen, zato se baza po zagonu napolni sama.

Ustavitev: `docker compose down`.

## Kubernetes (kind)

```bash
kind create cluster --name prpo
docker build -t restavracije:1.0.0 .
kind load docker-image restavracije:1.0.0 --name prpo
kubectl create secret generic bonradar-secret --from-literal=DB_PASSWORD=<geslo>
kubectl apply -f k8s/
kubectl get pods
kubectl port-forward service/restavracije 8080:8080
```

Pod storitve je pripravljen (`1/1 READY`), ko se konča prvi uvoz.

## Naslovi

| Naslov | Vsebina |
|---|---|
| <http://localhost:8080/q/swagger-ui> | Swagger UI (samo v razvojnem načinu) |
| <http://localhost:8080/q/openapi> | OpenAPI pogodba |
| <http://localhost:8080/q/health/live> | ali storitev teče |
| <http://localhost:8080/q/health/ready> | ali je pripravljena na promet (baza in uvoženi podatki) |

## API

| Metoda | Pot | Namen |
|---|---|---|
| GET | `/v1/restaurants?city=&page=&limit=` | seznam restavracij |
| GET | `/v1/restaurants/nearby?lat=&lon=&radius=&limit=` | najbližje restavracije |
| GET | `/v1/restaurants/{id}` | podrobnosti restavracije (z `ETag`) |
| POST | `/v1/admin/sync` | zagon uvoza |
| GET | `/v1/admin/sync/status` | stanje uvoza |

Celotna pogodba je v [openapi.yaml](api/src/main/resources/META-INF/openapi.yaml). Napake so v obliki Problem Details (RFC 9457).

## Okoljske spremenljivke

| Spremenljivka | Pomen | Privzeto |
|---|---|---|
| `DB_URL` | JDBC naslov baze | obvezno izven razvojnega načina |
| `DB_USER` | uporabnik baze | obvezno izven razvojnega načina |
| `DB_PASSWORD` | geslo baze | obvezno izven razvojnega načina |
| `DB_NAME` | ime baze (samo Docker Compose) | v `.env.example` |
| `CORS_ORIGINS` | dovoljeni izvori za brskalnik | `http://localhost:4200` |
| `BONRADAR_SYNC_SCHEDULED_ENABLED` | vklop periodičnega uvoza | `false` |
| `BONRADAR_SYNC_INTERVAL` | interval periodičnega uvoza | `24h` |
