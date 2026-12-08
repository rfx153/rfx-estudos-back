package rfx_estudos.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import rfx_estudos.domain.MetaMensal;
import rfx_estudos.dto.MetaMensalDTO;
import rfx_estudos.dto.MetaMensalResumoDTO;
import rfx_estudos.service.MetaMensalService;

@RestController
@RequestMapping("/api/metas-mensais")
@CrossOrigin(origins = "${app.frontend.url}")
public class MetaMensalController {

    private final MetaMensalService metaMensalService;

    public MetaMensalController(MetaMensalService metaMensalService) {
        this.metaMensalService = metaMensalService;
    }

    @GetMapping("/resumo")
    public ResponseEntity<List<MetaMensalResumoDTO>> resumir(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate mesReferencia,
            @RequestParam(required = false) Long categoriaId) {
        try {
            return ResponseEntity.ok(metaMensalService.resumir(mesReferencia, categoriaId));
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    public ResponseEntity<MetaMensal> criar(@RequestBody MetaMensalDTO dados) {
        return metaMensalService.criar(dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<MetaMensal> atualizar(
            @PathVariable Long id,
            @RequestBody MetaMensalDTO dados) {
        return metaMensalService.atualizar(id, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return metaMensalService.excluir(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
