package com.fiap.mecanica.notification.infra.messaging.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

  public static final String EXCHANGE = "mecanica.direct";

  public static final String QUEUE_OS_CRIADA = "mecanica.notification.os-criada";
  public static final String QUEUE_OS_FINALIZADA = "mecanica.notification.os-finalizada";
  public static final String QUEUE_ORCAMENTO_GERADO = "mecanica.notification.orcamento-gerado";

  public static final String RK_OS_CRIADA = "notification.os-criada";
  public static final String RK_OS_FINALIZADA = "notification.os-finalizada";
  public static final String RK_ORCAMENTO_GERADO = "notification.orcamento-gerado";

  @Bean
  DirectExchange mecanicaExchange() {
    return new DirectExchange(EXCHANGE, true, false);
  }

  @Bean
  Queue filaOsCriada() {
    return QueueBuilder.durable(QUEUE_OS_CRIADA).build();
  }

  @Bean
  Queue filaOsFinalizada() {
    return QueueBuilder.durable(QUEUE_OS_FINALIZADA).build();
  }

  @Bean
  Queue filaOrcamentoGerado() {
    return QueueBuilder.durable(QUEUE_ORCAMENTO_GERADO).build();
  }

  @Bean
  Binding bindingOsCriada(Queue filaOsCriada, DirectExchange mecanicaExchange) {
    return BindingBuilder.bind(filaOsCriada).to(mecanicaExchange).with(RK_OS_CRIADA);
  }

  @Bean
  Binding bindingOsFinalizada(Queue filaOsFinalizada, DirectExchange mecanicaExchange) {
    return BindingBuilder.bind(filaOsFinalizada).to(mecanicaExchange).with(RK_OS_FINALIZADA);
  }

  @Bean
  Binding bindingOrcamentoGerado(Queue filaOrcamentoGerado, DirectExchange mecanicaExchange) {
    return BindingBuilder.bind(filaOrcamentoGerado).to(mecanicaExchange).with(RK_ORCAMENTO_GERADO);
  }

  @Bean
  Jackson2JsonMessageConverter messageConverter(ObjectMapper objectMapper) {
    return new Jackson2JsonMessageConverter(objectMapper);
  }

  @Bean
  RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
      Jackson2JsonMessageConverter converter) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    template.setMessageConverter(converter);
    return template;
  }
}
