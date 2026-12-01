# Política de Seguridad – Punto de Venta Seguro

Este documento define las directrices de seguridad, reporte responsable de vulnerabilidades y gestión de secretos para el repositorio **punto-venta-seguro** (Backend en Spring Boot 4 / Java 21, Frontend en React 19 / Vite y Base de Datos MySQL 8.4).

---

## Versiones soportadas

Solo se brinda soporte y correcciones de seguridad a la rama principal endurecida (`main`) una vez integradas las mitigaciones V-01 a V-05.

| Versión / Rama | Estado de soporte |
| --- | --- |
| `main` (versión endurecida con mitigaciones V-01 a V-05) | ✅ Soportada |
| Ramas previas / base inicial sin hardening | ❌ No soportada |

---

## Cómo reportar una vulnerabilidad

Si detectas una vulnerabilidad de seguridad en este proyecto, **no abras un Issue público ni divulgues detalles de explotación públicamente**.

1. Dirígete a la pestaña **Security → Advisories → Report a vulnerability** del repositorio en GitHub:
   https://github.com/SebastianMorenoV/punto-venta-seguro/security/advisories/new
2. Incluye en el reporte la siguiente información:
   - Descripción clara de la vulnerabilidad y su impacto potencial.
   - Componente o endpoint afectado (por ejemplo, `/api/usuarios/*`, `/api/integraciones/*`, configuración Docker/CI).
   - Pasos reproducibles o prueba de concepto mínima.
   - Sugerencia de mitigación (si la conoces).

### Proceso y tiempos estimados de respuesta
- **Confirmación de recepción:** dentro de las primeras **48 horas**.
- **Evaluación y triaje:** clasificación por severidad (CVSS / OWASP / CWE) en un plazo estimado de **3 a 5 días hábiles**.
- **Corrección y divulgación coordinada:** la corrección se desarrollará en una rama dedicada y se integrará mediante Pull Request tras superar la revisión de pares y los análisis automáticos (CI + CodeQL).

---

## Política de cero secretos en el repositorio

Queda estrictamente prohibido almacenar credenciales, llaves privadas, tokens de API o contraseñas reales en el código fuente, archivos de configuración versionados (`application.yml`, `docker-compose.yml`), scripts de base de datos o historial de Git.

- **Desarrollo local:** utilizar exclusivamente un archivo `.env` local creado a partir de la plantilla [`.env.example`](.env.example). El archivo `.env` está excluido explícitamente en [`.gitignore`](.gitignore) y nunca debe agregarse al control de versiones.
- **Entornos de despliegue (`staging` y `production`):** todas las variables sensibles (`PASARELA_API_KEY`, `PASARELA_SECRET`, `JWT_SECRET`, `SMTP_PASSWORD`, `FACTURACION_API_TOKEN`, `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `MYSQL_APP_PASSWORD`) deben gestionarse mediante **GitHub Environments Secrets** o una bóveda externa de secretos, nunca en texto plano.
- **Principio de mínimo privilegio en BD:** la aplicación debe conectarse con un usuario dedicado (`MYSQL_APP_USER` / `DB_USER`) con privilegios mínimos, evitando el uso de `root` en tiempo de ejecución.
- **Protección automática:** el repositorio cuenta con **GitHub Secret Scanning** y **Push Protection** habilitados para bloquear commits que contengan patrones de secretos antes de llegar al remoto.
- **Respuesta ante exposición accidental:** si una credencial llegara a exponerse en un commit, se debe **revocar y rotar inmediatamente** el secreto afectado y limpiar el historial antes de continuar.

---

## Controles de seguridad implementados

### 1. Hardening del repositorio y acceso (Bloque A)
- **Protección de rama `main` (`Proteccion-main`):** bloquea pushes directos (incluyendo administradores) y exige Pull Request, rama actualizada, mínimo 1 aprobación de otro integrante y todos los checks requeridos en verde.
- **Autenticación segura de colaboradores:** uso obligatorio de **2FA** y tokens **PAT Fine-Grained** con alcance mínimo.
- **Despliegues controlados:** el workflow de despliegue a `production` requiere aprobación manual de un *Required reviewer* mediante GitHub Environments.

### 2. Seguridad en el pipeline CI/CD (Bloque B)
- **Integración continua (`ci.yml`):** compilación y pruebas automatizadas de backend (`Backend Build & Test`) y build reproducible + auditoría de dependencias en frontend (`Frontend Build & Audit`).
- **Análisis estático SAST (`codeql.yml`):** análisis automático con CodeQL (`security-extended`) para `java-kotlin` y `javascript-typescript`.
- **Gestión de dependencias (`dependabot.yml`):** monitoreo de alertas y Pull Requests automatizados para Maven, npm y GitHub Actions.
- **Endurecimiento de workflows:** permisos mínimos explícitos (`permissions: contents: read`) y fijación por SHA (*SHA pinning*) en acciones de terceros.

### 3. Mitigaciones OWASP en la aplicación
- **V-01 (SQL Injection / CWE-89):** reemplazo de consultas concatenadas por consultas parametrizadas.
- **V-02 (Broken Access Control / CWE-862):** aplicación de control de acceso basado en roles (`ROL_ADMIN` y `ROL_VENDEDOR`) y restricción de endpoints administrativos.
- **V-03 (Cryptographic Failures / CWE-256, CWE-312):** hashing seguro de contraseñas con BCrypt, ocultamiento de credenciales en respuestas y enmascarado de tarjetas bajo criterios PCI (sin almacenamiento de CVV).
- **V-04 (SSRF / CWE-918):** validación estricta de URLs salientes con lista blanca HTTPS, bloqueo de direcciones IP internas/privadas/metadatos y deshabilitación de escaneo de puertos.
- **V-05 (Security Misconfiguration y Secretos / CWE-798, CWE-209):** externalización de secretos mediante variables de entorno, desactivación de stack traces hacia el cliente y endurecimiento de cookies de sesión (`HttpOnly`, `SameSite=Strict`, expiración controlada) y servicios Docker.
