package com.shortlink.statistics.mq;

import cn.hutool.core.util.StrUtil;
import com.shortlink.common.mq.AccessLogMessage;
import com.shortlink.statistics.entity.AccessLog;
import com.shortlink.statistics.service.StatisticsService;
import com.shortlink.statistics.util.UserAgentParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccessLogBatchWriter {
    
    private final StatisticsService statisticsService;
    private final StringRedisTemplate redisTemplate;
    
    private static final String ACCESS_LOG_CACHE_KEY = "statistics:access:log:cache";
    private static final String DAILY_VISIT_KEY = "statistics:daily:visit:";
    private static final String DAILY_UV_KEY = "statistics:daily:uv:";
    private static final String SHORTLINK_VISIT_KEY = "statistics:shortlink:visit:";
    private static final String BROWSER_STATS_KEY = "statistics:browser:";
    private static final String OS_STATS_KEY = "statistics:os:";
    private static final String DEVICE_STATS_KEY = "statistics:device:";
    
    private final Queue<AccessLogMessage> messageQueue = new ConcurrentLinkedQueue<>();
    
    private static final int BATCH_SIZE = 500;
    private static final int FLUSH_INTERVAL_MS = 5000;
    
    private volatile long lastFlushTime = System.currentTimeMillis();
    
    public void addMessage(AccessLogMessage message) {
        messageQueue.offer(message);
        
        if (messageQueue.size() >= BATCH_SIZE || 
            System.currentTimeMillis() - lastFlushTime >= FLUSH_INTERVAL_MS) {
            flush();
        }
    }
    
    @Scheduled(fixedRate = 5000)
    public void scheduledFlush() {
        if (!messageQueue.isEmpty()) {
            flush();
        }
    }
    
    @Transactional
    public synchronized void flush() {
        if (messageQueue.isEmpty()) {
            return;
        }
        
        List<AccessLogMessage> batch = new ArrayList<>();
        AccessLogMessage message;
        while ((message = messageQueue.poll()) != null && batch.size() < BATCH_SIZE) {
            batch.add(message);
        }
        
        if (batch.isEmpty()) {
            return;
        }
        
        log.info("开始批量写入访问日志, 数量: {}", batch.size());
        
        try {
            List<AccessLog> accessLogs = new ArrayList<>(batch.size());
            LocalDate today = LocalDate.now();
            String dateStr = today.toString();
            
            Map<String, Integer> shortlinkStats = new HashMap<>();
            Map<String, Integer> browserStats = new HashMap<>();
            Map<String, Integer> osStats = new HashMap<>();
            Map<String, Integer> deviceStats = new HashMap<>();
            Set<String> uniqueIps = new HashSet<>();
            
            for (AccessLogMessage msg : batch) {
                AccessLog accessLog = convertToEntity(msg);
                accessLogs.add(accessLog);
                
                if (StrUtil.isNotBlank(msg.getShortCode())) {
                    shortlinkStats.merge(msg.getShortCode(), 1, Integer::sum);
                }
                
                if (StrUtil.isNotBlank(accessLog.getBrowser())) {
                    browserStats.merge(accessLog.getBrowser(), 1, Integer::sum);
                }
                
                if (StrUtil.isNotBlank(accessLog.getOs())) {
                    osStats.merge(accessLog.getOs(), 1, Integer::sum);
                }
                
                if (StrUtil.isNotBlank(accessLog.getDeviceType())) {
                    deviceStats.merge(accessLog.getDeviceType(), 1, Integer::sum);
                }
                
                if (StrUtil.isNotBlank(msg.getIpAddress())) {
                    uniqueIps.add(msg.getIpAddress());
                }
            }
            
            statisticsService.saveBatch(accessLogs);
            
            redisTemplate.opsForValue().increment(DAILY_VISIT_KEY + dateStr, batch.size());
            
            if (!uniqueIps.isEmpty()) {
                redisTemplate.opsForSet().add(DAILY_UV_KEY + dateStr, uniqueIps.toArray(new String[0]));
            }
            
            shortlinkStats.forEach((code, count) -> 
                    redisTemplate.opsForValue().increment(SHORTLINK_VISIT_KEY + code, count));
            
            browserStats.forEach((browser, count) -> 
                    redisTemplate.opsForHash().increment(BROWSER_STATS_KEY + dateStr, browser, count));
            
            osStats.forEach((os, count) -> 
                    redisTemplate.opsForHash().increment(OS_STATS_KEY + dateStr, os, count));
            
            deviceStats.forEach((device, count) -> 
                    redisTemplate.opsForHash().increment(DEVICE_STATS_KEY + dateStr, device, count));
            
            lastFlushTime = System.currentTimeMillis();
            log.info("批量写入访问日志完成, 数量: {}", accessLogs.size());
            
        } catch (Exception e) {
            log.error("批量写入访问日志失败", e);
            messageQueue.addAll(batch);
        }
    }
    
    private AccessLog convertToEntity(AccessLogMessage message) {
        AccessLog accessLog = new AccessLog();
        accessLog.setShortLinkId(message.getShortLinkId());
        accessLog.setShortCode(message.getShortCode());
        accessLog.setUserId(message.getUserId());
        accessLog.setIpAddress(message.getIpAddress());
        accessLog.setUserAgent(message.getUserAgent());
        accessLog.setReferer(message.getReferer());
        
        LocalDateTime timestamp = message.getTimestamp() != null ? 
                message.getTimestamp() : LocalDateTime.now();
        accessLog.setAccessTime(timestamp);
        accessLog.setAccessDate(timestamp.toLocalDate());
        
        if (StrUtil.isNotBlank(message.getUserAgent())) {
            UserAgentParser.ParsedUserAgent parsed = UserAgentParser.parse(message.getUserAgent());
            accessLog.setBrowser(parsed.getBrowser());
            accessLog.setBrowserVersion(parsed.getBrowserVersion());
            accessLog.setOs(parsed.getOs());
            accessLog.setDeviceType(parsed.getDeviceType());
        }
        
        return accessLog;
    }
}
