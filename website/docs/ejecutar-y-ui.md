---
sidebar_position: 4
---

# Ejecutar y abrir la UI

## Arrancar Spring Boot

En la raíz del proyecto:

```bash
mvn spring-boot:run
```

Espera el log de que Tomcat ha arrancado (por ejemplo en el puerto **8081**).

## Abrir la aplicación web

En el navegador:

```text
http://localhost:8081
```

(Ajusta el puerto si cambiaste `server.port`.)

Verás:

1. **Tareas**: formulario para crear tareas y lista en memoria (demo).
2. **Asistente**: chat que llama a `POST /api/assistant/chat` y muestra la respuesta con animación de escritura.

## Telegram

Con el proceso anterior en marcha, escribe a tu bot en la app de Telegram: usa el mismo `AgentOrchestrator` que el chat web.
