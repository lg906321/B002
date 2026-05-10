package com.shortlink.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "日访问量统计")
public class DailyVisitVO {
    
    @Schema(description = "日期")
    private LocalDate date;
    
    @Schema(description = "访问次数")
    private Long visitCount;
    
    @Schema(description = "独立访客数(按IP去重)")
    private Long uniqueVisitorCount;
}
