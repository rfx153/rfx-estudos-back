package rfx_estudos.controller;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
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
import org.springframework.web.bind.annotation.RestController;

import rfx_estudos.domain.Material;
import rfx_estudos.dto.MaterialVinculoRequestDTO;
import rfx_estudos.dto.PlanejamentoAssuntoOpcaoDTO;
import rfx_estudos.dto.PlanejamentoMaterialDTO;
import rfx_estudos.dto.PlanejamentoMaterialEtapaDTO;
import rfx_estudos.dto.PlanejamentoMaterialEtapaRequestDTO;
import rfx_estudos.dto.PlanejamentoMaterialModoRequestDTO;
import rfx_estudos.dto.PlanejamentoMaterialTipoRegistroRequestDTO;
import rfx_estudos.service.PlanejamentoConflitoException;
import rfx_estudos.service.PlanejamentoMaterialService;

@RestController
@RequestMapping("/api/planejamentos")
@CrossOrigin(origins = "${app.frontend.url}")
public class PlanejamentoMaterialController {

    private final PlanejamentoMaterialService service;

    public PlanejamentoMaterialController(PlanejamentoMaterialService service) {
        this.service = service;
    }

    @GetMapping("/{planejamentoId}/materiais")
    public ResponseEntity<List<PlanejamentoMaterialDTO>> listarDoPlanejamento(
            @PathVariable Long planejamentoId) {
        return service.listarDoPlanejamento(planejamentoId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{planejamentoId}/materiais")
    public ResponseEntity<PlanejamentoMaterialDTO> vincularNoPlanejamento(
            @PathVariable Long planejamentoId,
            @RequestBody MaterialVinculoRequestDTO dados) {
        if (dados == null || dados.getMaterialId() == null) {
            return ResponseEntity.badRequest().build();
        }
        return service.vincularNoPlanejamento(
                        planejamentoId,
                        dados.getMaterialId(),
                        dados.getTipoRegistroId())
                .map(vinculo -> ResponseEntity.status(HttpStatus.CREATED).body(vinculo))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{planejamentoId}/materiais/{vinculoId}")
    public ResponseEntity<Void> removerDoPlanejamento(
            @PathVariable Long planejamentoId,
            @PathVariable Long vinculoId) {
        return service.removerDoPlanejamento(planejamentoId, vinculoId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/{planejamentoId}/materiais/{vinculoId}/modo")
    public ResponseEntity<PlanejamentoMaterialDTO> atualizarModo(
            @PathVariable Long planejamentoId,
            @PathVariable Long vinculoId,
            @RequestBody PlanejamentoMaterialModoRequestDTO dados) {
        if (dados == null || dados.modo() == null) return ResponseEntity.badRequest().build();
        return service.atualizarModo(planejamentoId, vinculoId, dados.modo())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{planejamentoId}/materiais/{vinculoId}/tipo-registro")
    public ResponseEntity<PlanejamentoMaterialDTO> atualizarTipoRegistro(
            @PathVariable Long planejamentoId,
            @PathVariable Long vinculoId,
            @RequestBody PlanejamentoMaterialTipoRegistroRequestDTO dados) {
        if (dados == null) return ResponseEntity.badRequest().build();
        return service.atualizarTipoRegistro(planejamentoId, vinculoId, dados.tipoRegistroId())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{planejamentoId}/materiais/{vinculoId}/etapas")
    public ResponseEntity<List<PlanejamentoMaterialEtapaDTO>> listarEtapas(
            @PathVariable Long planejamentoId,
            @PathVariable Long vinculoId) {
        return service.listarEtapas(planejamentoId, vinculoId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{planejamentoId}/materiais/{vinculoId}/etapas")
    public ResponseEntity<PlanejamentoMaterialEtapaDTO> criarEtapa(
            @PathVariable Long planejamentoId,
            @PathVariable Long vinculoId,
            @RequestBody PlanejamentoMaterialEtapaRequestDTO dados) {
        return service.criarEtapa(planejamentoId, vinculoId, dados)
                .map(etapa -> ResponseEntity.status(HttpStatus.CREATED).body(etapa))
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{planejamentoId}/materiais/{vinculoId}/etapas/{etapaId}")
    public ResponseEntity<PlanejamentoMaterialEtapaDTO> atualizarEtapa(
            @PathVariable Long planejamentoId,
            @PathVariable Long vinculoId,
            @PathVariable Long etapaId,
            @RequestBody PlanejamentoMaterialEtapaRequestDTO dados) {
        return service.atualizarEtapa(planejamentoId, vinculoId, etapaId, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/{planejamentoId}/materiais/{vinculoId}/etapas/{etapaId}")
    public ResponseEntity<Void> removerEtapa(
            @PathVariable Long planejamentoId,
            @PathVariable Long vinculoId,
            @PathVariable Long etapaId) {
        return service.removerEtapa(planejamentoId, vinculoId, etapaId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{planejamentoId}/materias/{planejamentoMateriaId}/materiais")
    public ResponseEntity<List<PlanejamentoMaterialDTO>> listarDaMateria(
            @PathVariable Long planejamentoId,
            @PathVariable Long planejamentoMateriaId) {
        return service.listarDaMateria(planejamentoId, planejamentoMateriaId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{planejamentoId}/materias/{planejamentoMateriaId}/materiais")
    public ResponseEntity<PlanejamentoMaterialDTO> vincularNaMateria(
            @PathVariable Long planejamentoId,
            @PathVariable Long planejamentoMateriaId,
            @RequestBody MaterialVinculoRequestDTO dados) {
        if (dados == null || dados.getMaterialId() == null) {
            return ResponseEntity.badRequest().build();
        }
        return service.vincularNaMateria(
                        planejamentoId,
                        planejamentoMateriaId,
                        dados.getMaterialId(),
                        dados.getTipoRegistroId())
                .map(vinculo -> ResponseEntity.status(HttpStatus.CREATED).body(vinculo))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{planejamentoId}/materias/{planejamentoMateriaId}/materiais/{vinculoId}")
    public ResponseEntity<Void> removerDaMateria(
            @PathVariable Long planejamentoId,
            @PathVariable Long planejamentoMateriaId,
            @PathVariable Long vinculoId) {
        return service.removerDaMateria(planejamentoId, planejamentoMateriaId, vinculoId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{planejamentoId}/materias/{planejamentoMateriaId}/assuntos")
    public ResponseEntity<List<PlanejamentoAssuntoOpcaoDTO>> listarAssuntos(
            @PathVariable Long planejamentoId,
            @PathVariable Long planejamentoMateriaId) {
        return service.listarAssuntos(planejamentoId, planejamentoMateriaId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{planejamentoId}/materias/{planejamentoMateriaId}/assuntos/{itemId}/materiais")
    public ResponseEntity<List<PlanejamentoMaterialDTO>> listarDoAssunto(
            @PathVariable Long planejamentoId,
            @PathVariable Long planejamentoMateriaId,
            @PathVariable Long itemId) {
        return service.listarDoAssunto(planejamentoId, planejamentoMateriaId, itemId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{planejamentoId}/materias/{planejamentoMateriaId}/assuntos/{itemId}/materiais")
    public ResponseEntity<PlanejamentoMaterialDTO> vincularNoAssunto(
            @PathVariable Long planejamentoId,
            @PathVariable Long planejamentoMateriaId,
            @PathVariable Long itemId,
            @RequestBody MaterialVinculoRequestDTO dados) {
        if (dados == null || dados.getMaterialId() == null) {
            return ResponseEntity.badRequest().build();
        }
        return service.vincularNoAssunto(
                        planejamentoId,
                        planejamentoMateriaId,
                        itemId,
                        dados.getMaterialId(),
                        dados.getTipoRegistroId())
                .map(vinculo -> ResponseEntity.status(HttpStatus.CREATED).body(vinculo))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{planejamentoId}/materias/{planejamentoMateriaId}/assuntos/{itemId}/materiais/{vinculoId}")
    public ResponseEntity<Void> removerDoAssunto(
            @PathVariable Long planejamentoId,
            @PathVariable Long planejamentoMateriaId,
            @PathVariable Long itemId,
            @PathVariable Long vinculoId) {
        return service.removerDoAssunto(
                        planejamentoId,
                        planejamentoMateriaId,
                        itemId,
                        vinculoId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{planejamentoId}/materias/{planejamentoMateriaId}/assuntos/{itemId}/materiais-disponiveis")
    public ResponseEntity<List<Material>> listarDisponiveis(
            @PathVariable Long planejamentoId,
            @PathVariable Long planejamentoMateriaId,
            @PathVariable Long itemId) {
        return service.listarDisponiveis(planejamentoId, planejamentoMateriaId, itemId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @ExceptionHandler({PlanejamentoConflitoException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Void> tratarConflito() {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
