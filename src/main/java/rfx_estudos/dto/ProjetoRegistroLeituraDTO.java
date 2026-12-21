package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Registro enxuto de projeto. Não materializa o grafo JPA de Registro e, por
 * isso, não tenta carregar RegistroDiscursiva durante a listagem.
 */
public record ProjetoRegistroLeituraDTO(
        Long id,
        @JsonIgnore Long projetoId,
        Long usuarioId,
        MateriaResumo materia,
        TipoRegistroResumo tipoRegistro,
        PlanejamentoResumo planejamento,
        EtapaResumo projetoEtapa,
        TarefaProjetoResumo projetoTarefa,
        EtapaResumo planejamentoProjetoEtapa,
        TarefaPlanejamentoResumo planejamentoTarefa,
        Boolean concluido,
        Integer questoesFeitas,
        Integer questoesAcertadas,
        LocalDate dataEstudo,
        LocalTime horarioInicio,
        LocalTime tempoEstudado,
        String observacoes) {

    public static ProjetoRegistroLeituraDTO from(ProjetoRegistroLeituraLinha linha) {
        return new ProjetoRegistroLeituraDTO(
                linha.getId(),
                linha.getProjetoId(),
                linha.getUsuarioId(),
                linha.getMateriaId() == null
                        ? null
                        : new MateriaResumo(
                                linha.getMateriaId(), linha.getMateriaNome(), linha.getMateriaAtiva()),
                linha.getTipoRegistroId() == null
                        ? null
                        : new TipoRegistroResumo(
                                linha.getTipoRegistroId(), linha.getTipoRegistroNome(),
                                linha.getTipoRegistroAtivo(), linha.getTipoRegistroCodigo()),
                linha.getPlanejamentoId() == null
                        ? null
                        : new PlanejamentoResumo(
                                linha.getPlanejamentoId(), linha.getPlanejamentoNome(),
                                linha.getPlanejamentoAtivo()),
                etapa(
                        linha.getProjetoEtapaId(), linha.getProjetoEtapaNome(),
                        linha.getProjetoEtapaStatus()),
                linha.getProjetoTarefaId() == null
                        ? null
                        : new TarefaProjetoResumo(
                                linha.getProjetoTarefaId(), linha.getProjetoTarefaNome(),
                                linha.getProjetoTarefaStatus()),
                etapa(
                        linha.getPlanejamentoEtapaId(), linha.getPlanejamentoEtapaNome(),
                        linha.getPlanejamentoEtapaStatus()),
                linha.getPlanejamentoTarefaId() == null
                        ? null
                        : new TarefaPlanejamentoResumo(
                                linha.getPlanejamentoTarefaId(), linha.getPlanejamentoTarefaTitulo(),
                                linha.getPlanejamentoTarefaConcluida()),
                linha.getConcluido(),
                linha.getQuestoesFeitas(),
                linha.getQuestoesAcertadas(),
                linha.getDataEstudo(),
                linha.getHorarioInicio(),
                linha.getTempoEstudado(),
                linha.getObservacoes());
    }

    private static EtapaResumo etapa(Long id, String nome, String status) {
        return id == null ? null : new EtapaResumo(id, nome, status);
    }

    public record MateriaResumo(Long id, String nome, Boolean ativo) {}

    public record TipoRegistroResumo(
            Long id,
            String nome,
            Boolean ativo,
            String codigo) {}

    public record PlanejamentoResumo(Long id, String nome, Boolean ativo) {}

    public record EtapaResumo(Long id, String nome, String status) {}

    public record TarefaProjetoResumo(Long id, String nome, String status) {}

    public record TarefaPlanejamentoResumo(Long id, String titulo, Boolean concluida) {}
}
