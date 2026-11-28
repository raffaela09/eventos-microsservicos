package br.edu.ifms.eventos_service.service;

import br.edu.ifms.eventos_service.dto.EventoRequestDTO;
import br.edu.ifms.eventos_service.dto.EventoResponseDTO;
import br.edu.ifms.eventos_service.exception.RecursoNaoEncontradoException;
import br.edu.ifms.eventos_service.exception.RegraNegocioException;
import br.edu.ifms.eventos_service.model.Evento;
import br.edu.ifms.eventos_service.model.StatusEvento;
import br.edu.ifms.eventos_service.repository.EventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EventoService {

    private final EventoRepository eventoRepository;

    public EventoService(EventoRepository eventoRepository) {
        this.eventoRepository = eventoRepository;
    }

    @Transactional
    public EventoResponseDTO criar(EventoRequestDTO dto) {
        validarDados(dto);

        Evento evento = new Evento();
        evento.setTitulo(dto.titulo());
        evento.setDescricao(dto.descricao());
        evento.setLocal(dto.local());
        evento.setDataHora(dto.dataHora());
        evento.setCapacidadeMaxima(dto.capacidadeMaxima());
        evento.setVagasDisponiveis(dto.capacidadeMaxima());
        evento.setStatus(StatusEvento.ATIVO);

        return EventoResponseDTO.fromEntity(eventoRepository.save(evento));
    }

    @Transactional(readOnly = true)
    public List<EventoResponseDTO> listar() {
        return eventoRepository.findAll()
                .stream()
                .map(EventoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventoResponseDTO buscarPorId(Long id) {
        return EventoResponseDTO.fromEntity(buscarEntidade(id));
    }

    @Transactional
    public EventoResponseDTO atualizar(Long id, EventoRequestDTO dto) {
        validarDados(dto);
        Evento evento = buscarEntidade(id);

        if (evento.getStatus() == StatusEvento.CANCELADO) {
            throw new RegraNegocioException("Não é possível atualizar um evento cancelado.");
        }

        int vagasOcupadas = evento.getCapacidadeMaxima() - evento.getVagasDisponiveis();
        if (dto.capacidadeMaxima() < vagasOcupadas) {
            throw new RegraNegocioException(
                    "A nova capacidade não pode ser menor que o total de vagas já ocupadas (" + vagasOcupadas + ")."
            );
        }

        int novasVagasDisponiveis = dto.capacidadeMaxima() - vagasOcupadas;
        evento.setTitulo(dto.titulo());
        evento.setDescricao(dto.descricao());
        evento.setLocal(dto.local());
        evento.setDataHora(dto.dataHora());
        evento.setCapacidadeMaxima(dto.capacidadeMaxima());
        evento.setVagasDisponiveis(novasVagasDisponiveis);
        evento.setStatus(novasVagasDisponiveis == 0 ? StatusEvento.ESGOTADO : StatusEvento.ATIVO);

        return EventoResponseDTO.fromEntity(eventoRepository.save(evento));
    }

    @Transactional
    public EventoResponseDTO cancelar(Long id) {
        Evento evento = buscarEntidade(id);
        evento.setStatus(StatusEvento.CANCELADO);
        return EventoResponseDTO.fromEntity(eventoRepository.save(evento));
    }

    @Transactional
    public EventoResponseDTO reservarVaga(Long id) {
        Evento evento = buscarEntidade(id);

        if (evento.getStatus() == StatusEvento.CANCELADO) {
            throw new RegraNegocioException("Evento cancelado não aceita inscrições.");
        }
        if (evento.getVagasDisponiveis() <= 0) {
            throw new RegraNegocioException("Não há vagas disponíveis para este evento.");
        }

        int restantes = evento.getVagasDisponiveis() - 1;
        evento.setVagasDisponiveis(restantes);
        if (restantes == 0) {
            evento.setStatus(StatusEvento.ESGOTADO);
        }

        return EventoResponseDTO.fromEntity(eventoRepository.save(evento));
    }

    @Transactional
    public EventoResponseDTO liberarVaga(Long id) {
        Evento evento = buscarEntidade(id);

        if (evento.getVagasDisponiveis() < evento.getCapacidadeMaxima()) {
            evento.setVagasDisponiveis(evento.getVagasDisponiveis() + 1);
            if (evento.getStatus() == StatusEvento.ESGOTADO) {
                evento.setStatus(StatusEvento.ATIVO);
            }
        }

        return EventoResponseDTO.fromEntity(eventoRepository.save(evento));
    }

    private Evento buscarEntidade(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento não encontrado com id: " + id));
    }

    private void validarDados(EventoRequestDTO dto) {
        if (dto.titulo() == null || dto.titulo().isBlank()) {
            throw new RegraNegocioException("O título do evento é obrigatório.");
        }
        if (dto.local() == null || dto.local().isBlank()) {
            throw new RegraNegocioException("O local do evento é obrigatório.");
        }
        if (dto.dataHora() == null) {
            throw new RegraNegocioException("A data e hora do evento são obrigatórias.");
        }
        if (dto.capacidadeMaxima() == null || dto.capacidadeMaxima() <= 0) {
            throw new RegraNegocioException("A capacidade máxima deve ser maior que zero.");
        }
    }
}