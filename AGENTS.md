# Reglas del proyecto (obligatorias)

1. **Android + API.** La app Android vive en `_Android/`. El backend de la app vive en `backend/` (Node.js). No agregar código, rutas ni configuraciones de Next.js o web.
2. **No instalar dependencias.** No ejecutes instalaciones ni modifiques el Gradle para agregar librerías sin avisar. Si falta una librería, escribe el comando o la dependencia exacta y espera a que el usuario haga Sync/instale.
3. **No ejecutar builds ni scripts.** No ejecutes `gradlew`, `assemble`, `next`, `npm` ni similares. El usuario compila y prueba en Android Studio y reporta los errores.
4. **Base de datos PostgreSQL.** El backend usa PostgreSQL local para productos, campos, importaciones, fotos y escaneos. No cambiar el motor ni agregar ORM/servicios de base de datos sin avisar. Las fotos se guardan como archivos en `backend/subidas/fotos` y PostgreSQL guarda su ruta y metadatos.
5. **Carpetas protegidas:**
   - `_Android/` es el proyecto Android y no debe borrarse.
   - `public/` y `excels/` son datos de apoyo y no deben modificarse ni eliminarse.
6. **Idioma:** UI, comentarios y mensajes en español (Perú). Moneda en soles (S/) cuando corresponda.
7. **Cambios en `datos.sql`:** cada vez que modifiques `backend/datos/datos.sql`, crea también un archivo `.sql` separado en `backend/datos/cambios/` con únicamente los cambios (por ejemplo `ALTER TABLE`), comentado en español, para que el usuario los revise. No lo ejecutes; el usuario decide cuándo aplicarlo.
