package com.shortlink.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "热门短链接")
public class TopShortLinkVO {
    
    @Schema(description = "短链接ID")
    private Long shortLinkId;
    
    @Schema(description = "短链接码")
    private String shortCode;
    
    @Schema(description = "原始URL")
    private String originalUrl;
    
    @Schema(description = "标题")
    private String title;
    
    @Schema(description = "访问次数")
    private Long visitCount;
    
    @Schema(description = "排名")
    private Integer rank;
}
