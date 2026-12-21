package rfx_estudos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import rfx_estudos.domain.Planejamento;

import java.util.List;
import java.util.Optional;

public interface PlanejamentoRepository extends JpaRepository<Planejamento, Long> {

    @EntityGraph(attributePaths = {"categoria", "projeto"})
    List<Planejamento> findAllByOrderByNomeAsc();

    @EntityGraph(attributePaths = {"categoria", "projeto"})
    List<Planejamento> findByAtivoTrueOrderByNomeAsc();

    @EntityGraph(attributePaths = {"categoria", "projeto"})
    List<Planejamento> findByCategoriaIdOrderByNomeAsc(Long categoriaId);

    @EntityGraph(attributePaths = {"categoria", "projeto"})
    List<Planejamento> findByCategoriaIdAndAtivoTrueOrderByNomeAsc(Long categoriaId);

    Optional<Planejamento> findByIdAndAtivoTrue(Long id);

    boolean existsByIdAndAtivoTrue(Long id);

    boolean existsByIdAndAtivoTrueAndCategoriaId(Long id, Long categoriaId);

    boolean existsByProjetoId(Long projetoId);
}
