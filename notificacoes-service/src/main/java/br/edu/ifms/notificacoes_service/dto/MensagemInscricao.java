package br.edu.ifms.notificacoes_service.dto;

// mesmo json que o inscricoes-service manda na fila
public record MensagemInscricao(
        Long inscricaoId,
        Long eventoId,
        String tituloEvento,
        String nomeParticipante,
        String emailParticipante,
        String tipo
) {
}
