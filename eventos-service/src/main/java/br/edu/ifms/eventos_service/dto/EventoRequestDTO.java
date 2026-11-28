package br.edu.ifms.eventos_service.dto;

import java.time.LocalDateTime;

public record EventoRequestDTO(
        String titulo,
        String descricao,
        String local,
        LocalDateTime dataHora,
        Integer capacidadeMaxima
) {
}