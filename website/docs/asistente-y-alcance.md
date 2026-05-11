---
sidebar_position: 5
---

# Asistente: proyecto y guacamole

El comportamiento está acotado **a propósito**:

## Alcance permitido

1. **Proyecto agile (demo)**  
   Listar tareas, crear tareas, sprint, carga del equipo, ayuda según los parsers (`AgentOrchestrator`, `RuleBasedIntentParser`, opcionalmente `LlmIntentParser`).

2. **Guacamole**  
   Preguntas sobre **guacamole** (receta, ingredientes, etc.) cuando el mensaje menciona explícitamente *guacamole* / *guacamol* y el clasificador usa la intención `CHAT`.

## Fuera de alcance

Cualquier otro tema debe responder con un mensaje de **fuera de alcance** (intención `REFUSE` o equivalente en reglas).

:::info Sin LLM

Si `agent.ai.enabled=false` o no hay API key, solo aplican las **reglas** por texto. Para respuestas generadas sobre guacamole hace falta el modelo configurado.

:::

## APIs relevantes

| Ruta | Uso |
|------|-----|
| `GET /api/tasks` | Lista de tareas |
| `POST /api/tasks` | Crear tarea |
| `POST /api/assistant/chat` | Cuerpo JSON `{ "message": "..." }` → respuesta del orquestador |
