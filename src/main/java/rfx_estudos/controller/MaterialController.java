package rfx_estudos.controller;

import java.net.URI;
import java.util.List;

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
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import rfx_estudos.domain.Material;
import rfx_estudos.dto.MaterialItemDTO;
import rfx_estudos.dto.MaterialItemRequestDTO;
import rfx_estudos.dto.MaterialRequestDTO;
import rfx_estudos.service.MaterialService;

@RestController
@RequestMapping("/api/materiais")
@CrossOrigin(origins = "${app.frontend.url}")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public List<Material> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Long tipoMaterialId,
            @RequestParam(defaultValue = "false") boolean incluirInativos) {
        return materialService.pesquisar(nome, tipoMaterialId, incluirInativos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Material> buscarPorId(@PathVariable Long id) {
        return materialService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Material> criar(@RequestBody MaterialRequestDTO dados) {
        return materialService.criar(dados)
                .map(material -> {
                    URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
                            .path("/{id}")
                            .buildAndExpand(material.getId())
                            .toUri();
                    return ResponseEntity.created(localizacao).body(material);
                })
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Material> atualizar(
            @PathVariable Long id,
            @RequestBody MaterialRequestDTO dados) {
        return materialService.atualizar(id, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        return materialService.inativar(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/estrutura")
    public ResponseEntity<List<MaterialItemDTO>> listarEstrutura(@PathVariable Long id) {
        return materialService.listarEstrutura(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/itens")
    public ResponseEntity<MaterialItemDTO> criarItem(
            @PathVariable Long id,
            @RequestBody MaterialItemRequestDTO dados) {
        return materialService.criarItem(id, dados)
                .map(item -> ResponseEntity.created(
                        ServletUriComponentsBuilder.fromCurrentRequest()
                                .path("/{itemId}")
                                .buildAndExpand(item.id())
                                .toUri()).body(item))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}/itens/{itemId}")
    public ResponseEntity<MaterialItemDTO> atualizarItem(
            @PathVariable Long id,
            @PathVariable Long itemId,
            @RequestBody MaterialItemRequestDTO dados) {
        return materialService.atualizarItem(id, itemId, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/{id}/itens/{itemId}")
    public ResponseEntity<Void> inativarItem(
            @PathVariable Long id,
            @PathVariable Long itemId) {
        return materialService.inativarItem(id, itemId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
