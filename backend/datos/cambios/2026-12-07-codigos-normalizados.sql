-- ============================================================
-- Códigos normalizados: diagnóstico y candado de unicidad
-- Fecha: 2026-12-07
-- ============================================================
-- No borra nada automáticamente. Primero revisa los duplicados.
-- El EAN se exceptúa porque identifica el modelo, no la unidad.
--
-- 1) Ejecuta esta consulta para ver códigos repetidos después de
--    quitar espacios, guiones y signos.
--
-- SELECT
--   REGEXP_REPLACE(UPPER(codigo), '[^A-Z0-9]', '', 'g') AS codigo_normalizado,
--   COUNT(*) AS veces,
--   STRING_AGG(codigo || ' -> ' || producto_id, ' | ' ORDER BY codigo) AS registros
-- FROM codigos
-- WHERE tipo <> 'ean'
-- GROUP BY 1
-- HAVING COUNT(*) > 1
-- ORDER BY 2 DESC;
--
-- 2) Si la consulta anterior no devuelve filas, crea el índice.
--    Si devuelve filas, corrige primero esos códigos; no borres a ciegas.

CREATE UNIQUE INDEX IF NOT EXISTS codigos_codigo_normalizado_unico
  ON codigos (
    REGEXP_REPLACE(UPPER(codigo), '[^A-Z0-9]', '', 'g')
  )
  WHERE tipo <> 'ean';
