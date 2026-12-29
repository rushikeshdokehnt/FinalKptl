package com.kptl.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kptl.entity.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByChatSessionSessionIdAndDeletedDateIsNullOrderBySequenceNoAsc(Long sessionId);

    Optional<ChatMessage> findFirstByChatSessionSessionIdAndSequenceNoGreaterThanAndDeletedDateIsNullOrderBySequenceNoAsc(
            Long sessionId, Integer sequenceNo);

    long countByChatSessionSessionId(Long sessionId);
}
