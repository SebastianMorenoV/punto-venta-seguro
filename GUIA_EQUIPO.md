# Guía de Trabajo del Equipo – Proyecto Final: Hardening de un Punto de Venta

> **Repositorio:** https://github.com/SebastianMorenoV/punto-venta-seguro  
> **Fechas clave:**  
> - **Miércoles 2 de diciembre:** Revisión de avances (si queda listo sin correcciones, quedamos liberados).  
> - **Lunes 7 de diciembre:** Entrega final y presentación obligatoria.

---

## ⚠️ Regla importante antes de empezar
La rama `main` está **protegida por el Ruleset `Proteccion-main`**:
* **Nadie** puede hacer push directo a `main` (ni el administrador).
* Todo cambio debe entrar por **Pull Request (PR)**.
* Cada PR requiere **mínimo 1 aprobación de otro integrante** y los **4 checks en verde** (`Backend Build & Test`, `Frontend Build & Audit`, `CodeQL (java-kotlin)`, `CodeQL (javascript-typescript)`).
* **Por qué importa esto:** El profesor revisará el anexo **"Reparto de trabajo por integrante (commits/PRs)"**, así que los 3 debemos tener actividad real en GitHub (PRs abiertos, commits propios y aprobaciones de revisión).

---

## 📋 División de tareas por integrante

### 👤 Integrante 1 (Sebastián) — Infraestructura, Pipelines y PRs V-01 / V-02
- [x] Creación del repositorio, `.gitignore` y `.env.example` limpios.
- [x] Workflows de CI/CD: `ci.yml`, `codeql.yml`, `deploy.yml`, `dependabot.yml` (con permisos mínimos y SHA pinning).
- [x] Hardening del repositorio: Code Security, Secret Scanning, Push Protection, Dependabot, 2FA, PAT Fine-Grained y Ruleset `Proteccion-main`.
- [x] Prueba de push directo rechazado a `main` (`GH013`).
- [x] Programación de las 5 ramas de mitigación (`fix/v01` a `fix/v05`) y rama de prueba de bloqueo (`test/prueba-bloqueo-ci`).
- [ ] Abrir PR de prueba de bloqueo (`test/prueba-bloqueo-ci`), tomar captura del bloqueo y cerrarlo sin mergear.
- [ ] Abrir PRs **V-01** (`fix/v01-sql-injection`) y **V-02** (`fix/v02-broken-access-control`).
- [ ] Revisar y aprobar los PRs que abran Integrante 2 e Integrante 3.

---

### 👤 Integrante 2 — Revisión de PRs, PRs V-03 / V-04, Aprobación de Despliegue y Evidencias Antes/Después

#### 1. Primer paso en GitHub (2 min)
- [ ] Aceptar la invitación de colaborador al repositorio `punto-venta-seguro` (revisar correo o notificaciones de GitHub).
- [ ] Verificar tener **2FA activo** en su cuenta de GitHub.

#### 2. Aprobar los PRs de Sebastián (obligatorio para poder mergear)
- [ ] Entrar a https://github.com/SebastianMorenoV/punto-venta-seguro/pulls
- [ ] Abrir el PR de **V-01** y el PR de **V-02** → pestaña **Files changed** → botón verde **Review changes** → marcar **Approve** → dejar un comentario técnico corto (ej. *"Verificadas consultas parametrizadas y pruebas JUnit en verde"*) → **Submit review**.

#### 3. Abrir tus 2 PRs de vulnerabilidades (V-03 y V-04) + 1 commit propio
- [ ] Abrir el PR de **V-03 (Cryptographic Failures)**:  
  👉 https://github.com/SebastianMorenoV/punto-venta-seguro/compare/main...fix/v03-cryptographic-failures?expand=1  
  *(Título sugerido: `fix(V-03): BCrypt hashing, ocultar passwords y enmascarar tarjetas PCI`)*
- [ ] Abrir el PR de **V-04 (SSRF)**:  
  👉 https://github.com/SebastianMorenoV/punto-venta-seguro/compare/main...fix/v04-ssrf-protection?expand=1  
  *(Título sugerido: `fix(V-04): mitigar SSRF con lista blanca HTTPS y bloqueo de IPs internas`)*
- [ ] **Commit propio en GitHub (para que salgan commits tuyos en el historial):**
  * Crea una rama desde la web de GitHub llamada `docs/actualizar-readme` y actualiza `README.md` documentando cómo arrancar el POS seguro (`.env`, roles `ROL_ADMIN`/`ROL_VENDEDOR`, CI y CodeQL).
  * Abre el PR hacia `main` para que Sebastián o Integrante 3 lo apruebe y mergee.

#### 4. Aprobación manual del entorno `production` (Bloque B - Despliegue)
- [ ] Cuando Sebastián ejecute el workflow **Actions → Deploy (Staging & Production) → Run workflow** eligiendo `production`, entrar a la corrida y aprobar el despliegue como **Required reviewer**.
- [ ] 📸 **Tomar captura** de la aprobación manual y del despliegue en verde.

#### 5. Capturas de explotación ANTES y DESPUÉS (Sección 2.6 del informe)
- [ ] Tomar/recolectar las capturas de:
  * **V-01 (SQLi):** Antes (alerta CodeQL / `curl` a `/api/usuarios/buscar` con `UNION SELECT`) vs. Después (`SqlInjectionMitigationTest` en verde + CodeQL limpio).
  * **V-02 (BAC):** Antes (`curl` sin sesión a `/api/diagnostico` y `/api/ventas/1/anular` devolviendo `200 OK`) vs. Después (`401 Unauthorized` / `AccessControlMitigationTest` en verde).
  * **V-03 (Crypto):** Antes (passwords/CVV visibles en JSON) vs. Después (`CryptographicMitigationTest` en verde).
  * **V-04 (SSRF):** Antes (alerta CodeQL `java/ssrf` / `curl` a `localhost:8080/api/salud`) vs. Después (`400 Bad Request` / `SsrfMitigationTest` en verde + CodeQL limpio).
  * **V-05 (Misconfig/Secretos):** Antes (error `GH013` de Push Protection / stack trace) vs. Después (`MisconfigurationMitigationTest` en verde).

---

### 👤 Integrante 3 — Revisión de PRs, PR V-05, `SECURITY.md`, Dependabot y Armado del Informe/Presentación

#### 1. Primer paso en GitHub (2 min)
- [ ] Aceptar la invitación de colaborador al repositorio `punto-venta-seguro`.
- [ ] Verificar tener **2FA activo** en su cuenta de GitHub.

#### 2. Aprobar PRs en GitHub (revisión de pares)
- [ ] Entrar a https://github.com/SebastianMorenoV/punto-venta-seguro/pulls
- [ ] Revisar y aprobar (**Files changed → Review changes → Approve**) los PRs de **V-03** y **V-04** (y el de `README.md` de Integrante 2).

#### 3. Abrir PR de V-05 + crear `SECURITY.md` (commit propio) + Dependabot
- [ ] Abrir el PR de **V-05 (Security Misconfiguration y Secretos)**:  
  👉 https://github.com/SebastianMorenoV/punto-venta-seguro/compare/main...fix/v05-misconfiguration-secrets?expand=1  
  *(Título sugerido: `fix(V-05): externalizar secretos, desactivar stack traces y endurecer cookies/Docker`)*
- [ ] **Commit propio en GitHub (sin necesidad de instalar nada, directo desde el navegador):**
  1. En el repo, clic en **Add file → Create new file**.
  2. Nombre del archivo: `SECURITY.md`.
  3. Escribir la política de seguridad del Punto de Venta (versiones soportadas, cómo reportar vulnerabilidades, política de cero secretos en el repositorio y uso de variables de entorno/bóveda).
  4. Al guardar, elegir **"Create a new branch for this commit and start a pull request"** (nombre de rama: `docs/security-policy`) y abrir el PR hacia `main` para que un compañero lo apruebe y mergee.
- [ ] **Revisar Dependabot (Bloque B):**
  * Ir a **Security → Dependabot** y a los PRs abiertos por `dependabot[bot]`.
  * 📸 Tomar captura de las alertas/PRs de Dependabot.
  * Revisar al menos **1 PR seguro de Dependabot** (por ejemplo actualización de `axios` o `react` que pase los 4 checks en verde), aprobarlo y mergearlo (evidencia del ciclo completo de dependencias).

#### 4. Integrar el Informe Final (Google Docs) y Presentación
- [ ] Confirmar cuáles fueron exactamente las **3 vulnerabilidades entregadas en el pentest de la UC2** y verificar que estén reflejadas en la **Sección 2.5 (Matriz de trazabilidad OWASP)** (y colocar `N/A` en las que no apliquen).
- [ ] Completar en el Google Doc los datos de **Portada** (grupo, nombres completos, matrículas, docente, fecha) y **Anexo A (Reparto de trabajo con números de PR reales)**.
- [ ] Pegar todas las capturas tomadas por el equipo en los espacios marcados `📸 [PEGAR CAPTURA: ...]` del borrador `INFORME_PROYECTO_FINAL.md`.
- [ ] Preparar una presentación breve (6–8 diapositivas) para exponer el miércoles 2 / lunes 7: arquitectura POS, las 5 vulnerabilidades (antes/después), Bloque A (Ruleset + PAT + push bloqueado), Bloque B (CI + CodeQL + Dependabot + prueba de bloqueo + deploy) y conclusiones.

---

## 🔄 Orden para mergear los 5 PRs sin errores
1. Primero mergear **`fix/v01-sql-injection`** (cuando tenga 1 aprobación + 4 checks verdes).
2. Al pasar a **`fix/v02`**, GitHub mostrará el botón **"Update branch"** (porque activamos *Require branches to be up to date*) → pulsar **Update branch**, esperar ~1 min a que los 4 checks vuelvan a verde y luego **Merge pull request**.
3. Repetir igual con **`fix/v03`**, **`fix/v04`** y **`fix/v05`** *(no habrá conflictos de merge porque cada rama modifica archivos independientes)*.
4. Al terminar los 5 merges, tomar la 📸 **captura final de Security → Code scanning (DESPUÉS del fix)** y **Actions en verde**.
