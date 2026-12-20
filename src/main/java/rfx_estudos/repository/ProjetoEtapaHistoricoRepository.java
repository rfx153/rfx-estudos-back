package rfx_estudos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.ProjetoEtapaHistorico;

public interface ProjetoEtapaHistoricoRepository extends JpaRepository<ProjetoEtapaHistorico, Long> {
    List<ProjetoEtapaHistorico> findByProjetoIdOrderByConcluidaEmDesc(Long projetoId);
    List<ProjetoEtapaHistorico> findByProjetoIdInOrderByProjetoIdAscConcluidaEmDesc(List<Long> projetoIds);
}
