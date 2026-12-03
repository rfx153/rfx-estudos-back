package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rfx_estudos.domain.TipoMaterial;

public interface TipoMaterialRepository extends JpaRepository<TipoMaterial, Long> {
    List<TipoMaterial> findAllByOrderByNomeAsc();
    Optional<TipoMaterial> findByNomeIgnoreCase(String nome);
}
