# Punto de Venta Seguro

Aplicación de punto de venta para el proyecto final de ciberseguridad. Incluye una API con Spring Boot y Java 21, una interfaz React con Vite y una base de datos MySQL 8.4. Docker Compose levanta los servicios para desarrollo local.

> **Estado de seguridad:** estas instrucciones describen la configuración endurecida prevista por las mitigaciones V-01 a V-05. Para que el arranque con `.env` y los controles descritos estén activos, usa una versión de `main` que ya incluya los PR de hardening correspondientes.

## Requisitos

- Docker Desktop con Docker Compose
- Git

## Arranque local

1. Clona el repositorio y entra al directorio:

   ```bash
   git clone https://github.com/SebastianMorenoV/punto-venta-seguro.git
   cd punto-venta-seguro
   ```

2. Crea tu archivo local de variables de entorno:

   ```bash
   cp .env.example .env
   ```

   En PowerShell puedes usar `Copy-Item .env.example .env`.

3. Edita `.env`. Define valores únicos y robustos para `MYSQL_ROOT_PASSWORD`, `MYSQL_APP_PASSWORD` y `JWT_SECRET`. Mantén `MYSQL_APP_USER` y `DB_USER` con el mismo usuario, y `MYSQL_APP_PASSWORD` y `DB_PASSWORD` con la misma contraseña. No uses contraseñas reales de otros servicios.

   Las credenciales de pasarela, SMTP y facturación solo hacen falta si vas a probar esas integraciones. No agregues el archivo `.env` al repositorio: contiene secretos y está excluido por `.gitignore`.

4. Construye e inicia los servicios:

   ```bash
   docker compose up --build
   ```

   Direcciones locales:

   | Servicio | Dirección |
   |---|---|
   | Interfaz web | http://localhost:5173 |
   | API de salud | http://localhost:8080/api/salud |
   | MySQL desde el host | `localhost:3307` |

   Los puertos se pueden cambiar con `PUERTO_FRONTEND`, `PUERTO_BACKEND` y `PUERTO_MYSQL` en `.env`. En la configuración endurecida, los puertos de la aplicación se publican solo en la interfaz local.

Para detener los servicios, usa `docker compose down`. Para borrar también los datos de MySQL y volver a inicializar la base, usa `docker compose down -v`; ese comando elimina el volumen de la base de datos.

## Roles y acceso

La aplicación convierte los roles almacenados en la base de datos en autoridades de Spring Security:

- `ADMIN` → `ROL_ADMIN`
- `VENDEDOR` → `ROL_VENDEDOR`

El alta pública asigna el rol mínimo de vendedor. El rol de administrador debe reservarse a cuentas autorizadas y asignarse de forma controlada; no habilites privilegios de administrador desde el registro público. Las contraseñas de cuentas deben almacenarse con BCrypt.

## Integraciones externas

Las solicitudes salientes deben limitarse a los destinos HTTPS autorizados por la aplicación. No habilites consultas a URLs arbitrarias ni a direcciones locales, privadas o de metadatos. Las claves de pasarela, SMTP y facturación se configuran mediante variables de entorno, nunca directamente en el código.

## CI y análisis de seguridad

Los cambios propuestos mediante pull request ejecutan los workflows del repositorio:

- **Backend Build & Test:** compila el backend y ejecuta las pruebas JUnit.
- **Frontend Build & Audit:** instala dependencias de forma reproducible, construye el frontend y ejecuta la auditoría de npm.
- **CodeQL (java-kotlin)** y **CodeQL (javascript-typescript):** analizan el código en busca de vulnerabilidades.

La rama `main` está protegida: los cambios deben entrar mediante pull request, con aprobación de otro integrante y los checks requeridos en verde. Si CodeQL reporta alertas nuevas, revisa y corrige los hallazgos antes del merge. Los workflows están en `.github/workflows/`.

## Componentes

- `backend/`: API REST en Spring Boot.
- `frontend/`: aplicación web en React y Vite.
- `database/`: esquema y datos iniciales de MySQL.
- `docker-compose.yml`: servicios locales.

El sistema cubre autenticación, usuarios, productos, categorías, clientes, ventas, inventario, pagos, reportes, integraciones y configuración.
