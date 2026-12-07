package rfx_estudos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import rfx_estudos.domain.RegistroDiscursiva;

public interface RegistroDiscursivaRepository extends JpaRepository<RegistroDiscursiva, Long> {

    @EntityGraph(attributePaths = {"registro", "correcoes", "questaoDiscursiva"})
    Optional<RegistroDiscursiva>
            findFirstByQuestaoDiscursivaIdAndQuestaoDiscursivaPlanejamentoMateriaPlanejamentoIdOrderByRegistroDataEstudoDescRegistroIdDesc(
                    Long questaoDiscursivaId,
                    Long planejamentoId);
}
