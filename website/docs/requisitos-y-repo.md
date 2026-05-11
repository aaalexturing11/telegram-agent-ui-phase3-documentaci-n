---
sidebar_position: 2
---

# Requisitos y proyecto

## Qué necesitas

- **Java 17+** (el `pom.xml` del proyecto usa Java 17).
- **Maven** instalado (`mvn -v`).
- **Node.js 20+** solo si vas a editar esta documentación (`website/`).
- Cuenta en **Telegram** para crear un bot con [@BotFather](https://t.me/BotFather).
- (Opcional) API compatible **OpenAI** —por ejemplo **Groq** (`https://api.groq.com/openai/v1`)— si quieres el clasificador con LLM.

## Raíz del repositorio

Trabaja siempre desde la carpeta del proyecto Java (donde está `pom.xml`):

```bash
cd telegram-agent-ui-phase3
```

La aplicación Spring Boot vive ahí; la documentación que estás leyendo está en la subcarpeta `website/`.
