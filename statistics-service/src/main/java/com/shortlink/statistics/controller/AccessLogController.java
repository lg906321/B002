package com.shortlink.statistics.controller;

import com.shortlink.common.result.Result;
import com.shortlink.statistics.dto.AccessLogRecordDTO;
import com.shortlink.statistics.service.StatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "访问日志", description = "访问日志记录接口(内部使用)")
@RestController
@RequestMapping("/api/access-log")
@RequiredArgsConstructor
public class AccessLogController {
    
    private final StatisticsService statisticsService;
    
    @Operation(summary = "记录访问日志")
    @PostMapping("/record")
    public Result<Void> recordAccessLog(@RequestBody AccessLogRecordDTO dto) {
        statisticsService.recordAccessLog(dto);
        return Result.success();
    }
}
