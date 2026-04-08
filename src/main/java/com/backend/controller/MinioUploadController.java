package com.backend.controller;

import com.backend.commom.Result;
import com.backend.entity.vo.request.UploadPresignRequest;
import com.backend.entity.vo.response.UploadPresignItemResponse;
import com.backend.storage.application.UploadPresignApplicationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/minio")
@Tag(name = "MinIO上传", description = "MinIO预签名上传接口")
public class MinioUploadController {

    private final UploadPresignApplicationService uploadPresignApplicationService;

    @PostMapping("/presigned-put")
    public Result<List<UploadPresignItemResponse>> createPresignedPutUrls(@RequestBody UploadPresignRequest request) {
        String validationMessage = uploadPresignApplicationService.validate(request);
        if (validationMessage != null) {
            return Result.fail(400, validationMessage);
        }
        return Result.success(uploadPresignApplicationService.createPresignedPutUrls(request));
    }
}
