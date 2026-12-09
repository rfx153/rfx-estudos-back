package rfx_estudos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.MetaDiaria;

public interface MetaDiariaRepository extends JpaRepository<MetaDiaria, Long> {

    Optional<MetaDiaria> findByCategoriaIdAndData(Long categoriaId, LocalDate data);

    @Query(value = """
            SELECT md.id AS id,
                   md.data AS data,
                   c.id AS "categoriaId",
                   c.nome AS "categoriaNome",
                   c.cor AS "categoriaCor",
                   md.meta_minutos AS "metaMinutos",
                   COALESCE(SUM(EXTRACT(EPOCH FROM r.tempo_estudado) / 60), 0)::BIGINT
                       AS "tempoRealizadoMinutos"
              FROM metas_diarias md
              JOIN categorias c ON c.id = md.categoria_fk
              LEFT JOIN registros r ON r.data_estudo = md.data
                   AND r.categoria_fk = md.categoria_fk
             WHERE md.data BETWEEN :inicio AND :fim
               AND (:categoriaId IS NULL OR md.categoria_fk = :categoriaId)
             GROUP BY md.id, c.id, c.nome, c.cor, md.data, md.meta_minutos
             ORDER BY md.data, c.nome
            """, nativeQuery = true)
    List<ResumoMetaDiariaProjection> resumirPorPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            @Param("categoriaId") Long categoriaId);

    interface ResumoMetaDiariaProjection {
        Long getId();
        Long getCategoriaId();
        String getCategoriaNome();
        String getCategoriaCor();
        LocalDate getData();
        Integer getMetaMinutos();
        Long getTempoRealizadoMinutos();
    }
}
