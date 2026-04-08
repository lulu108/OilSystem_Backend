package com.backend.ai.application;

import com.backend.ai.domain.model.ChatHistory;
import com.backend.ai.infrastructure.dify.DifyClient;
import com.backend.ai.infrastructure.persistence.mapper.ChatHistoryMapper;
import com.backend.storage.application.ObjectStorageApplicationService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class ChatApplicationService {

    private final DifyClient difyClient;
    private final ChatHistoryMapper chatHistoryMapper;
    private final ObjectStorageApplicationService objectStorageApplicationService;

    public ChatApplicationService(DifyClient difyClient,
                                  ChatHistoryMapper chatHistoryMapper,
                                  ObjectStorageApplicationService objectStorageApplicationService) {
        this.difyClient = difyClient;
        this.chatHistoryMapper = chatHistoryMapper;
        this.objectStorageApplicationService = objectStorageApplicationService;
    }

    public void streamChat(Integer accountId, String query, String botName, SseEmitter emitter) {
        ChatHistory history = saveInitialHistory(accountId, botName, query, null);
        difyClient.sendChatMessageStream(query, botName, null, emitter,
                fullResponse -> updateHistoryResponse(history.getId(), fullResponse));
    }

    public void streamChatWithImage(Integer accountId, String query, String botName, MultipartFile image, SseEmitter emitter) {
        String imageUrl = objectStorageApplicationService.uploadImage(image);
        if (imageUrl != null && imageUrl.contains("?")) {
            imageUrl = imageUrl.substring(0, imageUrl.indexOf('?'));
        }
        ChatHistory history = saveInitialHistory(accountId, botName, query, imageUrl);
        difyClient.sendChatMessageStream(query, botName, imageUrl, emitter,
                fullResponse -> updateHistoryResponse(history.getId(), fullResponse));
    }

    private ChatHistory saveInitialHistory(Integer accountId, String botName, String query, String imageUrl) {
        ChatHistory history = ChatHistory.builder()
                .accountId(accountId)
                .botName(botName)
                .query(query)
                .imageUrl(imageUrl)
                .createTime(java.time.LocalDateTime.now())
                .build();
        chatHistoryMapper.insert(history);
        return history;
    }

    private void updateHistoryResponse(Long historyId, String fullResponse) {
        ChatHistory update = new ChatHistory();
        update.setId(historyId);
        update.setResponse(fullResponse);
        chatHistoryMapper.updateById(update);
    }
}
