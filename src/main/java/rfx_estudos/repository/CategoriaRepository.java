package rfx_estudos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rfx_estudos.domain.Categoria;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findAllByOrderByNomeAsc();

    List<Categoria> findByAtivoTrueOrderByNomeAsc();

    Optional<Categoria> findByNomeIgnoreCase(String nome);

    Optional<Categoria> findByNomeIgnoreCaseAndAtivoTrue(String nome);

    Optional<Categoria> findByIdAndAtivoTrue(Long id);

    @Query(value = """
            SELECT EXISTS (
                SELECT 1 FROM materia_categorias WHERE categoria_id = :categoriaId
                UNION ALL
                SELECT 1 FROM registros WHERE categoria_fk = :categoriaId
                UNION ALL
                SELECT 1 FROM planejamentos WHERE categoria_fk = :categoriaId
                UNION ALL
                SELECT 1 FROM ciclos WHERE categoria_fk = :categoriaId
                UNION ALL
                SELECT 1 FROM metas_diarias WHERE categoria_fk = :categoriaId
                UNION ALL
                SELECT 1 FROM metas_semanais WHERE categoria_fk = :categoriaId
                UNION ALL
                SELECT 1 FROM metas_materias WHERE categoria_fk = :categoriaId
                UNION ALL
                SELECT 1 FROM metas_mensais WHERE categoria_fk = :categoriaId
                UNION ALL
                SELECT 1 FROM tarefas_diarias WHERE categoria_fk = :categoriaId
            )
            """, nativeQuery = true)
    boolean categoriaEmUso(@Param("categoriaId") Long categoriaId);
}
