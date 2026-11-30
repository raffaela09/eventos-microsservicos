package br.edu.ifms.inscricoes_service.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // nome da fila. tem que ser o mesmo no notificacoes-service
    public static final String FILA_NOTIFICACOES = "fila.notificacoes";

    @Bean
    public Queue filaNotificacoes() {
        // true pra fila nao sumir se eu reiniciar o rabbit no meio do teste
        return new Queue(FILA_NOTIFICACOES, true);
    }
}
