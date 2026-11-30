package br.edu.ifms.notificacoes_service.consumer;

import br.edu.ifms.notificacoes_service.config.RabbitMQConfig;
import br.edu.ifms.notificacoes_service.dto.MensagemInscricao;
import br.edu.ifms.notificacoes_service.service.NotificacaoService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class NotificacaoConsumer {

    private final NotificacaoService notificacaoService;
    private final JsonMapper jsonMapper;

    public NotificacaoConsumer(NotificacaoService notificacaoService, JsonMapper jsonMapper) {
        this.notificacaoService = notificacaoService;
        this.jsonMapper = jsonMapper;
    }

    // fica escutando a fila. quando chega mensagem, eu gravo no banco
    @RabbitListener(queues = RabbitMQConfig.FILA_NOTIFICACOES)
    public void consumir(String json) {
        System.out.println("Chegou mensagem na fila: " + json);
        MensagemInscricao mensagem = jsonMapper.readValue(json, MensagemInscricao.class);
        notificacaoService.registrar(mensagem);
    }
}
