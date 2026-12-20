package rfx_estudos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import rfx_estudos.domain.Ciclo;

public interface CicloRepository extends JpaRepository<Ciclo, Long> {
    @EntityGraph(attributePaths = "categoria")
    List<Ciclo> findAllByOrderByNomeAsc();

    @EntityGraph(attributePaths = "categoria")
    List<Ciclo> findByCategoriaIdOrderByNomeAsc(Long categoriaId);
}
