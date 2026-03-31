package com.ddt_backend.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.ddt_backend.service.DifyService;
import com.ddt_backend.utils.DifyClient;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DifyServiceImpl implements DifyService {

    private final DifyClient difyClient;
    private final ObjectMapper objectMapper = new ObjectMapper();


    @Override
    public void streamChat(String query, String botName, SseEmitter emitter) {
        difyClient.sendChatMessageStream(query, botName, emitter);
    }
}
