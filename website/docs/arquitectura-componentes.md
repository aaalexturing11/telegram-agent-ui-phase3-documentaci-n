---
sidebar_position: 2
---

# Vista de componentes (C4 nivel 3)

Dentro del **contenedor** «aplicación Spring Boot», estos son los **componentes** principales y sus dependencias. Equivale al diagrama **C3 / component view** descrito en el repositorio (`architecture-c4/03-component.md`).

:::info Nivel C4

- **Contexto (C1)** y **contenedores (C2)**: quién usa el sistema y bloques como «backend», «UI estática», APIs externas.
- **Componentes (C3)** —esta página—: clases/paquetes **dentro** del backend y cómo se llaman entre sí.

:::

## Diagrama de componentes

```mermaid
flowchart TB
    app[TelegramAgentUiPhase3Application]
    tgBot[TelegramAgentBot]
    taskCtrl[TaskController]
    assistCtrl[AssistantController]
    orch[AgentOrchestrator]
    llm[LlmIntentParser]
    rule[RuleBasedIntentParser]
    ws[[ProjectWorkspaceService]]
    mem[InMemoryProjectWorkspaceService]
    web[Static Web UI]
    taskDto[CreateTaskRequest]
    chatReq[ChatRequest]
    chatRes[ChatResponse]
    tg[Telegram Bot API]
    llmApi[API LLM]

    app --> tgBot
    app --> taskCtrl
    app --> assistCtrl
    tgBot --> orch
    tgBot --> tg
    taskCtrl --> ws
    taskCtrl --> taskDto
    assistCtrl --> orch
    assistCtrl --> chatReq
    assistCtrl --> chatRes
    orch --> llm
    orch --> ws
    llm --> rule
    llm --> llmApi
    ws --> mem
    web --> taskCtrl
    web --> assistCtrl
```

## Rol de cada pieza (resumen)

| Componente | Rol |
|------------|-----|
| `TelegramAgentUiPhase3Application` | Arranque Spring; registra configuración (`BotProps`, `AiProps`). |
| `TelegramAgentBot` | Canal Telegram: recibe texto y delega en `AgentOrchestrator`. |
| `TaskController` | REST de tareas (`GET`/`POST` `/api/tasks`). |
| `AssistantController` | REST del chat (`POST` `/api/assistant/chat`). |
| `AgentOrchestrator` | Interpreta mensajes, ejecuta acciones del dominio y devuelve texto. |
| `LlmIntentParser` | Llama a la API tipo OpenAI y mapea a `ParsedIntent`. |
| `RuleBasedIntentParser` | Fallback local con reglas y regex. |
| `ProjectWorkspaceService` | Contrato del dominio (tareas, sprint, carga). |
| `InMemoryProjectWorkspaceService` | Implementación en memoria compartida por todos los canales. |
| UI estática (`index.html`, `app.js`, `styles.css`) | Llama a los controladores por HTTP; mismo origen que Spring. |

## Flujo por canal (recordatorio)

**Telegram:** `TelegramAgentBot` → `AgentOrchestrator` → respuesta al usuario vía API de Telegram.

**Chat web:** `app.js` → `AssistantController` → `AgentOrchestrator` → JSON al navegador.

**Tareas web:** `app.js` → `TaskController` → `ProjectWorkspaceService` → lista o alta de tareas.

La fuente canónica en el repo sigue siendo **`architecture-c4/03-component.md`** si necesitas el texto largo o futuras actualizaciones.
