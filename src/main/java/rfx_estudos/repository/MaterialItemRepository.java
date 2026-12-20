package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rfx_estudos.domain.MaterialItem;

public interface MaterialItemRepository extends JpaRepository<MaterialItem, Long> {

    List<MaterialItem> findByMaterialIdAndAtivoTrueOrderByOrdemAscIdAsc(Long materialId);

    Optional<MaterialItem> findByIdAndMaterialIdAndAtivoTrue(Long id, Long materialId);

    boolean existsByItemPaiIdAndAtivoTrue(Long itemPaiId);
}
