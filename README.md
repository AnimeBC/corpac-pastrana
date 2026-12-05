# Inventario Pastrana

Sistema de inventario para las tiendas Bitel de Pastrana:

- **`_Android/`**: aplicación Android (Kotlin + Jetpack Compose).
- **`backend/`**: API Node.js + PostgreSQL.
- **`frontend_subidas/`**: panel web para subir los Excel de inventario.
- **`docker-compose.yml`**: despliegue del backend, PostgreSQL y panel web en un VPS.

## Requisitos

- Node.js 22+
- PostgreSQL 17
- Android Studio (para compilar la app)
- Docker + Docker Compose (solo para el VPS)

## Ejecutar en local

### 1. Backend

```powershell
cd backend
Copy-Item .env.example .env
# Edita .env con los datos de tu PostgreSQL local
npm install
npm run dev
```

API local: `http://127.0.0.1:17321`

### 2. Panel web

```powershell
cd frontend_subidas
Copy-Item .env.example .env.local
npm install
npm run dev
```

Panel local: `http://127.0.0.1:3000`

### 3. Android

En `_Android\gradle.properties` configura la IP de tu PC:

```properties
API_BASE_URL=http://192.168.0.100:17321
```

El celular y la PC deben estar en la misma red Wi-Fi.

## Desplegar en el VPS

```bash
git clone https://github.com/AnimeBC/corpac-pastrana.git
cd corpac-pastrana
docker compose up -d --build
```

Luego abre los puertos:

- `3000`: panel web
- `17321`: API para la app Android

El contenedor de PostgreSQL crea las tablas usando `backend/datos/local-completo.sql`.

## Configurar Android para el VPS

Cambia en `_Android\gradle.properties`:

```properties
API_BASE_URL=http://IP_DEL_VPS:17321
```

Compila e instala la app de nuevo.

## Seguridad antes de producción

- Cambia la contraseña de PostgreSQL en `docker-compose.yml`.
- Cambia `API_KEY` en `backend/.env` y en `_Android/.../ApiCliente.kt` si vas a usar otra.
- No subas archivos `.env`, fotos de `backend/subidas/` ni la llave `.jks`.

## Usuario inicial

- Admin: `prueba@gmail.com` / `123456`
