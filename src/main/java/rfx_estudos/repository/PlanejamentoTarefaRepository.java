package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.PlanejamentoTarefa;

public interface PlanejamentoTarefaRepository extends JpaRepository<PlanejamentoTarefa, Long> {
    List<PlanejamentoTarefa> findByEtapaIdOrderByOrdemAsc(Long etapaId);
    Optional<PlanejamentoTarefa> findByIdAndEtapaId(Long id, Long etapaId);
    Optional<PlanejamentoTarefa> findFirstByEtapaIdOrderByOrdemDesc(Long etapaId);
}
