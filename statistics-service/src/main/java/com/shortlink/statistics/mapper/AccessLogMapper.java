package com.shortlink.statistics.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shortlink.statistics.entity.AccessLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface AccessLogMapper extends BaseMapper<AccessLog> {
    
    @Select("SELECT access_date, COUNT(*) as visit_count, COUNT(DISTINCT ip_address) as uv_count " +
            "FROM access_log WHERE access_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY access_date ORDER BY access_date ASC")
    List<Map<String, Object>> selectDailyVisits(@Param("startDate") LocalDate startDate, 
                                                  @Param("endDate") LocalDate endDate);
    
    @Select("SELECT sl.id, sl.short_code, sl.original_url, sl.title, COUNT(al.id) as visit_count " +
            "FROM access_log al " +
            "LEFT JOIN short_link sl ON al.short_link_id = sl.id " +
            "WHERE al.access_date BETWEEN #{startDate} AND #{endDate} " +
            "AND sl.deleted = 0 " +
            "GROUP BY sl.id, sl.short_code, sl.original_url, sl.title " +
            "ORDER BY visit_count DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectTopShortLinks(@Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate,
                                                   @Param("limit") Integer limit);
    
    @Select("SELECT browser, COUNT(*) as count FROM access_log " +
            "WHERE access_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY browser ORDER BY count DESC")
    List<Map<String, Object>> selectBrowserStats(@Param("startDate") LocalDate startDate,
                                                  @Param("endDate") LocalDate endDate);
    
    @Select("SELECT os, COUNT(*) as count FROM access_log " +
            "WHERE access_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY os ORDER BY count DESC")
    List<Map<String, Object>> selectOsStats(@Param("startDate") LocalDate startDate,
                                             @Param("endDate") LocalDate endDate);
    
    @Select("SELECT device_type, COUNT(*) as count FROM access_log " +
            "WHERE access_date BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY device_type ORDER BY count DESC")
    List<Map<String, Object>> selectDeviceStats(@Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);
    
    @Select("SELECT ip_region, COUNT(*) as count FROM access_log " +
            "WHERE access_date BETWEEN #{startDate} AND #{endDate} " +
            "AND ip_region IS NOT NULL " +
            "GROUP BY ip_region ORDER BY count DESC LIMIT 10")
    List<Map<String, Object>> selectRegionStats(@Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);
    
    @Select("SELECT COUNT(*) FROM access_log WHERE access_date BETWEEN #{startDate} AND #{endDate}")
    Long selectVisitCount(@Param("startDate") LocalDate startDate,
                           @Param("endDate") LocalDate endDate);
    
    @Select("SELECT COUNT(*) FROM access_log")
    Long selectTotalVisitCount();
}
