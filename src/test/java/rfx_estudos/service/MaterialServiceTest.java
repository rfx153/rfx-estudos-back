package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Material;
import rfx_estudos.domain.MaterialItem;
import rfx_estudos.domain.MaterialItemTipo;
import rfx_estudos.dto.MaterialItemRequestDTO;
import rfx_estudos.repository.MaterialItemRepository;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.TipoMaterialRepository;

@ExtendWith(MockitoExtension.class)
class MaterialServiceTest {

    @Mock private MaterialRepository materialRepository;
    @Mock private MaterialItemRepository materialItemRepository;
    @Mock private TipoMaterialRepository tipoMaterialRepository;

    @Test
    void deveMontarEstruturaHierarquicaOrdenada() {
        MaterialItem parte = item(1L, null, MaterialItemTipo.PARTE, "Parte", 2);
        MaterialItem capituloDois = item(3L, parte, MaterialItemTipo.CAPITULO, "Capítulo 2", 2);
        MaterialItem capituloUm = item(2L, parte, MaterialItemTipo.CAPITULO, "Capítulo 1", 1);
        when(materialRepository.existsById(10L)).thenReturn(true);
        when(materialItemRepository.findByMaterialIdAndAtivoTrueOrderByOrdemAscIdAsc(10L))
                .thenReturn(List.of(parte, capituloDois, capituloUm));

        var estrutura = service().listarEstrutura(10L).orElseThrow();

        assertThat(estrutura).hasSize(1);
        assertThat(estrutura.get(0).subetapas())
                .extracting(dto -> dto.nome())
                .containsExactly("Capítulo 1", "Capítulo 2");
    }

    @Test
    void deveCriarItemNaProximaOrdemDoMesmoPai() {
        Material material = material(10L);
        MaterialItem pai = item(20L, null, MaterialItemTipo.PARTE, "Parte", 1);
        pai.setMaterial(material);
        MaterialItem irmao = item(21L, pai, MaterialItemTipo.CAPITULO, "Anterior", 3);
        when(materialRepository.findByIdAndAtivoTrue(10L)).thenReturn(Optional.of(material));
        when(materialItemRepository.findByIdAndMaterialIdAndAtivoTrue(20L, 10L))
                .thenReturn(Optional.of(pai));
        when(materialItemRepository.findByMaterialIdAndAtivoTrueOrderByOrdemAscIdAsc(10L))
                .thenReturn(List.of(pai, irmao));
        when(materialItemRepository.save(any(MaterialItem.class))).thenAnswer(invocacao -> {
            MaterialItem salvo = invocacao.getArgument(0);
            salvo.setId(22L);
            return salvo;
        });

        var criado = service().criarItem(10L, new MaterialItemRequestDTO(
                20L, MaterialItemTipo.CAPITULO, " Novo ", null, null, null, null))
                .orElseThrow();

        assertThat(criado.nome()).isEqualTo("Novo");
        assertThat(criado.ordem()).isEqualTo(4);
        assertThat(criado.itemPaiId()).isEqualTo(20L);
    }

    @Test
    void devePreservarOrdemAoAtualizarSemOrdemInformada() {
        MaterialItem existente = item(20L, null, MaterialItemTipo.CAPITULO, "Antigo", 5);
        when(materialItemRepository.findByIdAndMaterialIdAndAtivoTrue(20L, 10L))
                .thenReturn(Optional.of(existente));
        when(materialItemRepository.save(existente)).thenReturn(existente);

        var atualizado = service().atualizarItem(10L, 20L, new MaterialItemRequestDTO(
                null, MaterialItemTipo.SECAO, "Novo", null, null, null, null))
                .orElseThrow();

        assertThat(atualizado.ordem()).isEqualTo(5);
        assertThat(atualizado.tipo()).isEqualTo(MaterialItemTipo.SECAO);
    }

    @Test
    void naoDevePermitirCicloNaHierarquia() {
        MaterialItem pai = item(20L, null, MaterialItemTipo.PARTE, "Pai", 1);
        MaterialItem filho = item(21L, pai, MaterialItemTipo.CAPITULO, "Filho", 1);
        when(materialItemRepository.findByIdAndMaterialIdAndAtivoTrue(20L, 10L))
                .thenReturn(Optional.of(pai));
        when(materialItemRepository.findByIdAndMaterialIdAndAtivoTrue(21L, 10L))
                .thenReturn(Optional.of(filho));

        assertThat(service().atualizarItem(10L, 20L, new MaterialItemRequestDTO(
                21L, MaterialItemTipo.PARTE, "Pai", 1, null, null, null)))
                .isEmpty();
    }

    @Test
    void deveInativarItemESeusDescendentes() {
        MaterialItem pai = item(20L, null, MaterialItemTipo.PARTE, "Pai", 1);
        MaterialItem filho = item(21L, pai, MaterialItemTipo.CAPITULO, "Filho", 1);
        MaterialItem neto = item(22L, filho, MaterialItemTipo.SECAO, "Neto", 1);
        when(materialItemRepository.findByIdAndMaterialIdAndAtivoTrue(20L, 10L))
                .thenReturn(Optional.of(pai));
        when(materialItemRepository.findByMaterialIdAndAtivoTrueOrderByOrdemAscIdAsc(10L))
                .thenReturn(List.of(pai, filho, neto));

        assertThat(service().inativarItem(10L, 20L)).isTrue();
        assertThat(List.of(pai, filho, neto))
                .allMatch(item -> Boolean.FALSE.equals(item.getAtivo()));
        verify(materialItemRepository).saveAll(List.of(pai, filho, neto));
    }

    private MaterialService service() {
        return new MaterialService(
                materialRepository,
                materialItemRepository,
                tipoMaterialRepository);
    }

    private Material material(Long id) {
        Material material = new Material();
        material.setId(id);
        material.setNome("Material");
        material.setAtivo(true);
        return material;
    }

    private MaterialItem item(
            Long id,
            MaterialItem pai,
            MaterialItemTipo tipo,
            String nome,
            int ordem) {
        MaterialItem item = new MaterialItem();
        item.setId(id);
        item.setItemPai(pai);
        item.setTipo(tipo);
        item.setNome(nome);
        item.setOrdem(ordem);
        item.setAtivo(true);
        return item;
    }
}
