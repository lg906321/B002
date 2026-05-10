package com.shortlink.shortlink.service;

import com.shortlink.shortlink.entity.ShortLink;

import java.util.List;

public interface ShortLinkCacheService {
    
    String getOriginalUrl(String shortCode);
    
    ShortLink getShortLinkFromCache(String shortCode);
    
    void cacheShortLink(ShortLink shortLink);
    
    void cacheHotShortLink(ShortLink shortLink);
    
    void incrementVisitCount(String shortCode);
    
    void evictShortLinkCache(String shortCode);
    
    List<ShortLink> getHotShortLinks(int limit);
    
    void warmUpCache();
    
    void syncVisitCountToDatabase();
    
    boolean acquireLock(String shortCode);
    
    void releaseLock(String shortCode);
}
