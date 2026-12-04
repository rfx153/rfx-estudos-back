package rfx_estudos.service;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Material;
import rfx_estudos.domain.TipoMaterial;
import rfx_estudos.dto.MaterialRequestDTO;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.TipoMaterialRepository;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final TipoMaterialRepository tipoMaterialRepository;

    public MaterialService(
            MaterialRepository materialRepository,
            TipoMaterialRepository tipoMaterialRepository) {
        this.materialRepository = materialRepository;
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
