package rfx_estudos.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.MetaSemanal;
import rfx_estudos.domain.Categoria;
import rfx_estudos.dto.MetaSemanalDTO;
import rfx_estudos.dto.MetaSemanalResumoDTO;
import rfx_estudos.repository.MetaSemanalRepository;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaSemanalService {

    private final MetaSemanalRepository metaSemanalRepository;
    private final CategoriaService categoriaService;
    private final UsuarioAtual usuarioAtual;

    public MetaSemanalService(
            MetaSemanalRepository metaSemanalRepository,
            CategoriaService categoriaService,
            UsuarioAtual usuarioAtual) {
        this.metaSemanalRepository = metaSemanalRepository;
        this.categoriaService = categoriaService;
        this.usuarioAtual = usuarioAtual;
    }

    @Transactional(readOnly = true)
    public List<MetaSemanalResumoDTO> resumir(LocalDate inicioSemana, Long categoriaId) {
        if (!inicioSemanaValido(inicioSemana)) {
            throw new IllegalArgumentException("O início da semana deve ser uma segunda-feira");
        }

        return metaSemanalRepository.resumir(
                inicioSemana, categoriaId, usuarioAtual.id()).stream()
                .map(meta -> new MetaSemanalResumoDTO(
                        meta.getId(),
                        meta.getCategoriaId(),
                        meta.getCategoriaNome(),
                        meta.getCategoriaCor(),
                        meta.getInicioSemana(),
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
    public Optional<MetaSemanal> criar(MetaSemanalDTO dados) {
        if (!dadosValidos(dados)) {
            return Optional.empty();
        }

        Optional<Categoria> categoria = categoriaService.resolver(dados.getCategoriaId());
        if (categoria.isEmpty() || metaSemanalRepository
                .findByCategoriaIdAndInicioSemana(
                        categoria.get().getId(), dados.getInicioSemana())
                .isPresent()) return Optional.empty();

        MetaSemanal meta = new MetaSemanal();
        preencher(meta, categoria.get(), dados);
        return Optional.of(metaSemanalRepository.save(meta));
    }

    @Transactional
    public Optional<MetaSemanal> atualizar(Long id, MetaSemanalDTO dados) {
        if (!dadosValidos(dados)) {
            return Optional.empty();
        }

        Optional<MetaSemanal> meta = metaSemanalRepository.findById(id);
        if (meta.isEmpty()) {
            return Optional.empty();
        }

        Optional<Categoria> categoria = dados.getCategoriaId() == null
                ? Optional.of(meta.get().getCategoria())
                : categoriaService.resolver(dados.getCategoriaId());
        if (categoria.isEmpty()) return Optional.empty();

        Optional<MetaSemanal> metaDaSemana = metaSemanalRepository
                .findByCategoriaIdAndInicioSemana(
                        categoria.get().getId(), dados.getInicioSemana());
        if (metaDaSemana.isPresent() && !metaDaSemana.get().getId().equals(id)) {
            return Optional.empty();
        }

        preencher(meta.get(), categoria.get(), dados);
        return Optional.of(metaSemanalRepository.save(meta.get()));
    }

    @Transactional
    public boolean excluir(Long id) {
        return metaSemanalRepository.findById(id)
                .map(meta -> {
                    metaSemanalRepository.delete(meta);
                    return true;
                })
                .orElse(false);
    }

    private boolean dadosValidos(MetaSemanalDTO dados) {
        if (dados == null || !inicioSemanaValido(dados.getInicioSemana())) return false;
        Integer minutos = dados.getMetaMinutos();
        Integer questoes = dados.getMetaQuestoes();
        Integer percentual = dados.getMetaPercentualAcertos();
        return (minutos == null || minutos > 0)
                && (questoes == null || questoes > 0)
                && (percentual == null || (percentual >= 1 && percentual <= 100))
                && (minutos != null || questoes != null || percentual != null);
    }

    private boolean inicioSemanaValido(LocalDate inicioSemana) {
        return inicioSemana != null && inicioSemana.getDayOfWeek() == DayOfWeek.MONDAY;
    }

    private void preencher(MetaSemanal meta, Categoria categoria, MetaSemanalDTO dados) {
        meta.setCategoria(categoria);
        meta.setInicioSemana(dados.getInicioSemana());
        meta.setMetaMinutos(dados.getMetaMinutos());
        meta.setMetaQuestoes(dados.getMetaQuestoes());
        meta.setMetaPercentualAcertos(dados.getMetaPercentualAcertos());
    }
}
