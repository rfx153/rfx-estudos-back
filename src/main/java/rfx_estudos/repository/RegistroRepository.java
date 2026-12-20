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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistroRepository extends JpaRepository<Registro, Long> {
    @EntityGraph(attributePaths = {"materia", "tipoRegistro", "planejamento", "projetoEtapa", "projetoTarefa", "planejamentoProjetoEtapa", "planejamentoTarefa"})
    List<Registro> findByProjetoIdOrderByDataEstudoDescIdDesc(Long projetoId);

    @EntityGraph(attributePaths = {"materia", "tipoRegistro", "planejamento", "projetoEtapa", "projetoTarefa", "planejamentoProjetoEtapa", "planejamentoTarefa"})
    List<Registro> findByProjetoIdInOrderByProjetoIdAscDataEstudoDescIdDesc(List<Long> projetoIds);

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
