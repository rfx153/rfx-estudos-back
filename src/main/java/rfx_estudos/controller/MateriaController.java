package rfx_estudos.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ExceptionHandler;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.Categoria;
import rfx_estudos.repository.CategoriaRepository;
import rfx_estudos.repository.MateriaRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/materias")
@CrossOrigin(origins = "${app.frontend.url}")
public class MateriaController {

    @Autowired
    private MateriaRepository materiaRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @GetMapping
    public List<Materia> listarTodas(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(defaultValue = "false") boolean incluirInativas) {
        if (categoriaId != null) {
            return incluirInativas
                    ? materiaRepository.findDistinctByCategoriasIdOrderByNomeAsc(categoriaId)
                    : materiaRepository.findDistinctByCategoriasIdAndAtivoTrueOrderByNomeAsc(categoriaId);
        }
        return incluirInativas
                ? materiaRepository.findAllByOrderByNomeAsc()
                : materiaRepository.findByAtivoTrueOrderByNomeAsc();
    }

    @PostMapping
    public ResponseEntity<Materia> criar(@RequestBody Materia materia) {
        String nome = normalizarNome(materia.getNome());
        if (nome == null) {
            return ResponseEntity.badRequest().build();
        }
        if (materiaRepository.contarPorNomeNormalizado(nome, null) > 0) {
            return ResponseEntity.status(409).build();
        }

        materia.setId(null);
        materia.setNome(nome);
        materia.setAtivo(true);
        materia.setCategorias(categoriasExistentes(materia, Set.of()));
        Materia novaMateria = materiaRepository.save(materia);
        return ResponseEntity.ok(novaMateria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Materia> atualizar(@PathVariable Long id, @RequestBody Materia dados) {
        return materiaRepository.findByIdAndAtivoTrue(id)
                .map(materia -> {
                    String nome = normalizarNome(dados.getNome());
                    if (nome == null) {
                        return ResponseEntity.badRequest().<Materia>build();
                    }
                    if (materiaRepository.contarPorNomeNormalizado(nome, id) > 0) {
                        return ResponseEntity.status(409).<Materia>build();
                    }

                    materia.setNome(nome);
                    Set<Long> categoriasAtuais = materia.getCategorias().stream()
                            .map(Categoria::getId)
                            .collect(Collectors.toSet());
                    materia.setCategorias(categoriasExistentes(dados, categoriasAtuais));
                    return ResponseEntity.ok(materiaRepository.save(materia));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private String normalizarNome(String nome) {
        if (nome == null || nome.isBlank()) return null;
        return nome.trim();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        return materiaRepository.findByIdAndAtivoTrue(id)
                .map(materia -> {
                    materia.setAtivo(false);
                    materiaRepository.save(materia);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private Set<Categoria> categoriasExistentes(
            Materia materia,
            Set<Long> categoriasInativasPermitidas) {
        if (materia.getCategorias() == null) return new java.util.HashSet<>();
        return materia.getCategorias().stream()
                .map(categoria -> categoriaRepository.findById(categoria.getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Categoria não encontrada: " + categoria.getId())))
                .peek(categoria -> {
                    if (!Boolean.TRUE.equals(categoria.getAtivo())
                            && !categoriasInativasPermitidas.contains(categoria.getId())) {
                        throw new IllegalArgumentException(
                                "Categoria desativada: " + categoria.getId());
                    }
                })
                .collect(Collectors.toSet());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Void> tratarCategoriaInvalida() {
        return ResponseEntity.badRequest().build();
    }
}
