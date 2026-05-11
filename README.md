# Telegram Agent UI Phase 3

Tercera variante del ejemplo didactico.

Esta version toma como base el sistema agentico de `telegram-agent-phase2` y agrega una interfaz web para:

- gestionar tareas desde navegador
- consultar el sistema desde un panel de chat
- reutilizar el mismo asistente que responde en Telegram

## Objetivo

Mostrar una evolucion completa:

1. bot con comandos
2. bot agente con lenguaje natural
3. sistema multicanal: Telegram + UI web + asistente web

## Canales incluidos

- Telegram: mensajes al bot
- Web UI: lista y alta de tareas
- Web Chat: asistente que consulta y actua sobre el sistema

## Arquitectura

- `bot/TelegramAgentBot.java`: canal Telegram
- `agent/AgentOrchestrator.java`: cerebro del asistente
- `service/InMemoryProjectWorkspaceService.java`: dominio demo
- `controller/TaskController.java`: API REST de tareas
- `controller/AssistantController.java`: API REST del chat
- `src/main/resources/static/index.html`: UI web
- `src/main/resources/static/app.js`: frontend de tareas y chat
- `src/main/resources/static/styles.css`: estilos

## Que demuestra

- un mismo orquestador puede servir a multiples interfaces
- Telegram no tiene que ser el unico canal del bot
- la UI web y el bot pueden compartir servicios y reglas

## Ajustes realizados y su proposito

### Asistente y parser con LLM

- **Intencion `CHAT` y campo `chatReply`**: el prompt del `LlmIntentParser` clasifica tambien mensajes que no son del dominio agile (charla, recetas, meta-instrucciones). El `AgentOrchestrator` devuelve `chatReply` cuando el intent es `CHAT`, en lugar de caer siempre en UNKNOWN y el mensaje generico de “no entendi”.
- **`extractJsonObject`**: algunos modelos devuelven el JSON rodeado de markdown (fences con etiqueta json u otro texto alrededor). Se normaliza el texto antes de deserializar a `ParsedIntent` para no forzar el fallback por reglas por un detalle de formato.
- **`effectiveBaseUrl()`**: si `agent.ai.base-url` queda vacio (por ejemplo porque una variable de entorno `AGENT_AI_BASE_URL=` vacia pisa el valor del `application.properties`), `RestClient` fallaba con “URI with undefined scheme”. Se normaliza la URL base y, si falta, se infiere Groq cuando la clave empieza por `gsk_`, u OpenAI por defecto en otros casos, ademas de un warning en log.

**Proposito**: que el chat web y Telegram puedan responder conversacion general cuando el LLM esta activo, y que la integracion con APIs tipo OpenAI/Groq sea mas robusta frente a respuestas mal formateadas o configuracion de URL vacia.

### Interfaz web (`static/`)

- **Diseno simple**: fondo gris claro, tarjetas blancas, bordes finos, tipografia `system-ui` sin cargar fuentes externas.
- **Un acento de color** en botones principales; chat con area de mensajes legible y burbujas diferenciadas (usuario vs asistente) sin gradientes ni adornos llamativos.

**Proposito**: una UI clara para demo o clase, que se perciba como herramienta interna y no como landing “generica con IA”, manteniendo los mismos `id` y flujo de `app.js`.

### Configuracion y puerto

- El proyecto usa **`server.port=8081`** por defecto en `application.properties` para no chocar con otros servicios que suelen usar **8080**. Si necesitas otro puerto, cambia esa propiedad.

**Proposito**: poder tener Spring y otro proceso (por ejemplo un tunel en 8080) al mismo tiempo sin conflicto.

### Propiedades de aplicacion

- **`application.properties.example`**: plantilla versionada con variables `${...}` y valores por defecto seguros (sin tokens ni API keys).
- **`.gitignore`**: ignora `src/main/resources/application.properties` para que cada quien copie el ejemplo y rellene credenciales sin arriesgar un commit accidental.

**Proposito**: mismo flujo que muchos proyectos open source: clonar, copiar el example a `application.properties`, ejecutar.

## Configuracion

La plantilla versionada es `src/main/resources/application.properties.example` (sin credenciales). Copiala a `application.properties` y rellena valores o usa variables de entorno como indica el ejemplo. Ese archivo local esta en `.gitignore` para no subir tokens ni API keys al repositorio.

Entrar al proyecto:

```bash
cd telegram-agent-ui-phase3
```

Copiar propiedades:

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Editar `application.properties` (o exportar las mismas variables en mayusculas). Minimo para el bot:

```properties
server.port=8081
telegram.bot.name=MiOraclePlannerBot
telegram.bot.token=TU_TOKEN
```

Opcional para parser con LLM (por ejemplo Groq: `agent.ai.base-url=https://api.groq.com/openai/v1` y un modelo compatible):

```properties
agent.ai.enabled=true
agent.ai.base-url=https://api.openai.com/v1
agent.ai.api-key=TU_API_KEY
agent.ai.model=gpt-4o-mini
```

## Ejecutar localmente

```bash
mvn spring-boot:run
```

## Probar

- UI web: por defecto [http://localhost:8081](http://localhost:8081) (ajusta el puerto si cambiaste `server.port`)
- Telegram: escribir al bot

## Documentacion con Docusaurus

Sitio de documentacion en la carpeta `website/` (guia en español: configuracion, ejecucion, asistente y Docusaurus mismo).

```bash
cd website
npm install
npm start
```

Abre [http://localhost:3000](http://localhost:3000). Build de produccion: `npm run build` (salida en `website/build/`).

Los diagramas en la guía usan **Mermaid** (` ```mermaid ` en Markdown); ya está el tema `@docusaurus/theme-mermaid` en `website/package.json`.

## Flujo recomendado en clase

1. crear tareas desde la UI
2. consultarlas desde el chat web
3. consultarlas tambien desde Telegram
4. explicar que ambos canales usan el mismo `AgentOrchestrator`

## Siguiente evolucion

Reemplazar la implementacion en memoria por una capa real conectada al backend y la base de datos del proyecto.

