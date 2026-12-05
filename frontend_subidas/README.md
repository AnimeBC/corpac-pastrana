# Panel web de carga de inventario

Este proyecto es el panel administrativo para subir los Excel de inventario. Usa **Next.js 16** y se conecta al backend Node.js que ya usa la aplicación Android.

## Qué incluye

- Login solo para administrador.
- Rechazo de cuentas de tienda.
- Selección de tienda.
- Carga de Excel XLSX, XLS o CSV.
- Vista previa antes de importar.
- Resumen de productos, stock, campos, servicios y errores.
- Aviso si el Excel ya fue subido el mismo día.
- Tema oscuro grafito/plata, adaptable a celular y PC.
- Iconos SVG locales, sin depender de CDN.
- Interfaz y mensajes en español.

## Configuración

Copia el archivo de ejemplo:

```powershell
Copy-Item .env.example .env.local
```

Edita `.env.local`:

```env
BACKEND_URL=http://127.0.0.1:17321
BACKEND_API_KEY=PASTRANA-2026
```

Para probar con el backend de tu PC puedes usar:

```env
BACKEND_URL=http://127.0.0.1:17321
```

La web **no se conecta directo a PostgreSQL**. El backend es el que usa la base de datos.

## Desarrollo

```powershell
npm install
npm run dev
```

Abre:

```text
http://localhost:3000
```

## Producción

```powershell
npm run build
npm start
```

## Acceso

Solo entra un usuario con rol `admin`. Las cuentas de tienda son rechazadas.

## Privacidad

La política está en:

```text
public/privacidad.html
```

Cuando publiques la web quedará disponible en:

```text
https://tu-dominio.com/privacidad.html
```
