package com.shortlink.statistics.controller;

import com.shortlink.common.result.Result;
import com.shortlink.statistics.service.StatisticsService;
import com.shortlink.statistics.vo.DailyVisitVO;
import com.shortlink.statistics.vo.StatisticsOverviewVO;
import com.shortlink.statistics.vo.TopShortLinkVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "统计管理", description = "短链接访问统计接口")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    
    private final StatisticsService statisticsService;
    
    @Operation(summary = "获取日访问量统计")
    @GetMapping("/daily-visits")
    public Result<List<DailyVisitVO>> getDailyVisits(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getDailyVisits(startDate, endDate));
    }
    
    @Operation(summary = "获取热门短链接TOP10")
    @GetMapping("/top-shortlinks")
    public Result<List<TopShortLinkVO>> getTopShortLinks(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return Result.success(statisticsService.getTopShortLinks(startDate, endDate, limit));
    }
    
    @Operation(summary = "获取统计概览")
    @GetMapping("/overview")
    public Result<StatisticsOverviewVO> getOverview(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.success(statisticsService.getOverview(startDate, endDate));
    }
}
