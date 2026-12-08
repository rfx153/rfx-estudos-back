package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.ProjetoEtapa;

public interface ProjetoEtapaRepository extends JpaRepository<ProjetoEtapa, Long> {
    List<ProjetoEtapa> findByProjetoIdOrderByOrdemAsc(Long projetoId);
    Optional<ProjetoEtapa> findByIdAndProjetoId(Long id, Long projetoId);
}
