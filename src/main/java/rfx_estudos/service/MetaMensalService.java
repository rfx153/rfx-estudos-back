package rfx_estudos.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.MetaMensal;
import rfx_estudos.dto.MetaMensalDTO;
import rfx_estudos.dto.MetaMensalResumoDTO;
import rfx_estudos.repository.MetaMensalRepository;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaMensalService {

    private final MetaMensalRepository metaMensalRepository;
    private final CategoriaService categoriaService;
    private final UsuarioAtual usuarioAtual;

    public MetaMensalService(
            MetaMensalRepository metaMensalRepository,
            CategoriaService categoriaService,
            UsuarioAtual usuarioAtual) {
        this.metaMensalRepository = metaMensalRepository;
        this.categoriaService = categoriaService;
        this.usuarioAtual = usuarioAtual;
    }

    @Transactional(readOnly = true)
    public List<MetaMensalResumoDTO> resumir(LocalDate mesReferencia, Long categoriaId) {
        if (!mesValido(mesReferencia)) {
            throw new IllegalArgumentException("O mês de referência deve usar o primeiro dia do mês");
        }

        return metaMensalRepository.resumir(
                mesReferencia, categoriaId, usuarioAtual.id()).stream()
                .map(meta -> new MetaMensalResumoDTO(
                        meta.getId(),
                        meta.getCategoriaId(),
                        meta.getCategoriaNome(),
                        meta.getCategoriaCor(),
                        meta.getMesReferencia(),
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
    public Optional<MetaMensal> criar(MetaMensalDTO dados) {
        if (!dadosValidos(dados)) return Optional.empty();

        Optional<Categoria> categoria = categoriaService.resolver(dados.getCategoriaId());
        if (categoria.isEmpty() || metaMensalRepository
                .findByCategoriaIdAndMesReferencia(
                        categoria.get().getId(), dados.getMesReferencia())
                .isPresent()) return Optional.empty();

        MetaMensal meta = new MetaMensal();
        preencher(meta, categoria.get(), dados);
        return Optional.of(metaMensalRepository.save(meta));
    }

    @Transactional
    public Optional<MetaMensal> atualizar(Long id, MetaMensalDTO dados) {
        if (!dadosValidos(dados)) return Optional.empty();

        Optional<MetaMensal> meta = metaMensalRepository.findById(id);
        if (meta.isEmpty()) return Optional.empty();

        Optional<Categoria> categoria = dados.getCategoriaId() == null
                ? Optional.of(meta.get().getCategoria())
                : categoriaService.resolver(dados.getCategoriaId());
        if (categoria.isEmpty()) return Optional.empty();

        Optional<MetaMensal> metaDoMes = metaMensalRepository
                .findByCategoriaIdAndMesReferencia(
                        categoria.get().getId(), dados.getMesReferencia());
        if (metaDoMes.isPresent() && !metaDoMes.get().getId().equals(id)) {
            return Optional.empty();
        }

        preencher(meta.get(), categoria.get(), dados);
        return Optional.of(metaMensalRepository.save(meta.get()));
    }

    @Transactional
    public boolean excluir(Long id) {
        return metaMensalRepository.findById(id)
                .map(meta -> {
                    metaMensalRepository.delete(meta);
                    return true;
                })
                .orElse(false);
    }

    private boolean dadosValidos(MetaMensalDTO dados) {
        if (dados == null || !mesValido(dados.getMesReferencia())) return false;
        Integer minutos = dados.getMetaMinutos();
        Integer questoes = dados.getMetaQuestoes();
        Integer percentual = dados.getMetaPercentualAcertos();
        return (minutos == null || minutos > 0)
                && (questoes == null || questoes > 0)
                && (percentual == null || (percentual >= 1 && percentual <= 100))
                && (minutos != null || questoes != null || percentual != null);
    }

    private boolean mesValido(LocalDate mesReferencia) {
        return mesReferencia != null && mesReferencia.getDayOfMonth() == 1;
    }

    private void preencher(MetaMensal meta, Categoria categoria, MetaMensalDTO dados) {
        meta.setCategoria(categoria);
        meta.setMesReferencia(dados.getMesReferencia());
        meta.setMetaMinutos(dados.getMetaMinutos());
        meta.setMetaQuestoes(dados.getMetaQuestoes());
        meta.setMetaPercentualAcertos(dados.getMetaPercentualAcertos());
    }
}
