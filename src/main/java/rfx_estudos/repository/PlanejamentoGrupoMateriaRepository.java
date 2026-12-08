package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rfx_estudos.domain.PlanejamentoGrupoMateria;
import rfx_estudos.dto.TarefaDiariaBlocoOpcaoDTO;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PlanejamentoGrupoMateriaRepository
        extends JpaRepository<PlanejamentoGrupoMateria, Long> {

    List<PlanejamentoGrupoMateria> findByPlanejamentoIdOrderByOrdemAsc(Long planejamentoId);

    Optional<PlanejamentoGrupoMateria> findByIdAndPlanejamentoId(Long id, Long planejamentoId);

    Optional<PlanejamentoGrupoMateria> findByIdAndPlanejamentoAtivoTrue(Long id);

    @Query("""
            select new rfx_estudos.dto.TarefaDiariaBlocoOpcaoDTO(
                grupo.id,
                grupo.nome,
                planejamento.id,
                planejamento.nome,
                planejamento.categoria.id)
            from PlanejamentoGrupoMateria grupo
            join grupo.planejamento planejamento
            where planejamento.ativo = true
              and (:categoriaId is null or planejamento.categoria.id = :categoriaId)
            order by lower(planejamento.nome), grupo.ordem, lower(grupo.nome)
            """)
    List<TarefaDiariaBlocoOpcaoDTO> listarOpcoesTarefas(
            @Param("categoriaId") Long categoriaId);
}
