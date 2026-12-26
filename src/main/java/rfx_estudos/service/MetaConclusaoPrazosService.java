package rfx_estudos.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaConclusaoPrazosService {
    private record Fonte(MetaConclusaoVinculo tipo, String data, String categoria, String ativo) {}

    private static final String MATERIA = "planejamentoMateria.planejamento";
    private static final String ASSUNTO = "planejamentoGrupoAssunto.planejamentoMateria.planejamento";
    private static final List<Fonte> FONTES = List.of(
            new Fonte(MetaConclusaoVinculo.PLANEJAMENTO, "dataFimPrevista", "categoria", "ativo"),
            new Fonte(MetaConclusaoVinculo.MATERIA_PLANEJAMENTO, "dataFinalizarPrevista", "planejamento.categoria", "planejamento.ativo"),
            new Fonte(MetaConclusaoVinculo.BLOCO_ASSUNTOS_PLANEJAMENTO, "dataPrevista", MATERIA + ".categoria", MATERIA + ".ativo"),
            new Fonte(MetaConclusaoVinculo.ASSUNTO_PLANEJAMENTO, "dataPrevista", ASSUNTO + ".categoria", ASSUNTO + ".ativo"),
            new Fonte(MetaConclusaoVinculo.ETAPA_ASSUNTO_PLANEJAMENTO, "dataPrevista", "planejamentoGrupoAssuntoItem." + ASSUNTO + ".categoria", "planejamentoGrupoAssuntoItem." + ASSUNTO + ".ativo"),
            new Fonte(MetaConclusaoVinculo.ETAPA_PLANEJAMENTO, "dataFim", "planejamento.categoria", "planejamento.ativo"),
            new Fonte(MetaConclusaoVinculo.TAREFA_PLANEJAMENTO, "dataFim", "etapa.planejamento.categoria", "etapa.planejamento.ativo"),
            new Fonte(MetaConclusaoVinculo.PROJETO, "dataFim", "categoria", null),
            new Fonte(MetaConclusaoVinculo.ETAPA_PROJETO, "dataFim", "projeto.categoria", null),
            new Fonte(MetaConclusaoVinculo.TAREFA_PROJETO, "dataFim", "etapa.projeto.categoria", null));

    private final EntityManager entityManager;
    private final UsuarioAtual usuarioAtual;
    private final MetaConclusaoService metasService;
    private final MetaConclusaoVinculosService vinculos;

    public MetaConclusaoPrazosService(EntityManager entityManager, UsuarioAtual usuarioAtual,
            MetaConclusaoService metasService, MetaConclusaoVinculosService vinculos) {
        this.entityManager = entityManager;
        this.usuarioAtual = usuarioAtual;
        this.metasService = metasService;
        this.vinculos = vinculos;
    }

    @Transactional(readOnly = true)
    public List<MetaConclusaoPrazoDTO> listar(Long categoriaId) {
        List<MetaConclusaoDTO> metas = metasService.listar(categoriaId);
        Map<String, List<MetaConclusaoDTO>> metasPorItem = new HashMap<>();
        for (var meta : metas) {
            if (meta.vinculoId() != null) metasPorItem.computeIfAbsent(chave(meta.tipoVinculo(), meta.vinculoId()),
                    ignorada -> new ArrayList<>()).add(meta);
        }
        List<MetaConclusaoPrazoDTO> prazos = new ArrayList<>();
        Map<Long, LocalDate> prazosOrigemPorMeta = new HashMap<>();
        for (Fonte fonte : FONTES) {
            for (Object[] linha : consultar(fonte, categoriaId)) {
                var entidade = (EntidadeDoUsuario) linha[0];
                var categoria = (Categoria) linha[1];
                var data = (LocalDate) linha[2];
                var item = vinculos.descrever(fonte.tipo(), entidade);
                String chave = chave(fonte.tipo(), item.id());
                var relacionadas = metasPorItem.getOrDefault(chave, List.of());
                relacionadas.forEach(meta -> prazosOrigemPorMeta.put(meta.id(), data));
                String origem = item.contextoTipo() == MetaConclusaoVinculo.PROJETO ? "Projeto" : "Planejamento";
                prazos.add(new MetaConclusaoPrazoDTO(chave, origem, categoria.getId(), categoria.getNome(),
                        data, concluido(fonte.tipo(), entidade), item, List.copyOf(relacionadas)));
            }
        }
        var itensSemOrigem = new HashSet<String>();
        for (var meta : metas) {
            if (meta.dataLimite() == null || meta.dataLimite().equals(prazosOrigemPorMeta.get(meta.id()))) continue;
            String chaveItem = meta.vinculoId() == null ? "META:" + meta.id() : chave(meta.tipoVinculo(), meta.vinculoId());
            if (!itensSemOrigem.add(chaveItem)) continue;
            var relacionadas = meta.vinculoId() == null ? List.of(meta) : metasPorItem.get(chaveItem);
            var item = new MetaConclusaoDestinoDTO(meta.tipoVinculo(), meta.vinculoId(),
                    meta.vinculoNome() == null ? meta.nome() : meta.vinculoNome(), meta.vinculoRotulo(),
                    meta.contextoTipo(), meta.contextoId(), meta.contextoNome(), List.of());
            prazos.add(new MetaConclusaoPrazoDTO(chaveItem, "Meta", meta.categoriaId(),
                    meta.categoriaNome(), meta.dataLimite(), meta.concluida(), item, List.copyOf(relacionadas)));
        }
        return prazos.stream().sorted(Comparator.comparing(MetaConclusaoPrazoDTO::dataPrevista)
                .thenComparing(prazo -> prazo.item().nome()).thenComparing(MetaConclusaoPrazoDTO::chave)).toList();
    }

    private List<Object[]> consultar(Fonte fonte, Long categoriaId) {
        String categoria = "e." + fonte.categoria();
        String jpql = "select e, " + categoria + ", e.prazo.dataPrevista from "
                + fonte.tipo().getEntidade().getSimpleName() + " e"
                + " where e.usuarioId = :usuarioId and " + categoria + ".usuarioId = :usuarioId"
                + " and (:categoriaId is null or " + categoria + ".id = :categoriaId)"
                + " and e.prazo.dataPrevista is not null";
        if (fonte.ativo() != null) jpql += " and e." + fonte.ativo() + " = true";
        if (fonte.tipo() == MetaConclusaoVinculo.BLOCO_ASSUNTOS_PLANEJAMENTO) {
            jpql += " and e.tipo = rfx_estudos.domain.PlanejamentoGrupoAssuntoTipo.BLOCO";
        }
        return entityManager.createQuery(jpql, Object[].class)
                .setParameter("usuarioId", usuarioAtual.id()).setParameter("categoriaId", categoriaId)
                .getResultList();
    }

    private boolean concluido(MetaConclusaoVinculo tipo, EntidadeDoUsuario entidade) {
        return switch (tipo) {
            case PROJETO -> "CONCLUIDO".equals(((Projeto) entidade).getStatus());
            case ETAPA_PROJETO -> "CONCLUIDA".equals(((ProjetoEtapa) entidade).getStatus());
            case TAREFA_PROJETO -> "CONCLUIDA".equals(((ProjetoTarefa) entidade).getStatus());
            case ETAPA_PLANEJAMENTO -> "CONCLUIDA".equals(((PlanejamentoEtapa) entidade).getStatus());
            case TAREFA_PLANEJAMENTO -> Boolean.TRUE.equals(((PlanejamentoTarefa) entidade).getConcluida());
            case MATERIA_PLANEJAMENTO -> ((PlanejamentoMateria) entidade).getDataFinalizado() != null;
            case BLOCO_ASSUNTOS_PLANEJAMENTO -> ((PlanejamentoGrupoAssunto) entidade).getDataFinalizada() != null;
            case ETAPA_ASSUNTO_PLANEJAMENTO -> Boolean.TRUE.equals(((PlanejamentoItemEtapa) entidade).getConcluida());
            default -> false;
        };
    }

    private String chave(MetaConclusaoVinculo tipo, Long id) { return tipo.name() + ":" + id; }
}
