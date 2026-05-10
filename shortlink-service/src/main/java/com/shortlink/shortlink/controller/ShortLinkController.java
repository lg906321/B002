package com.shortlink.shortlink.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shortlink.common.mq.AccessLogMessage;
import com.shortlink.common.result.Result;
import com.shortlink.shortlink.dto.CreateShortLinkDTO;
import com.shortlink.shortlink.entity.ShortLink;
import com.shortlink.shortlink.mq.AccessLogProducer;
import com.shortlink.shortlink.service.ShortLinkService;
import com.shortlink.shortlink.vo.ShortLinkVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Slf4j
@Tag(name = "短链接管理", description = "短链接的创建、删除、查询等接口")
@RestController
@RequestMapping("/api/shortlink")
@RequiredArgsConstructor
public class ShortLinkController {
    
    private final ShortLinkService shortLinkService;
    private final AccessLogProducer accessLogProducer;
    
    @Operation(summary = "创建短链接")
    @PostMapping
    public Result<ShortLinkVO> create(@Valid @RequestBody CreateShortLinkDTO dto) {
        return Result.success(shortLinkService.createShortLink(dto));
    }
    
    @Operation(summary = "删除短链接")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        shortLinkService.deleteShortLink(id);
        return Result.success();
    }
    
    @Operation(summary = "查询短链接列表")
    @GetMapping("/list")
    public Result<IPage<ShortLinkVO>> list(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size) {
        return Result.success(shortLinkService.listShortLinks(page, size));
    }
    
    @Operation(summary = "短链接跳转")
    @GetMapping("/{shortCode}")
    public Result<String> redirect(@PathVariable String shortCode, HttpServletRequest request) {
        ShortLink shortLink = shortLinkService.getOriginalUrlWithInfo(shortCode);
        
        sendAccessLogToMQ(shortLink, request);
        
        return Result.success(shortLink.getOriginalUrl());
    }
    
    private void sendAccessLogToMQ(ShortLink shortLink, HttpServletRequest request) {
        try {
            AccessLogMessage message = AccessLogMessage.builder()
                    .shortLinkId(shortLink.getId())
                    .shortCode(shortLink.getShortCode())
                    .userId(parseUserId(request.getHeader("X-User-Id")))
                    .ipAddress(getClientIp(request))
                    .userAgent(request.getHeader("User-Agent"))
                    .referer(request.getHeader("Referer"))
                    .timestamp(LocalDateTime.now())
                    .build();
            
            accessLogProducer.sendAccessLog(message);
        } catch (Exception e) {
            log.warn("发送访问日志消息失败", e);
        }
    }
    
    private Long parseUserId(String userIdStr) {
        if (StrUtil.isBlank(userIdStr)) {
            return null;
        }
        try {
            return Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
