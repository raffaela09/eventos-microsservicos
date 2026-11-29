package br.edu.ifms.inscricoes_service.controller;

import br.edu.ifms.inscricoes_service.dto.InscricaoRequestDTO;
import br.edu.ifms.inscricoes_service.dto.InscricaoResponseDTO;
import br.edu.ifms.inscricoes_service.service.InscricaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscricoes")
public class InscricaoController {

    private final InscricaoService inscricaoService;

    public InscricaoController(InscricaoService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @PostMapping
    public ResponseEntity<InscricaoResponseDTO> criar(@RequestBody InscricaoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inscricaoService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<InscricaoResponseDTO>> listar() {
        return ResponseEntity.ok(inscricaoService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InscricaoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(inscricaoService.buscarPorId(id));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<InscricaoResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(inscricaoService.cancelar(id));
    }
}
