package com.shortlink.statistics.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.shortlink.common.mq.RabbitMQConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    
    @Value("${rabbitmq.consumer.batch-size:100}")
    private int batchSize;
    
    @Value("${rabbitmq.consumer.concurrency:2}")
    private int concurrency;
    
    @Value("${rabbitmq.consumer.max-concurrency:5}")
    private int maxConcurrency;
    
    @Value("${rabbitmq.consumer.prefetch:200}")
    private int prefetch;
    
    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }
    
    @Bean
    public RabbitListenerContainerFactory<?> rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setConcurrentConsumers(concurrency);
        factory.setMaxConcurrentConsumers(maxConcurrency);
        factory.setPrefetchCount(prefetch);
        factory.setBatchListener(true);
        factory.setConsumerBatchEnabled(true);
        factory.setBatchSize(batchSize);
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        return factory;
    }
    
    @Bean
    public DirectExchange accessLogExchange() {
        return ExchangeBuilder.directExchange(RabbitMQConstants.ACCESS_LOG_EXCHANGE)
                .durable(true)
                .build();
    }
    
    @Bean
    public Queue accessLogQueue() {
        return QueueBuilder.durable(RabbitMQConstants.ACCESS_LOG_QUEUE)
                .withArgument("x-dead-letter-exchange", RabbitMQConstants.ACCESS_LOG_DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", RabbitMQConstants.ACCESS_LOG_DLX_ROUTING_KEY)
                .withArgument("x-message-ttl", 60000)
                .build();
    }
    
    @Bean
    public Binding accessLogBinding(Queue accessLogQueue, DirectExchange accessLogExchange) {
        return BindingBuilder.bind(accessLogQueue)
                .to(accessLogExchange)
                .with(RabbitMQConstants.ACCESS_LOG_ROUTING_KEY);
    }
    
    @Bean
    public DirectExchange accessLogDlxExchange() {
        return ExchangeBuilder.directExchange(RabbitMQConstants.ACCESS_LOG_DLX_EXCHANGE)
                .durable(true)
                .build();
    }
    
    @Bean
    public Queue accessLogDlxQueue() {
        return QueueBuilder.durable(RabbitMQConstants.ACCESS_LOG_DLX_QUEUE)
                .build();
    }
    
    @Bean
    public Binding accessLogDlxBinding(Queue accessLogDlxQueue, DirectExchange accessLogDlxExchange) {
        return BindingBuilder.bind(accessLogDlxQueue)
                .to(accessLogDlxExchange)
                .with(RabbitMQConstants.ACCESS_LOG_DLX_ROUTING_KEY);
    }
}
