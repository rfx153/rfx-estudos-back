package rfx_estudos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Material;
import rfx_estudos.domain.PlanejamentoGrupoAssuntoItem;
import rfx_estudos.domain.PlanejamentoMaterialEstudo;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.dto.PlanejamentoAssuntoOpcaoDTO;
import rfx_estudos.dto.PlanejamentoMaterialDTO;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.PlanejamentoGrupoAssuntoItemRepository;
import rfx_estudos.repository.PlanejamentoMaterialEstudoRepository;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.PlanejamentoRepository;

@Service
public class PlanejamentoMaterialService {

    private final PlanejamentoRepository planejamentoRepository;
    private final PlanejamentoMateriaRepository planejamentoMateriaRepository;
    private final PlanejamentoGrupoAssuntoItemRepository itemRepository;
    private final MaterialRepository materialRepository;
    private final PlanejamentoMaterialEstudoRepository vinculoRepository;

    public PlanejamentoMaterialService(
            PlanejamentoRepository planejamentoRepository,
            PlanejamentoMateriaRepository planejamentoMateriaRepository,
            PlanejamentoGrupoAssuntoItemRepository itemRepository,
            MaterialRepository materialRepository,
            PlanejamentoMaterialEstudoRepository vinculoRepository) {
        this.planejamentoRepository = planejamentoRepository;
        this.planejamentoMateriaRepository = planejamentoMateriaRepository;
        this.itemRepository = itemRepository;
        this.materialRepository = materialRepository;
        this.vinculoRepository = vinculoRepository;
    }

    @Transactional(readOnly = true)
    public Optional<List<PlanejamentoMaterialDTO>> listarDoPlanejamento(Long planejamentoId) {
        if (!planejamentoRepository.existsById(planejamentoId)) return Optional.empty();
        return Optional.of(vinculoRepository.findByPlanejamentoId(planejamentoId)
                .stream()
                .map(PlanejamentoMaterialDTO::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public Optional<List<PlanejamentoMaterialDTO>> listarDaMateria(
            Long planejamentoId,
            Long planejamentoMateriaId) {
        if (buscarMateria(planejamentoId, planejamentoMateriaId).isEmpty()) return Optional.empty();
        return Optional.of(vinculoRepository.findByPlanejamentoMateriaId(planejamentoMateriaId)
                .stream()
                .map(PlanejamentoMaterialDTO::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public Optional<List<PlanejamentoAssuntoOpcaoDTO>> listarAssuntos(
            Long planejamentoId,
            Long planejamentoMateriaId) {
        if (buscarMateria(planejamentoId, planejamentoMateriaId).isEmpty()) return Optional.empty();

        return Optional.of(itemRepository.findByPlanejamentoMateriaId(planejamentoMateriaId)
                .stream()
                .map(item -> new PlanejamentoAssuntoOpcaoDTO(
                        item.getId(),
                        item.getAssunto().getId(),
                        item.getAssunto().getNome(),
                        item.getPlanejamentoGrupoAssunto().getId(),
                        item.getPlanejamentoGrupoAssunto().getNome()))
                .toList());
    }

    @Transactional(readOnly = true)
    public Optional<List<PlanejamentoMaterialDTO>> listarDoAssunto(
            Long planejamentoId,
            Long planejamentoMateriaId,
            Long itemId) {
        if (buscarItem(planejamentoId, planejamentoMateriaId, itemId).isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(vinculoRepository.findByItemId(itemId)
                .stream()
                .map(PlanejamentoMaterialDTO::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public Optional<List<Material>> listarDisponiveis(
            Long planejamentoId,
            Long planejamentoMateriaId,
            Long itemId) {
        if (buscarItem(planejamentoId, planejamentoMateriaId, itemId).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(vinculoRepository.findMateriaisDisponiveis(
                planejamentoMateriaId,
                itemId));
    }

    @Transactional
    public Optional<PlanejamentoMaterialDTO> vincularNaMateria(
            Long planejamentoId,
            Long planejamentoMateriaId,
            Long materialId) {
        Optional<PlanejamentoMateria> materia = buscarMateria(planejamentoId, planejamentoMateriaId);
        Optional<Material> material = materialRepository.findByIdAndAtivoTrue(materialId);
        if (materia.isEmpty() || material.isEmpty()) return Optional.empty();

        if (vinculoRepository.existsByPlanejamentoMateriaIdAndMaterialId(
                planejamentoMateriaId,
                materialId)) {
            throw new PlanejamentoConflitoException("Material ja vinculado a materia");
        }

        PlanejamentoMaterialEstudo vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setPlanejamentoMateria(materia.get());
        vinculo.setMaterial(material.get());
        return Optional.of(PlanejamentoMaterialDTO.from(vinculoRepository.save(vinculo)));
    }

    @Transactional
    public Optional<PlanejamentoMaterialDTO> vincularNoAssunto(
            Long planejamentoId,
            Long planejamentoMateriaId,
            Long itemId,
            Long materialId) {
        Optional<PlanejamentoGrupoAssuntoItem> item = buscarItem(
                planejamentoId,
                planejamentoMateriaId,
                itemId);
        Optional<Material> material = materialRepository.findByIdAndAtivoTrue(materialId);
        if (item.isEmpty() || material.isEmpty()) return Optional.empty();

        if (vinculoRepository.existsByPlanejamentoGrupoAssuntoItemIdAndMaterialId(
                itemId,
                materialId)) {
            throw new PlanejamentoConflitoException("Material ja vinculado ao assunto");
        }

        PlanejamentoMaterialEstudo vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setPlanejamentoGrupoAssuntoItem(item.get());
        vinculo.setMaterial(material.get());
        return Optional.of(PlanejamentoMaterialDTO.from(vinculoRepository.save(vinculo)));
    }

    @Transactional
    public boolean removerDaMateria(Long planejamentoId, Long planejamentoMateriaId, Long vinculoId) {
        if (buscarMateria(planejamentoId, planejamentoMateriaId).isEmpty()) return false;
        return vinculoRepository.findByIdAndPlanejamentoMateriaId(vinculoId, planejamentoMateriaId)
                .map(vinculo -> {
                    vinculoRepository.delete(vinculo);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public boolean removerDoAssunto(
            Long planejamentoId,
            Long planejamentoMateriaId,
            Long itemId,
            Long vinculoId) {
        if (buscarItem(planejamentoId, planejamentoMateriaId, itemId).isEmpty()) return false;
        return vinculoRepository.findByIdAndPlanejamentoGrupoAssuntoItemId(vinculoId, itemId)
                .map(vinculo -> {
                    vinculoRepository.delete(vinculo);
                    return true;
                })
                .orElse(false);
    }

    private Optional<PlanejamentoMateria> buscarMateria(
            Long planejamentoId,
            Long planejamentoMateriaId) {
        return planejamentoMateriaRepository.findByIdAndPlanejamentoId(
                planejamentoMateriaId,
                planejamentoId);
    }

    private Optional<PlanejamentoGrupoAssuntoItem> buscarItem(
            Long planejamentoId,
            Long planejamentoMateriaId,
            Long itemId) {
        Optional<PlanejamentoMateria> materia = buscarMateria(planejamentoId, planejamentoMateriaId);
        if (materia.isEmpty()) return Optional.empty();

        return itemRepository.findById(itemId)
                .filter(item -> item.getPlanejamentoGrupoAssunto()
                        .getPlanejamentoMateria()
                        .getId()
                        .equals(planejamentoMateriaId));
    }
}
