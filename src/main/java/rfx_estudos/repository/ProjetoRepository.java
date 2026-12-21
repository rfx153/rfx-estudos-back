package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rfx_estudos.domain.Projeto;
import rfx_estudos.dto.ProjetoOpcaoDTO;

public interface ProjetoRepository extends JpaRepository<Projeto, Long> {
    @EntityGraph(attributePaths = {"categoria", "materias", "materiais", "materiais.tipoMaterial", "planejamentos"})
    List<Projeto> findAllByOrderByDataFimAscNomeAsc();

    @EntityGraph(attributePaths = {"categoria", "materias", "materiais", "materiais.tipoMaterial", "planejamentos"})
    List<Projeto> findByCategoriaIdOrderByDataFimAscNomeAsc(Long categoriaId);

    @Override
    @EntityGraph(attributePaths = {"categoria", "materias", "materiais", "materiais.tipoMaterial", "planejamentos"})
    Optional<Projeto> findById(Long id);

    boolean existsByPlanejamentosId(Long planejamentoId);

    @Query("""
            select new rfx_estudos.dto.ProjetoOpcaoDTO(p.id, p.nome, p.categoria.id)
            from Projeto p
            where (:categoriaId is null or p.categoria.id = :categoriaId)
            order by lower(p.nome)
            """)
    List<ProjetoOpcaoDTO> listarOpcoes(@Param("categoriaId") Long categoriaId);
}
