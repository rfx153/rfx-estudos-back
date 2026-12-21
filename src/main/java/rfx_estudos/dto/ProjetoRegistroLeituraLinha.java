package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Projeção escalar dos registros exibidos dentro de projetos. */
public interface ProjetoRegistroLeituraLinha {
    Long getId();
    Long getProjetoId();
    Long getUsuarioId();
    Boolean getConcluido();
    Integer getQuestoesFeitas();
    Integer getQuestoesAcertadas();
    LocalDate getDataEstudo();
    LocalTime getHorarioInicio();
    LocalTime getTempoEstudado();
    String getObservacoes();

    Long getMateriaId();
    String getMateriaNome();
    Boolean getMateriaAtiva();

    Long getTipoRegistroId();
    String getTipoRegistroNome();
    Boolean getTipoRegistroAtivo();
    String getTipoRegistroCodigo();

    Long getPlanejamentoId();
    String getPlanejamentoNome();
    Boolean getPlanejamentoAtivo();

    Long getProjetoEtapaId();
    String getProjetoEtapaNome();
    String getProjetoEtapaStatus();

    Long getProjetoTarefaId();
    String getProjetoTarefaNome();
    String getProjetoTarefaStatus();

    Long getPlanejamentoEtapaId();
    String getPlanejamentoEtapaNome();
    String getPlanejamentoEtapaStatus();

    Long getPlanejamentoTarefaId();
    String getPlanejamentoTarefaTitulo();
    Boolean getPlanejamentoTarefaConcluida();
}
