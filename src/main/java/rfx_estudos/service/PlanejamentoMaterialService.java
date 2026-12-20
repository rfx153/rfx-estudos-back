package rfx_estudos.service;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Material;
import rfx_estudos.domain.MaterialItem;
import rfx_estudos.domain.MaterialItemTipo;
import rfx_estudos.domain.PlanejamentoGrupoAssuntoItem;
import rfx_estudos.domain.PlanejamentoMaterialEstudo;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.domain.PlanejamentoMaterialEtapa;
import rfx_estudos.domain.PlanejamentoMaterialModo;
import rfx_estudos.domain.PlanejamentoModoAcompanhamento;
import rfx_estudos.domain.TipoRegistro;
import rfx_estudos.dto.PlanejamentoAssuntoOpcaoDTO;
import rfx_estudos.dto.PlanejamentoMaterialDTO;
import rfx_estudos.dto.PlanejamentoMaterialEtapaDTO;
import rfx_estudos.dto.PlanejamentoMaterialEtapaRequestDTO;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.MaterialItemRepository;
import rfx_estudos.repository.PlanejamentoGrupoAssuntoItemRepository;
import rfx_estudos.repository.PlanejamentoMaterialEstudoRepository;
import rfx_estudos.repository.PlanejamentoMaterialEtapaRepository;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.TipoRegistroRepository;

@Service
public class PlanejamentoMaterialService {

    private final PlanejamentoRepository planejamentoRepository;
    private final PlanejamentoMateriaRepository planejamentoMateriaRepository;
    private final PlanejamentoGrupoAssuntoItemRepository itemRepository;
    private final MaterialRepository materialRepository;
    private final MaterialItemRepository materialItemRepository;
    private final PlanejamentoMaterialEstudoRepository vinculoRepository;
    private final PlanejamentoMaterialEtapaRepository etapaRepository;
    private final TipoRegistroRepository tipoRegistroRepository;

    public PlanejamentoMaterialService(
            PlanejamentoRepository planejamentoRepository,
            PlanejamentoMateriaRepository planejamentoMateriaRepository,
            PlanejamentoGrupoAssuntoItemRepository itemRepository,
            MaterialRepository materialRepository,
            MaterialItemRepository materialItemRepository,
            PlanejamentoMaterialEstudoRepository vinculoRepository,
            PlanejamentoMaterialEtapaRepository etapaRepository,
            TipoRegistroRepository tipoRegistroRepository) {
        this.planejamentoRepository = planejamentoRepository;
        this.planejamentoMateriaRepository = planejamentoMateriaRepository;
        this.itemRepository = itemRepository;
        this.materialRepository = materialRepository;
        this.materialItemRepository = materialItemRepository;
        this.vinculoRepository = vinculoRepository;
        this.etapaRepository = etapaRepository;
        this.tipoRegistroRepository = tipoRegistroRepository;
    }

    @Transactional(readOnly = true)
    public Optional<List<PlanejamentoMaterialDTO>> listarDoPlanejamento(Long planejamentoId) {
        if (!planejamentoRepository.existsById(planejamentoId)) return Optional.empty();
        return Optional.of(vinculoRepository.findByPlanejamentoId(planejamentoId)
                .stream()
                .map(PlanejamentoMaterialDTO::from)
                .toList());
    }

    @Transactional
    public Optional<PlanejamentoMaterialDTO> vincularNoPlanejamento(
            Long planejamentoId,
            Long materialId,
            Long tipoRegistroId) {
        var planejamento = planejamentoRepository.findById(planejamentoId);
        Optional<Material> material = materialRepository.findByIdAndAtivoTrue(materialId);
        Optional<TipoRegistro> tipoRegistro = buscarTipoRegistro(tipoRegistroId);
        if (planejamento.isEmpty()
                || material.isEmpty()
                || (tipoRegistroId != null && tipoRegistro.isEmpty())) return Optional.empty();

        if (vinculoRepository.existsByPlanejamentoIdAndMaterialId(planejamentoId, materialId)) {
            throw new PlanejamentoConflitoException("Material ja vinculado ao planejamento");
        }

        PlanejamentoMaterialEstudo vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setPlanejamento(planejamento.get());
        vinculo.setMaterial(material.get());
        vinculo.setTipoRegistro(tipoRegistro.orElse(null));
        aplicarModoInicial(vinculo);
        return Optional.of(PlanejamentoMaterialDTO.from(vinculoRepository.save(vinculo)));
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
            Long materialId,
            Long tipoRegistroId) {
        Optional<PlanejamentoMateria> materia = buscarMateria(planejamentoId, planejamentoMateriaId);
        Optional<Material> material = materialRepository.findByIdAndAtivoTrue(materialId);
        Optional<TipoRegistro> tipoRegistro = buscarTipoRegistro(tipoRegistroId);
        if (materia.isEmpty()
                || material.isEmpty()
                || (tipoRegistroId != null && tipoRegistro.isEmpty())) return Optional.empty();

        if (vinculoRepository.existsByPlanejamentoMateriaIdAndMaterialId(
                planejamentoMateriaId,
                materialId)) {
            throw new PlanejamentoConflitoException("Material ja vinculado a materia");
        }

        PlanejamentoMaterialEstudo vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setPlanejamentoMateria(materia.get());
        vinculo.setMaterial(material.get());
        vinculo.setTipoRegistro(tipoRegistro.orElse(null));
        aplicarModoInicial(vinculo);
        return Optional.of(PlanejamentoMaterialDTO.from(vinculoRepository.save(vinculo)));
    }

    @Transactional
    public boolean removerDoPlanejamento(Long planejamentoId, Long vinculoId) {
        return vinculoRepository.findByIdAndPlanejamentoId(vinculoId, planejamentoId)
                .filter(vinculo -> vinculo.getPlanejamento() != null)
                .map(vinculo -> {
                    vinculoRepository.delete(vinculo);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public Optional<PlanejamentoMaterialDTO> atualizarModo(
            Long planejamentoId,
            Long vinculoId,
            PlanejamentoMaterialModo modo) {
        if (modo == null) return Optional.empty();
        return buscarVinculo(planejamentoId, vinculoId)
                .filter(vinculo -> modoDoPlanejamento(vinculo)
                        == PlanejamentoModoAcompanhamento.HIBRIDO)
                .map(vinculo -> {
                    vinculo.setModo(modo);
                    return PlanejamentoMaterialDTO.from(vinculoRepository.save(vinculo));
                });
    }

    @Transactional
    public Optional<PlanejamentoMaterialDTO> atualizarTipoRegistro(
            Long planejamentoId,
            Long vinculoId,
            Long tipoRegistroId) {
        Optional<TipoRegistro> tipoRegistro = buscarTipoRegistro(tipoRegistroId);
        if (tipoRegistroId != null && tipoRegistro.isEmpty()) return Optional.empty();

        return buscarVinculo(planejamentoId, vinculoId).map(vinculo -> {
            vinculo.setTipoRegistro(tipoRegistro.orElse(null));
            return PlanejamentoMaterialDTO.from(vinculoRepository.save(vinculo));
        });
    }

    @Transactional(readOnly = true)
    public Optional<List<PlanejamentoMaterialEtapaDTO>> listarEtapas(
            Long planejamentoId,
            Long vinculoId) {
        return buscarVinculo(planejamentoId, vinculoId)
                .map(vinculo -> vinculo.getEtapas().stream()
                        .map(PlanejamentoMaterialEtapaDTO::from)
                        .toList());
    }

    @Transactional
    public Optional<PlanejamentoMaterialEtapaDTO> criarEtapa(
            Long planejamentoId,
            Long vinculoId,
            PlanejamentoMaterialEtapaRequestDTO dados) {
        Optional<PlanejamentoMaterialEstudo> vinculo = buscarVinculo(
                planejamentoId,
                vinculoId);
        String nome = nomeValido(dados == null ? null : dados.nome());
        Optional<MaterialItem> itemExistente = buscarItemDoMaterial(vinculo, dados);
        if (vinculo.isEmpty()
                || !acompanhaEtapas(vinculo.get())
                || dados == null
                || (dados.materialItemId() == null && nome == null)
                || (dados.nome() != null && !dados.nome().isBlank() && nome == null)
                || (dados.materialItemId() != null && itemExistente.isEmpty())
                || (dados.ordem() != null && dados.ordem() <= 0)) {
            return Optional.empty();
        }

        MaterialItem materialItem = itemExistente.orElseGet(
                () -> criarItemLegado(vinculo.get(), nome, dados.ordem()));
        if (etapaRepository.findByPlanejamentoMaterialEstudoIdAndMaterialItemId(
                vinculoId,
                materialItem.getId()).isPresent()) {
            throw new PlanejamentoConflitoException("Item do material ja adicionado ao planejamento");
        }

        PlanejamentoMaterialEtapa etapa = new PlanejamentoMaterialEtapa();
        etapa.setPlanejamentoMaterialEstudo(vinculo.get());
        etapa.setMaterialItem(materialItem);
        etapa.setNome(nome == null ? materialItem.getNome() : nome);
        etapa.setOrdem(dados.ordem() != null ? dados.ordem()
                : materialItem.getOrdem() != null ? materialItem.getOrdem()
                : vinculo.get().getEtapas().stream()
                        .map(PlanejamentoMaterialEtapa::getOrdem)
                        .max(Integer::compareTo)
                        .orElse(0) + 1);
        aplicarConclusao(etapa, Boolean.TRUE.equals(dados.concluida()));
        return Optional.of(PlanejamentoMaterialEtapaDTO.from(etapaRepository.save(etapa)));
    }

    @Transactional
    public Optional<PlanejamentoMaterialEtapaDTO> atualizarEtapa(
            Long planejamentoId,
            Long vinculoId,
            Long etapaId,
            PlanejamentoMaterialEtapaRequestDTO dados) {
        Optional<PlanejamentoMaterialEstudo> vinculo = buscarVinculo(
                planejamentoId,
                vinculoId);
        String nome = nomeValido(dados == null ? null : dados.nome());
        if (vinculo.isEmpty()
                || !acompanhaEtapas(vinculo.get())
                || dados == null
                || (dados.nome() != null && nome == null)
                || (dados.ordem() != null && dados.ordem() <= 0)) {
            return Optional.empty();
        }

        return etapaRepository.findByIdAndPlanejamentoMaterialEstudoId(etapaId, vinculoId)
                .filter(etapa -> dados.materialItemId() == null
                        || dados.materialItemId().equals(etapa.getMaterialItem().getId()))
                .map(etapa -> {
                    if (nome != null) etapa.setNome(nome);
                    if (dados.ordem() != null) etapa.setOrdem(dados.ordem());
                    aplicarConclusao(etapa, Boolean.TRUE.equals(dados.concluida()));
                    return PlanejamentoMaterialEtapaDTO.from(etapaRepository.save(etapa));
                });
    }

    @Transactional
    public boolean removerEtapa(Long planejamentoId, Long vinculoId, Long etapaId) {
        Optional<PlanejamentoMaterialEstudo> vinculo = buscarVinculo(planejamentoId, vinculoId);
        if (vinculo.isEmpty() || !acompanhaEtapas(vinculo.get())) return false;
        return etapaRepository.findByIdAndPlanejamentoMaterialEstudoId(etapaId, vinculoId)
                .map(etapa -> {
                    etapaRepository.delete(etapa);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public Optional<PlanejamentoMaterialDTO> vincularNoAssunto(
            Long planejamentoId,
            Long planejamentoMateriaId,
            Long itemId,
            Long materialId,
            Long tipoRegistroId) {
        Optional<PlanejamentoGrupoAssuntoItem> item = buscarItem(
                planejamentoId,
                planejamentoMateriaId,
                itemId);
        Optional<Material> material = materialRepository.findByIdAndAtivoTrue(materialId);
        Optional<TipoRegistro> tipoRegistro = buscarTipoRegistro(tipoRegistroId);
        if (item.isEmpty()
                || material.isEmpty()
                || (tipoRegistroId != null && tipoRegistro.isEmpty())) return Optional.empty();

        if (vinculoRepository.existsByPlanejamentoGrupoAssuntoItemIdAndMaterialId(
                itemId,
                materialId)) {
            throw new PlanejamentoConflitoException("Material ja vinculado ao assunto");
        }

        PlanejamentoMaterialEstudo vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setPlanejamentoGrupoAssuntoItem(item.get());
        vinculo.setMaterial(material.get());
        vinculo.setTipoRegistro(tipoRegistro.orElse(null));
        aplicarModoInicial(vinculo);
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

    private Optional<PlanejamentoMaterialEstudo> buscarVinculo(
            Long planejamentoId,
            Long vinculoId) {
        return vinculoRepository.findByIdAndPlanejamentoId(vinculoId, planejamentoId);
    }

    private Optional<TipoRegistro> buscarTipoRegistro(Long tipoRegistroId) {
        return tipoRegistroId == null
                ? Optional.empty()
                : tipoRegistroRepository.findByIdAndAtivoTrue(tipoRegistroId);
    }

    private Optional<MaterialItem> buscarItemDoMaterial(
            Optional<PlanejamentoMaterialEstudo> vinculo,
            PlanejamentoMaterialEtapaRequestDTO dados) {
        if (vinculo.isEmpty() || dados == null || dados.materialItemId() == null) {
            return Optional.empty();
        }
        return materialItemRepository.findByIdAndMaterialIdAndAtivoTrue(
                dados.materialItemId(),
                vinculo.get().getMaterial().getId());
    }

    private MaterialItem criarItemLegado(
            PlanejamentoMaterialEstudo vinculo,
            String nome,
            Integer ordem) {
        MaterialItem item = new MaterialItem();
        item.setMaterial(vinculo.getMaterial());
        item.setTipo(MaterialItemTipo.OUTRO);
        item.setNome(nome);
        item.setOrdem(ordem != null ? ordem : proximaOrdemRaiz(vinculo.getMaterial().getId()));
        item.setAtivo(true);
        return materialItemRepository.save(item);
    }

    private int proximaOrdemRaiz(Long materialId) {
        return materialItemRepository
                .findByMaterialIdAndAtivoTrueOrderByOrdemAscIdAsc(materialId).stream()
                .filter(item -> item.getItemPai() == null)
                .map(MaterialItem::getOrdem)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }

    private String nomeValido(String nome) {
        if (nome == null || nome.isBlank()) return null;
        String texto = nome.trim();
        return texto.length() <= 150 ? texto : null;
    }

    private void aplicarConclusao(PlanejamentoMaterialEtapa etapa, boolean concluida) {
        etapa.setConcluida(concluida);
        etapa.setDataConclusao(concluida ? LocalDate.now() : null);
    }

    private void aplicarModoInicial(PlanejamentoMaterialEstudo vinculo) {
        vinculo.setModo(modoDoPlanejamento(vinculo) == PlanejamentoModoAcompanhamento.MATERIAIS
                ? PlanejamentoMaterialModo.DIRECIONADO
                : PlanejamentoMaterialModo.APOIO);
    }

    private boolean acompanhaEtapas(PlanejamentoMaterialEstudo vinculo) {
        PlanejamentoModoAcompanhamento modoPlanejamento = modoDoPlanejamento(vinculo);
        return modoPlanejamento == PlanejamentoModoAcompanhamento.MATERIAIS
                || (modoPlanejamento == PlanejamentoModoAcompanhamento.HIBRIDO
                    && vinculo.getModo() == PlanejamentoMaterialModo.DIRECIONADO);
    }

    private PlanejamentoModoAcompanhamento modoDoPlanejamento(
            PlanejamentoMaterialEstudo vinculo) {
        if (vinculo.getPlanejamento() != null) {
            return vinculo.getPlanejamento().getModoAcompanhamento();
        }
        if (vinculo.getPlanejamentoMateria() != null) {
            return vinculo.getPlanejamentoMateria().getPlanejamento().getModoAcompanhamento();
        }
        return vinculo.getPlanejamentoGrupoAssuntoItem()
                .getPlanejamentoGrupoAssunto()
                .getPlanejamentoMateria()
                .getPlanejamento()
                .getModoAcompanhamento();
    }
}
