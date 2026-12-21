package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Projeção escalar usada para não materializar o grafo JPA de Registro. */
public interface CicloItemLeituraLinha {
    Long getId();
    Long getUsuarioId();
    LocalDateTime getConcluidoEm();
    Integer getOrdem();
    Boolean getAtivo();

    Long getMateriaId();
    String getMateriaNome();
    Boolean getMateriaAtiva();

    Long getGrupoId();
    String getGrupoNome();
    Short getGrupoPeso();
    Short getGrupoDificuldade();
    Integer getGrupoOrdem();
    LocalDate getGrupoDataPrevista();
    LocalDate getGrupoDataFinalizada();
    String getGrupoObservacoes();

    Long getRegistroId();
    Long getRegistroUsuarioId();
    Boolean getRegistroConcluido();
    Integer getRegistroQuestoesFeitas();
    Integer getRegistroQuestoesAcertadas();
    LocalDate getRegistroDataEstudo();
    LocalTime getRegistroHorarioInicio();
    LocalTime getRegistroTempoEstudado();
    String getRegistroObservacoes();

    Long getRegistroMateriaId();
    String getRegistroMateriaNome();
    Boolean getRegistroMateriaAtiva();

    Long getRegistroPlanejamentoMateriaId();
    Long getRegistroGrupoId();
    String getRegistroGrupoNome();
    Short getRegistroGrupoPeso();
    Short getRegistroGrupoDificuldade();
    Integer getRegistroGrupoOrdem();
    LocalDate getRegistroGrupoDataPrevista();
    LocalDate getRegistroGrupoDataFinalizada();
    String getRegistroGrupoObservacoes();
}
