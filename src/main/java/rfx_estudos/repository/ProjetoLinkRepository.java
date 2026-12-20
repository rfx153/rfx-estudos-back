package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.ProjetoLink;

public interface ProjetoLinkRepository extends JpaRepository<ProjetoLink, Long> {
    List<ProjetoLink> findByProjetoIdOrderByTituloAsc(Long projetoId);
    List<ProjetoLink> findByProjetoIdInOrderByProjetoIdAscTituloAsc(List<Long> projetoIds);
    Optional<ProjetoLink> findByIdAndProjetoId(Long id, Long projetoId);
}
