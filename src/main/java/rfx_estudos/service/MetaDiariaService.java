package rfx_estudos.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.MetaDiaria;
import rfx_estudos.domain.Categoria;
import rfx_estudos.dto.MetaDiariaDTO;
import rfx_estudos.dto.MetaDiariaResumoDTO;
import rfx_estudos.repository.MetaDiariaRepository;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaDiariaService {

    private final MetaDiariaRepository metaDiariaRepository;
    private final CategoriaService categoriaService;
    private final UsuarioAtual usuarioAtual;

    public MetaDiariaService(
            MetaDiariaRepository metaDiariaRepository,
            CategoriaService categoriaService,
            UsuarioAtual usuarioAtual) {
        this.metaDiariaRepository = metaDiariaRepository;
        this.categoriaService = categoriaService;
        this.usuarioAtual = usuarioAtual;
    }

    @Transactional(readOnly = true)
    public List<MetaDiariaResumoDTO> resumir(
            LocalDate inicio,
            LocalDate fim,
            Long categoriaId) {
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new IllegalArgumentException("O período informado é inválido");
        }

        return metaDiariaRepository.resumirPorPeriodo(
                inicio, fim, categoriaId, usuarioAtual.id()).stream()
                .map(meta -> new MetaDiariaResumoDTO(
                        meta.getId(),
                        meta.getCategoriaId(),
                        meta.getCategoriaNome(),
                        meta.getCategoriaCor(),
                        meta.getData(),
                        meta.getMetaMinutos(),
                        meta.getMetaQuestoes(),
                        meta.getMetaPercentualAcertos(),
                        meta.getTempoRealizadoMinutos(),
                        meta.getQuestoesRealizadas(),
                        meta.getQuestoesAcertadas(),
                        meta.getPercentualAcertosRealizado()))
                .toList();
    }

    @Transactional
    public Optional<MetaDiaria> criar(MetaDiariaDTO dados) {
        if (!dadosValidos(dados)) {
            return Optional.empty();
        }

        Optional<Categoria> categoria = categoriaService.resolver(dados.getCategoriaId());
        if (categoria.isEmpty() || metaDiariaRepository
                .findByCategoriaIdAndData(categoria.get().getId(), dados.getData())
                .isPresent()) return Optional.empty();

        MetaDiaria meta = new MetaDiaria();
        preencher(meta, categoria.get(), dados);
        return Optional.of(metaDiariaRepository.save(meta));
    }

    @Transactional
    public Optional<MetaDiaria> atualizar(Long id, MetaDiariaDTO dados) {
        if (!dadosValidos(dados)) {
            return Optional.empty();
        }

        Optional<MetaDiaria> meta = metaDiariaRepository.findById(id);
        if (meta.isEmpty()) {
            return Optional.empty();
        }

        Optional<Categoria> categoria = dados.getCategoriaId() == null
                ? Optional.of(meta.get().getCategoria())
                : categoriaService.resolver(dados.getCategoriaId());
        if (categoria.isEmpty()) return Optional.empty();

        Optional<MetaDiaria> metaDaData = metaDiariaRepository
                .findByCategoriaIdAndData(categoria.get().getId(), dados.getData());
        if (metaDaData.isPresent() && !metaDaData.get().getId().equals(id)) {
            return Optional.empty();
        }

        preencher(meta.get(), categoria.get(), dados);
        return Optional.of(metaDiariaRepository.save(meta.get()));
    }

    @Transactional
    public boolean excluir(Long id) {
        return metaDiariaRepository.findById(id)
                .map(meta -> {
                    metaDiariaRepository.delete(meta);
                    return true;
                })
                .orElse(false);
    }

    private boolean dadosValidos(MetaDiariaDTO dados) {
        if (dados == null || dados.getData() == null) return false;
        Integer minutos = dados.getMetaMinutos();
        Integer questoes = dados.getMetaQuestoes();
        Integer percentual = dados.getMetaPercentualAcertos();
        return (minutos == null || minutos > 0)
                && (questoes == null || questoes > 0)
                && (percentual == null || (percentual >= 1 && percentual <= 100))
                && (minutos != null || questoes != null || percentual != null);
    }

    private void preencher(MetaDiaria meta, Categoria categoria, MetaDiariaDTO dados) {
        meta.setCategoria(categoria);
        meta.setData(dados.getData());
        meta.setMetaMinutos(dados.getMetaMinutos());
        meta.setMetaQuestoes(dados.getMetaQuestoes());
        meta.setMetaPercentualAcertos(dados.getMetaPercentualAcertos());
    }
}
