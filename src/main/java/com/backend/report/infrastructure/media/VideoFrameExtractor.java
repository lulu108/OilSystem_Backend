package com.backend.report.infrastructure.media;

import jakarta.annotation.Resource;
import org.bytedeco.javacv.FFmpegFrameGrabber;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.springframework.beans.factory.annotation.Value;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 视频帧抽取工具（基于 JavaCV + FFmpeg）
 * 支持所有视频编码：H264/H265/MOV/AVI/MKV 等
 *
 * @author tyuou2
 */
public class VideoFrameExtractor {

    public static class FrameInfo {
        private final int frameId;
        private final int second;
        private final byte[] imageBytes;

        public FrameInfo(int frameId, int second, byte[] imageBytes) {
            this.frameId = frameId;
            this.second = second;
            this.imageBytes = imageBytes;
        }

        public int getFrameId() {
            return frameId;
        }

        public int getSecond() {
            return second;
        }

        public byte[] getImageBytes() {
            return imageBytes;
        }
    }

    private VideoFrameExtractor() {
    }

    static {
        if (!ImageIO.getImageWritersByFormatName("jpg").hasNext()) {
            throw new RuntimeException("当前环境不支持 JPEG 图像编码");
        }
    }

    // ====================== 对外接口完全不变 ======================
    public static List<FrameInfo> extractFrames(byte[] videoBytes, int intervalSeconds) {
        if (videoBytes == null || videoBytes.length == 0) {
            throw new RuntimeException("视频数据为空");
        }

        Path tempFile = null;
        try {
            tempFile = Files.createTempFile("detect-video-", ".mp4");
            Files.write(tempFile, videoBytes);
            return extractFrames(tempFile.toFile(), intervalSeconds);
        } catch (IOException e) {
            throw new RuntimeException("视频帧提取失败：临时文件处理异常", e);
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException e) {
                    System.err.println("警告：临时视频文件删除失败");
                }
            }
        }
    }

    // ====================== 核心：JavaCV + FFmpeg 实现 ======================
    public static List<FrameInfo> extractFrames(File videoFile, int intervalSeconds) {
        if (intervalSeconds <= 0) {
            intervalSeconds = 3;
        }

        List<FrameInfo> frames = new ArrayList<>();
        FFmpegFrameGrabber grabber = new FFmpegFrameGrabber(videoFile);
        Java2DFrameConverter converter = new Java2DFrameConverter();

        try {
            grabber.start();
            double fps = grabber.getFrameRate();
            double duration = grabber.getLengthInTime() / 1_000_000.0; // 微秒 → 秒
            int maxSecond = (int) Math.min(duration, 3600);

            int frameId = 1;
            for (int sec = 0; sec <= maxSecond; sec += intervalSeconds) {
                ByteArrayOutputStream output = null;

                try {
                    // 跳转到指定秒
                    long timestamp = (long) (sec * 1_000_000L);
                    grabber.setTimestamp(timestamp);

                    // 抓取图像帧（自动跳过音频帧）
                    Frame frame = grabber.grabImage();
                    if (frame == null || frame.image == null) {
                        System.out.println("提示：" + sec + " 秒无画面，已跳过");
                        continue;
                    }

                    // 转 BufferedImage
                    BufferedImage image = converter.getBufferedImage(frame);
                    if (image == null) continue;

                    // 转 JPG 字节
                    output = new ByteArrayOutputStream();
                    ImageIO.write(image, "jpg", output);
                    frames.add(new FrameInfo(frameId++, sec, output.toByteArray()));

                } catch (Exception e) {
                    System.err.println("警告：提取 " + sec + " 秒失败：" + e.getMessage());
                } finally {
                    if (output != null) {
                        try { output.close(); } catch (Exception ignored) {}
                    }
                }
            }

            if (frames.isEmpty()) {
                throw new RuntimeException("未提取到任何有效视频帧");
            }

            return frames;

        } catch (Exception e) {
            throw new RuntimeException("视频帧提取失败(JavaCV): " + e.getMessage(), e);
        } finally {
            // 安全关闭
            try {
                grabber.stop();
                grabber.close();
            } catch (Exception ignored) {}
        }
    }
}
