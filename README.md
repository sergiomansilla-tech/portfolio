# Portfolio profesional de Sergio Mansilla

Portfolio con asistente conversacional. Los datos se leen de Cloud Firestore **solo a través del backend Java**; el navegador nunca se conecta a Firebase ni a xAI.

## Arquitectura

```
Navegador (HTML/CSS/JS vanilla)
   └─ fetch same-origin ─▶ Servlets Jakarta 6 (controller)
                              └─▶ Servicios ─▶ Repositorios ─▶ Firebase Admin SDK ─▶ Cloud Firestore
Chat:  chat.js ─▶ POST /api/agente/chat ─▶ AgenteChatController ─▶ AgenteService
          ├─ KnowledgeService (contexto autorizado desde Firestore, cache 5 min)
          ├─ ConfiguracionService (ajustes de cofiguracion/agente_ia)
          └─ GrokClient (java.net.http) ─▶ https://api.x.ai/v1/chat/completions
```

Java 17 · Jakarta Servlets 6 · Tomcat 10.1 · Maven · Firebase Admin 9.2 · Gson. Sin Spring/React/Node.

## Requisitos (Windows 11 + PowerShell 5.1)

- JDK 17 o superior (Temurin recomendado). Verificar: `java -version`.
- Credencial de cuenta de servicio de Firebase **fuera del repo**.
- Para el chat: cuenta xAI con API key y un modelo disponible.
- Tomcat 10.1 y Maven: `scripts\setup-tools.ps1` los descarga a `.tools\` (ignorado por Git, verifica SHA-512).

## Variables de entorno

| Variable | Obligatoria | Descripción |
|---|---|---|
| `GOOGLE_APPLICATION_CREDENTIALS` | Sí | Ruta al JSON de Firebase, p. ej. `C:\Users\<usuario>\.secrets\serviceAccountKey.json` |
| `XAI_API_KEY` | Para el chat | API key de xAI (se crea en `https://grok.com/dashboard/api-keys` o `https://console.x.ai`). Nunca va al frontend ni al repo |
| `XAI_MODEL` | Opcional (chat) | ID de modelo xAI. Por defecto **`grok-4.3`** (alternativa flagship: `grok-4.7`). Listar modelos habilitados: `scripts\list-xai-models.ps1` |
| `AGENT_SIMULATED_MODE` | Solo pruebas locales | `true` activa `SimulatedLlmClient` cuando falta `XAI_API_KEY`, marcando las respuestas como simuladas. **Nunca activar en producción** (si existe `XAI_API_KEY`, siempre prevalece Grok real) |

Definirlas solo en la sesión actual:

```powershell
$env:GOOGLE_APPLICATION_CREDENTIALS = "C:\Users\<usuario>\.secrets\serviceAccountKey.json"
$env:XAI_API_KEY = Read-Host "XAI_API_KEY"      # se escribe en la consola, no queda en archivos
# Opcional (si querés cambiar grok-4.3 por otro modelo de tu cuenta):
powershell -ExecutionPolicy Bypass -File scripts\list-xai-models.ps1
$env:XAI_MODEL = "grok-4.3"
```

Persistentes (usuario actual; reabrir PowerShell después): `[Environment]::SetEnvironmentVariable("XAI_MODEL","grok-4.3","User")`. Ver `.env.example` (solo placeholders; Tomcat no lo lee).

## Ejecución local (Windows 11 + PowerShell 5.1)

1. **Servicios necesarios:** No requiere base de datos local; el backend se conecta por HTTPS a Cloud Firestore y a `https://api.x.ai`. El único proceso local es Apache Tomcat 10.1 escuchando en el puerto `8080`.
2. **Variables de entorno:** Definir `GOOGLE_APPLICATION_CREDENTIALS` y (para el chat) `XAI_API_KEY` (opcionalmente `XAI_MODEL`, por defecto `grok-4.3`).
3. **Instalar herramientas (una sola vez):**
   ```powershell
   cd C:\Users\<usuario>\Desktop\Portfolio
   powershell -ExecutionPolicy Bypass -File scripts\setup-tools.ps1
   ```
4. **Compilar, generar el WAR, desplegar e iniciar Tomcat:**
   ```powershell
   # Modo real (requiere XAI_API_KEY para el chat; sin ella responde HTTP 503 controlado):
   powershell -ExecutionPolicy Bypass -File scripts\start-local.ps1

   # Modo simulado local (sin API Key de xAI, para probar la UI del chat sin cargos):
   powershell -ExecutionPolicy Bypass -File scripts\start-local.ps1 -SimulatedMode
   ```
   El script valida requisitos, ejecuta `mvn clean package` (`backend\target\portfolio.war`), copia el WAR a `.tools\apache-tomcat-10.1.62\webapps\portfolio.war` e inicia `startup.bat` esperando a que `/api/perfil` responda `HTTP 200`.
5. **URL para abrir en el navegador:** **http://localhost:8080/portfolio/**
6. **Comprobar Firestore, endpoints y chat desde consola:**
   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts\check-local.ps1
   # En modo simulado local:
   powershell -ExecutionPolicy Bypass -File scripts\check-local.ps1 -ModoSimulado
   # Con XAI_API_KEY configurada, para validar respuestas reales del modelo:
   powershell -ExecutionPolicy Bypass -File scripts\check-local.ps1 -ConversacionReal
   ```
7. **Probar el chat en la UI:** Abrir el botón flotante inferior derecho, hacer clic en una sugerencia (p. ej. *"¿Quién es Sergio Mansilla?"*) o enviar preguntas con Enter, probar el botón de nueva conversación y cerrar con Escape.
8. **Identificar errores:** Revisar `.tools\apache-tomcat-10.1.62\logs\catalina.*.log` y `localhost.*.log`, además de la consola/red de DevTools (`F12`).
9. **Detener el servidor:**
   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts\stop-local.ps1
   ```

Las variables se leen al iniciar Tomcat: si las cambiás, detené y volvé a iniciar.

## Compilación y pruebas

```powershell
cd backend
mvn clean test       # pruebas unitarias (sin red, sin consumir xAI)
mvn clean package    # genera backend\target\portfolio.war
```

## Endpoints

| Método | Ruta | Respuestas |
|---|---|---|
| GET | `/api/perfil`, `/api/proyectos`, `/api/experiencias`, `/api/formacion`, `/api/conocimientos`, `/api/preguntas-frecuentes` | 200 / 404 / 500 |
| GET | `/api/configuracion/agente` | 200 (claves públicas de `cofiguracion/agente_ia`) |
| POST | `/api/agente/chat` | 200, 400, 413, 415, 429, 502, 503, 504 |

Chat: `{"mensaje":"...","sesionId":"opcional","historial":[{"rol":"user|assistant","contenido":"..."}]}` → `{"ok":true,"data":{"respuesta":"...","sesionId":"..."}}`.
Límites: mensaje 800 caracteres, historial 10 mensajes (2000 c/u), cuerpo 16 KB, 10 solicitudes/min por IP, 4 consultas simultáneas, timeouts 10 s conexión / 45 s lectura. Si hay un proxy inverso delante, el límite por IP usa `getRemoteAddr()`; configurar el proxy para pasar la IP real antes de publicar.

## Firestore

- Colecciones públicas usadas: `perfil/principal`, `proyectos`, `experiencias/ceramica-sp`, `formacion/analisis-de-sistemas`, `conocimientos` (solo `visible != false`).
- Configuración del agente: **`cofiguracion/agente_ia`** (la colección conserva una errata histórica, sin segunda "n"; no se renombró). Se usan `activo`, `temperatura`, `maxTokens`, `permitirConsultas*`, `mostrarFuentes`. `instrucciones`, `nombre`, `subtitulo` y `mensajeBienvenida` están vacíos en Firestore: el prompt base está en código y la bienvenida por defecto en `chat.js`.
- `conocimiento_ia` (`visible=false`) **no** se usa. No se guardan conversaciones. No hay escrituras desde el chat.

## xAI

Documentación oficial (`docs.x.ai`): endpoint `POST https://api.x.ai/v1/chat/completions`, autenticación `Authorization: Bearer <XAI_API_KEY>`, formato de mensajes compatible con OpenAI. Tras el retiro del 15/05/2026 de `grok-4-fast`, `grok-4-1-fast` y `grok-4-0709`, se seleccionó **`grok-4.3`** como modelo por defecto (modelo activo, eficiente y multimodal; alternativa flagship configurable mediante `XAI_MODEL`: `grok-4.7`). El parámetro de tope de tokens usado es `max_completion_tokens`.
**Imágenes:** no implementado en el chat (la especificación previa del portfolio no lo requería y no se simula). Aunque `grok-4.3` soporta entrada de imágenes mediante bloques `image_url`, habilitarlo requeriría agregar selector de archivos en `chat.js`, límite de tamaño, validación de firma/MIME real y construcción multimodal en `GrokClient`.

## Seguridad

- Secretos solo en variables de entorno; `.gitignore` excluye `.env*`, `*adminsdk*.json`, `serviceAccount*.json`, `.tools/`, `*.war` y `target/`.
- El WAR solo incluye `*.html`, `frontend/` y `config/`. Verificar: `jar tf backend\target\portfolio.war | Select-String "json|secret|key"`.
- Respuestas de error genéricas, sin stack traces. Sin CORS habilitado (mismo origen).
- Prompt de sistema con reglas anti-inyección; el historial del cliente solo admite roles `user`/`assistant`.
- Si existe en la raíz un `*-firebase-adminsdk-*.json` viejo, está ignorado por Git pero **conviene borrarlo** (clave comprometida ya rotada).

## Solución de errores comunes

| Síntoma | Causa / solución |
|---|---|
| `start-local` dice que falta Tomcat/Maven | Ejecutar `scripts\setup-tools.ps1` |
| `/api/*` responde 500 | Revisar `GOOGLE_APPLICATION_CREDENTIALS` y `logs\localhost.*.log` |
| Chat responde 503 "no está configurado" | Falta `XAI_API_KEY` (o `XAI_MODEL` quedó en blanco inválido); definirla y reiniciar Tomcat |
| Chat responde 502 | Clave inválida, modelo inexistente o error del proveedor (ver logs: solo código HTTP) |
| Chat responde 504 | El proveedor tardó más de 45 s |
| Chat responde 429 | Límite de frecuencia/concurrencia |
| Puerto 8080 ocupado | `scripts\stop-local.ps1` o cerrar el proceso que lo usa |
