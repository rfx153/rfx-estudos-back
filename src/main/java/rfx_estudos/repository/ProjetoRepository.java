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
    // As coleções são carregadas em lote pelo default_batch_fetch_size. Buscar as
    // três coleções no mesmo EntityGraph cria um produto cartesiano grande e pode
    // derrubar a consulta antes mesmo de o serviço montar o DTO.
    @EntityGraph(attributePaths = "categoria")
    @Query("select p from Projeto p left join p.prazo prazo order by prazo.dataPrevista asc nulls last, p.nome")
    List<Projeto> findAllByOrderByDataFimAscNomeAsc();

    @EntityGraph(attributePaths = "categoria")
    @Query("select p from Projeto p left join p.prazo prazo where p.categoria.id = :categoriaId order by prazo.dataPrevista asc nulls last, p.nome")
    List<Projeto> findByCategoriaIdOrderByDataFimAscNomeAsc(@Param("categoriaId") Long categoriaId);

    @Override
    @EntityGraph(attributePaths = "categoria")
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
