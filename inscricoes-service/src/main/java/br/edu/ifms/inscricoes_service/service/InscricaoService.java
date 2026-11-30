package br.edu.ifms.inscricoes_service.service;

import br.edu.ifms.inscricoes_service.client.EventoClient;
import br.edu.ifms.inscricoes_service.dto.EventoRemotoDTO;
import br.edu.ifms.inscricoes_service.dto.InscricaoRequestDTO;
import br.edu.ifms.inscricoes_service.dto.InscricaoResponseDTO;
import br.edu.ifms.inscricoes_service.exception.RecursoNaoEncontradoException;
import br.edu.ifms.inscricoes_service.exception.RegraNegocioException;
import br.edu.ifms.inscricoes_service.model.Inscricao;
import br.edu.ifms.inscricoes_service.model.StatusInscricao;
import br.edu.ifms.inscricoes_service.repository.InscricaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InscricaoService {

    private final InscricaoRepository inscricaoRepository;
    private final EventoClient eventoClient;
    private final NotificacaoPublisher notificacaoPublisher;

    public InscricaoService(InscricaoRepository inscricaoRepository,
                            EventoClient eventoClient,
                            NotificacaoPublisher notificacaoPublisher) {
        this.inscricaoRepository = inscricaoRepository;
        this.eventoClient = eventoClient;
        this.notificacaoPublisher = notificacaoPublisher;
    }

    @Transactional
    public InscricaoResponseDTO criar(InscricaoRequestDTO dto) {
        validar(dto);
        String email = dto.emailParticipante().trim().toLowerCase();

        // se a inscricao foi cancelada, a pessoa pode se inscrever de novo
        if (inscricaoRepository.existsByEventoIdAndEmailParticipanteIgnoreCaseAndStatus(
                dto.eventoId(), email, StatusInscricao.CONFIRMADA)) {
            throw new RegraNegocioException("Você já está inscrito neste evento.");
        }

        // pergunto pro eventos-service se existe e se ainda tem vaga
        EventoRemotoDTO evento = eventoClient.buscarPorId(dto.eventoId());
        if (!"ATIVO".equals(evento.status())) {
            throw new RegraNegocioException("Esse evento não está ativo.");
        }
        if (evento.vagasDisponiveis() == null || evento.vagasDisponiveis() <= 0) {
            throw new RegraNegocioException("Esse evento não tem vaga.");
        }

        // ai eu reservo a vaga la
        eventoClient.reservarVaga(dto.eventoId());

        Inscricao inscricao = new Inscricao();
        inscricao.setEventoId(evento.id());
        inscricao.setTituloEvento(evento.titulo());
        inscricao.setNomeParticipante(dto.nomeParticipante().trim());
        inscricao.setEmailParticipante(email);
        inscricao.setStatus(StatusInscricao.CONFIRMADA);
        inscricao.setDataInscricao(LocalDateTime.now());

        Inscricao salva = inscricaoRepository.save(inscricao);

        // mando pra fila. quem grava o comprovante é o notificacoes-service
        notificacaoPublisher.publicar(salva, "CONFIRMACAO");
        return InscricaoResponseDTO.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<InscricaoResponseDTO> listar() {
        return inscricaoRepository.findAll()
                .stream()
                .map(InscricaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public InscricaoResponseDTO buscarPorId(Long id) {
        return InscricaoResponseDTO.fromEntity(buscarEntidade(id));
    }

    @Transactional
    public InscricaoResponseDTO cancelar(Long id) {
        Inscricao inscricao = buscarEntidade(id);
        if (inscricao.getStatus() == StatusInscricao.CANCELADA) {
            throw new RegraNegocioException("Essa inscrição já está cancelada.");
        }

        inscricao.setStatus(StatusInscricao.CANCELADA);
        Inscricao salva = inscricaoRepository.save(inscricao);

        // devolvo a vaga e aviso a fila
        eventoClient.liberarVaga(inscricao.getEventoId());
        notificacaoPublisher.publicar(salva, "CANCELAMENTO");
        return InscricaoResponseDTO.fromEntity(salva);
    }

    private Inscricao buscarEntidade(Long id) {
        return inscricaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Inscrição não encontrada com id: " + id));
    }

    private void validar(InscricaoRequestDTO dto) {
        if (dto.eventoId() == null) {
            throw new RegraNegocioException("Informe o id do evento.");
        }
        if (dto.nomeParticipante() == null || dto.nomeParticipante().isBlank()) {
            throw new RegraNegocioException("O nome do participante é obrigatório.");
        }
        if (dto.emailParticipante() == null || !dto.emailParticipante().contains("@")) {
            throw new RegraNegocioException("Informe um e-mail válido.");
        }
    }
}
