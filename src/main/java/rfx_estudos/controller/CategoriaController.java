package rfx_estudos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rfx_estudos.domain.Categoria;
import rfx_estudos.repository.CategoriaRepository;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "${app.frontend.url}")
public class CategoriaController {

    private static final String COR_PADRAO = "#64748B";
    private static final Set<String> CATEGORIAS_DO_SISTEMA =
            Set.of("CONCURSO", "TECNOLOGIA", "BASE", "TRABALHO", "SEM CATEGORIA");

    @Autowired
    private CategoriaRepository categoriaRepository;

    @GetMapping
    public List<Categoria> listarTodas(
            @RequestParam(defaultValue = "false") boolean incluirInativas) {
        return incluirInativas
                ? categoriaRepository.findAllByOrderByNomeAsc()
                : categoriaRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @PostMapping
    public ResponseEntity<Categoria> criar(@RequestBody Categoria dados) {
        String nome = normalizarNome(dados.getNome());
        if (nome == null) return ResponseEntity.badRequest().build();
        if (categoriaRepository.findByNomeIgnoreCase(nome).isPresent()) {
            return ResponseEntity.status(409).build();
        }

        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setDescricao(normalizarDescricao(dados.getDescricao()));
        categoria.setAtivo(true);
        String cor = dados.getCor() == null ? COR_PADRAO : normalizarCor(dados.getCor());
        if (cor == null) return ResponseEntity.badRequest().build();
        categoria.setCor(cor);
        return ResponseEntity.ok(categoriaRepository.save(categoria));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Categoria> atualizar(@PathVariable Long id, @RequestBody Categoria dados) {
        return categoriaRepository.findById(id)
                .map(categoria -> {
                    String nomeAtual = normalizarNome(categoria.getNome());
                    String nome = dados.getNome() == null
                            ? nomeAtual
                            : normalizarNome(dados.getNome());
                    if (nome == null) {
                        return ResponseEntity.badRequest().<Categoria>build();
                    }
                    if (CATEGORIAS_DO_SISTEMA.contains(nomeAtual)
                            && !nomeAtual.equals(nome)) {
                        return ResponseEntity.status(409).<Categoria>build();
                    }
                    boolean nomeEmUso = categoriaRepository.findByNomeIgnoreCase(nome)
                            .filter(encontrada -> !encontrada.getId().equals(id))
                            .isPresent();
                    if (nomeEmUso) {
                        return ResponseEntity.status(409).<Categoria>build();
                    }
                    categoria.setNome(nome);
                    if (dados.getDescricao() != null) {
                        categoria.setDescricao(normalizarDescricao(dados.getDescricao()));
                    }
                    if (dados.getAtivo() != null) {
                        categoria.setAtivo(dados.getAtivo());
                    }
                    if (dados.getCor() != null) {
                        String cor = normalizarCor(dados.getCor());
                        if (cor == null) {
                            return ResponseEntity.badRequest().<Categoria>build();
                        }
                        categoria.setCor(cor);
                    }
                    return ResponseEntity.ok(categoriaRepository.save(categoria));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return categoriaRepository.findById(id)
                .map(categoria -> {
                    String nome = normalizarNome(categoria.getNome());
                    if (CATEGORIAS_DO_SISTEMA.contains(nome)
                            || categoriaRepository.categoriaEmUso(id)) {
                        return ResponseEntity.status(409).<Void>build();
                    }

                    categoriaRepository.delete(categoria);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private String normalizarNome(String nome) {
        return nome == null || nome.isBlank() ? null : nome.trim().toUpperCase();
    }

    private String normalizarCor(String cor) {
        if (cor == null) return null;
        String normalizada = cor.trim().toUpperCase();
        return normalizada.matches("^#[0-9A-F]{6}$") ? normalizada : null;
    }

    private String normalizarDescricao(String descricao) {
        return descricao == null || descricao.isBlank() ? null : descricao.trim();
    }
}
