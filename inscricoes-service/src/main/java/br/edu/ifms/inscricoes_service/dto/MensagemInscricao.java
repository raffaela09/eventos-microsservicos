package br.edu.ifms.inscricoes_service.dto;

// o outro serviço tem uma classe parecida. o que importa é o json ter esses campos
public record MensagemInscricao(
        Long inscricaoId,
        Long eventoId,
        String tituloEvento,
        String nomeParticipante,
        String emailParticipante,
        String tipo
) {
}
