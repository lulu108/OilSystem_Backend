package com.ddt_backend.service;


import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

public interface DifyService {
    void streamChat(String query, String botName, SseEmitter emitter);
}
