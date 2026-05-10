package com.shortlink.shortlink.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shortlink.shortlink.dto.CreateShortLinkDTO;
import com.shortlink.shortlink.entity.ShortLink;
import com.shortlink.shortlink.vo.ShortLinkVO;

public interface ShortLinkService extends IService<ShortLink> {
    
    ShortLinkVO createShortLink(CreateShortLinkDTO dto);
    
    ShortLink getOriginalUrlWithInfo(String shortCode);
    
    void deleteShortLink(Long id);
    
    IPage<ShortLinkVO> listShortLinks(Long page, Long size);
    
    ShortLink getByShortCode(String shortCode);
}
