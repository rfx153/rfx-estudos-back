package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.Material;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    @EntityGraph(attributePaths = "tipoMaterial")
    @Query("""
            select material
            from Material material
            where (:incluirInativos = true or material.ativo = true)
              and (:tipoMaterialId is null or material.tipoMaterial.id = :tipoMaterialId)
              and (:nome = '' or lower(material.nome) like lower(concat('%', :nome, '%')))
            order by material.nome
            """)
    List<Material> pesquisar(
            @Param("nome") String nome,
            @Param("tipoMaterialId") Long tipoMaterialId,
            @Param("incluirInativos") boolean incluirInativos);

    @Override
    @EntityGraph(attributePaths = "tipoMaterial")
    Optional<Material> findById(Long id);

    @EntityGraph(attributePaths = "tipoMaterial")
    Optional<Material> findByIdAndAtivoTrue(Long id);
}
