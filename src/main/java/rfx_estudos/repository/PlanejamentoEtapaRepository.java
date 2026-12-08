package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.PlanejamentoEtapa;

public interface PlanejamentoEtapaRepository extends JpaRepository<PlanejamentoEtapa, Long> {
    List<PlanejamentoEtapa> findByPlanejamentoIdOrderByOrdemAsc(Long planejamentoId);
    Optional<PlanejamentoEtapa> findByIdAndPlanejamentoId(Long id, Long planejamentoId);
    Optional<PlanejamentoEtapa> findFirstByPlanejamentoIdOrderByOrdemDesc(Long planejamentoId);
}
