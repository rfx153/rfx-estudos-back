package rfx_estudos.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.repository.MetaConclusaoRepository;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaConclusaoService {
    private final MetaConclusaoRepository repository;
    private final CategoriaService categoriaService;
    private final UsuarioAtual usuarioAtual;
    private final EntityManager entityManager;

    public MetaConclusaoService(MetaConclusaoRepository repository, CategoriaService categoriaService,
            UsuarioAtual usuarioAtual, EntityManager entityManager) {
        this.repository = repository;
        this.categoriaService = categoriaService;
        this.usuarioAtual = usuarioAtual;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<MetaConclusaoDTO> listar(Long categoriaId) {
        return repository.listar(usuarioAtual.id(), categoriaId).stream().map(this::paraDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<MetaConclusaoOpcaoDTO> listarOpcoes(MetaConclusaoVinculo tipo, Long categoriaId) {
        return consultarVinculos(tipo, categoriaValida(categoriaId), false, null);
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
        if (dados.dataLimite() != null && dados.dataLimite().isBefore(dados.dataInicio())) {
            throw new IllegalArgumentException("A data limite deve ser igual ou posterior ao início.");
        }

        Categoria categoria = categoriaValida(dados.categoriaId());
        MetaConclusaoVinculo tipo = dados.tipoVinculo() == null
                ? MetaConclusaoVinculo.SEM_VINCULO : dados.tipoVinculo();
        if (tipo == MetaConclusaoVinculo.SEM_VINCULO && dados.vinculoId() != null) {
            throw new IllegalArgumentException("Escolha o tipo do vínculo.");
        }
        if (tipo != MetaConclusaoVinculo.SEM_VINCULO) {
            boolean mesmoVinculo = tipo == tipoDaMeta(meta)
                    && Objects.equals(dados.vinculoId(), opcaoDaMeta(meta).id());
            if (dados.vinculoId() == null
                    || consultarVinculos(tipo, categoria, mesmoVinculo, dados.vinculoId()).isEmpty()) {
                throw new IllegalArgumentException("O vínculo não está disponível nesta categoria.");
            }
        }

        meta.setNome(dados.nome().trim());
        meta.setCategoria(categoria);
        meta.setDescricao(dados.descricao() == null || dados.descricao().isBlank()
                ? null : dados.descricao().trim());
        meta.setDataInicio(dados.dataInicio());
        meta.setDataLimite(dados.dataLimite());
        meta.setPlanejamento(null);
        meta.setMateria(null);
        meta.setAssunto(null);
        meta.setMaterial(null);
        meta.setProjeto(null);
        meta.setProjetoEtapa(null);
        switch (tipo) {
            case PLANEJAMENTO -> meta.setPlanejamento(entityManager.getReference(Planejamento.class, dados.vinculoId()));
            case MATERIA -> meta.setMateria(entityManager.getReference(Materia.class, dados.vinculoId()));
            case ASSUNTO -> meta.setAssunto(entityManager.getReference(Assunto.class, dados.vinculoId()));
            case MATERIAL -> meta.setMaterial(entityManager.getReference(Material.class, dados.vinculoId()));
            case PROJETO -> meta.setProjeto(entityManager.getReference(Projeto.class, dados.vinculoId()));
            case ETAPA_PROJETO -> meta.setProjetoEtapa(entityManager.getReference(ProjetoEtapa.class, dados.vinculoId()));
            case SEM_VINCULO -> { }
        }
    }

    private List<MetaConclusaoOpcaoDTO> consultarVinculos(
            MetaConclusaoVinculo tipo, Categoria categoria, boolean incluirInativos, Long id) {
        if (tipo == null || tipo == MetaConclusaoVinculo.SEM_VINCULO) return List.of();
        String nome = switch (tipo) {
            case ASSUNTO -> "concat(e.materia.nome, ' · ', e.nome)";
            case ETAPA_PROJETO -> "concat(e.projeto.nome, ' · ', e.nome)";
            default -> "e.nome";
        };
        String origem = switch (tipo) {
            case PLANEJAMENTO -> "Planejamento e where e.categoria.id = :categoriaId";
            case MATERIA -> "Materia e where " + filtroCategoriaMateria("e", categoria);
            case ASSUNTO -> "Assunto e where " + filtroCategoriaMateria("e.materia", categoria);
            case MATERIAL -> "Material e where :categoriaId = :categoriaId";
            case PROJETO -> "Projeto e where e.categoria.id = :categoriaId";
            case ETAPA_PROJETO -> "ProjetoEtapa e where e.projeto.categoria.id = :categoriaId";
            case SEM_VINCULO -> throw new IllegalArgumentException("Tipo de vínculo inválido.");
        };
        String ativos = switch (tipo) {
            case PLANEJAMENTO, MATERIA, MATERIAL -> " and e.ativo = true";
            case ASSUNTO -> " and e.ativo = true and e.materia.ativo = true";
            default -> "";
        };
        String jpql = "select new rfx_estudos.dto.MetaConclusaoOpcaoDTO(e.id, " + nome + ") from "
                + origem + " and e.usuarioId = :usuarioId"
                + (incluirInativos ? "" : ativos)
                + (id == null ? "" : " and e.id = :vinculoId")
                + " order by " + nome + ", e.id";
        var query = entityManager.createQuery(jpql, MetaConclusaoOpcaoDTO.class)
                .setParameter("categoriaId", categoria.getId())
                .setParameter("usuarioId", usuarioAtual.id());
        if (id != null) query.setParameter("vinculoId", id);
        return query.getResultList();
    }

    private String filtroCategoriaMateria(String materia, Categoria categoria) {
        String filtro = "exists (select c.id from " + materia + ".categorias c where c.id = :categoriaId)";
        if (CategoriaService.CATEGORIA_SEM_CATEGORIA.equalsIgnoreCase(categoria.getNome())) {
            return "(" + filtro + " or " + materia + ".categorias is empty)";
        }
        return filtro;
    }

    private MetaConclusaoVinculo tipoDaMeta(MetaConclusao meta) {
        if (meta.getPlanejamento() != null) return MetaConclusaoVinculo.PLANEJAMENTO;
        if (meta.getMateria() != null) return MetaConclusaoVinculo.MATERIA;
        if (meta.getAssunto() != null) return MetaConclusaoVinculo.ASSUNTO;
        if (meta.getMaterial() != null) return MetaConclusaoVinculo.MATERIAL;
        if (meta.getProjeto() != null) return MetaConclusaoVinculo.PROJETO;
        if (meta.getProjetoEtapa() != null) return MetaConclusaoVinculo.ETAPA_PROJETO;
        return MetaConclusaoVinculo.SEM_VINCULO;
    }

    private MetaConclusaoOpcaoDTO opcaoDaMeta(MetaConclusao meta) {
        return switch (tipoDaMeta(meta)) {
            case PLANEJAMENTO -> new MetaConclusaoOpcaoDTO(meta.getPlanejamento().getId(), meta.getPlanejamento().getNome());
            case MATERIA -> new MetaConclusaoOpcaoDTO(meta.getMateria().getId(), meta.getMateria().getNome());
            case ASSUNTO -> new MetaConclusaoOpcaoDTO(meta.getAssunto().getId(),
                    meta.getAssunto().getMateria().getNome() + " · " + meta.getAssunto().getNome());
            case MATERIAL -> new MetaConclusaoOpcaoDTO(meta.getMaterial().getId(), meta.getMaterial().getNome());
            case PROJETO -> new MetaConclusaoOpcaoDTO(meta.getProjeto().getId(), meta.getProjeto().getNome());
            case ETAPA_PROJETO -> new MetaConclusaoOpcaoDTO(meta.getProjetoEtapa().getId(),
                    meta.getProjetoEtapa().getProjeto().getNome() + " · " + meta.getProjetoEtapa().getNome());
            case SEM_VINCULO -> new MetaConclusaoOpcaoDTO(null, null);
        };
    }

    private MetaConclusaoDTO paraDTO(MetaConclusao meta) {
        MetaConclusaoOpcaoDTO vinculo = opcaoDaMeta(meta);
        return new MetaConclusaoDTO(meta.getId(), meta.getNome(), meta.getCategoria().getId(),
                meta.getCategoria().getNome(), meta.getCategoria().getCor(), meta.getDescricao(),
                meta.getDataInicio(), meta.getDataLimite(), meta.isConcluida(),
                tipoDaMeta(meta), vinculo.id(), vinculo.nome());
    }
}
