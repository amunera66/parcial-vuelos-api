# Vuelos API – Aeropuerto José María Córdova (MDE)

API REST para consultar y programar vuelos del Aeropuerto Internacional José María Córdova. Usa Spring Boot 3.4 y Java 21, con MySQL 8.4 como base de datos y Redis como caché (TTL de 60 s). Las respuestas siguen HATEOAS (HAL) con paginación. La API se versiona con el header `X-API-VERSION`, se documenta con Swagger/OpenAPI y se observa con Actuator, Prometheus y Grafana.

## Cómo levantarla

Requisitos: Docker Desktop (con Compose v2). Para correr las pruebas fuera de Docker se necesita además un JDK 21.

```powershell
Copy-Item .env.example .env      # luego cambie las contraseñas del .env
docker compose up -d --build
docker compose ps                # los 5 contenedores deben quedar "healthy"
```

La primera vez que arranca con la base vacía, la API carga 3 aerolíneas (Avianca AV, LATAM LA, Wingo P5) y 8 vuelos de ejemplo.

| Servicio   | URL                                           |
|------------|-----------------------------------------------|
| API        | http://localhost:8080/api/vuelos              |
| Swagger UI | http://localhost:8080/swagger-ui.html         |
| OpenAPI    | http://localhost:8080/v3/api-docs             |
| Actuator   | http://localhost:8080/actuator (health, info, metrics, prometheus) |
| Prometheus | http://localhost:9090 (Status > Targets)      |
| Grafana    | http://localhost:3000 (usuario y contraseña del `.env`), dashboard *Vuelos API* |
| MySQL      | localhost:3307                                |
| Redis      | localhost:6379                                |

## Versionamiento

Todas las operaciones exigen el header `X-API-VERSION` con valor `1` o `2`. Si falta o trae otra versión, la API responde 400 con un JSON de error. En los vuelos, la versión 2 agrega `duracionMinutos` y trae la aerolínea como objeto anidado; en la versión 1 la aerolínea es solo su código IATA.

## Endpoints

| Método | Ruta | Respuestas |
|--------|------|------------|
| GET  | `/api/vuelos?numeroVuelo=AV8402` · `?aerolinea=Avianca` (nombre o código) · paginado `page,size,sort` | 200 |
| GET  | `/api/vuelos/{id}` | 200 / 404 |
| POST | `/api/vuelos` | 201 + Location / 400 / 404 (aerolínea) / 409 (duplicado) |
| GET  | `/api/aerolineas` (paginado) | 200 |
| GET  | `/api/aerolineas/{id}` | 200 / 404 |
| POST | `/api/aerolineas` | 201 / 400 / 409 (código repetido) |

Formato de error: `{"timestamp","status","error","mensaje","path"}`.

## Ejemplos con curl

```powershell
curl.exe -H "X-API-VERSION: 1" "http://localhost:8080/api/vuelos?numeroVuelo=AV8402"
curl.exe -H "X-API-VERSION: 2" "http://localhost:8080/api/vuelos?aerolinea=latam&page=0&size=2"
curl.exe -i "http://localhost:8080/api/vuelos"                      # 400: falta el header
curl.exe -i -X POST "http://localhost:8080/api/vuelos" -H "X-API-VERSION: 1" -H "Content-Type: application/json" `
  --data-binary '{\"numeroVuelo\":\"AV9310\",\"aerolineaId\":1,\"origen\":\"MDE\",\"destino\":\"BOG\",\"fechaHoraSalida\":\"2026-12-20T08:00:00\",\"fechaHoraLlegada\":\"2026-12-20T09:05:00\",\"terminal\":\"T1\",\"puertaEmbarque\":\"A5\"}'
```

## Pruebas

```powershell
.\mvnw.cmd test        # pruebas con MockMvc + H2, sin caché
.\pruebas.ps1          # con el stack arriba: todos los casos con curl, guardados en evidencias\respuestas
```

`pruebas.ps1` repite la misma consulta tres veces. Solo la primera deja en los logs la línea `Consultando BD`; las otras dos se responden desde Redis. Al final el script muestra `redis-cli KEYS *`.
