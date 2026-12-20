package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rfx_estudos.domain.ProjetoHora;

public interface ProjetoHoraRepository extends JpaRepository<ProjetoHora, Long> {
    List<ProjetoHora> findByProjetoIdOrderByDataDescCriadoEmDesc(Long projetoId);
    List<ProjetoHora> findByProjetoIdInOrderByProjetoIdAscDataDescCriadoEmDesc(List<Long> projetoIds);
    Optional<ProjetoHora> findByIdAndProjetoId(Long id, Long projetoId);
}
