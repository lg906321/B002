package com.shortlink.shortlink.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("short_link")
public class ShortLink {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String originalUrl;
    
    private String shortCode;
    
    private String shortUrl;
    
    private String title;
    
    private String description;
    
    private Long visitCount;
    
    private LocalDateTime expireTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
}
