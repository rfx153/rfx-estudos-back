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

import rfx_estudos.domain.QuestaoDiscursiva;
import rfx_estudos.dto.QuestaoDiscursivaRequestDTO;
import rfx_estudos.dto.CorrecaoDiscursivaResumoDTO;
import rfx_estudos.dto.CorrecaoDiscursivaRequestDTO;
import rfx_estudos.service.QuestaoDiscursivaService;

@RestController
@RequestMapping("/api/planejamentos/{planejamentoId}/discursivas")
@CrossOrigin(origins = "${app.frontend.url}")
public class QuestaoDiscursivaController {

    private final QuestaoDiscursivaService questaoDiscursivaService;

    public QuestaoDiscursivaController(QuestaoDiscursivaService questaoDiscursivaService) {
        this.questaoDiscursivaService = questaoDiscursivaService;
    }

    @GetMapping
    public ResponseEntity<List<QuestaoDiscursiva>> listar(
            @PathVariable Long planejamentoId,
            @RequestParam(defaultValue = "false") boolean incluirInativas) {
        return questaoDiscursivaService.listar(planejamentoId, incluirInativas)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/correcoes")
    public ResponseEntity<List<CorrecaoDiscursivaResumoDTO>> listarCorrecoes(
            @PathVariable Long planejamentoId) {
        return questaoDiscursivaService.listarCorrecoes(planejamentoId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuestaoDiscursiva> buscar(
            @PathVariable Long planejamentoId,
            @PathVariable Long id) {
        return questaoDiscursivaService.buscar(planejamentoId, id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/correcoes")
    public ResponseEntity<CorrecaoDiscursivaResumoDTO> adicionarCorrecao(
            @PathVariable Long planejamentoId,
            @PathVariable Long id,
            @RequestBody CorrecaoDiscursivaRequestDTO dados) {
        return questaoDiscursivaService.adicionarCorrecao(planejamentoId, id, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping
    public ResponseEntity<QuestaoDiscursiva> criar(
            @PathVariable Long planejamentoId,
            @RequestBody QuestaoDiscursivaRequestDTO dados) {
        return questaoDiscursivaService.criar(planejamentoId, dados)
                .map(questao -> {
                    URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
                            .path("/{id}")
                            .buildAndExpand(questao.getId())
                            .toUri();
                    return ResponseEntity.created(localizacao).body(questao);
                })
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuestaoDiscursiva> atualizar(
            @PathVariable Long planejamentoId,
            @PathVariable Long id,
            @RequestBody QuestaoDiscursivaRequestDTO dados) {
        return questaoDiscursivaService.atualizar(planejamentoId, id, dados)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(
            @PathVariable Long planejamentoId,
            @PathVariable Long id) {
        return questaoDiscursivaService.inativar(planejamentoId, id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
