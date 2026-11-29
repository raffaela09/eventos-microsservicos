package br.edu.ifms.inscricoes_service.dto;

import br.edu.ifms.inscricoes_service.model.Inscricao;
import br.edu.ifms.inscricoes_service.model.StatusInscricao;

import java.time.LocalDateTime;

public record InscricaoResponseDTO(
        Long id,
        Long eventoId,
        String tituloEvento,
        String nomeParticipante,
        String emailParticipante,
        StatusInscricao status,
        LocalDateTime dataInscricao
) {
    public static InscricaoResponseDTO fromEntity(Inscricao inscricao) {
        return new InscricaoResponseDTO(
                inscricao.getId(),
                inscricao.getEventoId(),
                inscricao.getTituloEvento(),
                inscricao.getNomeParticipante(),
                inscricao.getEmailParticipante(),
                inscricao.getStatus(),
                inscricao.getDataInscricao()
        );
    }
}
