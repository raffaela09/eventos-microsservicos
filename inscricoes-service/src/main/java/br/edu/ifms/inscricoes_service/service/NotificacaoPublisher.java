package br.edu.ifms.inscricoes_service.service;

import br.edu.ifms.inscricoes_service.config.RabbitMQConfig;
import br.edu.ifms.inscricoes_service.dto.MensagemInscricao;
import br.edu.ifms.inscricoes_service.model.Inscricao;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class NotificacaoPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public NotificacaoPublisher(RabbitTemplate rabbitTemplate, JsonMapper jsonMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void publicar(Inscricao inscricao, String tipo) {
        MensagemInscricao mensagem = new MensagemInscricao(
                inscricao.getId(),
                inscricao.getEventoId(),
                inscricao.getTituloEvento(),
                inscricao.getNomeParticipante(),
                inscricao.getEmailParticipante(),
                tipo
        );

        // mando como texto. se mandar o objeto, vai o nome da minha classe e o outro serviço nao consegue ler
        String json = jsonMapper.writeValueAsString(mensagem);
        rabbitTemplate.convertAndSend(RabbitMQConfig.FILA_NOTIFICACOES, json);
    }
}
