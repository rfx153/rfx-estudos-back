package rfx_estudos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.MetaSemanal;

public interface MetaSemanalRepository extends JpaRepository<MetaSemanal, Long> {

    Optional<MetaSemanal> findByCategoriaIdAndInicioSemana(
            Long categoriaId,
            LocalDate inicioSemana);

    @Query(value = """
            SELECT ms.id AS id,
                   ms.inicio_semana AS "inicioSemana",
                   c.id AS "categoriaId",
                   c.nome AS "categoriaNome",
                   c.cor AS "categoriaCor",
                   ms.meta_minutos AS "metaMinutos",
                   COALESCE(SUM(EXTRACT(EPOCH FROM r.tempo_estudado) / 60), 0)::BIGINT
                       AS "tempoRealizadoMinutos"
              FROM metas_semanais ms
              JOIN categorias c ON c.id = ms.categoria_fk
              LEFT JOIN registros r
                ON r.data_estudo BETWEEN ms.inicio_semana AND (ms.inicio_semana + 6)
               AND r.categoria_fk = ms.categoria_fk
             WHERE ms.inicio_semana = :inicioSemana
               AND (:categoriaId IS NULL OR ms.categoria_fk = :categoriaId)
             GROUP BY ms.id, c.id, c.nome, c.cor, ms.inicio_semana, ms.meta_minutos
             ORDER BY c.nome
            """, nativeQuery = true)
    List<ResumoMetaSemanalProjection> resumir(
            @Param("inicioSemana") LocalDate inicioSemana,
            @Param("categoriaId") Long categoriaId);

    interface ResumoMetaSemanalProjection {
        Long getId();
        Long getCategoriaId();
        String getCategoriaNome();
        String getCategoriaCor();
        LocalDate getInicioSemana();
        Integer getMetaMinutos();
        Long getTempoRealizadoMinutos();
    }
}
