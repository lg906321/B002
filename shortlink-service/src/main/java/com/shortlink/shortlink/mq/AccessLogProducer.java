package com.shortlink.shortlink.mq;

import com.shortlink.common.mq.AccessLogMessage;
import com.shortlink.common.mq.RabbitMQConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccessLogProducer {
    
    private final RabbitTemplate rabbitTemplate;
    
    public void sendAccessLog(AccessLogMessage message) {
        try {
            log.debug("发送访问日志消息: shortCode={}", message.getShortCode());
            rabbitTemplate.convertAndSend(
                    RabbitMQConstants.ACCESS_LOG_EXCHANGE,
                    RabbitMQConstants.ACCESS_LOG_ROUTING_KEY,
                    message
            );
        } catch (Exception e) {
            log.error("发送访问日志消息失败", e);
        }
    }
}
