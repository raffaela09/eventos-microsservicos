package br.edu.ifms.eventos_service.dto;

import br.edu.ifms.eventos_service.model.Evento;
import br.edu.ifms.eventos_service.model.StatusEvento;
import java.time.LocalDateTime;

public record EventoResponseDTO(
        Long id,
        String titulo,
        String descricao,
        String local,
        LocalDateTime dataHora,
        Integer capacidadeMaxima,
        Integer vagasDisponiveis,
        StatusEvento status
) {
    public static EventoResponseDTO fromEntity(Evento evento) {
        return new EventoResponseDTO(
                evento.getId(),
                evento.getTitulo(),
                evento.getDescricao(),
                evento.getLocal(),
                evento.getDataHora(),
                evento.getCapacidadeMaxima(),
                evento.getVagasDisponiveis(),
                evento.getStatus()
        );
    }
} 