package rfx_estudos.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.TarefaDiaria;

public interface TarefaDiariaRepository extends JpaRepository<TarefaDiaria, Long> {

    @Query("""
            select distinct tarefa
            from TarefaDiaria tarefa
            left join fetch tarefa.materia materia
            left join fetch materia.categorias
            left join fetch tarefa.projeto projeto
            left join fetch projeto.categoria
            left join fetch tarefa.material
            left join fetch tarefa.categoria
            left join fetch tarefa.planejamentoGrupoMateria grupoMateria
            left join fetch grupoMateria.planejamento
            where tarefa.data = :data
              and (:categoriaId is null
                or tarefa.categoria.id = :categoriaId
                or tarefa.titulo is not null)
            order by tarefa.concluida, tarefa.horarioPrevisto, tarefa.id
            """)
    List<TarefaDiaria> listarPorData(
            @Param("data") LocalDate data,
            @Param("categoriaId") Long categoriaId);

    @Query("""
            select distinct tarefa
            from TarefaDiaria tarefa
            left join fetch tarefa.materia materia
            left join fetch materia.categorias
            left join fetch tarefa.projeto projeto
            left join fetch projeto.categoria
            left join fetch tarefa.material
            left join fetch tarefa.categoria
            left join fetch tarefa.planejamentoGrupoMateria grupoMateria
            left join fetch grupoMateria.planejamento
            where tarefa.id = :id
            """)
    Optional<TarefaDiaria> buscarDetalhada(@Param("id") Long id);

    @Modifying(flushAutomatically = true)
    @Query("""
            update TarefaDiaria tarefa
               set tarefa.concluida = true
             where tarefa.data = :data
               and tarefa.categoria.id = :categoriaId
               and tarefa.concluida = false
               and ((:materiaId is not null and tarefa.materia.id = :materiaId)
                 or (:projetoId is not null and tarefa.projeto.id = :projetoId)
                 or (:materialId is not null and tarefa.material.id = :materialId)
                 or (:grupoMateriaId is not null
                     and tarefa.planejamentoGrupoMateria.id = :grupoMateriaId))
            """)
    int concluirCorrespondentes(
            @Param("data") LocalDate data,
            @Param("categoriaId") Long categoriaId,
            @Param("materiaId") Long materiaId,
            @Param("projetoId") Long projetoId,
            @Param("materialId") Long materialId,
            @Param("grupoMateriaId") Long grupoMateriaId);
}
