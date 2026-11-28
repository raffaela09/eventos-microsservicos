package br.edu.ifms.eventos_service.controller;

import br.edu.ifms.eventos_service.dto.EventoRequestDTO;
import br.edu.ifms.eventos_service.dto.EventoResponseDTO;
import br.edu.ifms.eventos_service.service.EventoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/eventos")
public class EventoController {

    private final EventoService eventoService;

    public EventoController(EventoService eventoService) {
        this.eventoService = eventoService;
    }

    @PostMapping
    public ResponseEntity<EventoResponseDTO> criar(@RequestBody EventoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventoService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<EventoResponseDTO>> listar() {
        return ResponseEntity.ok(eventoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventoResponseDTO> atualizar(@PathVariable Long id, @RequestBody EventoRequestDTO dto) {
        return ResponseEntity.ok(eventoService.atualizar(id, dto));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<EventoResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.cancelar(id));
    }

    @PostMapping("/{id}/reservar-vaga")
    public ResponseEntity<EventoResponseDTO> reservarVaga(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.reservarVaga(id));
    }

    @PostMapping("/{id}/liberar-vaga")
    public ResponseEntity<EventoResponseDTO> liberarVaga(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.liberarVaga(id));
    }
}