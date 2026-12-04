package rfx_estudos.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import rfx_estudos.domain.TipoMaterial;
import rfx_estudos.service.PlanejamentoConflitoException;
import rfx_estudos.service.TipoMaterialService;

@RestController
@RequestMapping("/api/tipos-material")
@CrossOrigin(origins = "${app.frontend.url}")
public class TipoMaterialController {

    private final TipoMaterialService service;

    public TipoMaterialController(TipoMaterialService service) {
        this.service = service;
    }

    @GetMapping
    public List<TipoMaterial> listar() {
        return service.listar();
    }

    @PostMapping
    public ResponseEntity<TipoMaterial> criar(@RequestBody TipoMaterial dados) {
        return service.criar(dados)
                .map(tipo -> {
                    URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
                            .path("/{id}")
                            .buildAndExpand(tipo.getId())
                            .toUri();
                    return ResponseEntity.created(localizacao).body(tipo);
                })
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<TipoMaterial> atualizar(
            @PathVariable Long id,
            @RequestBody TipoMaterial dados) {
        return service.atualizar(id, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @ExceptionHandler(PlanejamentoConflitoException.class)
    public ResponseEntity<Void> tratarConflito() {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
