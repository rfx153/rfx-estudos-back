package rfx_estudos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.Planejamento;

import java.util.List;
import java.util.Optional;

public interface PlanejamentoRepository extends JpaRepository<Planejamento, Long> {

    List<Planejamento> findAllByOrderByNomeAsc();

    List<Planejamento> findByAtivoTrueOrderByNomeAsc();

    List<Planejamento> findByCategoriaIdOrderByNomeAsc(Long categoriaId);

    List<Planejamento> findByCategoriaIdAndAtivoTrueOrderByNomeAsc(Long categoriaId);

    Optional<Planejamento> findByIdAndAtivoTrue(Long id);

    boolean existsByIdAndAtivoTrue(Long id);

    boolean existsByIdAndAtivoTrueAndCategoriaId(Long id, Long categoriaId);

    boolean existsByProjetoId(Long projetoId);
}
