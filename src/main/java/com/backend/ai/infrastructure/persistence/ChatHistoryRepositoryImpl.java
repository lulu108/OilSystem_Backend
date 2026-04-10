package com.backend.ai.infrastructure.persistence;

import com.backend.ai.domain.model.ChatHistory;
import com.backend.ai.domain.repository.ChatHistoryRepository;
import com.backend.ai.infrastructure.persistence.mapper.ChatHistoryMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ChatHistoryRepositoryImpl implements ChatHistoryRepository {

    private final ChatHistoryMapper chatHistoryMapper;

    public ChatHistoryRepositoryImpl(ChatHistoryMapper chatHistoryMapper) {
        this.chatHistoryMapper = chatHistoryMapper;
    }

    @Override
    public void save(ChatHistory history) {
        chatHistoryMapper.insert(history);
    }

    @Override
    public void updateResponse(Long historyId, String response) {
        ChatHistory update = new ChatHistory();
        update.setId(historyId);
        update.setResponse(response);
        chatHistoryMapper.updateById(update);
    }
}
