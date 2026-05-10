package com.shortlink.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccessLogMessage implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Long shortLinkId;
    
    private String shortCode;
    
    private Long userId;
    
    private String ipAddress;
    
    private String userAgent;
    
    private String referer;
    
    private LocalDateTime timestamp;
}
