package rfx_estudos.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import rfx_estudos.domain.*;
import rfx_estudos.dto.MetaConclusaoDestinoDTO;
import rfx_estudos.security.UsuarioAtual;

@Service
public class MetaConclusaoVinculosService {
    private final EntityManager entityManager;
    private final UsuarioAtual usuarioAtual;

    public MetaConclusaoVinculosService(EntityManager entityManager, UsuarioAtual usuarioAtual) {
        this.entityManager = entityManager;
        this.usuarioAtual = usuarioAtual;
    }

    public List<MetaConclusaoDestinoDTO> consultar(MetaConclusaoVinculo tipo, Categoria categoria,
            boolean incluirInativos, Long id, Long contextoId) {
        if (tipo == null || tipo == MetaConclusaoVinculo.SEM_VINCULO) return List.of();
        String raiz = tipo.getEntidade().getSimpleName() + " e";
        if (tipo == MetaConclusaoVinculo.MATERIAL_PLANEJAMENTO) {
            raiz += juncoesMaterialPlanejado("e");
        } else if (tipo == MetaConclusaoVinculo.ETAPA_MATERIAL_PLANEJAMENTO) {
            raiz += " join e.planejamentoMaterialEstudo v" + juncoesMaterialPlanejado("v");
        }
        String categoriaFiltro = switch (tipo) {
            case PLANEJAMENTO, PROJETO -> "e.categoria.id = :categoriaId";
            case MATERIA -> filtroCategoriaMateria("e", categoria);
            case ASSUNTO -> filtroCategoriaMateria("e.materia", categoria);
            case ETAPA_PROJETO -> "e.projeto.categoria.id = :categoriaId";
            case MATERIA_PLANEJAMENTO -> "e.planejamento.categoria.id = :categoriaId";
            case ASSUNTO_PLANEJAMENTO -> "e.planejamentoGrupoAssunto.planejamentoMateria.planejamento.categoria.id = :categoriaId";
            case MATERIAL_PLANEJAMENTO, ETAPA_MATERIAL_PLANEJAMENTO ->
                    "coalesce(p.categoria.id, pp.categoria.id, ap.categoria.id) = :categoriaId";
            default -> ":categoriaId = :categoriaId";
        };
        String ativos = switch (tipo) {
            case PLANEJAMENTO, MATERIA, MATERIAL -> " and e.ativo = true";
            case ASSUNTO -> " and e.ativo = true and e.materia.ativo = true";
            case ITEM_MATERIAL -> " and e.ativo = true and e.material.ativo = true";
            case MATERIA_PLANEJAMENTO -> " and e.planejamento.ativo = true and e.materia.ativo = true";
            case ASSUNTO_PLANEJAMENTO -> " and e.assunto.ativo = true and e.planejamentoGrupoAssunto.planejamentoMateria.planejamento.ativo = true";
            case MATERIAL_PLANEJAMENTO -> " and e.material.ativo = true and coalesce(p.ativo, pp.ativo, ap.ativo) = true";
            case ETAPA_MATERIAL_PLANEJAMENTO -> " and v.material.ativo = true and e.materialItem.ativo = true and coalesce(p.ativo, pp.ativo, ap.ativo) = true";
            default -> "";
        };
        String jpql = "select e from " + raiz + " where " + categoriaFiltro
                + " and e.usuarioId = :usuarioId"
                + (incluirInativos ? "" : ativos)
                + (id == null ? "" : " and e.id = :vinculoId");
        if (contextoId != null) jpql += " and " + filtroContexto(tipo);
        var query = entityManager.createQuery(jpql, tipo.getEntidade())
                .setParameter("usuarioId", usuarioAtual.id()).setParameter("categoriaId", categoria.getId());
        if (id != null) query.setParameter("vinculoId", id);
        if (contextoId != null) query.setParameter("contextoId", contextoId);
        return query.getResultList().stream().map(entidade -> descrever(tipo, entidade)).toList();
    }

    private String juncoesMaterialPlanejado(String alias) {
        return " left join " + alias + ".planejamento p"
                + " left join " + alias + ".planejamentoMateria pm left join pm.planejamento pp"
                + " left join " + alias + ".planejamentoGrupoAssuntoItem ai"
                + " left join ai.planejamentoGrupoAssunto ag left join ag.planejamentoMateria am"
                + " left join am.planejamento ap";
    }

    private String filtroContexto(MetaConclusaoVinculo tipo) {
        return switch (tipo) {
            case MATERIA_PLANEJAMENTO -> "e.planejamento.id = :contextoId";
            case ASSUNTO_PLANEJAMENTO -> "e.planejamentoGrupoAssunto.planejamentoMateria.planejamento.id = :contextoId";
            case MATERIAL_PLANEJAMENTO, ETAPA_MATERIAL_PLANEJAMENTO ->
                    "coalesce(p.id, pp.id, ap.id) = :contextoId";
            case ITEM_MATERIAL -> "e.material.id = :contextoId";
            case ETAPA_PROJETO -> "e.projeto.id = :contextoId";
            default -> throw new IllegalArgumentException("Esse vínculo não possui conteúdo selecionável.");
        };
    }

    private String filtroCategoriaMateria(String materia, Categoria categoria) {
        String filtro = "exists (select c.id from " + materia + ".categorias c where c.id = :categoriaId)";
        if (CategoriaService.CATEGORIA_SEM_CATEGORIA.equalsIgnoreCase(categoria.getNome())) {
            return "(" + filtro + " or " + materia + ".categorias is empty)";
        }
        return filtro;
    }

    public MetaConclusaoDestinoDTO daMeta(MetaConclusao meta) {
        if (meta.getPlanejamento() != null) return descrever(MetaConclusaoVinculo.PLANEJAMENTO, meta.getPlanejamento());
        if (meta.getMateria() != null) return descrever(MetaConclusaoVinculo.MATERIA, meta.getMateria());
        if (meta.getAssunto() != null) return descrever(MetaConclusaoVinculo.ASSUNTO, meta.getAssunto());
        if (meta.getMaterial() != null) return descrever(MetaConclusaoVinculo.MATERIAL, meta.getMaterial());
        if (meta.getProjeto() != null) return descrever(MetaConclusaoVinculo.PROJETO, meta.getProjeto());
        if (meta.getProjetoEtapa() != null) return descrever(MetaConclusaoVinculo.ETAPA_PROJETO, meta.getProjetoEtapa());
        if (meta.getPlanejamentoMateria() != null) return descrever(MetaConclusaoVinculo.MATERIA_PLANEJAMENTO, meta.getPlanejamentoMateria());
        if (meta.getPlanejamentoAssunto() != null) return descrever(MetaConclusaoVinculo.ASSUNTO_PLANEJAMENTO, meta.getPlanejamentoAssunto());
        if (meta.getMaterialItem() != null) return descrever(MetaConclusaoVinculo.ITEM_MATERIAL, meta.getMaterialItem());
        if (meta.getPlanejamentoMaterial() != null) return descrever(MetaConclusaoVinculo.MATERIAL_PLANEJAMENTO, meta.getPlanejamentoMaterial());
        if (meta.getPlanejamentoMaterialEtapa() != null) return descrever(MetaConclusaoVinculo.ETAPA_MATERIAL_PLANEJAMENTO, meta.getPlanejamentoMaterialEtapa());
        return raiz(MetaConclusaoVinculo.SEM_VINCULO, null, null, null);
    }

    public void aplicar(MetaConclusao meta, MetaConclusaoVinculo tipo, Long id) {
        meta.setPlanejamento(null);
        meta.setMateria(null);
        meta.setAssunto(null);
        meta.setMaterial(null);
        meta.setProjeto(null);
        meta.setProjetoEtapa(null);
        meta.setPlanejamentoMateria(null);
        meta.setPlanejamentoAssunto(null);
        meta.setMaterialItem(null);
        meta.setPlanejamentoMaterial(null);
        meta.setPlanejamentoMaterialEtapa(null);
        if (tipo == MetaConclusaoVinculo.SEM_VINCULO) return;
        var entidade = entityManager.getReference(tipo.getEntidade(), id);
        switch (tipo) {
            case PLANEJAMENTO -> meta.setPlanejamento((Planejamento) entidade);
            case MATERIA -> meta.setMateria((Materia) entidade);
            case ASSUNTO -> meta.setAssunto((Assunto) entidade);
            case MATERIAL -> meta.setMaterial((Material) entidade);
            case PROJETO -> meta.setProjeto((Projeto) entidade);
            case ETAPA_PROJETO -> meta.setProjetoEtapa((ProjetoEtapa) entidade);
            case MATERIA_PLANEJAMENTO -> meta.setPlanejamentoMateria((PlanejamentoMateria) entidade);
            case ASSUNTO_PLANEJAMENTO -> meta.setPlanejamentoAssunto((PlanejamentoGrupoAssuntoItem) entidade);
            case ITEM_MATERIAL -> meta.setMaterialItem((MaterialItem) entidade);
            case MATERIAL_PLANEJAMENTO -> meta.setPlanejamentoMaterial((PlanejamentoMaterialEstudo) entidade);
            case ETAPA_MATERIAL_PLANEJAMENTO -> meta.setPlanejamentoMaterialEtapa((PlanejamentoMaterialEtapa) entidade);
            case SEM_VINCULO -> { }
        }
    }

    public MetaConclusaoDestinoDTO descrever(MetaConclusaoVinculo tipo, EntidadeDoUsuario entidade) {
        return switch (tipo) {
            case PLANEJAMENTO -> {
                Planejamento p = (Planejamento) entidade;
                yield raiz(tipo, p.getId(), p.getNome(), "Planejamento");
            }
            case MATERIA -> {
                Materia m = (Materia) entidade;
                yield raiz(tipo, m.getId(), m.getNome(), "Matéria");
            }
            case ASSUNTO -> {
                Assunto a = (Assunto) entidade;
                yield raiz(tipo, a.getId(), a.getMateria().getNome() + " › " + a.getNome(), "Assunto");
            }
            case MATERIAL -> {
                Material m = (Material) entidade;
                yield raiz(tipo, m.getId(), m.getNome(), "Material");
            }
            case PROJETO -> {
                Projeto p = (Projeto) entidade;
                yield raiz(tipo, p.getId(), p.getNome(), "Projeto");
            }
            case ETAPA_PROJETO -> {
                ProjetoEtapa e = (ProjetoEtapa) entidade;
                yield filho(tipo, e.getId(), e.getProjeto().getNome() + " › " + e.getNome(), "Etapa",
                        descrever(MetaConclusaoVinculo.PROJETO, e.getProjeto()));
            }
            case MATERIA_PLANEJAMENTO -> {
                PlanejamentoMateria m = (PlanejamentoMateria) entidade;
                yield filho(tipo, m.getId(), caminhoMateria(m), "Matéria",
                        descrever(MetaConclusaoVinculo.PLANEJAMENTO, m.getPlanejamento()));
            }
            case ASSUNTO_PLANEJAMENTO -> {
                PlanejamentoGrupoAssuntoItem a = (PlanejamentoGrupoAssuntoItem) entidade;
                yield filho(tipo, a.getId(), caminhoAssunto(a), "Assunto",
                        descrever(MetaConclusaoVinculo.MATERIA_PLANEJAMENTO, a.getPlanejamentoGrupoAssunto().getPlanejamentoMateria()));
            }
            case ITEM_MATERIAL -> {
                MaterialItem i = (MaterialItem) entidade;
                yield filho(tipo, i.getId(), i.getMaterial().getNome() + " › " + caminhoItem(i), rotuloItem(i),
                        descrever(MetaConclusaoVinculo.MATERIAL, i.getMaterial()));
            }
            case MATERIAL_PLANEJAMENTO -> {
                PlanejamentoMaterialEstudo v = (PlanejamentoMaterialEstudo) entidade;
                var contexto = contextoMaterialPlanejado(v);
                yield filho(tipo, v.getId(), contexto.nome() + " › " + v.getMaterial().getNome(), "Material", contexto);
            }
            case ETAPA_MATERIAL_PLANEJAMENTO -> {
                PlanejamentoMaterialEtapa e = (PlanejamentoMaterialEtapa) entidade;
                var material = descrever(MetaConclusaoVinculo.MATERIAL_PLANEJAMENTO, e.getPlanejamentoMaterialEstudo());
                String pai = e.getMaterialItem().getItemPai() == null ? ""
                        : caminhoItem(e.getMaterialItem().getItemPai()) + " › ";
                yield filho(tipo, e.getId(), material.nome() + " › " + pai + e.getNome(), rotuloItem(e.getMaterialItem()), material);
            }
            case SEM_VINCULO -> raiz(tipo, null, null, null);
        };
    }

    private MetaConclusaoDestinoDTO contextoMaterialPlanejado(PlanejamentoMaterialEstudo v) {
        if (v.getPlanejamento() != null) return descrever(MetaConclusaoVinculo.PLANEJAMENTO, v.getPlanejamento());
        if (v.getPlanejamentoMateria() != null) return descrever(MetaConclusaoVinculo.MATERIA_PLANEJAMENTO, v.getPlanejamentoMateria());
        return descrever(MetaConclusaoVinculo.ASSUNTO_PLANEJAMENTO, v.getPlanejamentoGrupoAssuntoItem());
    }

    private String caminhoMateria(PlanejamentoMateria m) {
        String bloco = m.getPlanejamentoGrupoMateria() == null ? "" : m.getPlanejamentoGrupoMateria().getNome() + " › ";
        String ordem = m.getOrdem() == null ? "" : " (ordem " + m.getOrdem() + ")";
        return m.getPlanejamento().getNome() + " › " + bloco + m.getMateria().getNome() + ordem;
    }

    private String caminhoAssunto(PlanejamentoGrupoAssuntoItem a) {
        var grupo = a.getPlanejamentoGrupoAssunto();
        String bloco = grupo.getNome() == null || grupo.getNome().isBlank() ? "" : grupo.getNome() + " › ";
        return caminhoMateria(grupo.getPlanejamentoMateria()) + " › " + bloco + a.getAssunto().getNome();
    }

    private String caminhoItem(MaterialItem item) {
        List<String> nomes = new ArrayList<>();
        var visitados = new HashSet<MaterialItem>();
        for (MaterialItem atual = item; atual != null && visitados.add(atual); atual = atual.getItemPai()) {
            nomes.add(atual.getNome());
        }
        Collections.reverse(nomes);
        return String.join(" › ", nomes);
    }

    private String rotuloItem(MaterialItem item) {
        return switch (item.getTipo()) {
            case PARTE -> "Parte";
            case CAPITULO -> "Capítulo";
            case SECAO -> "Seção";
            case AULA -> "Aula";
            case VIDEO -> "Vídeo";
            case ATIVIDADE -> "Atividade";
            case OUTRO -> "Conteúdo";
        };
    }

    private MetaConclusaoDestinoDTO raiz(MetaConclusaoVinculo tipo, Long id, String nome, String rotulo) {
        return new MetaConclusaoDestinoDTO(tipo, id, nome, rotulo, tipo, id, nome);
    }

    private MetaConclusaoDestinoDTO filho(MetaConclusaoVinculo tipo, Long id, String nome, String rotulo,
            MetaConclusaoDestinoDTO contexto) {
        return new MetaConclusaoDestinoDTO(tipo, id, nome, rotulo,
                contexto.contextoTipo(), contexto.contextoId(), contexto.contextoNome());
    }
}
