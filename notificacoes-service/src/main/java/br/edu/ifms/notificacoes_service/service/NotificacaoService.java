package br.edu.ifms.notificacoes_service.service;

import br.edu.ifms.notificacoes_service.dto.MensagemInscricao;
import br.edu.ifms.notificacoes_service.dto.NotificacaoResponseDTO;
import br.edu.ifms.notificacoes_service.exception.RecursoNaoEncontradoException;
import br.edu.ifms.notificacoes_service.model.Notificacao;
import br.edu.ifms.notificacoes_service.model.TipoNotificacao;
import br.edu.ifms.notificacoes_service.repository.NotificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    @Transactional
    public void registrar(MensagemInscricao mensagem) {
        TipoNotificacao tipo = TipoNotificacao.valueOf(mensagem.tipo());

        String texto;
        if (tipo == TipoNotificacao.CONFIRMACAO) {
            texto = "Inscrição confirmada para " + mensagem.nomeParticipante()
                    + " no evento " + mensagem.tituloEvento() + ".";
        } else {
            texto = "Inscrição cancelada para " + mensagem.nomeParticipante()
                    + " no evento " + mensagem.tituloEvento() + ".";
        }

        Notificacao notificacao = new Notificacao();
        notificacao.setInscricaoId(mensagem.inscricaoId());
        notificacao.setEventoId(mensagem.eventoId());
        notificacao.setTituloEvento(mensagem.tituloEvento());
        notificacao.setNomeParticipante(mensagem.nomeParticipante());
        notificacao.setEmailParticipante(mensagem.emailParticipante());
        notificacao.setTipo(tipo);
        notificacao.setMensagem(texto);
        notificacao.setDataRegistro(LocalDateTime.now());

        notificacaoRepository.save(notificacao);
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
