package rfx_estudos.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Categoria;
import rfx_estudos.repository.CategoriaRepository;

@Service
public class CategoriaService {

    public static final String CATEGORIA_CONCURSO = "CONCURSO";
    public static final String CATEGORIA_SEM_CATEGORIA = "SEM CATEGORIA";

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Categoria> resolver(Long categoriaId) {
        return categoriaId == null
                ? categoriaRepository.findByNomeIgnoreCaseAndAtivoTrue(CATEGORIA_SEM_CATEGORIA)
                : categoriaRepository.findByIdAndAtivoTrue(categoriaId);
    }
}
