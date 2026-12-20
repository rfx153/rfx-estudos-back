package rfx_estudos.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Materia;
import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.MetaMateria;
import rfx_estudos.dto.MetaMateriaDTO;
import rfx_estudos.dto.MetaMateriaResumoDTO;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.repository.MetaMateriaRepository;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaMateriaService {

    private final MetaMateriaRepository metaMateriaRepository;
    private final MateriaRepository materiaRepository;
    private final CategoriaService categoriaService;
    private final UsuarioAtual usuarioAtual;

    public MetaMateriaService(
            MetaMateriaRepository metaMateriaRepository,
            MateriaRepository materiaRepository,
            CategoriaService categoriaService,
            UsuarioAtual usuarioAtual) {
        this.metaMateriaRepository = metaMateriaRepository;
        this.materiaRepository = materiaRepository;
        this.categoriaService = categoriaService;
        this.usuarioAtual = usuarioAtual;
    }

    @Transactional(readOnly = true)
    public List<MetaMateria> listarTodas(Long categoriaId) {
        return categoriaId == null
                ? metaMateriaRepository.findAllByOrderByMateriaNomeAsc()
                : metaMateriaRepository.findByCategoriaIdOrderByMateriaNomeAsc(categoriaId);
    }

    @Transactional
    public Optional<MetaMateria> criar(MetaMateriaDTO dados) {
        if (!dadosValidos(dados)) {
            return Optional.empty();
        }

        Optional<Categoria> categoria = categoriaService.resolver(dados.getCategoriaId());
        if (categoria.isEmpty()
                || !materiaRepository.existsByIdAndCategoriasId(
                        dados.getMateriaId(), categoria.get().getId())
                || metaMateriaRepository.findByCategoriaIdAndMateriaId(
                        categoria.get().getId(), dados.getMateriaId()).isPresent()) {
            return Optional.empty();
        }

        return materiaRepository.findByIdAndAtivoTrue(dados.getMateriaId()).map(materia -> {
            MetaMateria meta = new MetaMateria();
            preencher(meta, categoria.get(), materia, dados);
            return metaMateriaRepository.save(meta);
        });
    }

    @Transactional
    public Optional<MetaMateria> atualizar(Long id, MetaMateriaDTO dados) {
        if (!dadosValidos(dados)) {
            return Optional.empty();
        }

        Optional<MetaMateria> meta = metaMateriaRepository.findById(id);
        Optional<Materia> materia = materiaRepository.findByIdAndAtivoTrue(dados.getMateriaId());
        if (meta.isEmpty() || materia.isEmpty()) {
            return Optional.empty();
        }

        Optional<Categoria> categoria = dados.getCategoriaId() == null
                ? Optional.of(meta.get().getCategoria())
                : categoriaService.resolver(dados.getCategoriaId());
        if (categoria.isEmpty() || !materiaRepository.existsByIdAndCategoriasId(
                dados.getMateriaId(), categoria.get().getId())) return Optional.empty();

        Optional<MetaMateria> outraMeta = metaMateriaRepository
                .findByCategoriaIdAndMateriaId(categoria.get().getId(), dados.getMateriaId());
        if (outraMeta.isPresent() && !outraMeta.get().getId().equals(id)) {
            return Optional.empty();
        }

        preencher(meta.get(), categoria.get(), materia.get(), dados);
        return Optional.of(metaMateriaRepository.save(meta.get()));
    }

    @Transactional
    public boolean excluir(Long id) {
        return metaMateriaRepository.findById(id)
                .map(meta -> {
                    metaMateriaRepository.delete(meta);
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public List<MetaMateriaResumoDTO> resumir(
            LocalDate inicio,
            LocalDate fim,
            boolean mensal,
            Long categoriaId) {
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new IllegalArgumentException("O período informado é inválido");
        }

        long multiplicador = mensal ? 4L : 1L;
        return metaMateriaRepository.resumirPorPeriodo(
                inicio, fim, categoriaId, usuarioAtual.id()).stream()
                .map(meta -> new MetaMateriaResumoDTO(
                        meta.getId(),
                        meta.getCategoriaId(),
                        meta.getCategoriaNome(),
                        meta.getCategoriaCor(),
                        meta.getMateriaId(),
                        meta.getMateriaNome(),
                        meta.getMetaSemanalMinutos(),
                        meta.getMetaSemanalMinutos().longValue() * multiplicador,
                        meta.getTempoRealizadoMinutos()))
                .toList();
    }

    private boolean dadosValidos(MetaMateriaDTO dados) {
        return dados != null
                && dados.getMateriaId() != null
                && dados.getMetaSemanalMinutos() != null
                && dados.getMetaSemanalMinutos() > 0;
    }

    private void preencher(
            MetaMateria meta,
            Categoria categoria,
            Materia materia,
            MetaMateriaDTO dados) {
        meta.setCategoria(categoria);
        meta.setMateria(materia);
        meta.setMetaSemanalMinutos(dados.getMetaSemanalMinutos());
    }
}
