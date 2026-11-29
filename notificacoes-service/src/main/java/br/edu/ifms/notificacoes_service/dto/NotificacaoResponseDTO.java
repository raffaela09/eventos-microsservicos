package br.edu.ifms.notificacoes_service.dto;

import br.edu.ifms.notificacoes_service.model.Notificacao;
import br.edu.ifms.notificacoes_service.model.TipoNotificacao;

import java.time.LocalDateTime;

public record NotificacaoResponseDTO(
        Long id,
        Long inscricaoId,
        Long eventoId,
        String tituloEvento,
        String nomeParticipante,
        String emailParticipante,
        TipoNotificacao tipo,
        String mensagem,
        LocalDateTime dataRegistro
) {
    public static NotificacaoResponseDTO fromEntity(Notificacao notificacao) {
        return new NotificacaoResponseDTO(
                notificacao.getId(),
                notificacao.getInscricaoId(),
                notificacao.getEventoId(),
                notificacao.getTituloEvento(),
                notificacao.getNomeParticipante(),
                notificacao.getEmailParticipante(),
                notificacao.getTipo(),
                notificacao.getMensagem(),
                notificacao.getDataRegistro()
        );
    }
}
