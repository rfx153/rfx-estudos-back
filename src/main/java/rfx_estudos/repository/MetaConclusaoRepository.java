package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rfx_estudos.domain.MetaConclusao;

public interface MetaConclusaoRepository extends JpaRepository<MetaConclusao, Long> {
    @EntityGraph(attributePaths = {
            "prazo", "categoria", "planejamento", "materia", "assunto", "assunto.materia",
            "material", "projeto", "projetoEtapa", "projetoEtapa.projeto",
            "planejamentoMateria", "planejamentoAssunto", "materialItem",
            "planejamentoMaterial", "planejamentoMaterialEtapa", "planejamentoBlocoAssuntos",
            "planejamentoAssuntoEtapa", "planejamentoEtapa", "planejamentoTarefa", "projetoTarefa"})
    @Query("""
            select m from MetaConclusao m left join m.prazo prazo
            where m.usuarioId = :usuarioId
              and (:categoriaId is null or m.categoria.id = :categoriaId)
            order by m.concluida, prazo.dataPrevista asc nulls last, m.nome, m.id
            """)
    List<MetaConclusao> listar(@Param("usuarioId") Long usuarioId,
            @Param("categoriaId") Long categoriaId);

    Optional<MetaConclusao> findByIdAndUsuarioId(Long id, Long usuarioId);
}
