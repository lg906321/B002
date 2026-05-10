package com.shortlink.shortlink.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shortlink.common.context.UserContext;
import com.shortlink.common.exception.BusinessException;
import com.shortlink.common.result.ResultCode;
import com.shortlink.common.util.ShortCodeUtil;
import com.shortlink.shortlink.dto.CreateShortLinkDTO;
import com.shortlink.shortlink.entity.ShortLink;
import com.shortlink.shortlink.mapper.ShortLinkMapper;
import com.shortlink.shortlink.service.ShortLinkCacheService;
import com.shortlink.shortlink.service.ShortLinkService;
import com.shortlink.shortlink.vo.ShortLinkVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShortLinkServiceImpl extends ServiceImpl<ShortLinkMapper, ShortLink> implements ShortLinkService {
    
    private final ShortLinkCacheService shortLinkCacheService;
    
    @Override
    public ShortLinkVO createShortLink(CreateShortLinkDTO dto) {
        Long userId = UserContext.getUserId();
        
        String shortCode;
        if (StrUtil.isNotBlank(dto.getCustomCode())) {
            shortCode = dto.getCustomCode();
            if (getByShortCode(shortCode) != null) {
                throw new BusinessException(ResultCode.SHORTLINK_CODE_EXIST);
            }
        } else {
            do {
                shortCode = ShortCodeUtil.generate();
            } while (getByShortCode(shortCode) != null);
        }
        
        ShortLink shortLink = new ShortLink();
        shortLink.setUserId(userId);
        shortLink.setOriginalUrl(dto.getOriginalUrl());
        shortLink.setShortCode(shortCode);
        shortLink.setShortUrl(buildShortUrl(shortCode));
        shortLink.setTitle(dto.getTitle());
        shortLink.setDescription(dto.getDescription());
        shortLink.setVisitCount(0L);
        shortLink.setExpireTime(dto.getExpireTime());
        shortLink.setCreateTime(LocalDateTime.now());
        shortLink.setUpdateTime(LocalDateTime.now());
        shortLink.setDeleted(0);
        save(shortLink);
        
        shortLinkCacheService.cacheShortLink(shortLink);
        
        return toVO(shortLink);
    }
    
    @Override
    public ShortLink getOriginalUrlWithInfo(String shortCode) {
        String cachedUrl = shortLinkCacheService.getOriginalUrl(shortCode);
        
        if (cachedUrl != null) {
            shortLinkCacheService.incrementVisitCount(shortCode);
            ShortLink cached = shortLinkCacheService.getShortLinkFromCache(shortCode);
            if (cached != null) {
                return cached;
            }
            ShortLink result = new ShortLink();
            result.setShortCode(shortCode);
            result.setOriginalUrl(cachedUrl);
            return result;
        }
        
        boolean locked = shortLinkCacheService.acquireLock(shortCode);
        if (!locked) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return getOriginalUrlWithInfo(shortCode);
        }
        
        try {
            cachedUrl = shortLinkCacheService.getOriginalUrl(shortCode);
            if (cachedUrl != null) {
                shortLinkCacheService.incrementVisitCount(shortCode);
                ShortLink cached = shortLinkCacheService.getShortLinkFromCache(shortCode);
                if (cached != null) {
                    return cached;
                }
                ShortLink result = new ShortLink();
                result.setShortCode(shortCode);
                result.setOriginalUrl(cachedUrl);
                return result;
            }
            
            ShortLink shortLink = getByShortCode(shortCode);
            if (shortLink == null) {
                throw new BusinessException(ResultCode.SHORTLINK_NOT_EXIST);
            }
            if (shortLink.getExpireTime() != null && shortLink.getExpireTime().isBefore(LocalDateTime.now())) {
                throw new BusinessException(ResultCode.SHORTLINK_EXPIRED);
            }
            
            shortLinkCacheService.cacheShortLink(shortLink);
            shortLinkCacheService.incrementVisitCount(shortCode);
            
            return shortLink;
            
        } finally {
            shortLinkCacheService.releaseLock(shortCode);
        }
    }
    
    @Override
    public void deleteShortLink(Long id) {
        Long userId = UserContext.getUserId();
        ShortLink shortLink = getById(id);
        if (shortLink == null || !shortLink.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.SHORTLINK_NOT_EXIST);
        }
        removeById(id);
        shortLinkCacheService.evictShortLinkCache(shortLink.getShortCode());
    }
    
    @Override
    public IPage<ShortLinkVO> listShortLinks(Long page, Long size) {
        Long userId = UserContext.getUserId();
        Page<ShortLink> pageParam = new Page<>(page, size);
        IPage<ShortLink> pageResult = page(pageParam, new LambdaQueryWrapper<ShortLink>()
                .eq(ShortLink::getUserId, userId)
                .orderByDesc(ShortLink::getCreateTime));
        
        List<ShortLinkVO> voList = pageResult.getRecords().stream()
                .map(this::toVO)
                .toList();
        
        Page<ShortLinkVO> result = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        result.setRecords(voList);
        return result;
    }
    
    @Override
    public ShortLink getByShortCode(String shortCode) {
        return getOne(new LambdaQueryWrapper<ShortLink>().eq(ShortLink::getShortCode, shortCode));
    }
    
    private String buildShortUrl(String shortCode) {
        return "http://localhost:8080/" + shortCode;
    }
    
    private ShortLinkVO toVO(ShortLink shortLink) {
        return ShortLinkVO.builder()
                .id(shortLink.getId())
                .originalUrl(shortLink.getOriginalUrl())
                .shortCode(shortLink.getShortCode())
                .shortUrl(shortLink.getShortUrl())
                .title(shortLink.getTitle())
                .description(shortLink.getDescription())
                .visitCount(shortLink.getVisitCount())
                .expireTime(shortLink.getExpireTime())
                .createTime(shortLink.getCreateTime())
                .build();
    }
}
