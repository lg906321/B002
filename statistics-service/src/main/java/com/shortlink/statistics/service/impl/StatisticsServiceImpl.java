package com.shortlink.statistics.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shortlink.statistics.dto.AccessLogRecordDTO;
import com.shortlink.statistics.entity.AccessLog;
import com.shortlink.statistics.mapper.AccessLogMapper;
import com.shortlink.statistics.service.StatisticsService;
import com.shortlink.statistics.util.UserAgentParser;
import com.shortlink.statistics.vo.DailyVisitVO;
import com.shortlink.statistics.vo.StatisticsOverviewVO;
import com.shortlink.statistics.vo.TopShortLinkVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl extends ServiceImpl<AccessLogMapper, AccessLog> implements StatisticsService {
    
    private final AccessLogMapper accessLogMapper;
    
    @Override
    public void recordAccessLog(AccessLogRecordDTO dto) {
        try {
            AccessLog accessLog = new AccessLog();
            accessLog.setShortLinkId(dto.getShortLinkId());
            accessLog.setShortCode(dto.getShortCode());
            accessLog.setUserId(dto.getUserId());
            accessLog.setIpAddress(dto.getIpAddress());
            accessLog.setUserAgent(dto.getUserAgent());
            accessLog.setReferer(dto.getReferer());
            accessLog.setAccessTime(LocalDateTime.now());
            accessLog.setAccessDate(LocalDate.now());
            
            if (dto.getUserAgent() != null) {
                UserAgentParser.ParsedUserAgent parsed = UserAgentParser.parse(dto.getUserAgent());
                accessLog.setBrowser(parsed.getBrowser());
                accessLog.setBrowserVersion(parsed.getBrowserVersion());
                accessLog.setOs(parsed.getOs());
                accessLog.setDeviceType(parsed.getDeviceType());
            }
            
            save(accessLog);
        } catch (Exception e) {
            log.error("记录访问日志失败", e);
        }
    }
    
    @Override
    public List<DailyVisitVO> getDailyVisits(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(7);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (startDate.isAfter(endDate)) {
            LocalDate temp = startDate;
            startDate = endDate;
            endDate = temp;
        }
        
        List<Map<String, Object>> rawData = accessLogMapper.selectDailyVisits(startDate, endDate);
        
        List<DailyVisitVO> result = new ArrayList<>();
        LocalDate current = startDate;
        
        while (!current.isAfter(endDate)) {
            final LocalDate date = current;
            Map<String, Object> dayData = rawData.stream()
                    .filter(row -> date.equals(row.get("access_date")))
                    .findFirst()
                    .orElse(null);
            
            DailyVisitVO vo = DailyVisitVO.builder()
                    .date(date)
                    .visitCount(dayData != null ? ((Number) dayData.get("visit_count")).longValue() : 0L)
                    .uniqueVisitorCount(dayData != null ? ((Number) dayData.get("uv_count")).longValue() : 0L)
                    .build();
            result.add(vo);
            
            current = current.plusDays(1);
        }
        
        return result;
    }
    
    @Override
    public List<TopShortLinkVO> getTopShortLinks(LocalDate startDate, LocalDate endDate, Integer limit) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        if (limit == null || limit <= 0 || limit > 100) {
            limit = 10;
        }
        
        List<Map<String, Object>> rawData = accessLogMapper.selectTopShortLinks(startDate, endDate, limit);
        
        List<TopShortLinkVO> result = new ArrayList<>();
        for (int i = 0; i < rawData.size(); i++) {
            Map<String, Object> row = rawData.get(i);
            TopShortLinkVO vo = TopShortLinkVO.builder()
                    .shortLinkId(row.get("id") != null ? ((Number) row.get("id")).longValue() : null)
                    .shortCode((String) row.get("short_code"))
                    .originalUrl((String) row.get("original_url"))
                    .title((String) row.get("title"))
                    .visitCount(((Number) row.get("visit_count")).longValue())
                    .rank(i + 1)
                    .build();
            result.add(vo);
        }
        
        return result;
    }
    
    @Override
    public StatisticsOverviewVO getOverview(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(7);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        Long totalVisitCount = accessLogMapper.selectTotalVisitCount();
        Long todayVisitCount = accessLogMapper.selectVisitCount(LocalDate.now(), LocalDate.now());
        
        List<Map<String, Object>> browserStats = accessLogMapper.selectBrowserStats(startDate, endDate);
        List<Map<String, Object>> osStats = accessLogMapper.selectOsStats(startDate, endDate);
        List<Map<String, Object>> deviceStats = accessLogMapper.selectDeviceStats(startDate, endDate);
        List<Map<String, Object>> regionStats = accessLogMapper.selectRegionStats(startDate, endDate);
        
        return StatisticsOverviewVO.builder()
                .totalVisitCount(totalVisitCount != null ? totalVisitCount : 0L)
                .todayVisitCount(todayVisitCount != null ? todayVisitCount : 0L)
                .browserStats(browserStats)
                .osStats(osStats)
                .deviceStats(deviceStats)
                .regionStats(regionStats)
                .build();
    }
}
