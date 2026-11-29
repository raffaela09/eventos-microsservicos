package br.edu.ifms.notificacoes_service.repository;

import br.edu.ifms.notificacoes_service.model.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {
}
