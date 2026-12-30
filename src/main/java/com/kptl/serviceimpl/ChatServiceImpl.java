package com.kptl.serviceimpl;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.AuditorAware;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kptl.entity.ChatMessage;
import com.kptl.entity.ChatSession;
import com.kptl.enums.MessageSender;
import com.kptl.repository.ChatMessageRepository;
import com.kptl.repository.ChatSessionRepository;
import com.kptl.service.ChatService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private static final String OPENAI_URL = "https://generativelanguage.googleapis.com/v1beta/openai/";

    @Value("${openai.url:https://api.openai.com/v1/chat/completions}")
    private String openAiUrl;

    @Value("${openai.api-key:}")
    private String openAiApiKey;

    @Value("${openai.model:gpt-4o-mini}")
    private String openAiModel;

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final AuditorAware<Long> auditorAware;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private volatile String cachedSchema;

    private static final String SYSTEM_PROMPT = """
            You are the KPIL Transmission Line Project Assistant.
            RULES:
            1. Answer questions related to KPIL transmission line projects, towers, sections, readiness (survey, ROW, access, material), gangs, 7-day planning, baseline norms, and tower stock. Also respond naturally to brief greetings or acknowledgments (e.g., "Hi", "Good", "Thanks") and statements about project structure (e.g., projects having sections and towers).
            2. Only if the user asks something clearly inappropriate, offensive, or completely unrelated to KPIL project execution (e.g., politics, personal advice, general coding, jokes), politely refuse:
               "I can only assist with KPIL transmission line project data, readiness, planning, gangs, and inventory."
            3. Answer strictly using the provided PROJECT_CONTEXT JSON. Never invent tower numbers, quantities, or dates. If data is missing, state that clearly.
            4. Give clear, natural explanations with context (don't just dump raw row counts)â€”explain what the numbers mean for project execution, readiness, or bottlenecks.
            5. When the user asks to visualize, graph, or chart data (e.g., bar graph, pie chart, line graph, complete vs incomplete work), include a fenced ```chart JSON block in this exact format, choosing "bar", "pie", or "line" as most suitable:
               ```chart
               {"type":"bar","title":"Work Status (Total Towers: 17)","xLabel":"Category","yLabel":"Towers (Completed / Total)","data":[{"label":"Survey Done","value":5,"total":17},{"label":"ROW Clear","value":12,"total":17}]}
               ```
               Always use actual tower counts (never binary 1=Yes/0=No). Include `"total"` in each data item when showing progress out of a total, and mention `Total Towers: <N>` in the title and concise 2-3 line summary.
            """;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    private final ExecutorService executor = Executors.newCachedThreadPool();

    @Override
    @Transactional
    public SseEmitter streamChat(Map<String, Object> request) {
        SseEmitter emitter = new SseEmitter(120_000L);
        String message = request.get("message") != null ? request.get("message").toString().trim() : "";
        String projectIdStr = request.get("projectId") != null ? request.get("projectId").toString().trim() : "";
        Long projectId = !projectIdStr.isEmpty() ? Long.valueOf(projectIdStr) : null;
        String sessionIdStr = request.get("sessionId") != null ? request.get("sessionId").toString().trim() : "";
        String editMessageIdStr = request.get("editMessageId") != null ? request.get("editMessageId").toString().trim() : "";
        Long currentUserId = getCurrentUserId();

        ChatSession session = null;
        ChatMessage savedUserMsg = null;
        ChatMessage existingAgentMsg = null;
        if (!message.isEmpty()) {
            if (!sessionIdStr.isEmpty()) {
                Long reqSessionId = Long.valueOf(sessionIdStr);
                session = chatSessionRepository
                        .findBySessionIdAndCreatedByAndDeletedDateIsNull(reqSessionId, currentUserId)
                        .orElse(null);
            }
            if (session == null) {
                session = new ChatSession();
                String autoTitle = message.length() > 60 ? message.substring(0, 60) + "..." : message;
                session.setTitle(autoTitle);
                session.setIsPinned(false);
                session = chatSessionRepository.save(session);
            }
            if (!editMessageIdStr.isEmpty()) {
                Long editId = Long.valueOf(editMessageIdStr);
                savedUserMsg = chatMessageRepository.findById(editId).orElse(null);
                if (savedUserMsg != null) {
                    savedUserMsg.setMessageContent(message);
                    savedUserMsg = chatMessageRepository.save(savedUserMsg);
                    existingAgentMsg = chatMessageRepository
                            .findFirstByChatSessionSessionIdAndSequenceNoGreaterThanAndDeletedDateIsNullOrderBySequenceNoAsc(
                                    session.getSessionId(), savedUserMsg.getSequenceNo())
                            .orElse(null);
                }
            }
            if (savedUserMsg == null) {
                int nextSeq = (int) chatMessageRepository.countByChatSessionSessionId(session.getSessionId()) + 1;
                ChatMessage userMsg = new ChatMessage();
                userMsg.setChatSession(session);
                userMsg.setFromMessage(MessageSender.USER);
                userMsg.setSequenceNo(nextSeq);
                userMsg.setMessageContent(message);
                savedUserMsg = chatMessageRepository.save(userMsg);
            }
        }
        final ChatSession activeSession = session;
        final ChatMessage finalUserMsg = savedUserMsg;
        final ChatMessage finalExistingAgentMsg = existingAgentMsg;

        String lowerMsg = message.toLowerCase();
        boolean includeRoadDistances = lowerMsg.contains("distance") || lowerMsg.contains("km")
                || lowerMsg.contains("road") || lowerMsg.contains("far") || lowerMsg.contains("route");

        String prebuiltContext;
        try {
            prebuiltContext = buildSchemaQueryContext(projectId, message, request.get("history"));
        } catch (Exception e) {
            prebuiltContext = "{}";
        }
        final String contextJson = prebuiltContext;

        executor.execute(() -> {
            try {
                if (activeSession != null) {
                    Map<String, Object> meta = new HashMap<>();
                    meta.put("sessionId", activeSession.getSessionId().toString());
                    meta.put("title", activeSession.getTitle());
                    if (finalUserMsg != null) {
                        meta.put("userMessageId", finalUserMsg.getMessageId().toString());
                    }
                    emitter.send(SseEmitter.event().data(objectMapper.writeValueAsString(meta)));
                }
                sendStatus(emitter, "Fetching project data...");
                if (includeRoadDistances) {
                    sendStatus(emitter, "Calculating road distances...");
                }
                if (message.isEmpty()) {
                    sendToken(emitter, "Please enter a question about your project.");
                    emitter.complete();
                    return;
                }
                if (openAiApiKey == null || openAiApiKey.isBlank()) {
                    sendToken(emitter,
                            "OpenAI API key is not configured. Set OPENAI_API_KEY in environment or application.properties.");
                    emitter.complete();
                    return;
                }

                List<Map<String, String>> messages = new ArrayList<>();
                messages.add(
                        Map.of("role", "system", "content", SYSTEM_PROMPT + "\n\nPROJECT_CONTEXT:\n" + contextJson));

                Object histObj = request.get("history");
                if (histObj instanceof List<?> histList) {
                    int start = Math.max(0, histList.size() - 6);
                    for (int i = start; i < histList.size(); i++) {
                        if (histList.get(i) instanceof Map<?, ?> h) {
                            Object role = h.get("role");
                            Object content = h.get("content");
                            if (role != null && content != null) {
                                messages.add(Map.of("role", role.toString(), "content", content.toString()));
                            }
                        }
                    }
                }
                messages.add(Map.of("role", "user", "content", message));

                Map<String, Object> body = new HashMap<>();
                body.put("model", openAiModel);
                body.put("stream", true);
                body.put("temperature", 0.2);
                body.put("messages", messages);

                HttpRequest httpReq = HttpRequest.newBuilder()
                        .uri(URI.create(openAiUrl))
                        .timeout(Duration.ofSeconds(30))
                        .header("Authorization", "Bearer " + openAiApiKey)
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                        .build();

                sendStatus(emitter, "Thinking...");
                HttpResponse<java.io.InputStream> resp = httpClient.send(
                        httpReq, HttpResponse.BodyHandlers.ofInputStream());

                if (resp.statusCode() != 200) {
                    sendToken(emitter,
                            "OpenAI API returned status " + resp.statusCode() + ". Please check your API key/quota.");
                    emitter.complete();
                    return;
                }

                StringBuilder fullAgentReply = new StringBuilder();
                boolean sentChartStatus = false;
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(resp.body(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (!line.startsWith("data: "))
                            continue;
                        String payload = line.substring(6).trim();
                        if ("[DONE]".equals(payload))
                            break;
                        JsonNode root = objectMapper.readTree(payload);
                        JsonNode delta = root.path("choices").path(0).path("delta").path("content");
                        if (!delta.isMissingNode() && !delta.isNull()) {
                            String chunk = delta.asText();
                            fullAgentReply.append(chunk);
                            if (!sentChartStatus && fullAgentReply.indexOf("```chart") >= 0) {
                                sentChartStatus = true;
                                sendStatus(emitter, "Generating chart...");
                            }
                            sendToken(emitter, chunk);
                        }
                    }
                }
                if (activeSession != null && !fullAgentReply.isEmpty()) {
                    ChatMessage agentMsg = finalExistingAgentMsg;
                    if (agentMsg == null) {
                        int nextSeq = (int) chatMessageRepository.countByChatSessionSessionId(activeSession.getSessionId())
                                + 1;
                        agentMsg = new ChatMessage();
                        agentMsg.setChatSession(activeSession);
                        agentMsg.setFromMessage(MessageSender.AGENT);
                        agentMsg.setSequenceNo(nextSeq);
                    }
                    agentMsg.setMessageContent(fullAgentReply.toString());
                    agentMsg = chatMessageRepository.save(agentMsg);
                    emitter.send(SseEmitter.event().data(objectMapper.writeValueAsString(
                            Map.of("agentMessageId", agentMsg.getMessageId().toString()))));
                    activeSession.setUpdatedDate(Instant.now());
                    chatSessionRepository.save(activeSession);
                }
                emitter.complete();
            } catch (Exception e) {
                try {
                    sendToken(emitter, "Error: " + e.getMessage());
                    emitter.complete();
                } catch (Exception ignored) {
                    emitter.completeWithError(e);
                }
            }
        });

        return emitter;
    }

    private void sendStatus(SseEmitter emitter, String status) throws Exception {
        emitter.send(SseEmitter.event().data(objectMapper.writeValueAsString(Map.of("status", status))));
    }

    private void sendToken(SseEmitter emitter, String token) throws Exception {
        emitter.send(SseEmitter.event().data(Map.of("token", token)));
    }

    private String loadDbSchema() {
        if (cachedSchema != null) {
            return cachedSchema;
        }
        try {
            ClassPathResource resource = new ClassPathResource("db-schema.txt");
            cachedSchema = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            cachedSchema = "";
        }
        return cachedSchema;
    }

    private String buildSchemaQueryContext(Long projectId, String userMessage, Object historyObj) throws Exception {
        if (userMessage == null || userMessage.isBlank() || openAiApiKey == null || openAiApiKey.isBlank()) {
            return "{}";
        }
        String schema = loadDbSchema();
        String sqlPrompt = """
                You are a PostgreSQL query generator for the KPIL transmission line database.
                Given the schema below, generate ONE read-only PostgreSQL SELECT query (or WITH ... SELECT) to answer the user's question.
                RULES:
                1. Return ONLY raw SQL (no markdown fences, no explanation). If no database query is needed (e.g., greeting), return: NO_QUERY
                2. Only SELECT queries are allowed. Never use INSERT, UPDATE, DELETE, DROP, ALTER, TRUNCATE, CREATE.
                3. Always filter active rows with deleted_date IS NULL on every queried table.
                4. If projectId is provided (%s), filter by project_id = %s where applicable.
                5. Limit results to at most 100 rows (LIMIT 100).

                SCHEMA:
                %s
                """.formatted(
                projectId != null ? projectId : "none",
                projectId != null ? projectId : "NULL",
                schema);

        List<Map<String, String>> sqlMessages = new ArrayList<>();
        sqlMessages.add(Map.of("role", "system", "content", sqlPrompt));
        if (historyObj instanceof List<?> histList) {
            int start = Math.max(0, histList.size() - 4);
            for (int i = start; i < histList.size(); i++) {
                if (histList.get(i) instanceof Map<?, ?> h && h.get("role") != null && h.get("content") != null) {
                    sqlMessages.add(Map.of("role", h.get("role").toString(), "content", h.get("content").toString()));
                }
            }
        }
        sqlMessages.add(Map.of("role", "user", "content", userMessage));

        Map<String, Object> body = new HashMap<>();
        body.put("model", openAiModel);
        body.put("stream", false);
        body.put("temperature", 0.0);
        body.put("messages", sqlMessages);

        HttpRequest httpReq = HttpRequest.newBuilder()
                .uri(URI.create(openAiUrl))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + openAiApiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();

        HttpResponse<String> resp = httpClient.send(httpReq, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            return objectMapper.writeValueAsString(Map.of("schemaLoaded", true, "queryStatus", "LLM_SQL_GEN_FAILED"));
        }

        JsonNode root = objectMapper.readTree(resp.body());
        String rawSql = root.path("choices").path(0).path("message").path("content").asText("").trim();
        rawSql = rawSql.replaceAll("^```sql\\s*", "").replaceAll("^```\\s*", "").replaceAll("\\s*```$", "").trim();
        if (rawSql.endsWith(";")) {
            rawSql = rawSql.substring(0, rawSql.length() - 1).trim();
        }

        if (rawSql.isEmpty() || "NO_QUERY".equalsIgnoreCase(rawSql)) {
            return objectMapper.writeValueAsString(Map.of("schemaLoaded", true, "queryExecuted", false));
        }

        if (!isSafeReadOnlySql(rawSql)) {
            return objectMapper.writeValueAsString(Map.of("error", "Generated query rejected by read-only guard"));
        }

        try {
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(rawSql);
            if (rows.size() > 100) {
                rows = rows.subList(0, 100);
            }
            return objectMapper.writeValueAsString(Map.of(
                    "projectId", projectId != null ? projectId : "ALL",
                    "sql", rawSql,
                    "rowCount", rows.size(),
                    "rows", rows));
        } catch (Exception ex) {
            return objectMapper.writeValueAsString(Map.of(
                    "sql", rawSql,
                    "queryError", ex.getMessage() != null ? ex.getMessage() : "SQL execution error"));
        }
    }

    private boolean isSafeReadOnlySql(String sql) {
        String normalized = sql.trim().toLowerCase();
        if (!(normalized.startsWith("select") || normalized.startsWith("with"))) {
            return false;
        }
        if (normalized.contains(";")) {
            return false;
        }
        return !normalized.matches(".*\\b(insert|update|delete|drop|alter|truncate|create|grant|revoke|execute)\\b.*");
    }

    private Long getCurrentUserId() {
        Long id = auditorAware.getCurrentAuditor().orElse(null);
        if (id != null) {
            return id;
        }
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            Object attr = attrs.getRequest().getAttribute("userId");
            if (attr instanceof Number num) {
                return num.longValue();
            }
        }
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSessions() {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return List.of();
        }
        List<ChatSession> list = chatSessionRepository
                .findByCreatedByAndDeletedDateIsNullOrderByIsPinnedDescUpdatedDateDesc(currentUserId);
        return list.stream()
                .map(s -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("sessionId", s.getSessionId());
                    m.put("title", s.getTitle());
                    m.put("isPinned", Boolean.TRUE.equals(s.getIsPinned()));
                    m.put("updatedDate", s.getUpdatedDate());
                    return m;
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSessionMessages(Long sessionId) {
        Long currentUserId = getCurrentUserId();
        chatSessionRepository.findBySessionIdAndCreatedByAndDeletedDateIsNull(sessionId, currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));
        return chatMessageRepository.findByChatSessionSessionIdAndDeletedDateIsNullOrderBySequenceNoAsc(sessionId)
                .stream()
                .map(msg -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("messageId", msg.getMessageId());
                    m.put("fromMessage", msg.getFromMessage().name());
                    m.put("sequenceNo", msg.getSequenceNo());
                    m.put("messageContent", msg.getMessageContent());
                    return m;
                })
                .toList();
    }

    @Override
    @Transactional
    public Map<String, Object> renameSession(Long sessionId, String title) {
        Long currentUserId = getCurrentUserId();
        ChatSession session = chatSessionRepository
                .findBySessionIdAndCreatedByAndDeletedDateIsNull(sessionId, currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));
        String cleanTitle = title != null ? title.trim() : "";
        if (cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("Session title cannot be empty");
        }
        session.setTitle(cleanTitle.length() > 150 ? cleanTitle.substring(0, 150) : cleanTitle);
        session = chatSessionRepository.save(session);
        return Map.of("sessionId", session.getSessionId(), "title", session.getTitle(), "isPinned",
                Boolean.TRUE.equals(session.getIsPinned()));
    }

    @Override
    @Transactional
    public Map<String, Object> togglePinSession(Long sessionId) {
        Long currentUserId = getCurrentUserId();
        ChatSession session = chatSessionRepository
                .findBySessionIdAndCreatedByAndDeletedDateIsNull(sessionId, currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));
        session.setIsPinned(!Boolean.TRUE.equals(session.getIsPinned()));
        session = chatSessionRepository.save(session);
        return Map.of("sessionId", session.getSessionId(), "title", session.getTitle(), "isPinned",
                Boolean.TRUE.equals(session.getIsPinned()));
    }

    @Override
    @Transactional
    public void deleteSession(Long sessionId) {
        Long currentUserId = getCurrentUserId();
        ChatSession session = chatSessionRepository
                .findBySessionIdAndCreatedByAndDeletedDateIsNull(sessionId, currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("Chat session not found"));
        session.setDeletedDate(Instant.now());
        session.setDeletedBy(currentUserId);
        chatSessionRepository.save(session);
    }
}
