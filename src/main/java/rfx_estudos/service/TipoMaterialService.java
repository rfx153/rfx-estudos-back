package rfx_estudos.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.TipoMaterial;
import rfx_estudos.repository.TipoMaterialRepository;

@Service
public class TipoMaterialService {

    private final TipoMaterialRepository repository;

    public TipoMaterialService(TipoMaterialRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<TipoMaterial> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional
    public Optional<TipoMaterial> criar(TipoMaterial dados) {
        String nome = nomeValido(dados);
        if (nome == null || repository.findByNomeIgnoreCase(nome).isPresent()) {
            return Optional.empty();
        }

        TipoMaterial tipo = new TipoMaterial();
        tipo.setNome(nome);
        return Optional.of(repository.save(tipo));
    }

    @Transactional
    public Optional<TipoMaterial> atualizar(Long id, TipoMaterial dados) {
        String nome = nomeValido(dados);
        Optional<TipoMaterial> existente = repository.findById(id);
        if (nome == null || existente.isEmpty()) return Optional.empty();

        Optional<TipoMaterial> mesmoNome = repository.findByNomeIgnoreCase(nome);
        if (mesmoNome.isPresent() && !mesmoNome.get().getId().equals(id)) {
            throw new PlanejamentoConflitoException("Tipo de material ja cadastrado");
        }

        existente.get().setNome(nome);
        return Optional.of(repository.save(existente.get()));
    }

    private String nomeValido(TipoMaterial dados) {
        if (dados == null || dados.getNome() == null || dados.getNome().isBlank()) return null;
        String nome = dados.getNome().trim();
        return nome.length() <= 50 ? nome : null;
    }
}
