package com.shortlink.statistics.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("access_log")
public class AccessLog {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long shortLinkId;
    
    private String shortCode;
    
    private Long userId;
    
    private String ipAddress;
    
    private String ipRegion;
    
    private String browser;
    
    private String browserVersion;
    
    private String os;
    
    private String deviceType;
    
    private String referer;
    
    private String userAgent;
    
    private LocalDateTime accessTime;
    
    private LocalDate accessDate;
}
