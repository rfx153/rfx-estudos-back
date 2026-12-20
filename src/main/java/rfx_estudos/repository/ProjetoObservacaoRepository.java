package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.ProjetoObservacao;

public interface ProjetoObservacaoRepository extends JpaRepository<ProjetoObservacao, Long> {
    List<ProjetoObservacao> findByProjetoIdOrderByCriadoEmDesc(Long projetoId);
    List<ProjetoObservacao> findByProjetoIdInOrderByProjetoIdAscCriadoEmDesc(List<Long> projetoIds);
    Optional<ProjetoObservacao> findByIdAndProjetoId(Long id, Long projetoId);
}
