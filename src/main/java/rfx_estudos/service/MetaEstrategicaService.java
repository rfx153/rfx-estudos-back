package rfx_estudos.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.repository.MetaEstrategicaRepository;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaEstrategicaService {
    private final MetaEstrategicaRepository repository;
    private final CategoriaService categorias;
    private final UsuarioAtual usuario;
    public MetaEstrategicaService(MetaEstrategicaRepository repository, CategoriaService categorias, UsuarioAtual usuario) {
        this.repository = repository; this.categorias = categorias; this.usuario = usuario;
    }
    @Transactional(readOnly = true)
    public List<MetaEstrategicaDTO> listar(PeriodicidadeMetaEstrategica periodicidade, LocalDate referencia, Long categoriaId) {
        validarPeriodo(periodicidade, referencia);
        return repository.listar(usuario.id(), periodicidade, referencia, categoriaId).stream().map(this::dto).toList();
    }
    @Transactional
    public MetaEstrategicaDTO criar(MetaEstrategicaRequestDTO dados) {
        MetaEstrategica meta = new MetaEstrategica();
        preencher(meta, dados);
        meta.setStatus(StatusMetaEstrategica.NAO_INICIADA);
        return dto(repository.save(meta));
    }
    @Transactional
    public Optional<MetaEstrategicaDTO> atualizar(Long id, MetaEstrategicaRequestDTO dados) {
        return repository.findByIdAndUsuarioId(id, usuario.id()).map(meta -> {
            preencher(meta, dados);
            if (dados.status() != null) meta.setStatus(dados.status());
            return dto(repository.save(meta));
        });
    }
    @Transactional
    public Optional<MetaEstrategicaDTO> atualizarStatus(Long id, StatusMetaEstrategica status) {
        if (status == null) throw new IllegalArgumentException("Informe o status da meta.");
        return repository.findByIdAndUsuarioId(id, usuario.id()).map(meta -> {
            meta.setStatus(status);
            return dto(repository.save(meta));
        });
    }
    @Transactional
    public boolean excluir(Long id) {
        return repository.findByIdAndUsuarioId(id, usuario.id()).map(meta -> {
            repository.delete(meta); return true;
        }).orElse(false);
    }
    private void preencher(MetaEstrategica meta, MetaEstrategicaRequestDTO dados) {
        if (dados == null || dados.nome() == null || dados.nome().isBlank() || dados.nome().trim().length() > 180)
            throw new IllegalArgumentException("Informe um nome com até 180 caracteres.");
        validarPeriodo(dados.periodicidade(), dados.periodoReferencia());
        if (dados.categoriaId() == null) throw new IllegalArgumentException("Escolha a categoria da meta.");
        Categoria categoria = meta.getCategoria() != null && Objects.equals(meta.getCategoria().getId(), dados.categoriaId())
                ? meta.getCategoria() : categorias.resolver(dados.categoriaId()).orElseThrow(
                        () -> new IllegalArgumentException("Categoria não encontrada ou inativa."));
        if (!Objects.equals(categoria.getUsuarioId(), usuario.id()))
            throw new IllegalArgumentException("Categoria não encontrada ou inativa.");
        meta.setCategoria(categoria); meta.setNome(dados.nome().trim());
        meta.setDescricao(texto(dados.descricao())); meta.setObservacoes(texto(dados.observacoes()));
        meta.setPeriodicidade(dados.periodicidade()); meta.setPeriodoReferencia(dados.periodoReferencia());
    }
    private void validarPeriodo(PeriodicidadeMetaEstrategica periodicidade, LocalDate data) {
        if (periodicidade == null || !periodicidade.referenciaValida(data))
            throw new IllegalArgumentException("Informe o primeiro dia de um período válido para a periodicidade.");
    }
    private String texto(String valor) { return valor == null || valor.isBlank() ? null : valor.trim(); }
    private MetaEstrategicaDTO dto(MetaEstrategica meta) {
        Categoria categoria = meta.getCategoria();
        return new MetaEstrategicaDTO(meta.getId(), meta.getNome(), meta.getDescricao(), categoria.getId(),
                categoria.getNome(), categoria.getCor(), meta.getPeriodicidade(), meta.getPeriodoReferencia(),
                meta.getStatus(), meta.getObservacoes());
    }
}
