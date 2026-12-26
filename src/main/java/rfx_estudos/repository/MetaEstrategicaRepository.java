package rfx_estudos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rfx_estudos.domain.MetaEstrategica;
import rfx_estudos.domain.PeriodicidadeMetaEstrategica;

public interface MetaEstrategicaRepository extends JpaRepository<MetaEstrategica, Long> {
    @EntityGraph(attributePaths = "categoria")
    @Query("""
        select m from MetaEstrategica m
        where m.usuarioId = :usuarioId and m.categoria.usuarioId = :usuarioId
          and m.periodicidade = :periodicidade and m.periodoReferencia = :referencia
          and (:categoriaId is null or m.categoria.id = :categoriaId)
        order by m.categoria.nome, m.nome, m.id
        """)
    List<MetaEstrategica> listar(@Param("usuarioId") Long usuarioId,
            @Param("periodicidade") PeriodicidadeMetaEstrategica periodicidade,
            @Param("referencia") LocalDate referencia, @Param("categoriaId") Long categoriaId);
    @EntityGraph(attributePaths = "categoria")
    Optional<MetaEstrategica> findByIdAndUsuarioId(Long id, Long usuarioId);
}
