package rfx_estudos.dto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import rfx_estudos.domain.MaterialItem;
import rfx_estudos.domain.MaterialItemTipo;

public record MaterialItemDTO(
        Long id,
        Long itemPaiId,
        MaterialItemTipo tipo,
        String nome,
        Integer ordem,
        String descricao,
        String link,
        Integer duracaoMinutos,
        List<MaterialItemDTO> subetapas) {

    public static MaterialItemDTO from(MaterialItem item) {
        return new MaterialItemDTO(
                item.getId(),
                item.getItemPai() == null ? null : item.getItemPai().getId(),
                item.getTipo(),
                item.getNome(),
                item.getOrdem(),
                item.getDescricao(),
                item.getLink(),
                item.getDuracaoMinutos(),
                List.of());
    }

    public static List<MaterialItemDTO> arvore(List<MaterialItem> itens) {
        Map<Long, List<MaterialItem>> filhos = new LinkedHashMap<>();
        itens.forEach(item -> filhos.computeIfAbsent(
                item.getItemPai() == null ? null : item.getItemPai().getId(),
                ignorado -> new ArrayList<>()).add(item));
        filhos.values().forEach(lista -> lista.sort(
                Comparator.comparing(MaterialItem::getOrdem).thenComparing(MaterialItem::getId)));
        return montar(null, filhos);
    }

    private static List<MaterialItemDTO> montar(
            Long paiId,
            Map<Long, List<MaterialItem>> filhos) {
        return filhos.getOrDefault(paiId, List.of()).stream()
                .map(item -> {
                    MaterialItemDTO base = from(item);
                    return new MaterialItemDTO(
                            base.id(), base.itemPaiId(), base.tipo(), base.nome(), base.ordem(),
                            base.descricao(), base.link(), base.duracaoMinutos(),
                            montar(item.getId(), filhos));
                })
                .toList();
    }
}
