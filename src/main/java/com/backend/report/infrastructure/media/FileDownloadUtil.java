package com.backend.report.infrastructure.media;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class FileDownloadUtil {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    private FileDownloadUtil() {
    }

    public static byte[] downloadAsBytes(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMinutes(2))
                    .GET()
                    .build();
            HttpResponse<byte[]> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() >= 400) {
                throw new RuntimeException("文件下载失败: " + response.statusCode());
            }
            System.out.println("Downloaded file size: " + response.body().length + " bytes");
            return response.body();
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("文件下载失败", e);
        }
    }

    public static String downloadAsString(String url) {
        byte[] data = downloadAsBytes(url);
        System.out.println("Downloaded file size: " + data.length + " bytes");
        return new String(data, StandardCharsets.UTF_8);
    }
}
