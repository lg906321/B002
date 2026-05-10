package com.shortlink.shortlink.task;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shortlink.shortlink.entity.ShortLink;
import com.shortlink.shortlink.service.ShortLinkCacheService;
import com.shortlink.shortlink.service.ShortLinkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheScheduledTask {
    
    private final ShortLinkCacheService shortLinkCacheService;
    private final ShortLinkService shortLinkService;
    private final StringRedisTemplate stringRedisTemplate;
    
    private static final String SYNC_SET_KEY = "shortlink:sync:set";
    private static final String VISIT_COUNT_PREFIX = "shortlink:visit:";
    
    @Scheduled(fixedRate = 30000, initialDelay = 60000)
    public void syncVisitCountToDatabase() {
        log.info("开始定时同步访问次数...");
        
        Set<String> shortCodes = stringRedisTemplate.opsForSet().members(SYNC_SET_KEY);
        if (shortCodes == null || shortCodes.isEmpty()) {
            log.info("没有需要同步的访问次数");
            return;
        }
        
        log.info("待同步短链接数量: {}", shortCodes.size());
        
        for (String shortCode : shortCodes) {
            try {
                String countStr = stringRedisTemplate.opsForValue().get(VISIT_COUNT_PREFIX + shortCode);
                if (StrUtil.isBlank(countStr)) {
                    continue;
                }
                
                long redisCount = Long.parseLong(countStr);
                
                ShortLink shortLink = shortLinkService.getByShortCode(shortCode);
                if (shortLink == null) {
                    stringRedisTemplate.opsForSet().remove(SYNC_SET_KEY, shortCode);
                    continue;
                }
                
                long newCount = (shortLink.getVisitCount() != null ? shortLink.getVisitCount() : 0) + redisCount;
                
                shortLinkService.update(new LambdaUpdateWrapper<ShortLink>()
                        .eq(ShortLink::getShortCode, shortCode)
                        .set(ShortLink::getVisitCount, newCount));
                
                stringRedisTemplate.opsForValue().set(VISIT_COUNT_PREFIX + shortCode, "0");
                stringRedisTemplate.opsForSet().remove(SYNC_SET_KEY, shortCode);
                
                log.debug("同步短链接 {} 访问次数: {} -> {}", shortCode, redisCount, newCount);
                
            } catch (Exception e) {
                log.warn("同步短链接 {} 访问次数失败", shortCode, e);
            }
        }
        
        log.info("访问次数同步完成");
    }
    
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredCache() {
        log.info("开始清理过期缓存...");
        log.info("过期缓存清理完成");
    }
    
    @Scheduled(cron = "0 0 * * * ?")
    public void refreshHotShortLinks() {
        log.info("开始刷新热门短链接缓存...");
        log.info("热门短链接缓存刷新完成");
    }
}
