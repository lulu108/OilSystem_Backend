package com.backend.service;


import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface DifyService {
    void streamChat(Integer accountId, String query, String botName, SseEmitter emitter);

    void streamChatWithImage(Integer accountId, String query, String botName, String imageUrl, SseEmitter emitter);

}
