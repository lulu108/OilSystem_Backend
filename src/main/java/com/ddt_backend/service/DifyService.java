package com.ddt_backend.service;


import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

public interface DifyService {
    void streamChat(Integer accountId, String query, String botName, SseEmitter emitter);

    void streamChatWithImage(Integer accountId, String query, String botName, String imageUrl, SseEmitter emitter);

}
