package rfx_estudos.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import rfx_estudos.domain.PlanejamentoMaterialEtapa;

public interface PlanejamentoMaterialEtapaRepository
        extends JpaRepository<PlanejamentoMaterialEtapa, Long> {

    Optional<PlanejamentoMaterialEtapa> findByIdAndPlanejamentoMaterialEstudoId(
            Long id,
            Long planejamentoMaterialEstudoId);

    Optional<PlanejamentoMaterialEtapa> findByPlanejamentoMaterialEstudoIdAndMaterialItemId(
            Long planejamentoMaterialEstudoId,
            Long materialItemId);
}
