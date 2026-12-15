package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.Material;
import rfx_estudos.domain.PlanejamentoMaterialEstudo;

public interface PlanejamentoMaterialEstudoRepository
        extends JpaRepository<PlanejamentoMaterialEstudo, Long> {

    @Query("""
            select distinct vinculo
            from PlanejamentoMaterialEstudo vinculo
            join fetch vinculo.material material
            left join fetch material.tipoMaterial
            left join fetch vinculo.tipoRegistro
            left join fetch vinculo.planejamento planejamento
            left join fetch vinculo.planejamentoMateria materiaPlanejada
            left join fetch materiaPlanejada.materia
            left join fetch vinculo.planejamentoGrupoAssuntoItem item
            left join fetch item.assunto
            left join fetch item.planejamentoGrupoAssunto grupo
            left join fetch grupo.planejamentoMateria materiaDoItem
            left join fetch materiaDoItem.materia
            left join fetch vinculo.etapas
            where planejamento.id = :planejamentoId
               or materiaPlanejada.planejamento.id = :planejamentoId
               or materiaDoItem.planejamento.id = :planejamentoId
            order by materiaPlanejada.ordem, materiaDoItem.ordem, material.nome
            """)
    List<PlanejamentoMaterialEstudo> findByPlanejamentoId(
            @Param("planejamentoId") Long planejamentoId);

    @Query("""
            select distinct vinculo
            from PlanejamentoMaterialEstudo vinculo
            join fetch vinculo.material material
            left join fetch material.tipoMaterial
            left join fetch vinculo.tipoRegistro
            left join fetch vinculo.etapas
            where vinculo.planejamentoMateria.id = :planejamentoMateriaId
            order by material.nome
            """)
    List<PlanejamentoMaterialEstudo> findByPlanejamentoMateriaId(
            @Param("planejamentoMateriaId") Long planejamentoMateriaId);

    @Query("""
            select distinct vinculo
            from PlanejamentoMaterialEstudo vinculo
            join fetch vinculo.material material
            left join fetch material.tipoMaterial
            left join fetch vinculo.tipoRegistro
            left join fetch vinculo.etapas
            where vinculo.planejamentoGrupoAssuntoItem.id = :itemId
            order by material.nome
            """)
    List<PlanejamentoMaterialEstudo> findByItemId(@Param("itemId") Long itemId);

    @Query("""
            select distinct material
            from PlanejamentoMaterialEstudo vinculo
            join vinculo.material material
            left join fetch material.tipoMaterial
            where material.ativo = true
              and (vinculo.planejamentoMateria.id = :planejamentoMateriaId
                   or vinculo.planejamentoGrupoAssuntoItem.id = :itemId)
            order by material.nome
            """)
    List<Material> findMateriaisDisponiveis(
            @Param("planejamentoMateriaId") Long planejamentoMateriaId,
            @Param("itemId") Long itemId);

    boolean existsByPlanejamentoIdAndMaterialId(Long planejamentoId, Long materialId);

    boolean existsByPlanejamentoMateriaIdAndMaterialId(
            Long planejamentoMateriaId,
            Long materialId);

    boolean existsByPlanejamentoGrupoAssuntoItemIdAndMaterialId(
            Long itemId,
            Long materialId);

    @Query("""
            select case when count(vinculo) > 0 then true else false end
            from PlanejamentoMaterialEstudo vinculo
            where vinculo.material.id = :materialId
              and (vinculo.planejamentoMateria.id = :planejamentoMateriaId
                   or vinculo.planejamentoGrupoAssuntoItem.id = :itemId)
            """)
    boolean materialDisponivel(
            @Param("planejamentoMateriaId") Long planejamentoMateriaId,
            @Param("itemId") Long itemId,
            @Param("materialId") Long materialId);

    Optional<PlanejamentoMaterialEstudo> findByIdAndPlanejamentoMateriaId(
            Long id,
            Long planejamentoMateriaId);

    Optional<PlanejamentoMaterialEstudo> findByIdAndPlanejamentoGrupoAssuntoItemId(
            Long id,
            Long itemId);

    @Query("""
            select distinct vinculo
            from PlanejamentoMaterialEstudo vinculo
            left join fetch vinculo.etapas
            left join fetch vinculo.tipoRegistro
            left join vinculo.planejamento planejamento
            left join vinculo.planejamentoMateria materiaPlanejada
            left join vinculo.planejamentoGrupoAssuntoItem item
            left join item.planejamentoGrupoAssunto grupo
            left join grupo.planejamentoMateria materiaDoItem
            where vinculo.id = :vinculoId
              and (planejamento.id = :planejamentoId
                   or materiaPlanejada.planejamento.id = :planejamentoId
                   or materiaDoItem.planejamento.id = :planejamentoId)
            """)
    Optional<PlanejamentoMaterialEstudo> findByIdAndPlanejamentoId(
            @Param("vinculoId") Long vinculoId,
            @Param("planejamentoId") Long planejamentoId);
}
