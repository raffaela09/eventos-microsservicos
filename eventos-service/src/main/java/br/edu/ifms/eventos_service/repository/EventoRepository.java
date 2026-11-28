package br.edu.ifms.eventos_service.repository;

import br.edu.ifms.eventos_service.model.Evento;
import br.edu.ifms.eventos_service.model.StatusEvento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findByStatus(StatusEvento status);
}