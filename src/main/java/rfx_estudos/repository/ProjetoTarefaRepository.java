package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.ProjetoTarefa;

public interface ProjetoTarefaRepository extends JpaRepository<ProjetoTarefa, Long> {
    List<ProjetoTarefa> findByEtapaIdOrderByOrdemAsc(Long etapaId);
    List<ProjetoTarefa> findByEtapaIdInOrderByEtapaIdAscOrdemAsc(List<Long> etapaIds);
    Optional<ProjetoTarefa> findByIdAndEtapaId(Long id, Long etapaId);
    Optional<ProjetoTarefa> findFirstByEtapaIdOrderByOrdemDesc(Long etapaId);
}
