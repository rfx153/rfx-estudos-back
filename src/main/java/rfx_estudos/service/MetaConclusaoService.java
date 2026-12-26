package rfx_estudos.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.repository.MetaConclusaoRepository;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaConclusaoService {
    private final MetaConclusaoRepository repository;
    private final CategoriaService categoriaService;
    private final UsuarioAtual usuarioAtual;
    private final MetaConclusaoVinculosService vinculos;

    public MetaConclusaoService(MetaConclusaoRepository repository, CategoriaService categoriaService,
            UsuarioAtual usuarioAtual, MetaConclusaoVinculosService vinculos) {
        this.repository = repository;
        this.categoriaService = categoriaService;
        this.usuarioAtual = usuarioAtual;
        this.vinculos = vinculos;
    }

    @Transactional(readOnly = true)
    public List<MetaConclusaoDTO> listar(Long categoriaId) {
        return repository.listar(usuarioAtual.id(), categoriaId).stream().map(this::paraDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<MetaConclusaoOpcaoDTO> listarOpcoes(MetaConclusaoVinculo tipo, Long categoriaId) {
        return vinculos.consultar(tipo, categoriaValida(categoriaId), false, null, null).stream()
                .map(v -> new MetaConclusaoOpcaoDTO(v.id(), v.nome()))
                .sorted(Comparator.comparing(MetaConclusaoOpcaoDTO::nome).thenComparing(MetaConclusaoOpcaoDTO::id))
                .toList();
    }

    @Transactional(readOnly = true)
    public java.time.LocalDate prazoDoItem(MetaConclusaoVinculo tipo, Long id, Long categoriaId) {
        Categoria categoria = categoriaValida(categoriaId);
        if (tipo == null || tipo == MetaConclusaoVinculo.SEM_VINCULO || id == null
                || vinculos.consultar(tipo, categoria, true, id, null).isEmpty()) {
            throw new IllegalArgumentException("O vínculo não está disponível nesta categoria.");
        }
        return vinculos.alvoComPrazo(tipo, id).dataDoPrazo();
    }

    @Transactional(readOnly = true)
    public List<MetaConclusaoDestinoDTO> listarConteudos(MetaConclusaoVinculo contextoTipo,
            Long contextoId, Long categoriaId) {
        List<MetaConclusaoVinculo> tipos = switch (contextoTipo) {
            case PLANEJAMENTO -> List.of(MetaConclusaoVinculo.MATERIA_PLANEJAMENTO,
                    MetaConclusaoVinculo.ASSUNTO_PLANEJAMENTO, MetaConclusaoVinculo.MATERIAL_PLANEJAMENTO,
                    MetaConclusaoVinculo.ETAPA_MATERIAL_PLANEJAMENTO,
                    MetaConclusaoVinculo.BLOCO_ASSUNTOS_PLANEJAMENTO,
                    MetaConclusaoVinculo.ETAPA_ASSUNTO_PLANEJAMENTO,
                    MetaConclusaoVinculo.ETAPA_PLANEJAMENTO, MetaConclusaoVinculo.TAREFA_PLANEJAMENTO);
            case MATERIAL -> List.of(MetaConclusaoVinculo.ITEM_MATERIAL);
            case PROJETO -> List.of(MetaConclusaoVinculo.ETAPA_PROJETO, MetaConclusaoVinculo.TAREFA_PROJETO);
            default -> throw new IllegalArgumentException("Escolha um planejamento, material ou projeto.");
        };
        Categoria categoria = categoriaValida(categoriaId);
        if (contextoId == null || vinculos.consultar(contextoTipo, categoria, true, contextoId, null).isEmpty()) {
            throw new IllegalArgumentException("O item não está disponível nesta categoria.");
        }
        return tipos.stream()
                .flatMap(tipo -> vinculos.consultar(tipo, categoria, false, null, contextoId).stream())
                .sorted(Comparator.comparing(MetaConclusaoDestinoDTO::nome)
                        .thenComparing(v -> v.tipoVinculo().name()).thenComparing(MetaConclusaoDestinoDTO::id))
                .toList();
    }

    @Transactional
    public MetaConclusaoDTO criar(MetaConclusaoRequestDTO dados) {
        MetaConclusao meta = new MetaConclusao();
        preencher(meta, dados);
        return paraDTO(repository.save(meta));
    }

    @Transactional
    public Optional<MetaConclusaoDTO> atualizar(Long id, MetaConclusaoRequestDTO dados) {
        return repository.findByIdAndUsuarioId(id, usuarioAtual.id()).map(meta -> {
            preencher(meta, dados);
            return paraDTO(repository.save(meta));
        });
    }

    @Transactional
    public Optional<MetaConclusaoDTO> atualizarConclusao(Long id, MetaConclusaoStatusDTO dados) {
        if (dados == null || dados.concluida() == null) {
            throw new IllegalArgumentException("Informe se a meta está concluída.");
        }
        return repository.findByIdAndUsuarioId(id, usuarioAtual.id()).map(meta -> {
            meta.setConcluida(dados.concluida());
            return paraDTO(repository.save(meta));
        });
    }

    @Transactional
    public boolean excluir(Long id) {
        return repository.findByIdAndUsuarioId(id, usuarioAtual.id()).map(meta -> {
            repository.delete(meta);
            return true;
        }).orElse(false);
    }

    private Categoria categoriaValida(Long categoriaId) {
        if (categoriaId == null) throw new IllegalArgumentException("Escolha a categoria da meta.");
        return categoriaService.resolver(categoriaId)
                .filter(categoria -> Objects.equals(categoria.getUsuarioId(), usuarioAtual.id()))
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada ou inativa."));
    }

    private void preencher(MetaConclusao meta, MetaConclusaoRequestDTO dados) {
        if (dados == null || dados.nome() == null || dados.nome().isBlank()
                || dados.nome().trim().length() > 180 || dados.dataInicio() == null) {
            throw new IllegalArgumentException("Informe o nome e a data de início da meta.");
        }
        Categoria categoria = categoriaValida(dados.categoriaId());
        MetaConclusaoVinculo tipo = dados.tipoVinculo() == null
                ? MetaConclusaoVinculo.SEM_VINCULO : dados.tipoVinculo();
        var anterior = vinculos.daMeta(meta);
        boolean mesmoVinculo = tipo == anterior.tipoVinculo() && Objects.equals(dados.vinculoId(), anterior.id());
        if (tipo == MetaConclusaoVinculo.SEM_VINCULO && dados.vinculoId() != null) {
            throw new IllegalArgumentException("Escolha o tipo do vínculo.");
        }
        if (tipo != MetaConclusaoVinculo.SEM_VINCULO) {
            if (dados.vinculoId() == null
                    || vinculos.consultar(tipo, categoria, mesmoVinculo, dados.vinculoId(), null).isEmpty()) {
                throw new IllegalArgumentException("O vínculo não está disponível nesta categoria.");
            }
        }
        meta.setNome(dados.nome().trim());
        meta.setCategoria(categoria);
        meta.setDescricao(dados.descricao() == null || dados.descricao().isBlank()
                ? null : dados.descricao().trim());
        meta.setDataInicio(dados.dataInicio());
        if (tipo == MetaConclusaoVinculo.SEM_VINCULO) {
            if (!mesmoVinculo) meta.setPrazo(null);
            meta.setDataLimite(dados.dataLimite());
        } else {
            ComPrazo alvo = vinculos.alvoComPrazo(tipo, dados.vinculoId());
            var data = !mesmoVinculo && alvo.dataDoPrazo() != null ? alvo.dataDoPrazo() : dados.dataLimite();
            if (alvo instanceof Projeto projeto && data != null && projeto.getDataInicio() != null
                    && data.isBefore(projeto.getDataInicio())) {
                throw new IllegalArgumentException("A data limite deve ser igual ou posterior ao início do projeto.");
            }
            alvo.atualizarDataDoPrazo(data);
            meta.setPrazo(alvo.getPrazo());
        }
        vinculos.aplicar(meta, tipo, dados.vinculoId());
    }

    private MetaConclusaoDTO paraDTO(MetaConclusao meta) {
        var v = vinculos.daMeta(meta);
        return new MetaConclusaoDTO(meta.getId(), meta.getNome(), meta.getCategoria().getId(),
                meta.getCategoria().getNome(), meta.getCategoria().getCor(), meta.getDescricao(),
                meta.getDataInicio(), meta.getDataLimite(), meta.isConcluida(),
                v.tipoVinculo(), v.id(), v.nome(), v.rotulo(), v.contextoTipo(), v.contextoId(), v.contextoNome());
    }
}
