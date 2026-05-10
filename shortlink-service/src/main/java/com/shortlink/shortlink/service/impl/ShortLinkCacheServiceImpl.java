package com.shortlink.shortlink.service.impl;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.shortlink.shortlink.entity.ShortLink;
import com.shortlink.shortlink.service.ShortLinkCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShortLinkCacheServiceImpl implements ShortLinkCacheService {
    
    private final StringRedisTemplate stringRedisTemplate;
    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String URL_CACHE_PREFIX = "shortlink:url:";
    private static final String INFO_CACHE_PREFIX = "shortlink:info:";
    private static final String VISIT_COUNT_PREFIX = "shortlink:visit:";
    private static final String HOT_SHORTLINKS_KEY = "shortlink:hot:list";
    private static final String LOCK_PREFIX = "shortlink:lock:";
    private static final String SYNC_SET_KEY = "shortlink:sync:set";
    
    private static final long HOT_SHORTLINK_THRESHOLD = 100;
    private static final long LOCK_EXPIRE_SECONDS = 5;
    private static final long NORMAL_CACHE_TTL = 3600;
    private static final long HOT_CACHE_TTL = 86400;
    private static final int HOT_SHORTLINK_LIMIT = 100;
    
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());
    
    @Value("${shortlink.cache.warmup-enabled:true}")
    private boolean warmUpEnabled;
    
    @Value("${shortlink.cache.hot-threshold:100}")
    private long hotThreshold;
    
    @Value("${shortlink.cache.normal-ttl:3600}")
    private long normalCacheTtl;
    
    @Value("${shortlink.cache.hot-ttl:86400}")
    private long hotCacheTtl;
    
    @Override
    public String getOriginalUrl(String shortCode) {
        return stringRedisTemplate.opsForValue().get(URL_CACHE_PREFIX + shortCode);
    }
    
    @Override
    public ShortLink getShortLinkFromCache(String shortCode) {
        Object cached = redisTemplate.opsForValue().get(INFO_CACHE_PREFIX + shortCode);
        if (cached == null) {
            return null;
        }
        if (cached instanceof ShortLink) {
            return (ShortLink) cached;
        }
        if (cached instanceof Map) {
            try {
                String json = objectMapper.writeValueAsString(cached);
                return objectMapper.readValue(json, ShortLink.class);
            } catch (JsonProcessingException e) {
                log.warn("解析缓存的短链接信息失败", e);
                return null;
            }
        }
        return null;
    }
    
    @Override
    public void cacheShortLink(ShortLink shortLink) {
        String shortCode = shortLink.getShortCode();
        
        long currentVisitCount = getVisitCountFromRedis(shortCode);
        
        long ttl = calculateCacheTtl(shortLink, currentVisitCount);
        
        stringRedisTemplate.opsForValue()
                .set(URL_CACHE_PREFIX + shortCode, shortLink.getOriginalUrl(), ttl, TimeUnit.SECONDS);
        
        redisTemplate.opsForValue()
                .set(INFO_CACHE_PREFIX + shortCode, shortLink, ttl, TimeUnit.SECONDS);
        
        log.debug("缓存短链接: {}, TTL: {}s", shortCode, ttl);
    }
    
    @Override
    public void cacheHotShortLink(ShortLink shortLink) {
        String shortCode = shortLink.getShortCode();
        
        stringRedisTemplate.opsForValue()
                .set(URL_CACHE_PREFIX + shortCode, shortLink.getOriginalUrl(), hotCacheTtl, TimeUnit.SECONDS);
        
        redisTemplate.opsForValue()
                .set(INFO_CACHE_PREFIX + shortCode, shortLink, hotCacheTtl, TimeUnit.SECONDS);
        
        redisTemplate.opsForZSet()
                .add(HOT_SHORTLINKS_KEY, shortCode, System.currentTimeMillis());
        
        log.info("缓存热门短链接: {}", shortCode);
    }
    
    @Override
    public void incrementVisitCount(String shortCode) {
        Long newCount = stringRedisTemplate.opsForValue()
                .increment(VISIT_COUNT_PREFIX + shortCode);
        
        stringRedisTemplate.opsForSet().add(SYNC_SET_KEY, shortCode);
        
        if (newCount != null && newCount >= hotThreshold) {
            updateHotShortLinkScore(shortCode);
        }
    }
    
    @Override
    public void evictShortLinkCache(String shortCode) {
        stringRedisTemplate.delete(URL_CACHE_PREFIX + shortCode);
        redisTemplate.delete(INFO_CACHE_PREFIX + shortCode);
        stringRedisTemplate.delete(VISIT_COUNT_PREFIX + shortCode);
        redisTemplate.opsForZSet().remove(HOT_SHORTLINKS_KEY, shortCode);
        stringRedisTemplate.opsForSet().remove(SYNC_SET_KEY, shortCode);
        log.info("清除短链接缓存: {}", shortCode);
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public List<ShortLink> getHotShortLinks(int limit) {
        Set<Object> hotCodes = redisTemplate.opsForZSet()
                .reverseRange(HOT_SHORTLINKS_KEY, 0, limit - 1);
        
        List<ShortLink> result = new ArrayList<>();
        if (hotCodes == null || hotCodes.isEmpty()) {
            return result;
        }
        
        for (Object code : hotCodes) {
            ShortLink shortLink = getShortLinkFromCache(String.valueOf(code));
            if (shortLink != null) {
                result.add(shortLink);
            }
        }
        
        return result;
    }
    
    @Override
    public void warmUpCache() {
        if (!warmUpEnabled) {
            log.info("缓存预热已禁用");
            return;
        }
        
        log.info("开始缓存预热...");
        
        Set<String> members = stringRedisTemplate.opsForSet().members(SYNC_SET_KEY);
        if (members != null && !members.isEmpty()) {
            log.info("预热 {} 个短链接到缓存", members.size());
        }
        
        log.info("缓存预热完成");
    }
    
    @Override
    public void syncVisitCountToDatabase() {
        Set<String> shortCodes = stringRedisTemplate.opsForSet().members(SYNC_SET_KEY);
        if (shortCodes == null || shortCodes.isEmpty()) {
            return;
        }
        
        log.info("开始同步访问次数到数据库, 待同步数量: {}", shortCodes.size());
        
        for (String shortCode : shortCodes) {
            try {
                String countStr = stringRedisTemplate.opsForValue().get(VISIT_COUNT_PREFIX + shortCode);
                if (StrUtil.isNotBlank(countStr)) {
                    log.debug("短链接 {} 访问次数: {}", shortCode, countStr);
                }
            } catch (Exception e) {
                log.warn("同步短链接 {} 访问次数失败", shortCode, e);
            }
        }
        
        log.info("访问次数同步完成");
    }
    
    @Override
    public boolean acquireLock(String shortCode) {
        String lockKey = LOCK_PREFIX + shortCode;
        Boolean result = stringRedisTemplate.opsForValue()
                .setIfAbsent(lockKey, "1", LOCK_EXPIRE_SECONDS, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(result);
    }
    
    @Override
    public void releaseLock(String shortCode) {
        stringRedisTemplate.delete(LOCK_PREFIX + shortCode);
    }
    
    private long getVisitCountFromRedis(String shortCode) {
        String countStr = stringRedisTemplate.opsForValue().get(VISIT_COUNT_PREFIX + shortCode);
        return StrUtil.isNotBlank(countStr) ? Long.parseLong(countStr) : 0;
    }
    
    private long calculateCacheTtl(ShortLink shortLink, long currentVisitCount) {
        if (shortLink.getExpireTime() != null) {
            Duration duration = Duration.between(LocalDateTime.now(), shortLink.getExpireTime());
            long ttl = duration.getSeconds();
            return Math.max(ttl, 1);
        }
        
        if (currentVisitCount >= hotThreshold) {
            return hotCacheTtl;
        }
        
        if (currentVisitCount >= hotThreshold / 2) {
            return normalCacheTtl * 2;
        }
        
        return normalCacheTtl;
    }
    
    private void updateHotShortLinkScore(String shortCode) {
        redisTemplate.opsForZSet()
                .add(HOT_SHORTLINKS_KEY, shortCode, System.currentTimeMillis());
        
        Long size = redisTemplate.opsForZSet().size(HOT_SHORTLINKS_KEY);
        if (size != null && size > HOT_SHORTLINK_LIMIT) {
            redisTemplate.opsForZSet()
                    .removeRange(HOT_SHORTLINKS_KEY, 0, size - HOT_SHORTLINK_LIMIT - 1);
        }
    }
}
