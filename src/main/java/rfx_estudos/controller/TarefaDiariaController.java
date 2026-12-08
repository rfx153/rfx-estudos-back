package rfx_estudos.controller;

import java.net.URI;
import java.time.LocalDate;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import rfx_estudos.dto.TarefaDiariaConclusaoDTO;
import rfx_estudos.dto.TarefaDiariaBlocoOpcaoDTO;
import rfx_estudos.dto.TarefaDiariaDTO;
import rfx_estudos.dto.TarefaDiariaRequestDTO;
import rfx_estudos.dto.TarefasDiariasResumoDTO;
import rfx_estudos.service.TarefaDiariaService;

@RestController
@RequestMapping("/api/tarefas-diarias")
@CrossOrigin(origins = "${app.frontend.url}")
public class TarefaDiariaController {

    private final TarefaDiariaService tarefaService;

    public TarefaDiariaController(TarefaDiariaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    public TarefasDiariasResumoDTO resumir(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam(required = false) Long categoriaId) {
        return tarefaService.resumir(data, categoriaId);
    }

    @GetMapping("/blocos-materias")
    public java.util.List<TarefaDiariaBlocoOpcaoDTO> listarBlocos(
            @RequestParam(required = false) Long categoriaId) {
        return tarefaService.listarBlocos(categoriaId);
    }

    @PostMapping
    public ResponseEntity<TarefaDiariaDTO> criar(@RequestBody TarefaDiariaRequestDTO dados) {
        TarefaDiariaDTO tarefa = tarefaService.criar(dados);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(tarefa.id()).toUri();
        return ResponseEntity.created(localizacao).body(tarefa);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TarefaDiariaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody TarefaDiariaRequestDTO dados) {
        return tarefaService.atualizar(id, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/conclusao")
    public ResponseEntity<TarefaDiariaDTO> atualizarConclusao(
            @PathVariable Long id,
            @RequestBody TarefaDiariaConclusaoDTO dados) {
        return tarefaService.atualizarConclusao(id, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return tarefaService.excluir(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> tratarDadosInvalidos() {
        return ResponseEntity.badRequest().build();
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Void> tratarConflito() {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
