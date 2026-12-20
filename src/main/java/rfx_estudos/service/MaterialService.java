package rfx_estudos.service;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Material;
import rfx_estudos.domain.MaterialItem;
import rfx_estudos.domain.MaterialItemTipo;
import rfx_estudos.domain.TipoMaterial;
import rfx_estudos.dto.MaterialItemDTO;
import rfx_estudos.dto.MaterialItemRequestDTO;
import rfx_estudos.dto.MaterialRequestDTO;
import rfx_estudos.repository.MaterialItemRepository;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.TipoMaterialRepository;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final MaterialItemRepository materialItemRepository;
    private final TipoMaterialRepository tipoMaterialRepository;

    public MaterialService(
            MaterialRepository materialRepository,
            MaterialItemRepository materialItemRepository,
            TipoMaterialRepository tipoMaterialRepository) {
        this.materialRepository = materialRepository;
        this.materialItemRepository = materialItemRepository;
        this.tipoMaterialRepository = tipoMaterialRepository;
    }

    @Transactional(readOnly = true)
    public List<Material> pesquisar(String nome, Long tipoMaterialId, boolean incluirInativos) {
        String termo = Optional.ofNullable(textoOpcional(nome)).orElse("");
        return materialRepository.pesquisar(termo, tipoMaterialId, incluirInativos);
    }

    @Transactional(readOnly = true)
    public Optional<Material> buscarPorId(Long id) {
        return materialRepository.findById(id);
    }

    @Transactional
    public Optional<Material> criar(MaterialRequestDTO dados) {
        Optional<TipoMaterial> tipo = validarDados(dados);
        if (tipo.isEmpty()) return Optional.empty();

        Material material = new Material();
        material.setTipoMaterial(tipo.get());
        material.setAtivo(true);
        aplicarDados(material, dados);
        return Optional.of(materialRepository.save(material));
    }

    @Transactional
    public Optional<Material> atualizar(Long id, MaterialRequestDTO dados) {
        Optional<Material> material = materialRepository.findById(id);
        Optional<TipoMaterial> tipo = validarDados(dados);
        if (material.isEmpty() || tipo.isEmpty()) return Optional.empty();

        material.get().setTipoMaterial(tipo.get());
        aplicarDados(material.get(), dados);
        return Optional.of(materialRepository.save(material.get()));
    }

    @Transactional
    public boolean inativar(Long id) {
        return materialRepository.findByIdAndAtivoTrue(id)
                .map(material -> {
                    material.setAtivo(false);
                    materialRepository.save(material);
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<List<MaterialItemDTO>> listarEstrutura(Long materialId) {
        if (!materialRepository.existsById(materialId)) return Optional.empty();
        return Optional.of(MaterialItemDTO.arvore(
                materialItemRepository.findByMaterialIdAndAtivoTrueOrderByOrdemAscIdAsc(
                        materialId)));
    }

    @Transactional
    public Optional<MaterialItemDTO> criarItem(Long materialId, MaterialItemRequestDTO dados) {
        Optional<Material> material = materialRepository.findByIdAndAtivoTrue(materialId);
        String nome = nomeItemValido(dados);
        Optional<MaterialItem> pai = buscarPai(materialId, dados == null ? null : dados.itemPaiId());
        if (material.isEmpty() || nome == null || dados == null
                || (dados.itemPaiId() != null && pai.isEmpty())
                || !dadosItemValidos(dados)) {
            return Optional.empty();
        }

        MaterialItem item = new MaterialItem();
        item.setMaterial(material.get());
        item.setItemPai(pai.orElse(null));
        aplicarDadosItem(item, dados, nome);
        if (dados.ordem() == null) {
            Long paiId = pai.map(MaterialItem::getId).orElse(null);
            item.setOrdem(proximaOrdem(materialId, paiId, null));
        }
        MaterialItem salvo = materialItemRepository.save(item);
        return Optional.of(MaterialItemDTO.from(salvo));
    }

    @Transactional
    public Optional<MaterialItemDTO> atualizarItem(
            Long materialId,
            Long itemId,
            MaterialItemRequestDTO dados) {
        Optional<MaterialItem> existente = materialItemRepository
                .findByIdAndMaterialIdAndAtivoTrue(itemId, materialId);
        String nome = nomeItemValido(dados);
        Optional<MaterialItem> pai = buscarPai(materialId, dados == null ? null : dados.itemPaiId());
        if (existente.isEmpty() || dados == null || nome == null
                || (dados.itemPaiId() != null && pai.isEmpty())
                || itemId.equals(dados.itemPaiId())
                || paiCriaCiclo(itemId, pai.orElse(null))
                || !dadosItemValidos(dados)) {
            return Optional.empty();
        }

        MaterialItem item = existente.get();
        Long paiAnteriorId = item.getItemPai() == null ? null : item.getItemPai().getId();
        Integer ordemAtual = item.getOrdem();
        item.setItemPai(pai.orElse(null));
        aplicarDadosItem(item, dados, nome);
        if (dados.ordem() == null) {
            Long novoPaiId = pai.map(MaterialItem::getId).orElse(null);
            item.setOrdem(idsIguais(paiAnteriorId, novoPaiId)
                    ? ordemAtual
                    : proximaOrdem(materialId, novoPaiId, itemId));
        }
        MaterialItem salvo = materialItemRepository.save(item);
        return Optional.of(MaterialItemDTO.from(salvo));
    }

    @Transactional
    public boolean inativarItem(Long materialId, Long itemId) {
        Optional<MaterialItem> item = materialItemRepository
                .findByIdAndMaterialIdAndAtivoTrue(itemId, materialId);
        if (item.isEmpty()) return false;

        List<MaterialItem> itens = materialItemRepository
                .findByMaterialIdAndAtivoTrueOrderByOrdemAscIdAsc(materialId);
        inativarRecursivamente(item.get(), itens);
        materialItemRepository.saveAll(itens.stream()
                .filter(candidato -> !Boolean.TRUE.equals(candidato.getAtivo()))
                .toList());
        return true;
    }

    private void inativarRecursivamente(MaterialItem item, List<MaterialItem> itens) {
        item.setAtivo(false);
        itens.stream()
                .filter(candidato -> candidato.getItemPai() != null
                        && item.getId().equals(candidato.getItemPai().getId()))
                .forEach(filho -> inativarRecursivamente(filho, itens));
    }

    private Optional<MaterialItem> buscarPai(Long materialId, Long paiId) {
        return paiId == null
                ? Optional.empty()
                : materialItemRepository.findByIdAndMaterialIdAndAtivoTrue(paiId, materialId);
    }

    private boolean paiCriaCiclo(Long itemId, MaterialItem pai) {
        MaterialItem atual = pai;
        while (atual != null) {
            if (itemId.equals(atual.getId())) return true;
            atual = atual.getItemPai();
        }
        return false;
    }

    private void aplicarDadosItem(
            MaterialItem item,
            MaterialItemRequestDTO dados,
            String nome) {
        item.setTipo(dados.tipo() == null ? MaterialItemTipo.OUTRO : dados.tipo());
        item.setNome(nome);
        item.setOrdem(dados.ordem() == null ? 1 : dados.ordem());
        item.setDescricao(textoOpcional(dados.descricao()));
        item.setLink(textoOpcional(dados.link()));
        item.setDuracaoMinutos(dados.duracaoMinutos());
        item.setAtivo(true);
    }

    private boolean dadosItemValidos(MaterialItemRequestDTO dados) {
        return (dados.ordem() == null || dados.ordem() > 0)
                && (dados.duracaoMinutos() == null || dados.duracaoMinutos() > 0)
                && linkValido(dados.link());
    }

    private String nomeItemValido(MaterialItemRequestDTO dados) {
        String nome = dados == null ? null : textoOpcional(dados.nome());
        return nome == null || nome.length() > 150 ? null : nome;
    }

    private boolean idsIguais(Long primeiro, Long segundo) {
        return primeiro == null ? segundo == null : primeiro.equals(segundo);
    }

    private int proximaOrdem(Long materialId, Long paiId, Long itemIgnoradoId) {
        return materialItemRepository
                .findByMaterialIdAndAtivoTrueOrderByOrdemAscIdAsc(materialId).stream()
                .filter(item -> itemIgnoradoId == null || !itemIgnoradoId.equals(item.getId()))
                .filter(item -> idsIguais(
                        item.getItemPai() == null ? null : item.getItemPai().getId(),
                        paiId))
                .map(MaterialItem::getOrdem)
                .max(Integer::compareTo)
                .orElse(0) + 1;
    }

    private Optional<TipoMaterial> validarDados(MaterialRequestDTO dados) {
        if (dados == null
                || dados.getTipoMaterialId() == null
                || textoOpcional(dados.getNome()) == null
                || dados.getNome().trim().length() > 255
                || !linkValido(dados.getLink())) {
            return Optional.empty();
        }

        return tipoMaterialRepository.findById(dados.getTipoMaterialId());
    }

    private void aplicarDados(Material material, MaterialRequestDTO dados) {
        material.setNome(dados.getNome().trim());
        material.setLink(textoOpcional(dados.getLink()));
        material.setDescricao(textoOpcional(dados.getDescricao()));
    }

    private boolean linkValido(String link) {
        String valor = textoOpcional(link);
        if (valor == null) return true;

        try {
            URI uri = URI.create(valor);
            String esquema = uri.getScheme();
            return esquema != null
                    && (esquema.toLowerCase(Locale.ROOT).equals("http")
                        || esquema.toLowerCase(Locale.ROOT).equals("https"))
                    && uri.getHost() != null;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private String textoOpcional(String valor) {
        if (valor == null || valor.isBlank()) return null;
        return valor.trim();
    }
}
