package com.backend.controller;

import com.backend.service.DifyService;
import com.backend.service.MinioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;


/**
 * Dify AI 控制类
 *
 * @author tyuou2
 */
@RestController
@RequestMapping("/dify")
@RequiredArgsConstructor
@Tag(name = "Dify AI", description = "Dify AI相关接口")
public class DifyController {

    private final DifyService difyService;
    private final MinioService minioService;

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@RequestParam String query,
                                 @RequestParam String bot,
                                 @RequestParam(required = false) Integer accountId) {
        SseEmitter emitter = new SseEmitter(0L);
        emitter.onTimeout(emitter::complete);
        emitter.onError(e -> emitter.complete());

        difyService.streamChat(accountId, query, bot, emitter);

        return emitter;
    }

    @PostMapping(value = "/chat/image/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatImageStream(@RequestParam String query,
                                      @RequestParam String bot,
                                      @RequestParam("image") MultipartFile image,
                                      @RequestParam(required = false) Integer accountId) {
        String imageUrl = minioService.uploadImage(image);

        if (imageUrl != null && imageUrl.contains("?")) {
            imageUrl = imageUrl.substring(0, imageUrl.indexOf("?"));
        }
        SseEmitter emitter = new SseEmitter(0L);
        emitter.onTimeout(emitter::complete);
        emitter.onError(e -> emitter.complete());

        difyService.streamChatWithImage(accountId, query, bot, imageUrl, emitter);

        return emitter;
    }

}
