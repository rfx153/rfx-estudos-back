package rfx_estudos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import rfx_estudos.domain.Registro;
import rfx_estudos.dto.PlanejamentoAproveitamentoDTO;
import rfx_estudos.dto.ProjetoRegistroLeituraLinha;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistroRepository extends JpaRepository<Registro, Long> {
    interface ResumoPainelLinha {
        Long getCategoriaId();
        Long getMinutosSemana();
        Long getMinutosMes();
    }

    @Query(value = """
            SELECT r.categoria_fk AS "categoriaId",
                   COALESCE(SUM(FLOOR(EXTRACT(EPOCH FROM r.tempo_estudado) / 60))
                     FILTER (WHERE r.data_estudo BETWEEN :inicioSemana AND :fimSemana), 0)::BIGINT AS "minutosSemana",
                   COALESCE(SUM(FLOOR(EXTRACT(EPOCH FROM r.tempo_estudado) / 60))
                     FILTER (WHERE r.data_estudo BETWEEN :inicioMes AND :fimMes), 0)::BIGINT AS "minutosMes"
              FROM registros r
             WHERE r.usuario_fk = :usuarioId
               AND r.data_estudo BETWEEN :inicioConsulta AND :fimConsulta
             GROUP BY r.categoria_fk
            """, nativeQuery = true)
    List<ResumoPainelLinha> resumirPainel(@Param("usuarioId") Long usuarioId,
            @Param("inicioSemana") LocalDate inicioSemana, @Param("fimSemana") LocalDate fimSemana,
            @Param("inicioMes") LocalDate inicioMes, @Param("fimMes") LocalDate fimMes,
            @Param("inicioConsulta") LocalDate inicioConsulta, @Param("fimConsulta") LocalDate fimConsulta);

    @Query(value = """
            SELECT registro.id AS "id",
                   registro.projeto_fk AS "projetoId",
                   registro.usuario_fk AS "usuarioId",
                   registro.concluido AS "concluido",
                   registro.questoes_feitas AS "questoesFeitas",
                   registro.questoes_acertadas AS "questoesAcertadas",
                   registro.data_estudo AS "dataEstudo",
                   registro.horario_inicio AS "horarioInicio",
                   registro.tempo_estudado AS "tempoEstudado",
                   registro.observacoes AS "observacoes",
                   materia.id AS "materiaId",
                   materia.nome AS "materiaNome",
                   materia.ativo AS "materiaAtiva",
                   tipo.id AS "tipoRegistroId",
                   tipo.nome AS "tipoRegistroNome",
                   tipo.ativo AS "tipoRegistroAtivo",
                   tipo.codigo AS "tipoRegistroCodigo",
                   planejamento.id AS "planejamentoId",
                   planejamento.nome AS "planejamentoNome",
                   planejamento.ativo AS "planejamentoAtivo",
                   projeto_etapa.id AS "projetoEtapaId",
                   projeto_etapa.nome AS "projetoEtapaNome",
                   projeto_etapa.status AS "projetoEtapaStatus",
                   projeto_tarefa.id AS "projetoTarefaId",
                   projeto_tarefa.nome AS "projetoTarefaNome",
                   projeto_tarefa.status AS "projetoTarefaStatus",
                   planejamento_etapa.id AS "planejamentoEtapaId",
                   planejamento_etapa.nome AS "planejamentoEtapaNome",
                   planejamento_etapa.status AS "planejamentoEtapaStatus",
                   planejamento_tarefa.id AS "planejamentoTarefaId",
                   planejamento_tarefa.titulo AS "planejamentoTarefaTitulo",
                   planejamento_tarefa.concluida AS "planejamentoTarefaConcluida"
              FROM registros registro
              LEFT JOIN materias materia
                ON materia.id = registro.materia_fk
               AND materia.usuario_fk = registro.usuario_fk
              LEFT JOIN tipos_registro tipo ON tipo.id = registro.tipo_registro_fk
              LEFT JOIN planejamentos planejamento
                ON planejamento.id = registro.planejamento_fk
               AND planejamento.usuario_fk = registro.usuario_fk
              LEFT JOIN projeto_etapas projeto_etapa
                ON projeto_etapa.id = registro.projeto_etapa_fk
               AND projeto_etapa.usuario_fk = registro.usuario_fk
              LEFT JOIN projeto_tarefas projeto_tarefa
                ON projeto_tarefa.id = registro.projeto_tarefa_fk
               AND projeto_tarefa.usuario_fk = registro.usuario_fk
              LEFT JOIN planejamento_etapas planejamento_etapa
                ON planejamento_etapa.id = registro.planejamento_projeto_etapa_fk
               AND planejamento_etapa.usuario_fk = registro.usuario_fk
              LEFT JOIN planejamento_tarefas planejamento_tarefa
                ON planejamento_tarefa.id = registro.planejamento_tarefa_fk
               AND planejamento_tarefa.usuario_fk = registro.usuario_fk
             WHERE registro.projeto_fk IN (:projetoIds)
               AND registro.usuario_fk = :usuarioId
             ORDER BY registro.projeto_fk, registro.data_estudo DESC, registro.id DESC
            """, nativeQuery = true)
    List<ProjetoRegistroLeituraLinha> listarRegistrosDosProjetos(
            @Param("projetoIds") List<Long> projetoIds,
            @Param("usuarioId") Long usuarioId);

    boolean existsByProjetoId(Long projetoId);

    boolean existsByProjetoIdAndPlanejamentoId(Long projetoId, Long planejamentoId);
    
    // Busca todo o seu histórico ordenado pela data mais recente
    List<Registro> findAllByOrderByDataEstudoDesc();

    List<Registro> findByCategoriaIdOrderByDataEstudoDesc(Long categoriaId);

    List<Registro> findByDataEstudoOrderByDataEstudoDesc(LocalDate dataEstudo);

    List<Registro> findByCategoriaIdAndDataEstudoOrderByDataEstudoDesc(
            Long categoriaId,
            LocalDate dataEstudo);

    long countByCategoriaId(Long categoriaId);

    List<Registro> findByOrderByDataEstudoDesc(Pageable pageable);

    List<Registro> findByMateriaIdOrderByDataEstudoDesc(Long materiaId, Pageable pageable);

    @EntityGraph(attributePaths = {
            "materia",
            "categoria",
            "assunto",
            "material",
            "material.tipoMaterial",
            "planejamento",
            "projeto",
            "projetoEtapa",
            "projetoTarefa",
            "tipoRegistro",
            "planejamentoEtapa",
            "planejamentoProjetoEtapa",
            "planejamentoTarefa",
            "planejamentoMateria",
            "planejamentoGrupoAssuntoItem",
            "discursiva",
            "discursiva.questaoDiscursiva",
            "discursiva.correcoes"
    })
    @Query("select r from Registro r")
    Page<Registro> buscarHistorico(Pageable pageable);

    @EntityGraph(attributePaths = {
            "materia",
            "categoria",
            "assunto",
            "material",
            "material.tipoMaterial",
            "planejamento",
            "projeto",
            "projetoEtapa",
            "projetoTarefa",
            "tipoRegistro",
            "planejamentoEtapa",
            "planejamentoProjetoEtapa",
            "planejamentoTarefa",
            "planejamentoMateria",
            "planejamentoGrupoAssuntoItem",
            "discursiva",
            "discursiva.questaoDiscursiva",
            "discursiva.correcoes"
    })
    @Query("select r from Registro r where r.materia.id = :materiaId")
    Page<Registro> buscarHistoricoPorMateria(@Param("materiaId") Long materiaId, Pageable pageable);

    @EntityGraph(attributePaths = {
            "materia",
            "categoria",
            "assunto",
            "material",
            "material.tipoMaterial",
            "planejamento",
            "projeto",
            "projetoEtapa",
            "projetoTarefa",
            "tipoRegistro",
            "planejamentoEtapa",
            "planejamentoProjetoEtapa",
            "planejamentoTarefa",
            "planejamentoMateria",
            "planejamentoGrupoAssuntoItem",
            "discursiva",
            "discursiva.questaoDiscursiva",
            "discursiva.correcoes"
    })
    @Query("""
            select r
            from Registro r
            where (:materiaId is null or r.materia.id = :materiaId)
              and (:assuntoId is null or r.assunto.id = :assuntoId)
              and (:materialId is null or r.material.id = :materialId)
              and (:tipoRegistroId is null or r.tipoRegistro.id = :tipoRegistroId)
              and (:categoriaId is null or r.categoria.id = :categoriaId)
            """)
    Page<Registro> buscarHistoricoFiltrado(
            @Param("materiaId") Long materiaId,
            @Param("assuntoId") Long assuntoId,
            @Param("materialId") Long materialId,
            @Param("tipoRegistroId") Long tipoRegistroId,
            @Param("categoriaId") Long categoriaId,
            Pageable pageable);

    Optional<Registro> findFirstByPlanejamentoEtapaIdAndConcluidoTrueOrderByDataEstudoDescIdDesc(
            Long planejamentoEtapaId);

    boolean existsByPlanejamentoEtapaId(Long planejamentoEtapaId);

    @Query("""
            select distinct r.planejamentoEtapa.id
            from Registro r
            where r.planejamentoEtapa.planejamentoGrupoAssuntoItem.planejamentoGrupoAssunto
                    .planejamentoMateria.planejamento.id = :planejamentoId
            """)
    List<Long> buscarIdsEtapasIniciadas(
            @Param("planejamentoId") Long planejamentoId);

    @Query("""
            select new rfx_estudos.dto.PlanejamentoAproveitamentoDTO(
                    r.assunto.id,
                    coalesce(sum(r.questoesFeitas), 0),
                    coalesce(sum(r.questoesAcertadas), 0))
            from Registro r
            where r.planejamento.id = :planejamentoId
            group by r.assunto.id
            """)
    List<PlanejamentoAproveitamentoDTO> somarQuestoesPorPlanejamento(
            @Param("planejamentoId") Long planejamentoId);
}
