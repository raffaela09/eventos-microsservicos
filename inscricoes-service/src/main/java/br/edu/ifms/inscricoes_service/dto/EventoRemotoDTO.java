package br.edu.ifms.inscricoes_service.dto;

import java.time.LocalDateTime;

// campos do json que o eventos-service devolve. status deixei como texto
public record EventoRemotoDTO(
        Long id,
        String titulo,
        String descricao,
        String local,
        LocalDateTime dataHora,
        Integer capacidadeMaxima,
        Integer vagasDisponiveis,
        String status
) {
}
