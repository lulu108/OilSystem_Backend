package com.backend.ai.domain.repository;

import com.backend.ai.domain.model.ChatHistory;

public interface ChatHistoryRepository {

    void save(ChatHistory history);

    void updateResponse(Long historyId, String response);
}
