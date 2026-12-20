package rfx_estudos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.MetaMateria;

public interface MetaMateriaRepository extends JpaRepository<MetaMateria, Long> {

    @EntityGraph(attributePaths = {"materia", "categoria"})
    List<MetaMateria> findAllByOrderByMateriaNomeAsc();

    @EntityGraph(attributePaths = {"materia", "categoria"})
    List<MetaMateria> findByCategoriaIdOrderByMateriaNomeAsc(Long categoriaId);

    @EntityGraph(attributePaths = {"materia", "categoria"})
    Optional<MetaMateria> findByCategoriaIdAndMateriaId(Long categoriaId, Long materiaId);

    @Query(value = """
            SELECT mm.id AS id,
                   m.id AS "materiaId",
                   m.nome AS "materiaNome",
                   c.id AS "categoriaId",
                   c.nome AS "categoriaNome",
                   c.cor AS "categoriaCor",
                   mm.meta_semanal_minutos AS "metaSemanalMinutos",
                   COALESCE(SUM(EXTRACT(EPOCH FROM r.tempo_estudado) / 60), 0)::BIGINT
                       AS "tempoRealizadoMinutos"
              FROM metas_materias mm
              JOIN materias m ON m.id = mm.materia_fk
              JOIN categorias c ON c.id = mm.categoria_fk
              LEFT JOIN registros r ON r.materia_fk = m.id
                   AND r.categoria_fk = mm.categoria_fk
                   AND r.usuario_fk = :usuarioId
                   AND r.data_estudo BETWEEN :inicio AND :fim
             WHERE mm.usuario_fk = :usuarioId
               AND m.usuario_fk = :usuarioId
               AND c.usuario_fk = :usuarioId
               AND (:categoriaId IS NULL OR mm.categoria_fk = :categoriaId)
             GROUP BY mm.id, c.id, c.nome, c.cor, m.id, m.nome, mm.meta_semanal_minutos
             ORDER BY c.nome, m.nome
            """, nativeQuery = true)
    List<ResumoMetaMateriaProjection> resumirPorPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            @Param("categoriaId") Long categoriaId,
            @Param("usuarioId") Long usuarioId);

    interface ResumoMetaMateriaProjection {
        Long getId();
        Long getCategoriaId();
        String getCategoriaNome();
        String getCategoriaCor();
        Long getMateriaId();
        String getMateriaNome();
        Integer getMetaSemanalMinutos();
        Long getTempoRealizadoMinutos();
    }
}
