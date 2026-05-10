package com.shortlink.shortlink.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "短链接响应")
public class ShortLinkVO {
    
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "原始URL")
    private String originalUrl;
    
    @Schema(description = "短链接码")
    private String shortCode;
    
    @Schema(description = "短链接URL")
    private String shortUrl;
    
    @Schema(description = "标题")
    private String title;
    
    @Schema(description = "描述")
    private String description;
    
    @Schema(description = "访问次数")
    private Long visitCount;
    
    @Schema(description = "过期时间")
    private LocalDateTime expireTime;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
