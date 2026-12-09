import 'dotenv/config';
import cors from 'cors';
import express from 'express';
import morgan from 'morgan';
import { networkInterfaces } from 'node:os';
import { verificarConexion } from './datos/baseDatos.js';
import { carpetaSubidas } from './utilidades/archivos.js';
import { requerirUsuario } from './seguridad/auth.js';
import { asegurarAdmin } from './seguridad/semilla.js';
import auth from './rutas/auth.js';
import usuarios from './rutas/usuarios.js';
import productos from './rutas/productos.js';
import fotos from './rutas/fotos.js';
import escaneos from './rutas/escaneos.js';
import campos from './rutas/campos.js';
import reportes from './rutas/reportes.js';
import admin from './rutas/admin.js';

const app = express();
const puerto = Number(process.env.PORT) || 17321;
const host = process.env.HOST || '0.0.0.0';
const clave = String(process.env.API_KEY || '').trim();

app.disable('x-powered-by');
app.use(cors({ origin: process.env.CORS_ORIGIN || '*' }));
app.use(express.json({ limit: '2mb' }));
app.use(morgan('dev'));

app.get('/', (_req, res) => {
  res.json({
    api: 'Inventario Pastrana',
    salud: '/salud',
    productos: '/api/productos',
    campos: '/api/campos',
    fotos: '/api/fotos',
    escaneos: '/api/escaneos',
  });
});

app.get('/salud', (_req, res) => {
  res.json({ estado: 'ok', fecha: new Date().toISOString() });
});

app.use('/archivos', express.static(carpetaSubidas));

// Los paneles administrativos deben reflejar de inmediato los borrados y
// ediciones. No se cachean las respuestas de la API.
app.use((_req, res, next) => {
  res.setHeader('Cache-Control', 'no-store, no-cache, must-revalidate');
  res.setHeader('Pragma', 'no-cache');
  next();
});

app.use((req, res, next) => {
  if (!clave || req.path === '/salud') return next();
  if (req.get('x-api-key') === clave) return next();
  return res.status(401).json({ error: 'API key ausente o incorrecta.' });
});

app.use('/api/auth', auth);

app.use('/api', requerirUsuario);

app.use('/api/productos', productos);
app.use('/api/campos', campos);
app.use('/api/fotos', fotos);
app.use('/api/escaneos', escaneos);
app.use('/api/usuarios', usuarios);
app.use('/api/reportes', reportes);
app.use('/api/admin', admin);

app.use((_req, res) => {
  res.status(404).json({ error: 'Ruta no encontrada.' });
});

app.use((error, _req, res, _next) => {
  const esErrorDeArchivo = error?.name === 'MulterError' ||
    /foto|archivo|excel|jpg|jpeg|png|xlsx|xls|csv/i.test(error?.message || '');

  console.error(error);
  res.status(esErrorDeArchivo ? 400 : 500).json({
    error: error?.message || 'Error interno del servidor.',
  });
});

async function iniciar() {
  await verificarConexion();
  await asegurarAdmin();

  app.listen(puerto, host, () => {
    const ipLocal = Object.values(networkInterfaces())
      .flat()
      .find((interfaz) => interfaz && interfaz.family === 'IPv4' && !interfaz.internal)
      ?.address;

    console.log(`API escuchando en http://localhost:${puerto}`);
    console.log(`Emulador Android: http://10.0.2.2:${puerto}`);
    console.log(`Celular físico: http://${ipLocal || 'IP_DE_TU_PC'}:${puerto}`);
    console.log(clave ? 'API key requerida en x-api-key.' : 'API sin API key.');
    console.log('Base de datos: PostgreSQL');
  });
}

iniciar().catch((error) => {
  console.error('No se pudo iniciar la API:', error.message);
  process.exit(1);
});
