package rfx_estudos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import rfx_estudos.domain.MetaConclusaoVinculo;
import rfx_estudos.dto.*;
import rfx_estudos.service.MetaConclusaoService;
import rfx_estudos.service.MetaConclusaoPrazosService;

@RestController
@RequestMapping("/api/metas-conclusao")
public class MetaConclusaoController {
    private final MetaConclusaoService service;
    private final MetaConclusaoPrazosService prazosService;

    public MetaConclusaoController(MetaConclusaoService service, MetaConclusaoPrazosService prazosService) {
        this.service = service;
        this.prazosService = prazosService;
    }

    @GetMapping
    public List<MetaConclusaoDTO> listar(@RequestParam(required = false) Long categoriaId) {
        return service.listar(categoriaId);
    }

    @GetMapping("/prazos")
    public List<MetaConclusaoPrazoDTO> listarPrazos(@RequestParam(required = false) Long categoriaId) {
        return prazosService.listar(categoriaId);
    }

    @GetMapping("/prazo-item")
    public java.util.Map<String, java.time.LocalDate> prazoDoItem(@RequestParam MetaConclusaoVinculo tipoVinculo,
            @RequestParam Long vinculoId, @RequestParam Long categoriaId) {
        var resultado = new java.util.HashMap<String, java.time.LocalDate>();
        resultado.put("dataPrevista", service.prazoDoItem(tipoVinculo, vinculoId, categoriaId));
        return resultado;
    }

    @GetMapping("/opcoes")
    public List<MetaConclusaoOpcaoDTO> listarOpcoes(@RequestParam MetaConclusaoVinculo tipoVinculo,
            @RequestParam Long categoriaId) {
        return service.listarOpcoes(tipoVinculo, categoriaId);
    }

    @PostMapping
    public ResponseEntity<MetaConclusaoDTO> criar(@RequestBody MetaConclusaoRequestDTO dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dados));
    }

    @GetMapping("/conteudos")
    public List<MetaConclusaoDestinoDTO> listarConteudos(@RequestParam MetaConclusaoVinculo contextoTipo,
            @RequestParam Long contextoId, @RequestParam Long categoriaId) {
        return service.listarConteudos(contextoTipo, contextoId, categoriaId);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MetaConclusaoDTO> atualizar(@PathVariable Long id,
            @RequestBody MetaConclusaoRequestDTO dados) {
        return service.atualizar(id, dados).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/conclusao")
    public ResponseEntity<MetaConclusaoDTO> atualizarConclusao(@PathVariable Long id,
            @RequestBody MetaConclusaoStatusDTO dados) {
        return service.atualizarConclusao(id, dados).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return service.excluir(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<java.util.Map<String, String>> dadosInvalidos(IllegalArgumentException erro) {
        return ResponseEntity.badRequest().body(java.util.Map.of("message", erro.getMessage()));
    }
}
