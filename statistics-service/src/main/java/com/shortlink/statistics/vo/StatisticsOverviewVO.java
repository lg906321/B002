package com.shortlink.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统计概览")
public class StatisticsOverviewVO {
    
    @Schema(description = "总访问次数")
    private Long totalVisitCount;
    
    @Schema(description = "今日访问次数")
    private Long todayVisitCount;
    
    @Schema(description = "浏览器统计")
    private List<Map<String, Object>> browserStats;
    
    @Schema(description = "操作系统统计")
    private List<Map<String, Object>> osStats;
    
    @Schema(description = "设备类型统计")
    private List<Map<String, Object>> deviceStats;
    
    @Schema(description = "地区统计(TOP10)")
    private List<Map<String, Object>> regionStats;
}
