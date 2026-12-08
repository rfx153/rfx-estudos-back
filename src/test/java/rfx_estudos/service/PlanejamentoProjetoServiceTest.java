package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.PlanejamentoEtapa;
import rfx_estudos.domain.PlanejamentoTarefa;
import rfx_estudos.domain.Projeto;
import rfx_estudos.dto.PlanejamentoTarefaRequestDTO;
import rfx_estudos.repository.PlanejamentoEtapaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.PlanejamentoTarefaRepository;

@ExtendWith(MockitoExtension.class)
class PlanejamentoProjetoServiceTest {
    @Mock PlanejamentoRepository planejamentoRepository;
    @Mock PlanejamentoEtapaRepository etapaRepository;
    @Mock PlanejamentoTarefaRepository tarefaRepository;
    @InjectMocks PlanejamentoProjetoService service;

    @Test
    void deveConcluirEtapaQuandoTodasAsTarefasForemConcluidas() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        planejamento.setProjeto(new Projeto());
        PlanejamentoEtapa etapa = new PlanejamentoEtapa();
        etapa.setId(2L);
        etapa.setPlanejamento(planejamento);
        etapa.setStatus("NAO_INICIADA");
        PlanejamentoTarefa tarefa = new PlanejamentoTarefa();
        tarefa.setId(3L);
        tarefa.setEtapa(etapa);
        tarefa.setTitulo("Publicar entrega");
        tarefa.setConcluida(false);

        when(etapaRepository.findByIdAndPlanejamentoId(2L, 1L)).thenReturn(Optional.of(etapa));
        when(tarefaRepository.findByIdAndEtapaId(3L, 2L)).thenReturn(Optional.of(tarefa));
        when(tarefaRepository.findByEtapaIdOrderByOrdemAsc(2L)).thenReturn(List.of(tarefa));

        var atualizada = service.atualizarTarefa(
                1L, 2L, 3L,
                new PlanejamentoTarefaRequestDTO("Publicar entrega", null, null, true))
                .orElseThrow();

        assertThat(tarefa.getConcluida()).isTrue();
        assertThat(tarefa.getConcluidaEm()).isNotNull();
        assertThat(etapa.getStatus()).isEqualTo("CONCLUIDA");
        assertThat(atualizada.status()).isEqualTo("CONCLUIDA");
        verify(etapaRepository).save(etapa);
    }
}
