package br.edu.ifms.inscricoes_service.dto;

public record InscricaoRequestDTO(
        Long eventoId,
        String nomeParticipante,
        String emailParticipante
) {
}
