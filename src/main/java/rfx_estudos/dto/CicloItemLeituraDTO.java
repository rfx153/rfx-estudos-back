package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Resposta enxuta dos itens do ciclo. Preserva a estrutura consumida pelo
 * frontend sem carregar RegistroDiscursiva e o restante do grafo de Registro.
 */
public record CicloItemLeituraDTO(
        Long id,
        Long usuarioId,
        MateriaResumo materia,
        GrupoResumo planejamentoGrupoMateria,
        RegistroResumo registroConclusao,
        LocalDateTime concluidoEm,
        Integer ordem,
        Boolean ativo) {

    public static CicloItemLeituraDTO from(CicloItemLeituraLinha linha) {
        return new CicloItemLeituraDTO(
                linha.getId(),
                linha.getUsuarioId(),
                materia(linha.getMateriaId(), linha.getMateriaNome(), linha.getMateriaAtiva()),
                grupo(
                        linha.getGrupoId(), linha.getGrupoNome(), linha.getGrupoPeso(),
                        linha.getGrupoDificuldade(), linha.getGrupoOrdem(),
                        linha.getGrupoDataPrevista(), linha.getGrupoDataFinalizada(),
                        linha.getGrupoObservacoes()),
                registro(linha),
                linha.getConcluidoEm(),
                linha.getOrdem(),
                linha.getAtivo());
    }

    private static RegistroResumo registro(CicloItemLeituraLinha linha) {
        if (linha.getRegistroId() == null) return null;

        GrupoResumo grupo = grupo(
                linha.getRegistroGrupoId(), linha.getRegistroGrupoNome(),
                linha.getRegistroGrupoPeso(), linha.getRegistroGrupoDificuldade(),
                linha.getRegistroGrupoOrdem(), linha.getRegistroGrupoDataPrevista(),
                linha.getRegistroGrupoDataFinalizada(), linha.getRegistroGrupoObservacoes());
        PlanejamentoMateriaResumo planejamentoMateria =
                linha.getRegistroPlanejamentoMateriaId() == null
                        ? null
                        : new PlanejamentoMateriaResumo(
                                linha.getRegistroPlanejamentoMateriaId(), grupo);

        return new RegistroResumo(
                linha.getRegistroId(),
                linha.getRegistroUsuarioId(),
                materia(
                        linha.getRegistroMateriaId(), linha.getRegistroMateriaNome(),
                        linha.getRegistroMateriaAtiva()),
                planejamentoMateria,
                linha.getRegistroConcluido(),
                linha.getRegistroQuestoesFeitas(),
                linha.getRegistroQuestoesAcertadas(),
                linha.getRegistroDataEstudo(),
                linha.getRegistroHorarioInicio(),
                linha.getRegistroTempoEstudado(),
                linha.getRegistroObservacoes());
    }

    private static MateriaResumo materia(Long id, String nome, Boolean ativa) {
        return id == null ? null : new MateriaResumo(id, nome, ativa);
    }

    private static GrupoResumo grupo(
            Long id,
            String nome,
            Short peso,
            Short dificuldade,
            Integer ordem,
            LocalDate dataPrevista,
            LocalDate dataFinalizada,
            String observacoes) {
        return id == null
                ? null
                : new GrupoResumo(
                        id, nome, peso, dificuldade, ordem, dataPrevista,
                        dataFinalizada, observacoes);
    }

    public record MateriaResumo(Long id, String nome, Boolean ativo) {}

    public record GrupoResumo(
            Long id,
            String nome,
            Short peso,
            Short dificuldade,
            Integer ordem,
            LocalDate dataPrevista,
            LocalDate dataFinalizada,
            String observacoes) {}

    public record PlanejamentoMateriaResumo(
            Long id,
            GrupoResumo planejamentoGrupoMateria) {}

    public record RegistroResumo(
            Long id,
            Long usuarioId,
            MateriaResumo materia,
            PlanejamentoMateriaResumo planejamentoMateria,
            Boolean concluido,
            Integer questoesFeitas,
            Integer questoesAcertadas,
            LocalDate dataEstudo,
            LocalTime horarioInicio,
            LocalTime tempoEstudado,
            String observacoes) {}
}
