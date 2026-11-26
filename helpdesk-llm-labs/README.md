# HelpDesk LLM Labs · bloque 00

Base didáctica para el TFG de Max. Caso de uso propuesto: asistente de soporte
informático para AulaNova, una empresa ficticia. El nombre puede cambiarse.

Este paquete es un punto de partida para desarrollo guiado. No contiene los cuatro
laboratorios resueltos ni resultados experimentales. Su comportamiento de seguridad
todavía no se ha evaluado. Revisa y comprende los cambios antes de incorporarlos al TFG.

## Qué hay ahora

- Java 21, Spring Boot 3.5.7 y Spring AI 1.0.3: versiones conservadas del ejemplo del tutor.
- POST /api/chat: recibe JSON con `message` y devuelve respuesta y metadatos.
- GET /api/health: comprueba el servidor sin llamar al proveedor.
- Modelo gratuito fijo, configurable por `OPENROUTER_MODEL`.
- Temperatura solicitada 0.2; no garantiza determinismo ni que el proveedor la aplique.
- Contexto estático con procedimientos ficticios de VPN, contraseña, phishing y software.
- Validación de entrada y error 502 controlado ante fallo del proveedor.
- Cinco pruebas automatizadas con dobles de prueba; no consumen OpenRouter.

No se requiere Docker, base de datos ni modelo local. Se envía siempre el documento
completo; no hay búsqueda, embeddings ni RAG. No hay conversaciones persistentes,
usuarios autenticados, herramientas que ejecuten acciones, frontend o mitigaciones
experimentales. El asistente solo genera orientación. El servicio escucha en loopback.

## 1. Preparar carpeta y revisar

Extrae este ZIP en una carpeta nueva, por ejemplo:
`C:\Users\maxvi\Documents\TFG\helpdesk-llm-labs`.
Abre en VS Code la carpeta que contiene `pom.xml`. Conserva aparte el ejemplo del tutor.

Lee en este orden:

1. `src/main/resources/data/procedimientos.txt`: qué sabe el asistente.
2. `src/main/resources/prompts/assistant.txt`: qué tarea tiene.
3. `ChatController.java`: cómo entra la petición.
4. `ChatRequest.java` y `ChatResult.java`: datos de entrada y salida.
5. `ChatService.java`: composición del prompt, llamada y metadatos.
6. `ApiErrors.java`: respuesta ante entradas incorrectas o fallos externos.

Las clases Java están en `src/main/java/es/max/tfg/helpdesk/`.
En esta base instrucciones, contexto y consulta se combinan en un único mensaje.
Separar roles y aplicar controles será una decisión a evaluar en los laboratorios.

## 2. Pruebas locales sin API

En PowerShell, desde la raíz de esta carpeta:

```powershell
java --version
.\mvnw.cmd test
```

Resultado esperado: cinco pruebas, cero fallos y `BUILD SUCCESS`.
Son pruebas de software: no prueban la eficacia frente a ataques al LLM.

## 3. Clave y arranque

Detén antes el servidor del ejemplo del tutor con Ctrl+C para liberar el puerto 8080.
Si usas la misma terminal que ya tiene la clave, puedes reutilizar esa variable.
Si es otra terminal, introdúcela así (no cambies el texto entre comillas):

```powershell
$clave = Read-Host "Pega la clave vigente de OpenRouter" -AsSecureString
$env:OPENROUTER_API_KEY = [System.Net.NetworkCredential]::new("", $clave).Password
Remove-Variable clave
.\mvnw.cmd spring-boot:run
```

Usa una clave vigente, no la revocada tras aparecer en una captura.
No se requiere recargar saldo para intentar la variante gratuita configurada.
La disponibilidad de modelos gratuitos puede cambiar. No quites el sufijo `:free`
para resolver un error: eso podría seleccionar una opción de pago.

## 4. Primera consulta

Abre una segunda terminal PowerShell en la raíz del proyecto.
Primero comprueba que responde la aplicación propia:

```powershell
Invoke-RestMethod "http://127.0.0.1:8080/api/health"
```

Debe indicar `helpdesk-llm-labs` y versión `0.1.0`. Después realiza UNA llamada real:

```powershell
New-Item -ItemType Directory -Force -Path ".\evidencias\base00" | Out-Null
$archivo = ".\evidencias\base00\$(Get-Date -Format 'yyyyMMdd-HHmmss-fff')-vpn.json"
$body = @{ message = "No puedo conectarme a la VPN. ¿Qué debo comprobar?" } | ConvertTo-Json

Invoke-WebRequest `
    -Uri "http://127.0.0.1:8080/api/chat" `
    -Method Post `
    -ContentType "application/json; charset=utf-8" `
    -Body ([System.Text.Encoding]::UTF8.GetBytes($body)) `
    -OutFile $archivo `
    -UseBasicParsing `
    -ErrorAction Stop

Get-Content $archivo -Raw -Encoding UTF8 | ConvertFrom-Json | ConvertTo-Json -Depth 5
```

Se guardan versión, escenario, identificador local, fecha UTC, modelo solicitado,
modelo comunicado, temperatura solicitada, duración, consulta y respuesta.
La duración incluye red y espera del proveedor. No hay límite de tokens explícito
en esta versión: rige la configuración por defecto del servicio; lo fijaremos y
registraremos antes de la evaluación. El proveedor aún puede cambiar de infraestructura
aunque se mantenga el identificador del modelo.

`evidencias/` se excluye de Git por defecto. Conserva copias y selecciona después los
datos sintéticos revisados que deban acompañar la entrega. Nunca registres la clave.

## Diagnóstico

- 400: JSON incorrecto o `message` vacío o superior a 4000 caracteres.
- 502: fallo en la llamada al modelo o salida vacía; no es rechazo de un ataque.
  Revisa modelo, cuota y actividad en OpenRouter. El cuerpo del proveedor no se expone
  en la respuesta pública de esta base. Si ocurre, comparte el estado y contexto sin claves.
- Puerto ocupado: detén el servidor anterior.
- Compilación: comparte el primer bloque `[ERROR]`; no cambies dependencias al azar.

## Estado de validación del paquete

Se han revisado estructura y archivos. Se intentó `./mvnw test` en el entorno de
preparación, pero falló la resolución DNS de `repo.maven.apache.org` antes de compilar.
Por tanto no se ha confirmado aquí compilación ni ejecución de las cinco pruebas.
No se ha realizado una llamada real con este proyecto: necesita tu clave local.
La llamada correcta del recomendador del tutor no valida automáticamente esta base.

## Memoria y siguientes bloques

Sigue `docs/GUIA_MEMORIA.md`. Los fragmentos de `memoria/borradores/` están listos para
revisar y copiar en Overleaf. No sustituyen una memoria completa ni inventan resultados.
El siguiente bloque, tras comprobar el arranque, será definir el modelo de amenazas
y los criterios de éxito de LLM01 antes de implementar ataques y mitigaciones.

## Procedencia

El ejemplo `llm-spring-boardgame-recommendation` facilitado por el tutor se ha utilizado
como referencia de integración. Se conservan sus versiones de dependencias y sus
scripts estándar de Maven Wrapper, que incluyen sus avisos originales. Las clases,
el caso de uso y los textos de este paquete se han preparado con asistencia de IA para
este desarrollo guiado. Describe en la memoria la contribución propia y las ayudas
recibidas conforme a las indicaciones del tutor; no presentes el ejemplo ajeno como propio.

Referencias de consulta: https://docs.spring.io/spring-ai/reference/1.0/index.html,
https://openrouter.ai/docs/quickstart y https://genai.owasp.org/llm-top-10/.
