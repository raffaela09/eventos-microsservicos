package br.edu.ifms.notificacoes_service.service;

import br.edu.ifms.notificacoes_service.dto.NotificacaoResponseDTO;
import br.edu.ifms.notificacoes_service.exception.RecursoNaoEncontradoException;
import br.edu.ifms.notificacoes_service.model.Notificacao;
import br.edu.ifms.notificacoes_service.repository.NotificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificacaoResponseDTO> listar() {
        return notificacaoRepository.findAll()
                .stream()
                .map(NotificacaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public NotificacaoResponseDTO buscarPorId(Long id) {
        Notificacao notificacao = notificacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notificação não encontrada com id: " + id));
        return NotificacaoResponseDTO.fromEntity(notificacao);
    }
}
