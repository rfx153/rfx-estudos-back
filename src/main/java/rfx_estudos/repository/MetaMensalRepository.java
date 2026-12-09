package rfx_estudos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.MetaMensal;

public interface MetaMensalRepository extends JpaRepository<MetaMensal, Long> {

    Optional<MetaMensal> findByCategoriaIdAndMesReferencia(
            Long categoriaId,
            LocalDate mesReferencia);

    @Query(value = """
            SELECT mm.id AS id,
                   c.id AS "categoriaId",
                   c.nome AS "categoriaNome",
                   c.cor AS "categoriaCor",
                   mm.mes_referencia AS "mesReferencia",
                   mm.meta_minutos AS "metaMinutos",
                   COALESCE(SUM(EXTRACT(EPOCH FROM r.tempo_estudado) / 60), 0)::BIGINT
                       AS "tempoRealizadoMinutos"
              FROM metas_mensais mm
              JOIN categorias c ON c.id = mm.categoria_fk
              LEFT JOIN registros r
                ON r.categoria_fk = mm.categoria_fk
               AND r.data_estudo >= mm.mes_referencia
               AND r.data_estudo < (mm.mes_referencia + INTERVAL '1 month')
             WHERE mm.mes_referencia = :mesReferencia
               AND (:categoriaId IS NULL OR mm.categoria_fk = :categoriaId)
             GROUP BY mm.id, c.id, c.nome, c.cor, mm.mes_referencia, mm.meta_minutos
             ORDER BY c.nome
            """, nativeQuery = true)
    List<ResumoMetaMensalProjection> resumir(
            @Param("mesReferencia") LocalDate mesReferencia,
            @Param("categoriaId") Long categoriaId);

    interface ResumoMetaMensalProjection {
        Long getId();
        Long getCategoriaId();
        String getCategoriaNome();
        String getCategoriaCor();
        LocalDate getMesReferencia();
        Integer getMetaMinutos();
        Long getTempoRealizadoMinutos();
    }
}
