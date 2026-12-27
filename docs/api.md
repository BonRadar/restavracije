# API storitve restavracije

Osnovni naslov v razvoju: `http://localhost:8080/v1`. Celotna pogodba je v [openapi.yaml](../api/src/main/resources/META-INF/openapi.yaml).

Primeri uspešnih odgovorov vsebujejo izmišljene podatke. Polja brez vrednosti v odgovoru izpustimo.

## Viri

| Vir | Kanonični URI | Opis |
|---|---|---|
| restavracije | `/v1/restaurants` | zbirka restavracij na bone |
| restavracija | `/v1/restaurants/{id}` | ena restavracija s podrobnostmi; `id` je identifikator s StudentMeal |
| uvoz | `/v1/admin/sync` | uvoz podatkov s StudentMeal |

## Operacije

| Metoda | URI | Parametri | Uspeh | Napake |
|---|---|---|---|---|
| GET | `/v1/restaurants` | `city`, `page` (od 1), `limit` (1–40, privzeto 15) | `200` | `400`, `422`, `500` |
| GET | `/v1/restaurants/nearby` | `lat`, `lon` (obvezna), `radius` v metrih (1–3000, privzeto 1000), `limit` (1–40, privzeto 15) | `200` | `400`, `422`, `500` |
| GET | `/v1/restaurants/{id}` | glava `If-None-Match` (neobvezna) | `200`, `304` | `404`, `500` |
| POST | `/v1/admin/sync` | | `202` | `409`, `500` |
| GET | `/v1/admin/sync/status` | | `200` | `500` |

Seznama vrneta JSON tabelo. Če ni zadetkov, je tabela prazna. `/v1/restaurants` je urejen po `id`, `/v1/restaurants/nearby` pa po razdalji.

## Primeri

### Najbližje restavracije

```http
GET /v1/restaurants/nearby?lat=46.0500&lon=14.4690&radius=500&limit=2
```

```http
HTTP/1.1 200 OK
Content-Type: application/json

[
  {
    "id": "1001",
    "name": "Restavracija Primer",
    "address": "Večna pot 1, Ljubljana",
    "lat": 46.0503,
    "lon": 14.4689,
    "distanceMeters": 34.2,
    "openingHours": "Ponedeljek - petek: 09:00 - 17:00",
    "price": 3.50
  }
]
```

### Podrobnosti restavracije

```http
GET /v1/restaurants/1001
```

```http
HTTP/1.1 200 OK
Content-Type: application/json
ETag: "0"
Cache-Control: no-transform, max-age=60

{
  "id": "1001",
  "name": "Restavracija Primer",
  "address": "Večna pot 1, Ljubljana",
  "lat": 46.0503,
  "lon": 14.4689,
  "city": "Ljubljana",
  "openingHours": "Ponedeljek - petek: 09:00 - 17:00",
  "price": 3.50,
  "phone": "01 000 00 00",
  "menu": ["Zelenjavna juha", "Testenine s piščancem"],
  "features": ["Vegetarijanska ponudba"]
}
```

Če odjemalec v naslednji zahtevi pošlje `If-None-Match: "0"` in se restavracija ni spremenila, dobi `304 Not Modified` brez telesa.

### Zagon uvoza

```http
POST /v1/admin/sync
```

```http
HTTP/1.1 202 Accepted
Location: http://localhost:8080/v1/admin/sync/status
Retry-After: 5
```

Uvoz teče v ozadju. Stanje preverimo na naslovu iz glave `Location`:

```http
GET /v1/admin/sync/status
```

```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "state": "RUNNING",
  "startedAt": "2026-12-27T17:00:00.000+00:00",
  "restaurantCount": 0
}
```

Polje `state` ima vrednost `IDLE`, `RUNNING` ali `FAILED`. Ob neuspehu je razlog v `errorMessage`.

## Napake

Napake imajo `Content-Type: application/problem+json` (RFC 9457):

```http
GET /v1/restaurants/999999
```

```http
HTTP/1.1 404 Not Found
Content-Type: application/problem+json

{
  "type": "/problems/restaurant-not-found",
  "title": "Restavracija ne obstaja",
  "status": 404,
  "detail": "Restavracija z id 999999 ne obstaja.",
  "instance": "/v1/restaurants/999999"
}
```

| `type` | Status | Kdaj |
|---|---|---|
| `/problems/restaurant-not-found` | 404 | restavracije s tem `id` ni |
| `/problems/validation-error` | 422 | parameter je izven dovoljenih meja |
| `/problems/sync-already-running` | 409 | uvoz že teče |
| `/problems/unexpected-error` | 500 | nepričakovana napaka |
| `/problems/http-404` | 404 | pot ne obstaja |
| `/problems/http-404` | 400 | parametra ni mogoče pretvoriti, na primer `lat=abc` |
