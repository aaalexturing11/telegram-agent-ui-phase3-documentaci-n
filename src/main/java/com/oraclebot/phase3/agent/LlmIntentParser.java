package com.oraclebot.phase3.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oraclebot.phase3.config.AiProps;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class LlmIntentParser implements IntentParser {

    private static final Logger logger = LoggerFactory.getLogger(LlmIntentParser.class);

    private final AiProps aiProps;
    private final ObjectMapper objectMapper;
    private final RuleBasedIntentParser fallbackParser;

    public LlmIntentParser(AiProps aiProps, ObjectMapper objectMapper, RuleBasedIntentParser fallbackParser) {
        this.aiProps = aiProps;
        this.objectMapper = objectMapper;
        this.fallbackParser = fallbackParser;
    }

    @Override
    public ParsedIntent parse(String messageText) {
        if (!aiProps.isEnabled() || aiProps.getApiKey() == null || aiProps.getApiKey().isBlank()) {
            return fallbackParser.parse(messageText);
        }

        try {
            URI completionsUri = completionsUri();
            RestClient client = RestClient.builder()
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + aiProps.getApiKey())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

            String systemPrompt = """
                Eres un clasificador de intenciones para un asistente de gestion agile.
                Debes responder solo JSON valido, sin markdown ni texto fuera del JSON.
                Intenciones permitidas:
                HELP
                LIST_TASKS
                LIST_TASKS_BY_ASSIGNEE
                LIST_TASKS_BY_STATUS
                CREATE_TASK
                CURRENT_SPRINT_SUMMARY
                TEAM_LOAD_SUMMARY
                CHAT
                REFUSE
                UNKNOWN

                Alcance permitido:
                - Intenciones de proyecto: listar tareas, crear tareas, resumen de sprint, carga del equipo, ayuda.
                - CHAT: SOLO si el mensaje trata de guacamole (receta, ingredientes, variaciones, curiosidades del plato).
                  En CHAT rellena chatReply en español con la respuesta sobre guacamole.
                - REFUSE: cualquier tema que NO sea del proyecto NI sobre guacamole (otras recetas, chistes, noticias, codigo, etc.).

                No inventes intenciones de proyecto para temas ajenos: usa REFUSE.
                Devuelve JSON con:
                intent, assignee, status, title, storyPoints, sprintName, clarificationNeeded, clarificationQuestion, chatReply.
                Para REFUSE y para intenciones de proyecto, chatReply debe ser null o cadena vacia.
                Si falta informacion importante para una accion del proyecto, pide aclaracion (no uses REFUSE en ese caso).
                """;

            Map<String, Object> payload = Map.of(
                "model", aiProps.getModel(),
                "messages", List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", messageText)
                ),
                "temperature", 0
            );

            String responseBody = client.post()
                .uri(completionsUri)
                .body(payload)
                .retrieve()
                .body(String.class);

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isMissingNode() || content.asText().isBlank()) {
                return fallbackParser.parse(messageText);
            }

            String jsonPayload = extractJsonObject(content.asText());
            if (jsonPayload.isBlank()) {
                return fallbackParser.parse(messageText);
            }
            return objectMapper.readValue(jsonPayload, ParsedIntent.class);
        } catch (Exception ex) {
            logger.warn("Fallo el parser LLM. Uso fallback local.", ex);
            return fallbackParser.parse(messageText);
        }
    }

    /**
     * Algunos modelos envuelven el JSON en fences ```json ... ```; lo quitamos para poder deserializar.
     */
    static String extractJsonObject(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.trim();
        if (text.startsWith("```")) {
            int firstNl = text.indexOf('\n');
            if (firstNl > 0) {
                text = text.substring(firstNl + 1);
            }
            int fence = text.lastIndexOf("```");
            if (fence >= 0) {
                text = text.substring(0, fence);
            }
            text = text.trim();
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    /**
     * Si {@code agent.ai.base-url} queda vacío (p. ej. {@code AGENT_AI_BASE_URL=} en el entorno sobrescribe
     * el valor del properties), RestClient falla con "URI with undefined scheme" al usar solo {@code /chat/completions}.
     */
    private URI completionsUri() {
        String raw = aiProps.getBaseUrl();
        if (raw != null) {
            raw = raw.trim().replaceAll("\\s+", "");
        }
        if (raw == null || raw.isEmpty()) {
            String key = aiProps.getApiKey();
            if (key != null && key.startsWith("gsk_")) {
                logger.warn(
                    "agent.ai.base-url vacio; usando https://api.groq.com/openai/v1 (clave tipo Groq). "
                        + "Define agent.ai.base-url o quita AGENT_AI_BASE_URL vacia del entorno."
                );
                raw = "https://api.groq.com/openai/v1";
            } else {
                logger.warn(
                    "agent.ai.base-url vacio; usando https://api.openai.com/v1. "
                        + "Revisa que AGENT_AI_BASE_URL no este definida vacia en tu shell."
                );
                raw = "https://api.openai.com/v1";
            }
        }
        while (raw.endsWith("/")) {
            raw = raw.substring(0, raw.length() - 1);
        }
        return URI.create(raw + "/chat/completions");
    }
}

