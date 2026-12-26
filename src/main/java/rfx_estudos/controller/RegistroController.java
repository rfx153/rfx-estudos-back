package rfx_estudos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import rfx_estudos.domain.Registro;
import rfx_estudos.repository.RegistroRepository;
import rfx_estudos.service.RegistroService;
import rfx_estudos.security.UsuarioAtual;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api/registros")
public class RegistroController {

    @Autowired
    private RegistroRepository registroRepository;

    @Autowired
    private RegistroService registroService;

    @Autowired
    private UsuarioAtual usuarioAtual;

    public record ResumoPainelCategoria(Long categoriaId, long minutosSemana, long minutosMes) {}

    @GetMapping("/resumo-painel")
    public List<ResumoPainelCategoria> resumirPainel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        LocalDate inicioSemana = data.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDate fimSemana = inicioSemana.plusDays(6);
        LocalDate inicioMes = data.withDayOfMonth(1);
        LocalDate fimMes = data.with(java.time.temporal.TemporalAdjusters.lastDayOfMonth());
        LocalDate inicioConsulta = inicioSemana.isBefore(inicioMes) ? inicioSemana : inicioMes;
        LocalDate fimConsulta = fimSemana.isAfter(fimMes) ? fimSemana : fimMes;
        return registroRepository.resumirPainel(usuarioAtual.id(), inicioSemana, fimSemana, inicioMes,
                fimMes, inicioConsulta, fimConsulta).stream()
                .map(linha -> new ResumoPainelCategoria(linha.getCategoriaId(), linha.getMinutosSemana(), linha.getMinutosMes()))
                .toList();
    }

    // Rota: http://localhost:8080/api/registros (Listar histórico completo ordenado por data)
    @GetMapping
    public List<Registro> listarHistorico(
            @RequestParam(required = false) Long categoriaId) {
        return categoriaId == null
                ? registroRepository.findAllByOrderByDataEstudoDesc()
                : registroRepository.findByCategoriaIdOrderByDataEstudoDesc(categoriaId);
    }

    @GetMapping("/hoje")
    public List<Registro> listarRegistrosDeHoje(
            @RequestParam(required = false) Long categoriaId) {
         LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));

        return categoriaId == null
                ? registroRepository.findByDataEstudoOrderByDataEstudoDesc(hoje)
                : registroRepository.findByCategoriaIdAndDataEstudoOrderByDataEstudoDesc(
                        categoriaId, hoje);
    }

    @GetMapping("/total")
    public long contarRegistros(@RequestParam(required = false) Long categoriaId) {
        return categoriaId == null
                ? registroRepository.count()
                : registroRepository.countByCategoriaId(categoriaId);
    }

    @GetMapping("/recentes")
    public Page<Registro> listarRecentes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Integer size,
            @RequestParam(defaultValue = "100") int limite,
            @RequestParam(required = false) Long materiaId,
            @RequestParam(required = false) Long assuntoId,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) Long tipoRegistroId,
            @RequestParam(required = false) Long categoriaId
    ) {
        int tamanhoSolicitado = size != null ? size : limite;
        int tamanhoSeguro = Math.min(Math.max(tamanhoSolicitado, 1), 50);
        int paginaSegura = Math.max(page, 0);
        PageRequest pagina = PageRequest.of(
                paginaSegura,
                tamanhoSeguro,
                Sort.by(Sort.Direction.DESC, "dataEstudo").and(Sort.by(Sort.Direction.DESC, "id"))
        );

        return registroRepository.buscarHistoricoFiltrado(
                materiaId,
                assuntoId,
                materialId,
                tipoRegistroId,
                categoriaId,
                pagina);
    }

    // Rota: http://localhost:8080/api/registros (Salvar uma nova sessão realizada)
    @PostMapping
    public ResponseEntity<Registro> salvarSessao(@RequestBody Registro novoRegistro) {
        return registroService.criar(novoRegistro)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Registro> atualizar(@PathVariable Long id, @RequestBody Registro registroAtualizado) {
        return registroService.atualizar(id, registroAtualizado)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!registroService.excluir(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
