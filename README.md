# Vuelos API – Aeropuerto Internacional María José Córdova (MJC)

API REST para consultar y programar vuelos del Aeropuerto Internacional María José Córdova (MJC), con un frontend en React. El backend usa Spring Boot 3.4 y Java 21, con MySQL 8.4 como base de datos y Redis como caché (TTL de 60 s). Las respuestas siguen HATEOAS (HAL) con paginación. La API se versiona con el header `X-API-VERSION`, se documenta con Swagger/OpenAPI y se observa con Actuator, Prometheus y Grafana.

## Cómo levantarla

Requisitos: Docker Desktop (con Compose v2). Para correr las pruebas fuera de Docker se necesita además un JDK 21, y Node 22 para trabajar el frontend en modo desarrollo.

```powershell
Copy-Item .env.example .env      # luego cambie las contraseñas del .env
docker compose up -d --build
docker compose ps                # los 6 contenedores deben quedar "healthy"
```

La semilla solo se carga cuando la base está vacía. Para volver a los datos iniciales, borre el volumen de MySQL con `docker compose down -v` y levante el stack de nuevo.

### Datos de ejemplo

- **Aerolíneas:** Transoriente (TO), Rápido Ochoa (RO) y Flota Bernal (FB), las tres de Colombia.
- **Ciudades** (códigos inventados): MJC María José Córdova, CRT Cereté, SNT El Santuario, CLD Caldas, SHG Sahagún, LRC Lorica, YRM Yarumal, PBR Puerto Berrío y SNS Sonsón.
- **Vuelos:** 10 (TO1234, RO0457, FB2210, …), todos con salida o llegada en MJC y con estados variados.

| Servicio   | URL |
|------------|-----|
| Frontend   | http://localhost:8081 |
| API        | http://localhost:8080/api/vuelos |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI    | http://localhost:8080/v3/api-docs |
| Actuator   | http://localhost:8080/actuator (health, info, metrics, prometheus) |
| Prometheus | http://localhost:9090 (Status > Targets) |
| Grafana    | http://localhost:3000 (usuario y contraseña del `.env`), dashboard *Vuelos API* |
| MySQL      | localhost:3307 |
| Redis      | localhost:6379 |

## Frontend (`frontend/`)

Está hecho con React y Vite, con CSS propio. Lo sirve nginx, que también hace de proxy de `/api/` hacia el servicio `api`. Tiene estas partes:

- **Tablero de vuelos:** muestra número, aerolínea, origen y destino con nombre de ciudad, salida, llegada, duración, terminal, puerta y estado. El estado aparece como etiqueta de color.
- **Búsqueda:** por número de vuelo o por aerolínea (nombre o código, sin importar mayúsculas ni tildes).
- **Paginación:** usa los enlaces HATEOAS `first`, `prev`, `next` y `last`. Muestra "Página X de Y", el total de vuelos y un selector de tamaño de página.
- **Selector de versión:** cambia entre v1 y v2 y se envía en el header `X-API-VERSION` de todas las peticiones. En v1, la duración y el nombre de la aerolínea aparecen como "—".
- **Programar vuelo:** formulario que envía `POST /api/vuelos` y muestra el mensaje de la API cuando responde 201, 400, 404 o 409.
- **Aerolíneas:** lista paginada y formulario de registro.
- **Indicador de la última respuesta:** abajo a la derecha muestra el código HTTP y el tiempo que tardó.

Para desarrollarlo localmente, con la API corriendo en el puerto 8080:

```powershell
cd frontend
npm install
npm run dev      # http://localhost:5173 (Vite redirige /api a localhost:8080)
```

## Versionamiento

Todas las operaciones exigen el header `X-API-VERSION` con valor `1` o `2`. Si falta o trae otra versión, la API responde 400 con un JSON de error. En los vuelos, la versión 2 agrega `duracionMinutos` y trae la aerolínea como objeto anidado; en la versión 1 la aerolínea es solo su código.

## Endpoints

| Método | Ruta | Respuestas |
|--------|------|------------|
| GET  | `/api/vuelos?numeroVuelo=TO1234` · `?aerolinea=Rapido Ochoa` o `?aerolinea=FB` · paginado `page,size,sort` | 200 |
| GET  | `/api/vuelos/{id}` | 200 / 404 |
| POST | `/api/vuelos` | 201 + Location / 400 / 404 (aerolínea) / 409 (duplicado) |
| GET  | `/api/aerolineas` (paginado) | 200 |
| GET  | `/api/aerolineas/{id}` | 200 / 404 |
| POST | `/api/aerolineas` | 201 / 400 / 409 (código repetido) |

Formato de error: `{"timestamp","status","error","mensaje","path"}`.

## Ejemplos con curl

```powershell
curl.exe -H "X-API-VERSION: 1" "http://localhost:8080/api/vuelos?numeroVuelo=TO1234"
curl.exe -H "X-API-VERSION: 2" "http://localhost:8080/api/vuelos?aerolinea=Rapido%20Ochoa&page=0&size=2"
curl.exe -i "http://localhost:8080/api/vuelos"                      # 400: falta el header
curl.exe -i -X POST "http://localhost:8080/api/vuelos" -H "X-API-VERSION: 1" -H "Content-Type: application/json" `
  --data-binary '{\"numeroVuelo\":\"TO9310\",\"aerolineaId\":1,\"origen\":\"MJC\",\"destino\":\"CRT\",\"fechaHoraSalida\":\"2026-12-20T08:00:00\",\"fechaHoraLlegada\":\"2026-12-20T08:55:00\",\"terminal\":\"T1\",\"puertaEmbarque\":\"A5\"}'
```

## Pruebas

```powershell
.\mvnw.cmd test                                          # pruebas con MockMvc + H2, sin caché
powershell -ExecutionPolicy Bypass -File .\pruebas.ps1   # con el stack arriba: todos los casos con curl
```

`pruebas.ps1` guarda cada respuesta en `evidencias\respuestas`. Repite la misma consulta tres veces: solo la primera deja en los logs la línea `Consultando BD`, y las otras dos se responden desde Redis. Al final el script muestra `redis-cli KEYS *`.
