# Lecciones aprendidas

## 2026-12 — Conexión a MySQL en Render (Tomcat + Aiven)

### Síntoma
La interfaz cargaba en Render (`https://badeagle.onrender.com`) pero el login y el registro
redirigían a `?error=conexion`, y luego a `?error=bd`.

### Causas raíz
1. **`DB_HOST` contenía la Service URI completa** de Aiven en lugar del host:
   `mysql://avnadmin:...@host:10814/defaultdb?ssl-mode=REQUIRED`.
   El código construía `jdbc:mysql://<host>:<port>/...` → URL inválida.
2. **SSL:** Aiven exige cifrado. `useSSL=true` puede fallar; usar `sslMode=REQUIRED`.
3. **Base de datos vacía:** las tablas no existían en `defaultdb` de Aiven.
4. **Columna faltante:** la tabla `cliente` local no tenía `rol`, pero el `LoginServlet` la consulta.
   La importación solo llevaba datos (`INSERT`) sin estructura (`CREATE TABLE`).

### Reglas a recordar
- En Render, `DB_HOST` = **solo el host** (ej. `mysql-xxxx.h.aivencloud.com`).
  Nunca la URI completa, nunca `jdbc:...`, nunca con puerto/SSL embebidos.
- Usar siempre `sslMode=REQUIRED` para Aiven.
- Validar variables vacías: `if (host == null || host.isBlank())`.
- Registrar errores SQL con `java.util.logging` para verlos en Render → Logs (no hay shell en plan gratuito).
- Al exportar con MySQL Workbench: usar **Dump Structure and Data** + **Self-Contained File**;
  si solo se exportan datos, aparece `ERROR 1146 ... doesn't exist`.
- Alinear esquema entre local y nube: si el código consulta una columna (ej. `rol`), debe existir en producción.
- No hardcodear credenciales ni dejar contraseñas visibles en capturas; rotarlas si se filtran.

### Diagnóstico rápido
- `?error=conexion` → falla la conexión JDBC (host/usuario/password/SSL).
- `?error=bd` → conecta pero falla el SQL (tabla/columna inexistente).
- `/imagenes/*` con HTTP 200 = el servidor las sirve bien; si no se ven, es caché del navegador (Ctrl+Shift+R).
