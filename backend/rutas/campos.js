import { Router } from 'express';
import { consultar } from '../datos/baseDatos.js';
import { columnasCampo } from '../datos/columnas.js';

const router = Router();

router.get('/', async (req, res, next) => {
  try {
    const categoria = String(req.query.categoria ?? '').trim();
    const valores = [];
    let where = '';

    if (categoria) {
      valores.push(categoria);
      where = 'WHERE cardinality(categorias) = 0 OR $1 = ANY(categorias)';
    }

    const { rows } = await consultar(
      `SELECT ${columnasCampo} FROM campos ${where} ORDER BY nombre`,
      valores,
    );

    res.json(rows);
  } catch (error) {
    next(error);
  }
});

export default router;
