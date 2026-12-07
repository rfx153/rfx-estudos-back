package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Materia;
import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.domain.QuestaoDiscursiva;
import rfx_estudos.domain.TipoDiscursiva;
import rfx_estudos.domain.Registro;
import rfx_estudos.domain.RegistroDiscursiva;
import rfx_estudos.dto.CorrecaoDiscursivaRequestDTO;
import rfx_estudos.dto.QuestaoDiscursivaRequestDTO;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.QuestaoDiscursivaRepository;
import rfx_estudos.repository.CorrecaoDiscursivaRepository;
import rfx_estudos.repository.RegistroDiscursivaRepository;

@ExtendWith(MockitoExtension.class)
class QuestaoDiscursivaServiceTest {

    @Mock private QuestaoDiscursivaRepository questaoDiscursivaRepository;
    @Mock private PlanejamentoRepository planejamentoRepository;
    @Mock private PlanejamentoMateriaRepository planejamentoMateriaRepository;
    @Mock private CorrecaoDiscursivaRepository correcaoDiscursivaRepository;
    @Mock private RegistroDiscursivaRepository registroDiscursivaRepository;

    @InjectMocks private QuestaoDiscursivaService service;

    @Test
    void deveCriarDiscursivaNaMateriaPlanejada() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        Materia materia = new Materia();
        materia.setId(2L);
        materia.setNome("Discursiva");
        PlanejamentoMateria planejamentoMateria = new PlanejamentoMateria();
        planejamentoMateria.setId(10L);
        planejamentoMateria.setPlanejamento(planejamento);
        planejamentoMateria.setMateria(materia);
        QuestaoDiscursivaRequestDTO dados = dadosValidos();
        when(planejamentoRepository.findByIdAndAtivoTrue(1L))
                .thenReturn(Optional.of(planejamento));
        when(planejamentoMateriaRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.of(planejamentoMateria));
        when(questaoDiscursivaRepository.save(org.mockito.ArgumentMatchers.any()))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        QuestaoDiscursiva criada = service.criar(1L, dados).orElseThrow();

        assertThat(criada.getPlanejamento()).isSameAs(planejamento);
        assertThat(criada.getTema()).isEqualTo("Uso de IA no serviço público");
        assertThat(criada.getEnunciado()).isEqualTo("Analise os impactos do uso de IA.");
        assertThat(criada.getTipo()).isEqualTo(TipoDiscursiva.REDACAO);
        assertThat(criada.getPlanejamentoMateria()).isSameAs(planejamentoMateria);
        assertThat(criada.getPlanejamentoMateria().getMateria().getNome()).isEqualTo("Discursiva");
        assertThat(criada.getAtiva()).isTrue();
    }

    @Test
    void naoDeveCriarDiscursivaSemMateriaPlanejada() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        QuestaoDiscursivaRequestDTO dados = dadosValidos();
        dados.setPlanejamentoMateriaId(null);

        when(planejamentoRepository.findByIdAndAtivoTrue(1L))
                .thenReturn(Optional.of(planejamento));

        assertThat(service.criar(1L, dados)).isEmpty();
        verifyNoInteractions(questaoDiscursivaRepository, planejamentoMateriaRepository);
    }

    @Test
    void naoDeveAceitarMateriaDeOutroPlanejamento() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        QuestaoDiscursivaRequestDTO dados = dadosValidos();

        when(planejamentoRepository.findByIdAndAtivoTrue(1L))
                .thenReturn(Optional.of(planejamento));
        when(planejamentoMateriaRepository.findByIdAndPlanejamentoId(10L, 1L))
                .thenReturn(Optional.empty());

        assertThat(service.criar(1L, dados)).isEmpty();
        verifyNoInteractions(questaoDiscursivaRepository);
    }

    @Test
    void deveInativarSemExcluirQuestao() {
        QuestaoDiscursiva questao = new QuestaoDiscursiva();
        questao.setId(5L);
        questao.setAtiva(true);
        when(questaoDiscursivaRepository
                .findByIdAndPlanejamentoMateriaPlanejamentoIdAndAtivaTrue(5L, 1L))
                .thenReturn(Optional.of(questao));

        assertThat(service.inativar(1L, 5L)).isTrue();

        assertThat(questao.getAtiva()).isFalse();
        verify(questaoDiscursivaRepository).save(questao);
    }

    @Test
    void deveAdicionarCorrecaoNaTentativaMaisRecente() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        PlanejamentoMateria planejamentoMateria = new PlanejamentoMateria();
        planejamentoMateria.setPlanejamento(planejamento);
        QuestaoDiscursiva questao = new QuestaoDiscursiva();
        questao.setId(5L);
        questao.setPlanejamentoMateria(planejamentoMateria);
        questao.setNotaMaxima(BigDecimal.TEN);
        Registro registro = new Registro();
        registro.setId(20L);
        registro.setDataEstudo(LocalDate.of(2026, 12, 7));
        RegistroDiscursiva tentativa = new RegistroDiscursiva();
        tentativa.setRegistro(registro);
        tentativa.setQuestaoDiscursiva(questao);

        when(questaoDiscursivaRepository
                .findByIdAndPlanejamentoMateriaPlanejamentoIdAndAtivaTrue(5L, 1L))
                .thenReturn(Optional.of(questao));
        when(registroDiscursivaRepository
                .findFirstByQuestaoDiscursivaIdAndQuestaoDiscursivaPlanejamentoMateriaPlanejamentoIdOrderByRegistroDataEstudoDescRegistroIdDesc(
                        5L,
                        1L))
                .thenReturn(Optional.of(tentativa));

        var criada = service.adicionarCorrecao(
                1L,
                5L,
                new CorrecaoDiscursivaRequestDTO(
                        new BigDecimal("8.50"),
                        BigDecimal.TEN,
                        "Maria Silva",
                        "Boa fundamentação"))
                .orElseThrow();

        assertThat(criada.notaObtida()).isEqualByComparingTo("8.50");
        assertThat(tentativa.getCorrecoes()).hasSize(1);
        assertThat(tentativa.getNotaObtida()).isEqualByComparingTo("8.50");
        verify(registroDiscursivaRepository).saveAndFlush(tentativa);
    }

    private QuestaoDiscursivaRequestDTO dadosValidos() {
        QuestaoDiscursivaRequestDTO dados = new QuestaoDiscursivaRequestDTO();
        dados.setTema("  Uso de IA no serviço público  ");
        dados.setEnunciado("  Analise os impactos do uso de IA.  ");
        dados.setTipo(TipoDiscursiva.REDACAO);
        dados.setPlanejamentoMateriaId(10L);
        dados.setNotaMaxima(new BigDecimal("10.00"));
        return dados;
    }
}
