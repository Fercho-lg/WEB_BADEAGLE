# SIGIBE - Bad Eagle Confecciones

Sistema web de gestión y catálogo de prendas para **Bad Eagle Confecciones**.
Aplicación Java (WAR) desplegada en **Render** con base de datos **MySQL en Aiven**.

## Stack

| Componente | Versión / Tecnología |
|---|---|
| Java | 17 |
| Servlet API | Java EE 8 (`javax.servlet`) |
| Servidor | Tomcat 9 (`tomcat:9.0-jdk17-temurin`) |
| Driver BD | `com.mysql:mysql-connector-j:8.3.0` |
| Empaquetado | Maven WAR |
| Hosting | Render (Docker, plan gratuito) |
| Base de datos | Aiven for MySQL 8.4 (SSL obligatorio) |

## Ejecución local (NetBeans)

1. Importar el proyecto Maven.
2. Tener MySQL local con la base `badeagle` importada.
3. Ejecutar sobre **Tomcat 9**.
4. La clase `modelo.conexion` detecta automáticamente el entorno:
   - **Local**: si no hay variables de entorno, usa `localhost:3306/badeagle`.
   - **Nube**: si existen variables de entorno, las usa.

## Despliegue en Render

### Variables de entorno (obligatorias)

En **Render → Environment** del servicio:

| Variable | Valor |
|---|---|
| `DB_HOST` | **solo el host**, ej. `mysql-xxxx.h.aivencloud.com` |
| `DB_PORT` | puerto de Aiven (ej. `10814`) |
| `DB_NAME` | `defaultdb` (o el nombre de la base importada) |
| `DB_USER` | `avnadmin` |
| `DB_PASS` | contraseña del usuario Aiven |

> ⚠️ **Error común:** pegar la *Service URI* completa en `DB_HOST`. Debe contener **únicamente** el host,
> sin `mysql://`, sin usuario/contraseña, sin puerto y sin `?ssl-mode=...`.

### Dockerfile

El repositorio incluye `Dockerfile.txt`. En Render → **Settings → Dockerfile Path** debe apuntar a `./Dockerfile.txt`
(o renombrarlo a `Dockerfile` en el repo).

### URL de la base (SSL)

La clase `modelo.conexion` construye:

```
jdbc:mysql://<DB_HOST>:<DB_PORT>/<DB_NAME>?sslMode=REQUIRED&allowPublicKeyRetrieval=true&serverTimezone=UTC
```

Aiven exige `sslMode=REQUIRED`.

## Base de datos

La base `defaultdb` en Aiven debe contener las tablas:

`categorias`, `cliente`, `factura`, `inventario`, `item_pedido`, `pedido`, `pqr`, `produccion`, `producto`.

Para migrar desde local:

1. MySQL Workbench → `Server → Data Export` (schema `badeagle`, **Dump Structure and Data**, archivo único `.sql`).
2. Conectar a Aiven en Workbench (SSL Mode = Required).
3. `Server → Data Import/Restore` → importar el `.sql` en `defaultdb`.

Verificar:

```sql
USE defaultdb;
SHOW TABLES;
SELECT id_cliente, email, rol FROM cliente;
```

> La tabla `cliente` debe tener la columna `rol ENUM('cliente','administrador') NOT NULL DEFAULT 'cliente'`.

## Prueba de conexión

`modelo.TestConexion` tiene un `main` que intenta conectar e imprime el resultado.
En Render, revisar **Logs** — los errores de conexión se registran con `java.util.logging` (nivel `SEVERE`).

## Pendientes / Roadmap

- [ ] Rotar la contraseña de `avnadmin` (quedó expuesta en un screenshot).
- [ ] Completar funcionalidades pendientes de la interfaz (ver tareas futuras).
