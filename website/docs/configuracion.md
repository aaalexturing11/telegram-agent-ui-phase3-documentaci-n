---
sidebar_position: 3
---

# Configuración

## Archivo de propiedades

No subas credenciales al repositorio. Copia la plantilla:

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

Edita `application.properties` o define las mismas variables en **mayúsculas** en tu entorno (`TELEGRAM_BOT_TOKEN`, `AGENT_AI_API_KEY`, etc.).

### Telegram

- `telegram.bot.name`: nombre de tu bot.
- `telegram.bot.token`: token que te da BotFather.

### Puerto HTTP

Por defecto el ejemplo usa **`8081`** para no chocar con otros servicios en `8080`:

```properties
server.port=8081
```

### IA (opcional)

Si activas el LLM:

```properties
agent.ai.enabled=true
agent.ai.base-url=https://api.groq.com/openai/v1
agent.ai.api-key=TU_CLAVE
agent.ai.model=llama-3.1-8b-instant
```

:::caution Variable `AGENT_AI_BASE_URL` vacía

Si en la terminal tienes `export AGENT_AI_BASE_URL=` (vacío), **pisa** el valor del archivo y puede romper las llamadas HTTP. Usa `unset AGENT_AI_BASE_URL` o define una URL completa con `https://`.

:::
