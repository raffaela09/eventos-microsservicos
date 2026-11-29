package br.edu.ifms.inscricoes_service.repository;

import br.edu.ifms.inscricoes_service.model.Inscricao;
import br.edu.ifms.inscricoes_service.model.StatusInscricao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    // vejo se esse email ja ta inscrito nesse evento
    boolean existsByEventoIdAndEmailParticipanteIgnoreCaseAndStatus(
            Long eventoId, String emailParticipante, StatusInscricao status);
}
