package rfx_estudos.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rfx_estudos.domain.QuestaoDiscursiva;

@Repository
public interface QuestaoDiscursivaRepository extends JpaRepository<QuestaoDiscursiva, Long> {

    List<QuestaoDiscursiva> findByPlanejamentoMateriaPlanejamentoIdAndAtivaTrueOrderByOrdemAscIdAsc(
            Long planejamentoId);

    List<QuestaoDiscursiva> findByPlanejamentoMateriaPlanejamentoIdOrderByOrdemAscIdAsc(
            Long planejamentoId);

    Optional<QuestaoDiscursiva> findByIdAndPlanejamentoMateriaPlanejamentoIdAndAtivaTrue(
            Long id,
            Long planejamentoId);

    Optional<QuestaoDiscursiva> findByIdAndAtivaTrue(Long id);
}
