package rfx_estudos.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import rfx_estudos.dto.*;
import rfx_estudos.service.ProjetoService;

@RestController
@RequestMapping("/api/projetos")
@CrossOrigin(origins = "${app.frontend.url}")
public class ProjetoController {
    private final ProjetoService service;

    public ProjetoController(ProjetoService service) { this.service = service; }

    @GetMapping
    public List<ProjetoDTO> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) Long materiaId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate prazoAte,
            @RequestParam(required = false) String nome) {
        return service.listar(categoriaId, materiaId, status, prazoAte, nome);
    }

    @GetMapping("/opcoes")
    public List<ProjetoOpcaoDTO> listarOpcoes(
            @RequestParam(required = false) Long categoriaId) {
        return service.listarOpcoes(categoriaId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjetoDTO> buscar(@PathVariable Long id) {
        return service.buscar(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProjetoDTO> criar(@RequestBody ProjetoRequestDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dados));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjetoDTO> atualizar(@PathVariable Long id, @RequestBody ProjetoRequestDTO dados) {
        return service.atualizar(id, dados).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return service.excluir(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/etapas")
    public ResponseEntity<ProjetoDTO> adicionarEtapa(@PathVariable Long id, @RequestBody ProjetoEtapaRequestDTO dados) {
        return service.adicionarEtapa(id, dados).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/etapas/{etapaId}")
    public ResponseEntity<ProjetoDTO> atualizarEtapa(@PathVariable Long id, @PathVariable Long etapaId,
            @RequestBody ProjetoEtapaRequestDTO dados) {
        return service.atualizarEtapa(id, etapaId, dados).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/etapas/ordem")
    public ResponseEntity<ProjetoDTO> reordenar(@PathVariable Long id, @RequestBody ProjetoReordenacaoDTO dados) {
        return service.reordenarEtapas(id, dados).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/etapas/{etapaId}")
    public ResponseEntity<ProjetoDTO> excluirEtapa(@PathVariable Long id, @PathVariable Long etapaId) {
        return service.excluirEtapa(id, etapaId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/etapas/{etapaId}/tarefas")
    public ResponseEntity<ProjetoDTO> adicionarTarefa(@PathVariable Long id, @PathVariable Long etapaId,
            @RequestBody ProjetoTarefaRequestDTO dados) {
        return service.adicionarTarefa(id, etapaId, dados).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/etapas/{etapaId}/tarefas/{tarefaId}")
    public ResponseEntity<ProjetoDTO> atualizarTarefa(@PathVariable Long id, @PathVariable Long etapaId,
            @PathVariable Long tarefaId, @RequestBody ProjetoTarefaRequestDTO dados) {
        return service.atualizarTarefa(id, etapaId, tarefaId, dados).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/etapas/{etapaId}/tarefas/{tarefaId}")
    public ResponseEntity<ProjetoDTO> excluirTarefa(@PathVariable Long id, @PathVariable Long etapaId,
            @PathVariable Long tarefaId) {
        return service.excluirTarefa(id, etapaId, tarefaId).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/horas")
    public ResponseEntity<ProjetoDTO> adicionarHora(@PathVariable Long id, @RequestBody ProjetoHoraRequestDTO dados) {
        return service.adicionarHora(id, dados).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/horas/{registroId}")
    public ResponseEntity<ProjetoDTO> excluirHora(@PathVariable Long id, @PathVariable Long registroId) {
        return service.excluirHora(id, registroId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/links")
    public ResponseEntity<ProjetoDTO> adicionarLink(@PathVariable Long id, @RequestBody ProjetoLinkRequestDTO dados) {
        return service.adicionarLink(id, dados).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/links/{linkId}")
    public ResponseEntity<ProjetoDTO> excluirLink(@PathVariable Long id, @PathVariable Long linkId) {
        return service.excluirLink(id, linkId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/observacoes")
    public ResponseEntity<ProjetoDTO> adicionarObservacao(@PathVariable Long id, @RequestBody ProjetoObservacaoRequestDTO dados) {
        return service.adicionarObservacao(id, dados).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/observacoes/{observacaoId}")
    public ResponseEntity<ProjetoDTO> excluirObservacao(@PathVariable Long id, @PathVariable Long observacaoId) {
        return service.excluirObservacao(id, observacaoId).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> tratarDadosInvalidos() { return ResponseEntity.badRequest().build(); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Void> tratarConflito() { return ResponseEntity.status(HttpStatus.CONFLICT).build(); }
}
