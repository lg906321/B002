package com.shortlink.shortlink.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shortlink.shortlink.entity.ShortLink;
import com.shortlink.shortlink.service.ShortLinkCacheService;
import com.shortlink.shortlink.service.ShortLinkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheWarmUpRunner implements ApplicationRunner {
    
    private final ShortLinkCacheService shortLinkCacheService;
    private final ShortLinkService shortLinkService;
    
    @Value("${shortlink.cache.warmup-enabled:true}")
    private boolean warmUpEnabled;
    
    @Value("${shortlink.cache.warmup-hot-count:100}")
    private int warmUpHotCount;
    
    @Value("${shortlink.cache.warmup-days:30}")
    private int warmUpDays;
    
    @Override
    public void run(ApplicationArguments args) {
        if (!warmUpEnabled) {
            log.info("缓存预热已禁用");
            return;
        }
        
        log.info("开始执行缓存预热...");
        
        try {
            warmUpHotShortLinks();
            warmUpRecentShortLinks();
            log.info("缓存预热完成");
        } catch (Exception e) {
            log.error("缓存预热失败", e);
        }
    }
    
    private void warmUpHotShortLinks() {
        log.info("预热热门短链接...");
        
        LambdaQueryWrapper<ShortLink> wrapper = new LambdaQueryWrapper<ShortLink>()
                .eq(ShortLink::getDeleted, 0)
                .gt(ShortLink::getVisitCount, 0)
                .orderByDesc(ShortLink::getVisitCount)
                .last("LIMIT " + warmUpHotCount);
        
        List<ShortLink> hotShortLinks = shortLinkService.list(wrapper);
        
        if (hotShortLinks.isEmpty()) {
            log.info("没有需要预热的热门短链接");
            return;
        }
        
        for (ShortLink shortLink : hotShortLinks) {
            if (shortLink.getExpireTime() != null && shortLink.getExpireTime().isBefore(LocalDateTime.now())) {
                continue;
            }
            shortLinkCacheService.cacheHotShortLink(shortLink);
        }
        
        log.info("预热热门短链接完成, 数量: {}", hotShortLinks.size());
    }
    
    private void warmUpRecentShortLinks() {
        log.info("预热近期创建的短链接...");
        
        LocalDateTime threshold = LocalDateTime.now().minusDays(warmUpDays);
        
        LambdaQueryWrapper<ShortLink> wrapper = new LambdaQueryWrapper<ShortLink>()
                .eq(ShortLink::getDeleted, 0)
                .gt(ShortLink::getCreateTime, threshold)
                .orderByDesc(ShortLink::getCreateTime)
                .last("LIMIT 500");
        
        List<ShortLink> recentShortLinks = shortLinkService.list(wrapper);
        
        if (recentShortLinks.isEmpty()) {
            log.info("没有需要预热的近期短链接");
            return;
        }
        
        int cachedCount = 0;
        for (ShortLink shortLink : recentShortLinks) {
            if (shortLink.getExpireTime() != null && shortLink.getExpireTime().isBefore(LocalDateTime.now())) {
                continue;
            }
            shortLinkCacheService.cacheShortLink(shortLink);
            cachedCount++;
        }
        
        log.info("预热近期短链接完成, 数量: {}", cachedCount);
    }
}
