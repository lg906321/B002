package com.shortlink.shortlink.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "创建短链接请求")
public class CreateShortLinkDTO {
    
    @Schema(description = "原始URL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "原始URL不能为空")
    private String originalUrl;
    
    @Schema(description = "自定义短链接码")
    private String customCode;
    
    @Schema(description = "标题")
    private String title;
    
    @Schema(description = "描述")
    private String description;
    
    @Schema(description = "过期时间")
    private LocalDateTime expireTime;
}
