package com.shortlink.common.mq;

public class RabbitMQConstants {
    
    public static final String ACCESS_LOG_EXCHANGE = "shortlink.access.log.exchange";
    
    public static final String ACCESS_LOG_QUEUE = "shortlink.access.log.queue";
    
    public static final String ACCESS_LOG_ROUTING_KEY = "shortlink.access.log";
    
    public static final String ACCESS_LOG_DLX_EXCHANGE = "shortlink.access.log.dlx.exchange";
    
    public static final String ACCESS_LOG_DLX_QUEUE = "shortlink.access.log.dlx.queue";
    
    public static final String ACCESS_LOG_DLX_ROUTING_KEY = "shortlink.access.log.dlx";
    
    public static final String STATISTICS_EXCHANGE = "shortlink.statistics.exchange";
    
    public static final String STATISTICS_DAILY_QUEUE = "shortlink.statistics.daily.queue";
    
    public static final String STATISTICS_DAILY_ROUTING_KEY = "shortlink.statistics.daily";
}
