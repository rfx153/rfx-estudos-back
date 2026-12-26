package rfx_estudos.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.service.MetaEstrategicaService;

@RestController
@RequestMapping("/api/metas-estrategicas")
public class MetaEstrategicaController {
    private final MetaEstrategicaService service;
    public MetaEstrategicaController(MetaEstrategicaService service) { this.service = service; }
    @GetMapping
    public List<MetaEstrategicaDTO> listar(@RequestParam PeriodicidadeMetaEstrategica periodicidade,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate referencia,
            @RequestParam(required = false) Long categoriaId) {
        return service.listar(periodicidade, referencia, categoriaId);
    }
    @PostMapping
    public ResponseEntity<MetaEstrategicaDTO> criar(@RequestBody MetaEstrategicaRequestDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dados));
    }
    @PutMapping("/{id}")
    public ResponseEntity<MetaEstrategicaDTO> atualizar(@PathVariable Long id, @RequestBody MetaEstrategicaRequestDTO dados) {
        return service.atualizar(id, dados).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    public record StatusRequest(StatusMetaEstrategica status) {}
    @PutMapping("/{id}/status")
    public ResponseEntity<MetaEstrategicaDTO> atualizarStatus(@PathVariable Long id, @RequestBody StatusRequest dados) {
        return service.atualizarStatus(id, dados == null ? null : dados.status()).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return service.excluir(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> erro(IllegalArgumentException erro) {
        return ResponseEntity.badRequest().body(Map.of("message", erro.getMessage()));
    }
}
