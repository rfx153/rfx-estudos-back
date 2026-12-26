package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import jakarta.persistence.EntityManager;
import rfx_estudos.domain.*;
import rfx_estudos.security.UsuarioAtual;

class MetaConclusaoVinculosTest {
    private final EntityManager entityManager = mock(EntityManager.class);
    private final MetaConclusaoVinculosService service = new MetaConclusaoVinculosService(
            entityManager, mock(UsuarioAtual.class));

    @Test
    void identificaOcorrenciaDoAssuntoDentroDoPlanejamento() {
        var item = assuntoPlanejado();
        var destino = service.descrever(MetaConclusaoVinculo.ASSUNTO_PLANEJAMENTO, item);

        assertThat(destino.id()).isEqualTo(30L);
        assertThat(destino.nome()).isEqualTo("Concurso 2027 › Português (ordem 1) › Teoria › Interpretação");
        assertThat(destino.rotulo()).isEqualTo("Assunto");
        assertThat(destino.contextoTipo()).isEqualTo(MetaConclusaoVinculo.PLANEJAMENTO);
        assertThat(destino.contextoId()).isEqualTo(1L);
        assertThat(destino.tipoVinculo()).isEqualTo(MetaConclusaoVinculo.ASSUNTO_PLANEJAMENTO);
        assertThat(destino.caminho()).extracting(itemCaminho -> itemCaminho.chave())
                .containsExactly("PLANEJAMENTO:1", "MATERIA_PLANEJAMENTO:10", "BLOCO_ASSUNTOS_PLANEJAMENTO:20", "ASSUNTO_PLANEJAMENTO:30");
    }

    @Test
    void distingueCapituloDeLivroDeUmAssunto() {
        var capitulo = capitulo();
        var destino = service.descrever(MetaConclusaoVinculo.ITEM_MATERIAL, capitulo);

        assertThat(destino.nome()).isEqualTo("Livro de Economia › Parte I › Capítulo 3");
        assertThat(destino.rotulo()).isEqualTo("Capítulo");
        assertThat(destino.contextoTipo()).isEqualTo(MetaConclusaoVinculo.MATERIAL);
        assertThat(destino.contextoId()).isEqualTo(50L);
    }

    @Test
    void identificaCapituloNoContextoDoAssuntoPlanejadoEUsaNomeDaEtapa() {
        var capitulo = capitulo();
        var vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setId(60L);
        vinculo.setMaterial(capitulo.getMaterial());
        vinculo.setPlanejamentoGrupoAssuntoItem(assuntoPlanejado());
        var etapa = new PlanejamentoMaterialEtapa();
        etapa.setId(70L);
        etapa.setPlanejamentoMaterialEstudo(vinculo);
        etapa.setMaterialItem(capitulo);
        etapa.setNome("Capítulo 3 — revisão");

        var destino = service.descrever(MetaConclusaoVinculo.ETAPA_MATERIAL_PLANEJAMENTO, etapa);

        assertThat(destino.nome()).isEqualTo("Concurso 2027 › Português (ordem 1) › Teoria › Interpretação › Livro de Economia › Parte I › Capítulo 3 — revisão");
        assertThat(destino.rotulo()).isEqualTo("Capítulo");
        assertThat(destino.contextoId()).isEqualTo(1L);
        assertThat(destino.tipoVinculo()).isEqualTo(MetaConclusaoVinculo.ETAPA_MATERIAL_PLANEJAMENTO);
    }

    @Test
    void identificaMaterialGlobalDoPlanejamentoSemMateriaOuAssunto() {
        var vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setId(60L);
        vinculo.setMaterial(capitulo().getMaterial());
        vinculo.setPlanejamento(assuntoPlanejado().getPlanejamentoGrupoAssunto().getPlanejamentoMateria().getPlanejamento());

        var destino = service.descrever(MetaConclusaoVinculo.MATERIAL_PLANEJAMENTO, vinculo);

        assertThat(destino.nome()).isEqualTo("Concurso 2027 › Livro de Economia");
        assertThat(destino.contextoId()).isEqualTo(1L);
    }

    @Test
    void trocaVinculoParaCapituloMantendoUmUnicoDestinoEStatus() {
        var capitulo = capitulo();
        when(entityManager.getReference(MaterialItem.class, 52L)).thenReturn(capitulo);
        var meta = new MetaConclusao();
        meta.setMateria(new Materia());
        meta.setConcluida(true);

        service.aplicar(meta, MetaConclusaoVinculo.ITEM_MATERIAL, 52L);

        assertThat(meta.getMateria()).isNull();
        assertThat(meta.getMaterialItem()).isSameAs(capitulo);
        assertThat(meta.isConcluida()).isTrue();
        assertThat(service.daMeta(meta).contextoNome()).isEqualTo("Livro de Economia");
    }

    private MaterialItem capitulo() {
        var livro = new Material();
        livro.setId(50L);
        livro.setNome("Livro de Economia");
        var parte = new MaterialItem();
        parte.setId(51L);
        parte.setNome("Parte I");
        parte.setMaterial(livro);
        parte.setTipo(MaterialItemTipo.PARTE);
        var capitulo = new MaterialItem();
        capitulo.setId(52L);
        capitulo.setNome("Capítulo 3");
        capitulo.setTipo(MaterialItemTipo.CAPITULO);
        capitulo.setMaterial(livro);
        capitulo.setItemPai(parte);
        return capitulo;
    }

    private PlanejamentoGrupoAssuntoItem assuntoPlanejado() {
        var planejamento = new Planejamento();
        planejamento.setId(1L);
        planejamento.setNome("Concurso 2027");
        var materia = new Materia();
        materia.setId(5L);
        materia.setNome("Português");
        var pm = new PlanejamentoMateria();
        pm.setId(10L);
        pm.setMateria(materia);
        pm.setPlanejamento(planejamento);
        pm.setOrdem(1);
        var grupo = new PlanejamentoGrupoAssunto();
        grupo.setId(20L);
        grupo.setNome("Teoria");
        grupo.setTipo(PlanejamentoGrupoAssuntoTipo.BLOCO);
        grupo.setPlanejamentoMateria(pm);
        var assunto = new Assunto();
        assunto.setId(25L);
        assunto.setMateria(materia);
        assunto.setNome("Interpretação");
        var item = new PlanejamentoGrupoAssuntoItem();
        item.setId(30L);
        item.setAssunto(assunto);
        item.setPlanejamentoGrupoAssunto(grupo);
        return item;
    }
}
