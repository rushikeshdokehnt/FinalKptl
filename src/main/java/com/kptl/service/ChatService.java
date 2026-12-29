package com.kptl.service;

import java.util.List;
import java.util.Map;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface ChatService {

    SseEmitter streamChat(Map<String, Object> request);

    List<Map<String, Object>> getSessions();

    List<Map<String, Object>> getSessionMessages(Long sessionId);

    Map<String, Object> renameSession(Long sessionId, String title);

    Map<String, Object> togglePinSession(Long sessionId);

    void deleteSession(Long sessionId);
}
