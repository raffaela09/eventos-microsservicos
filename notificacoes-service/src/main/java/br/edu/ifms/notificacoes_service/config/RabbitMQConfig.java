package br.edu.ifms.notificacoes_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // mesmo nome da fila que o inscricoes-service usa
    public static final String FILA_NOTIFICACOES = "fila.notificacoes";

    @Bean
    public Queue filaNotificacoes() {
        return new Queue(FILA_NOTIFICACOES, true);
    }
}
