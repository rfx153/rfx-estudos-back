package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.PlanejamentoMaterialEstudo;
import rfx_estudos.domain.Material;
import rfx_estudos.domain.MaterialItem;
import rfx_estudos.domain.MaterialItemTipo;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.PlanejamentoMaterialEtapa;
import rfx_estudos.domain.PlanejamentoMaterialModo;
import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.domain.PlanejamentoModoAcompanhamento;
import rfx_estudos.domain.TipoRegistro;
import rfx_estudos.dto.PlanejamentoMaterialEtapaRequestDTO;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.MaterialItemRepository;
import rfx_estudos.repository.PlanejamentoGrupoAssuntoItemRepository;
import rfx_estudos.repository.PlanejamentoMaterialEstudoRepository;
import rfx_estudos.repository.PlanejamentoMaterialEtapaRepository;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.TipoRegistroRepository;

@ExtendWith(MockitoExtension.class)
class PlanejamentoMaterialServiceTest {

    @Mock private PlanejamentoRepository planejamentoRepository;
    @Mock private PlanejamentoMateriaRepository planejamentoMateriaRepository;
    @Mock private PlanejamentoGrupoAssuntoItemRepository itemRepository;
    @Mock private MaterialRepository materialRepository;
    @Mock private MaterialItemRepository materialItemRepository;
    @Mock private PlanejamentoMaterialEstudoRepository vinculoRepository;
    @Mock private PlanejamentoMaterialEtapaRepository etapaRepository;
    @Mock private TipoRegistroRepository tipoRegistroRepository;

    @InjectMocks private PlanejamentoMaterialService service;

    @Test
    void deveClassificarVinculoPeloTipoDeRegistro() {
        PlanejamentoMaterialEstudo vinculo = vinculo(
                PlanejamentoModoAcompanhamento.ASSUNTOS,
                PlanejamentoMaterialModo.APOIO);
        TipoRegistro tipo = new TipoRegistro();
        tipo.setId(7L);
        tipo.setNome("Revisão");
        when(vinculoRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.of(vinculo));
        when(tipoRegistroRepository.findByIdAndAtivoTrue(7L)).thenReturn(Optional.of(tipo));
        when(vinculoRepository.save(vinculo)).thenReturn(vinculo);

        var atualizado = service.atualizarTipoRegistro(1L, 10L, 7L).orElseThrow();

        assertThat(atualizado.tipoRegistro()).isSameAs(tipo);
        verify(vinculoRepository).save(vinculo);
    }

    @Test
    void deveCriarEtapaSomenteNoMaterialDirecionado() {
        PlanejamentoMaterialEstudo vinculo = vinculo(
                PlanejamentoModoAcompanhamento.HIBRIDO,
                PlanejamentoMaterialModo.DIRECIONADO);
        when(vinculoRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.of(vinculo));
        when(materialItemRepository.save(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocacao -> {
                    MaterialItem item = invocacao.getArgument(0);
                    item.setId(30L);
                    return item;
                });
        when(etapaRepository.save(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocacao -> {
                    PlanejamentoMaterialEtapa etapa = invocacao.getArgument(0);
                    etapa.setId(20L);
                    return etapa;
                });

        var etapa = service.criarEtapa(
                1L,
                10L,
                new PlanejamentoMaterialEtapaRequestDTO("  Capítulos 1 a 3  ", null, false))
                .orElseThrow();

        assertThat(etapa.nome()).isEqualTo("Capítulos 1 a 3");
        assertThat(etapa.materialItemId()).isEqualTo(30L);
        assertThat(etapa.tipo()).isEqualTo(MaterialItemTipo.OUTRO);
        assertThat(etapa.ordem()).isEqualTo(1);
        assertThat(etapa.concluida()).isFalse();
    }

    @Test
    void naoDeveCriarEtapaEmMaterialDeApoio() {
        PlanejamentoMaterialEstudo vinculo = vinculo(
                PlanejamentoModoAcompanhamento.HIBRIDO,
                PlanejamentoMaterialModo.APOIO);
        when(vinculoRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.of(vinculo));

        assertThat(service.criarEtapa(
                1L,
                10L,
                new PlanejamentoMaterialEtapaRequestDTO("Capítulo 1", 1, false)))
                .isEmpty();
    }

    @Test
    void deveMarcarEtapaComoConcluida() {
        PlanejamentoMaterialEstudo vinculo = vinculo(
                PlanejamentoModoAcompanhamento.HIBRIDO,
                PlanejamentoMaterialModo.DIRECIONADO);
        PlanejamentoMaterialEtapa etapa = new PlanejamentoMaterialEtapa();
        etapa.setId(20L);
        etapa.setNome("Capítulo 1");
        etapa.setOrdem(1);
        etapa.setConcluida(false);
        when(vinculoRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.of(vinculo));
        when(etapaRepository.findByIdAndPlanejamentoMaterialEstudoId(20L, 10L))
                .thenReturn(Optional.of(etapa));
        when(etapaRepository.save(etapa)).thenReturn(etapa);

        var atualizada = service.atualizarEtapa(
                1L,
                10L,
                20L,
                new PlanejamentoMaterialEtapaRequestDTO("Capítulo 1", 1, true))
                .orElseThrow();

        assertThat(atualizada.concluida()).isTrue();
        assertThat(atualizada.dataConclusao()).isNotNull();
        verify(etapaRepository).save(etapa);
    }

    @Test
    void deveCriarEtapaParaTodoMaterialNoModoMateriais() {
        PlanejamentoMaterialEstudo vinculo = vinculo(
                PlanejamentoModoAcompanhamento.MATERIAIS,
                PlanejamentoMaterialModo.APOIO);
        when(vinculoRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.of(vinculo));
        when(materialItemRepository.save(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocacao -> invocacao.getArgument(0));
        when(etapaRepository.save(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        assertThat(service.criarEtapa(
                1L,
                10L,
                new PlanejamentoMaterialEtapaRequestDTO("Capítulo 1", 1, false)))
                .isPresent();
    }

    @Test
    void deveVincularEtapaAItemExistenteDoMesmoMaterial() {
        PlanejamentoMaterialEstudo vinculo = vinculo(
                PlanejamentoModoAcompanhamento.MATERIAIS,
                PlanejamentoMaterialModo.DIRECIONADO);
        MaterialItem item = new MaterialItem();
        item.setId(30L);
        item.setMaterial(vinculo.getMaterial());
        item.setTipo(MaterialItemTipo.CAPITULO);
        item.setNome("Capítulo 1");
        item.setOrdem(2);
        item.setAtivo(true);
        when(vinculoRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.of(vinculo));
        when(materialItemRepository.findByIdAndMaterialIdAndAtivoTrue(30L, 50L))
                .thenReturn(Optional.of(item));
        when(etapaRepository.save(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var etapa = service.criarEtapa(
                1L,
                10L,
                new PlanejamentoMaterialEtapaRequestDTO(30L, null, null, false))
                .orElseThrow();

        assertThat(etapa.materialItemId()).isEqualTo(30L);
        assertThat(etapa.tipo()).isEqualTo(MaterialItemTipo.CAPITULO);
        assertThat(etapa.nome()).isEqualTo("Capítulo 1");
        assertThat(etapa.ordem()).isEqualTo(2);
    }

    @Test
    void naoDeveCriarEtapaDeMaterialNoModoAssuntos() {
        PlanejamentoMaterialEstudo vinculo = vinculo(
                PlanejamentoModoAcompanhamento.ASSUNTOS,
                PlanejamentoMaterialModo.DIRECIONADO);
        when(vinculoRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.of(vinculo));

        assertThat(service.criarEtapa(
                1L,
                10L,
                new PlanejamentoMaterialEtapaRequestDTO("Capítulo 1", 1, false)))
                .isEmpty();
    }

    private PlanejamentoMaterialEstudo vinculo(
            PlanejamentoModoAcompanhamento modoPlanejamento,
            PlanejamentoMaterialModo modoMaterial) {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        planejamento.setModoAcompanhamento(modoPlanejamento);
        PlanejamentoMateria materia = new PlanejamentoMateria();
        materia.setPlanejamento(planejamento);
        Materia materiaBase = new Materia();
        materiaBase.setNome("Português");
        materia.setMateria(materiaBase);
        PlanejamentoMaterialEstudo vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setId(10L);
        Material material = new Material();
        material.setId(50L);
        material.setNome("Curso");
        vinculo.setMaterial(material);
        vinculo.setPlanejamentoMateria(materia);
        vinculo.setModo(modoMaterial);
        return vinculo;
    }
}
