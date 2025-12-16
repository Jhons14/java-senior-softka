package com.global66.cuenta.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String CLIENT_EVENTS_EXCHANGE = "client.events.exchange";
    public static final String CUENTA_CLIENT_EVENTS_QUEUE = "cuenta.client.events.queue";

    @Bean
    public TopicExchange clientEventsExchange() {
        return new TopicExchange(CLIENT_EVENTS_EXCHANGE);
    }

    @Bean
    public Queue cuentaClientEventsQueue() {
        return QueueBuilder.durable(CUENTA_CLIENT_EVENTS_QUEUE).build();
    }

    @Bean
    public Binding cuentaClientEventsBinding() {
        return BindingBuilder
                .bind(cuentaClientEventsQueue())
                .to(clientEventsExchange())
                .with("client.*");
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}