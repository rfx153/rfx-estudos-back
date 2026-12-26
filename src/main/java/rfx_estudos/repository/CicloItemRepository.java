package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.CicloItem;
import rfx_estudos.dto.CicloItemLeituraLinha;

public interface CicloItemRepository extends JpaRepository<CicloItem, Long> {

    @Query(value = """
            SELECT item.id AS "id",
                   item.usuario_fk AS "usuarioId",
                   item.concluido_em AS "concluidoEm",
                   item.ordem AS "ordem",
                   item.ativo AS "ativo",
                   materia.id AS "materiaId",
                   materia.nome AS "materiaNome",
                   materia.ativo AS "materiaAtiva",
                   grupo.id AS "grupoId",
                   grupo.nome AS "grupoNome",
                   grupo.peso AS "grupoPeso",
                   grupo.dificuldade AS "grupoDificuldade",
                   grupo.ordem AS "grupoOrdem",
                   grupo_prazo.data_prevista AS "grupoDataPrevista",
                   grupo.data_finalizada AS "grupoDataFinalizada",
                   grupo.observacoes AS "grupoObservacoes",
                   registro.id AS "registroId",
                   registro.usuario_fk AS "registroUsuarioId",
                   registro.concluido AS "registroConcluido",
                   registro.questoes_feitas AS "registroQuestoesFeitas",
                   registro.questoes_acertadas AS "registroQuestoesAcertadas",
                   registro.data_estudo AS "registroDataEstudo",
                   registro.horario_inicio AS "registroHorarioInicio",
                   registro.tempo_estudado AS "registroTempoEstudado",
                   registro.observacoes AS "registroObservacoes",
                   registro_materia.id AS "registroMateriaId",
                   registro_materia.nome AS "registroMateriaNome",
                   registro_materia.ativo AS "registroMateriaAtiva",
                   registro_planejamento_materia.id AS "registroPlanejamentoMateriaId",
                   registro_grupo.id AS "registroGrupoId",
                   registro_grupo.nome AS "registroGrupoNome",
                   registro_grupo.peso AS "registroGrupoPeso",
                   registro_grupo.dificuldade AS "registroGrupoDificuldade",
                   registro_grupo.ordem AS "registroGrupoOrdem",
                   registro_grupo_prazo.data_prevista AS "registroGrupoDataPrevista",
                   registro_grupo.data_finalizada AS "registroGrupoDataFinalizada",
                   registro_grupo.observacoes AS "registroGrupoObservacoes"
              FROM ciclo_itens item
              LEFT JOIN materias materia
                ON materia.id = item.materia_fk
               AND materia.usuario_fk = item.usuario_fk
              LEFT JOIN planejamento_grupos_materias grupo
                ON grupo.id = item.planejamento_grupo_materia_fk
               AND grupo.usuario_fk = item.usuario_fk
              LEFT JOIN prazos grupo_prazo
                ON grupo_prazo.id = grupo.prazo_fk AND grupo_prazo.usuario_fk = item.usuario_fk
              LEFT JOIN registros registro
                ON registro.id = item.registro_conclusao_fk
               AND registro.usuario_fk = item.usuario_fk
              LEFT JOIN materias registro_materia
                ON registro_materia.id = registro.materia_fk
               AND registro_materia.usuario_fk = item.usuario_fk
              LEFT JOIN planejamento_materias registro_planejamento_materia
                ON registro_planejamento_materia.id = registro.planejamento_materia_fk
               AND registro_planejamento_materia.usuario_fk = item.usuario_fk
              LEFT JOIN planejamento_grupos_materias registro_grupo
                ON registro_grupo.id = registro_planejamento_materia.planejamento_grupo_materia_fk
               AND registro_grupo.usuario_fk = item.usuario_fk
              LEFT JOIN prazos registro_grupo_prazo
                ON registro_grupo_prazo.id = registro_grupo.prazo_fk AND registro_grupo_prazo.usuario_fk = item.usuario_fk
             WHERE item.ciclo_fk = :cicloId
               AND item.usuario_fk = :usuarioId
             ORDER BY item.ordem
            """, nativeQuery = true)
    List<CicloItemLeituraLinha> listarItensParaLeitura(
            @Param("cicloId") Long cicloId,
            @Param("usuarioId") Long usuarioId);

    @Modifying(flushAutomatically = true)
    @Query(value = """
            UPDATE ciclo_itens
               SET registro_conclusao_fk = NULL,
                   concluido_em = NULL
             WHERE ciclo_fk = :cicloId
               AND usuario_fk = :usuarioId
               AND (
                    registro_conclusao_fk IS NOT NULL
                    OR concluido_em IS NOT NULL
               )
            """, nativeQuery = true)
    int reiniciar(
            @Param("cicloId") Long cicloId,
            @Param("usuarioId") Long usuarioId);

    @EntityGraph(attributePaths = {
        "materia",
        "planejamentoGrupoMateria",
        "registroConclusao"
    })
    List<CicloItem> findByCicloIdOrderByOrdemAsc(Long cicloId);

    Optional<CicloItem> findByIdAndCicloId(Long id, Long cicloId);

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
