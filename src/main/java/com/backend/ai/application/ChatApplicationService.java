package com.backend.ai.application;

import com.backend.ai.domain.model.ChatHistory;
import com.backend.ai.domain.repository.ChatHistoryRepository;
import com.backend.ai.domain.service.AiChatClient;
import com.backend.storage.application.ObjectStorageApplicationService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class ChatApplicationService {

    private final AiChatClient aiChatClient;
    private final ChatHistoryRepository chatHistoryRepository;
    private final ObjectStorageApplicationService objectStorageApplicationService;

    public ChatApplicationService(AiChatClient aiChatClient,
                                  ChatHistoryRepository chatHistoryRepository,
                                  ObjectStorageApplicationService objectStorageApplicationService) {
        this.aiChatClient = aiChatClient;
        this.chatHistoryRepository = chatHistoryRepository;
        this.objectStorageApplicationService = objectStorageApplicationService;
    }

    public void streamChat(Integer accountId, String query, String botName, SseEmitter emitter) {
        ChatHistory history = saveInitialHistory(accountId, botName, query, null);
        aiChatClient.sendChatMessageStream(query, botName, null, emitter,
                fullResponse -> chatHistoryRepository.updateResponse(history.getId(), fullResponse));
    }

    public void streamChatWithImage(Integer accountId, String query, String botName, MultipartFile image, SseEmitter emitter) {
        String imageUrl = objectStorageApplicationService.uploadImage(image);
        if (imageUrl != null && imageUrl.contains("?")) {
            imageUrl = imageUrl.substring(0, imageUrl.indexOf('?'));
        }
        ChatHistory history = saveInitialHistory(accountId, botName, query, imageUrl);
        aiChatClient.sendChatMessageStream(query, botName, imageUrl, emitter,
                fullResponse -> chatHistoryRepository.updateResponse(history.getId(), fullResponse));
    }

    private ChatHistory saveInitialHistory(Integer accountId, String botName, String query, String imageUrl) {
        ChatHistory history = ChatHistory.builder()
                .accountId(accountId)
                .botName(botName)
                .query(query)
                .imageUrl(imageUrl)
                .createTime(java.time.LocalDateTime.now())
                .build();
        chatHistoryRepository.save(history);
        return history;
    }
}
