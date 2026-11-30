package br.edu.ifms.notificacoes_service.controller;

import br.edu.ifms.notificacoes_service.dto.NotificacaoResponseDTO;
import br.edu.ifms.notificacoes_service.service.NotificacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    // nao tem post. o registro chega pela fila
    @GetMapping
    public ResponseEntity<List<NotificacaoResponseDTO>> listar() {
        return ResponseEntity.ok(notificacaoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificacaoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(notificacaoService.buscarPorId(id));
    }
}
