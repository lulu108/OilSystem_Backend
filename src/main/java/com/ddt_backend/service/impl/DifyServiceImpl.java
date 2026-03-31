package com.ddt_backend.service.impl;

import com.ddt_backend.service.DifyService;
import com.ddt_backend.utils.DifyClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.ddt_backend.mapper.ChatHistoryMapper;
import com.ddt_backend.entity.ChatHistory;


/**
 * Dify AI服务实现类
 *
 * @author tyuou2
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
public class DifyServiceImpl implements DifyService {

    private final DifyClient difyClient;
    private final ChatHistoryMapper chatHistoryMapper;


    @Override
    public void streamChat(Integer accountId, String query, String botName, SseEmitter emitter) {
        ChatHistory history = saveInitialHistory(accountId, botName, query, null);
        difyClient.sendChatMessageStream(query, botName, null, emitter,
                fullResponse -> updateHistoryResponse(history.getId(), fullResponse));
    }

    @Override
    public void streamChatWithImage(Integer accountId, String query, String botName, String imageUrl, SseEmitter emitter) {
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
        System.out.println(fullResponse);
        update.setResponse(fullResponse);
        chatHistoryMapper.updateById(update);
    }
}
