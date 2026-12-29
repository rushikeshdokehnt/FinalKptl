package com.kptl.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kptl.entity.ChatSession;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    List<ChatSession> findByCreatedByAndDeletedDateIsNullOrderByIsPinnedDescUpdatedDateDesc(Long createdBy);

    List<ChatSession> findByDeletedDateIsNullOrderByIsPinnedDescUpdatedDateDesc();

    Optional<ChatSession> findBySessionIdAndCreatedByAndDeletedDateIsNull(Long sessionId, Long createdBy);

    Optional<ChatSession> findBySessionIdAndDeletedDateIsNull(Long sessionId);
}
