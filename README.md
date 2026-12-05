# Inventario Pastrana

Sistema de inventario para las tiendas Bitel de Pastrana:

- **`_Android/`**: aplicación Android (Kotlin + Jetpack Compose).
- **`backend/`**: API Node.js + PostgreSQL.
- **`frontend_subidas/`**: panel web para subir los Excel de inventario.
- **`docker-compose.yml`**: alternativa de despliegue con contenedores (el VPS actual usa PM2 nativo).

## Requisitos

- Node.js 22+
- PostgreSQL 17
- Android Studio (para compilar la app)
- Nginx + PM2 + Certbot en el VPS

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

El VPS usa **Node 22 + PM2 + PostgreSQL + Nginx + Certbot**:

```bash
git clone https://github.com/AnimeBC/corpac-pastrana.git
cd corpac-pastrana
```

- API: `https://api.bitelpastrana.online`
- Panel web: `https://bitelpastrana.online`
- PostgreSQL escucha solo en `127.0.0.1`.
- PM2 mantiene `inventario-api` y `inventario-web` activos.

Comandos de administración:

```bash
su - debian
pm2 status
pm2 restart all
pm2 logs inventario-api
pm2 logs inventario-web
```

## Configurar Android para el VPS

En `_Android\gradle.properties`:

```properties
API_BASE_URL=https://api.bitelpastrana.online
```

Compila e instala la app de nuevo.

## Seguridad antes de producción

- Cambia la contraseña de PostgreSQL en `backend/.env` y en el rol `pastrana`.
- Cambia `API_KEY` en `backend/.env` y en `_Android/.../ApiCliente.kt` si vas a usar otra.
- No subas archivos `.env`, fotos de `backend/subidas/` ni la llave `.jks`.

## Usuario inicial

- Admin: `prueba@gmail.com` / `123456`
