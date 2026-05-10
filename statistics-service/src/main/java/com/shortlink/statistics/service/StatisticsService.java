package com.shortlink.statistics.service;

import com.shortlink.statistics.dto.AccessLogRecordDTO;
import com.shortlink.statistics.vo.DailyVisitVO;
import com.shortlink.statistics.vo.StatisticsOverviewVO;
import com.shortlink.statistics.vo.TopShortLinkVO;

import java.time.LocalDate;
import java.util.List;

public interface StatisticsService {
    
    void recordAccessLog(AccessLogRecordDTO dto);
    
    List<DailyVisitVO> getDailyVisits(LocalDate startDate, LocalDate endDate);
    
    List<TopShortLinkVO> getTopShortLinks(LocalDate startDate, LocalDate endDate, Integer limit);
    
    StatisticsOverviewVO getOverview(LocalDate startDate, LocalDate endDate);
}
