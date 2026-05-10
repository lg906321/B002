package com.shortlink.statistics.dto;

import lombok.Data;

@Data
public class AccessLogRecordDTO {
    
    private String shortCode;
    
    private Long shortLinkId;
    
    private String ipAddress;
    
    private String userAgent;
    
    private String referer;
    
    private Long userId;
}
