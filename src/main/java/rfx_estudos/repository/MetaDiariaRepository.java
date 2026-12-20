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
                   md.meta_questoes AS "metaQuestoes",
                   md.meta_percentual_acertos AS "metaPercentualAcertos",
                   COALESCE(SUM(EXTRACT(EPOCH FROM r.tempo_estudado) / 60), 0)::BIGINT
                       AS "tempoRealizadoMinutos",
                   COALESCE(SUM(r.questoes_feitas), 0)::BIGINT AS "questoesRealizadas",
                   COALESCE(SUM(r.questoes_acertadas), 0)::BIGINT AS "questoesAcertadas",
                   CASE WHEN COALESCE(SUM(r.questoes_feitas), 0) > 0
                       THEN ROUND(COALESCE(SUM(r.questoes_acertadas), 0)::numeric * 100
                           / SUM(r.questoes_feitas))::INTEGER
                       ELSE NULL
                   END AS "percentualAcertosRealizado"
              FROM metas_diarias md
              JOIN categorias c ON c.id = md.categoria_fk
              LEFT JOIN registros r ON r.data_estudo = md.data
                   AND r.categoria_fk = md.categoria_fk
                   AND r.usuario_fk = :usuarioId
             WHERE md.data BETWEEN :inicio AND :fim
               AND md.usuario_fk = :usuarioId
               AND c.usuario_fk = :usuarioId
               AND (:categoriaId IS NULL OR md.categoria_fk = :categoriaId)
             GROUP BY md.id, c.id, c.nome, c.cor, md.data, md.meta_minutos,
                      md.meta_questoes, md.meta_percentual_acertos
             ORDER BY md.data, c.nome
            """, nativeQuery = true)
    List<ResumoMetaDiariaProjection> resumirPorPeriodo(
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            @Param("categoriaId") Long categoriaId,
            @Param("usuarioId") Long usuarioId);

    interface ResumoMetaDiariaProjection {
        Long getId();
        Long getCategoriaId();
        String getCategoriaNome();
        String getCategoriaCor();
        LocalDate getData();
        Integer getMetaMinutos();
        Integer getMetaQuestoes();
        Integer getMetaPercentualAcertos();
        Long getTempoRealizadoMinutos();
        Long getQuestoesRealizadas();
        Long getQuestoesAcertadas();
        Integer getPercentualAcertosRealizado();
    }
}
