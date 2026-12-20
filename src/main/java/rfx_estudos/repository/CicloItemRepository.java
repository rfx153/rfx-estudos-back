package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.CicloItem;

public interface CicloItemRepository extends JpaRepository<CicloItem, Long> {

    @EntityGraph(attributePaths = {
        "materia",
        "planejamentoGrupoMateria",
        "registroConclusao",
        "registroConclusao.materia",
        "registroConclusao.planejamentoMateria.planejamentoGrupoMateria"
    })
    List<CicloItem> findByCicloIdOrderByOrdemAsc(Long cicloId);

    Optional<CicloItem> findByIdAndCicloId(Long id, Long cicloId);

    @EntityGraph(attributePaths = {"materia", "planejamentoGrupoMateria", "registroConclusao"})
    @Query(value = """
            SELECT ci.*
              FROM ciclo_itens ci
              LEFT JOIN registros registro
                ON registro.id = ci.registro_conclusao_fk
             WHERE ci.ciclo_fk = :cicloId
               AND ci.usuario_fk = :usuarioId
               AND ci.concluido_em IS NOT NULL
               AND (
                    ci.registro_conclusao_fk IS NULL
                    OR registro.usuario_fk = :usuarioId
               )
             ORDER BY ci.concluido_em DESC, ci.id DESC
             LIMIT 1
            """, nativeQuery = true)
    Optional<CicloItem> buscarUltimoConcluidoDoUsuario(
            @Param("cicloId") Long cicloId,
            @Param("usuarioId") Long usuarioId);

    boolean existsByCicloIdAndMateriaId(Long cicloId, Long materiaId);

    boolean existsByCicloId(Long cicloId);

    boolean existsByCicloIdAndPlanejamentoGrupoMateriaId(Long cicloId, Long grupoId);

    List<CicloItem> findByRegistroConclusaoId(Long registroId);

    @Query(value = """
            SELECT DISTINCT ci.*
              FROM ciclo_itens ci
              JOIN ciclos c ON c.id = ci.ciclo_fk
              LEFT JOIN planejamento_grupos_materias pg
                ON pg.id = ci.planejamento_grupo_materia_fk
              LEFT JOIN planejamento_materias pm
                ON pm.planejamento_grupo_materia_fk = pg.id
              LEFT JOIN planejamentos p
                ON p.id = pg.planejamento_fk
             WHERE c.ativo = TRUE
               AND ci.usuario_fk = :usuarioId
               AND c.usuario_fk = :usuarioId
               AND c.categoria_fk = :categoriaId
               AND ci.ativo = TRUE
               AND (ci.materia_fk IS NOT NULL OR p.ativo = TRUE)
               AND ci.concluido_em IS NULL
               AND (
                    ci.materia_fk = :materiaId
                    OR (
                        :planejamentoId IS NOT NULL
                        AND pg.planejamento_fk = :planejamentoId
                        AND p.ativo = TRUE
                        AND pm.materia_fk = :materiaId
                    )
               )
            """, nativeQuery = true)
    List<CicloItem> buscarPendentesDoRegistro(
            @Param("materiaId") Long materiaId,
            @Param("planejamentoId") Long planejamentoId,
            @Param("categoriaId") Long categoriaId,
            @Param("usuarioId") Long usuarioId);

    @Modifying
    @Query(value = "UPDATE ciclo_itens SET ordem = -ordem WHERE ciclo_fk = :cicloId AND usuario_fk = :usuarioId", nativeQuery = true)
    void tornarOrdensTemporarias(
            @Param("cicloId") Long cicloId,
            @Param("usuarioId") Long usuarioId);

    @Modifying
    @Query(value = "UPDATE ciclo_itens SET ordem = :ordem WHERE id = :id AND ciclo_fk = :cicloId AND usuario_fk = :usuarioId", nativeQuery = true)
    int atualizarOrdem(
            @Param("cicloId") Long cicloId,
            @Param("id") Long id,
            @Param("ordem") Integer ordem,
            @Param("usuarioId") Long usuarioId);
}
