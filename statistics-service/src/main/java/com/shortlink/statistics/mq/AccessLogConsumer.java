package com.shortlink.statistics.mq;

import com.shortlink.common.mq.AccessLogMessage;
import com.shortlink.common.mq.RabbitMQConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccessLogConsumer {
    
    private final AccessLogBatchWriter batchWriter;
    
    @RabbitListener(queues = RabbitMQConstants.ACCESS_LOG_QUEUE, containerFactory = "rabbitListenerContainerFactory")
    public void processBatch(List<AccessLogMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }
        
        log.debug("收到访问日志消息, 数量: {}", messages.size());
        
        for (AccessLogMessage message : messages) {
            batchWriter.addMessage(message);
        }
    }
}
