package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;
import static org.mockito.ArgumentMatchers.anyLong;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Ciclo;
import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.CicloItem;
import rfx_estudos.domain.CorrecaoDiscursiva;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.Material;
import rfx_estudos.domain.Assunto;
import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.PlanejamentoGrupoMateria;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.domain.PlanejamentoModoAcompanhamento;
import rfx_estudos.domain.PlanejamentoMaterialEtapa;
import rfx_estudos.domain.PlanejamentoMaterialEstudo;
import rfx_estudos.domain.PlanejamentoEtapa;
import rfx_estudos.domain.PlanejamentoTarefa;
import rfx_estudos.domain.QuestaoDiscursiva;
import rfx_estudos.domain.Registro;
import rfx_estudos.domain.RegistroDiscursiva;
import rfx_estudos.domain.Projeto;
import rfx_estudos.domain.ProjetoEtapa;
import rfx_estudos.domain.ProjetoEtapaHistorico;
import rfx_estudos.domain.ProjetoTarefa;
import rfx_estudos.domain.TipoDiscursiva;
import rfx_estudos.domain.TipoRegistro;
import rfx_estudos.repository.CicloItemRepository;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.repository.PlanejamentoGrupoAssuntoItemRepository;
import rfx_estudos.repository.PlanejamentoItemEtapaRepository;
import rfx_estudos.repository.PlanejamentoMaterialEstudoRepository;
import rfx_estudos.repository.PlanejamentoMaterialEtapaRepository;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.PlanejamentoEtapaRepository;
import rfx_estudos.repository.PlanejamentoTarefaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.RegistroRepository;
import rfx_estudos.repository.QuestaoDiscursivaRepository;
import rfx_estudos.repository.TipoRegistroRepository;
import rfx_estudos.repository.ProjetoRepository;
import rfx_estudos.repository.ProjetoEtapaRepository;
import rfx_estudos.repository.ProjetoEtapaHistoricoRepository;
import rfx_estudos.repository.ProjetoTarefaRepository;
import rfx_estudos.security.UsuarioAtual;

@ExtendWith(MockitoExtension.class)
class RegistroServiceTest {

    @Mock private RegistroRepository registroRepository;
    @Mock private PlanejamentoItemEtapaRepository planejamentoItemEtapaRepository;
    @Mock private PlanejamentoRepository planejamentoRepository;
    @Mock private CicloItemRepository cicloItemRepository;
    @Mock private PlanejamentoMateriaRepository planejamentoMateriaRepository;
    @Mock private PlanejamentoGrupoAssuntoItemRepository itemRepository;
    @Mock private MaterialRepository materialRepository;
    @Mock private MateriaRepository materiaRepository;
    @Mock private PlanejamentoMaterialEstudoRepository vinculoMaterialRepository;
    @Mock private PlanejamentoMaterialEtapaRepository etapaMaterialRepository;
    @Mock private QuestaoDiscursivaRepository questaoDiscursivaRepository;
    @Mock private TipoRegistroRepository tipoRegistroRepository;
    @Mock private CategoriaService categoriaService;
    @Mock private ProjetoRepository projetoRepository;
    @Mock private ProjetoEtapaRepository projetoEtapaRepository;
    @Mock private ProjetoEtapaHistoricoRepository projetoEtapaHistoricoRepository;
    @Mock private ProjetoTarefaRepository projetoTarefaRepository;
    @Mock private PlanejamentoEtapaRepository planejamentoProjetoEtapaRepository;
    @Mock private PlanejamentoTarefaRepository planejamentoTarefaRepository;
    @Mock private PlanejamentoProjetoService planejamentoProjetoService;
    @Mock private TarefaDiariaService tarefaDiariaService;
    @Mock private UsuarioAtual usuarioAtual;

    @InjectMocks private RegistroService service;

    @BeforeEach
    void configurarCategoriaPadrao() {
        Categoria concurso = new Categoria();
        concurso.setId(1L);
        concurso.setNome("CONCURSO");
        lenient().when(categoriaService.resolver(null)).thenReturn(Optional.of(concurso));
        lenient().when(materiaRepository.existsByIdAndCategoriasId(anyLong(), anyLong()))
                .thenReturn(true);
        lenient().when(usuarioAtual.id()).thenReturn(99L);
    }

    @Test
    void deveConcluirPrimeiraOcorrenciaCorrespondentePorCicloMesmoForaDaOrdem() {
        Materia matematica = new Materia();
        matematica.setId(10L);
        Registro registro = new Registro();
        registro.setMateria(matematica);
        registro.setAssunto(assunto(100L, matematica));

        Ciclo primeiroCiclo = ciclo(1L);
        CicloItem primeiraMatematica = item(primeiroCiclo, 1);
        CicloItem segundaMatematica = item(primeiroCiclo, 3);
        CicloItem matematicaOutroCiclo = item(ciclo(2L), 2);

        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);
        when(cicloItemRepository.buscarPendentesDoRegistro(10L, null, 1L, 99L))
                .thenReturn(List.of(
                        segundaMatematica,
                        primeiraMatematica,
                        matematicaOutroCiclo));

        service.criar(registro).orElseThrow();

        verify(tarefaDiariaService).concluirPorRegistro(registro);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<CicloItem>> itensSalvos = ArgumentCaptor.forClass(List.class);
        verify(cicloItemRepository).saveAllAndFlush(itensSalvos.capture());
        assertThat(itensSalvos.getValue())
                .containsExactly(primeiraMatematica, matematicaOutroCiclo);
        assertThat(primeiraMatematica.getRegistroConclusao()).isSameAs(registro);
        assertThat(segundaMatematica.getRegistroConclusao()).isNull();
        assertThat(matematicaOutroCiclo.getRegistroConclusao()).isSameAs(registro);
    }

    @Test
    void naoDeveAvancarQuandoAAtividadeAnteriorEraDaMesmaMateriaMesmoEmOutraReferencia() {
        Materia matematica = new Materia();
        matematica.setId(10L);
        Registro registro = new Registro();
        registro.setMateria(matematica);
        registro.setAssunto(assunto(100L, matematica));

        Ciclo ciclo = ciclo(1L);
        Registro registroAnterior = new Registro();
        registroAnterior.setMateria(matematica);
        PlanejamentoGrupoMateria bloco = new PlanejamentoGrupoMateria();
        bloco.setId(20L);
        CicloItem ultimoBloco = item(ciclo, 1);
        ultimoBloco.setPlanejamentoGrupoMateria(bloco);
        ultimoBloco.setRegistroConclusao(registroAnterior);
        CicloItem proximaMatematica = item(ciclo, 3);
        proximaMatematica.setMateria(matematica);

        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);
        when(cicloItemRepository.buscarPendentesDoRegistro(10L, null, 1L, 99L))
                .thenReturn(List.of(proximaMatematica));
        when(cicloItemRepository
                .findFirstByCicloIdAndConcluidoEmIsNotNullOrderByConcluidoEmDescIdDesc(1L))
                .thenReturn(Optional.of(ultimoBloco));

        service.criar(registro).orElseThrow();

        assertThat(proximaMatematica.getRegistroConclusao()).isNull();
        verify(cicloItemRepository).saveAllAndFlush(List.of());
    }

    @Test
    void deveAvancarParaOutraOcorrenciaDepoisDeConcluirReferenciaDiferente() {
        Materia matematica = new Materia();
        matematica.setId(10L);
        Materia portugues = new Materia();
        portugues.setId(11L);
        Registro registro = new Registro();
        registro.setMateria(matematica);
        registro.setAssunto(assunto(100L, matematica));

        Ciclo ciclo = ciclo(1L);
        CicloItem ultimoPortugues = item(ciclo, 2);
        ultimoPortugues.setMateria(portugues);
        CicloItem proximaMatematica = item(ciclo, 3);
        proximaMatematica.setMateria(matematica);

        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);
        when(cicloItemRepository.buscarPendentesDoRegistro(10L, null, 1L, 99L))
                .thenReturn(List.of(proximaMatematica));
        when(cicloItemRepository
                .findFirstByCicloIdAndConcluidoEmIsNotNullOrderByConcluidoEmDescIdDesc(1L))
                .thenReturn(Optional.of(ultimoPortugues));

        service.criar(registro).orElseThrow();

        assertThat(proximaMatematica.getRegistroConclusao()).isSameAs(registro);
        assertThat(proximaMatematica.getConcluidoEm()).isNotNull();
    }

    @Test
    void naoDeveCriarRegistroEmPlanejamentoDesabilitado() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        Assunto assunto = new Assunto();
        assunto.setId(2L);
        TipoRegistro tipoRegistro = new TipoRegistro();
        tipoRegistro.setId(3L);
        Registro registro = new Registro();
        registro.setPlanejamento(planejamento);
        Materia materia = new Materia();
        materia.setId(10L);
        registro.setMateria(materia);
        registro.setAssunto(assunto);
        registro.setTipoRegistro(tipoRegistro);
        when(planejamentoRepository.existsByIdAndAtivoTrueAndCategoriaId(1L, 1L))
                .thenReturn(false);

        assertThat(service.criar(registro)).isEmpty();

        verify(planejamentoRepository).existsByIdAndAtivoTrueAndCategoriaId(1L, 1L);
        verifyNoInteractions(registroRepository, planejamentoItemEtapaRepository);
    }

    @Test
    void deveCriarRegistroDeDiscursivaPlanejadaSemMateriaOuAssunto() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        QuestaoDiscursiva questao = new QuestaoDiscursiva();
        questao.setId(2L);
        Materia materiaDiscursiva = new Materia();
        materiaDiscursiva.setId(20L);
        materiaDiscursiva.setNome("Discursiva");
        PlanejamentoMateria planejamentoMateria = new PlanejamentoMateria();
        planejamentoMateria.setId(30L);
        planejamentoMateria.setPlanejamento(planejamento);
        planejamentoMateria.setMateria(materiaDiscursiva);
        questao.setPlanejamentoMateria(planejamentoMateria);
        questao.setTipo(TipoDiscursiva.REDACAO);
        questao.setTema("Inteligência artificial no serviço público");
        questao.setNotaMaxima(new BigDecimal("10.00"));

        TipoRegistro tipoRegistro = tipoRegistroDiscursiva();
        RegistroDiscursiva detalhe = new RegistroDiscursiva();
        QuestaoDiscursiva referencia = new QuestaoDiscursiva();
        referencia.setId(2L);
        detalhe.setQuestaoDiscursiva(referencia);
        detalhe.setNotaObtida(new BigDecimal("8.50"));

        Registro registro = new Registro();
        registro.setPlanejamento(planejamento);
        registro.setTipoRegistro(tipoRegistro);
        registro.setDiscursiva(detalhe);

        when(tipoRegistroRepository.findByIdAndAtivoTrue(6L))
                .thenReturn(Optional.of(tipoRegistro));
        when(questaoDiscursivaRepository.findByIdAndAtivaTrue(2L))
                .thenReturn(Optional.of(questao));
        when(planejamentoRepository.existsByIdAndAtivoTrueAndCategoriaId(1L, 1L))
                .thenReturn(true);
        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);

        Registro criado = service.criar(registro).orElseThrow();

        assertThat(criado.getMateria()).isSameAs(materiaDiscursiva);
        assertThat(criado.getAssunto()).isNull();
        assertThat(criado.getPlanejamentoMateria()).isSameAs(planejamentoMateria);
        assertThat(criado.getDiscursiva().getTipo()).isEqualTo(TipoDiscursiva.REDACAO);
        assertThat(criado.getDiscursiva().getTema())
                .isEqualTo("Inteligência artificial no serviço público");
        assertThat(criado.getDiscursiva().getNotaMaxima())
                .isEqualByComparingTo("10.00");
        assertThat(criado.getDiscursiva().getCorrecoes()).hasSize(1);
        assertThat(criado.getDiscursiva().getCorrecoes().get(0).getNotaObtida())
                .isEqualByComparingTo("8.50");
    }

    @Test
    void deveCalcularMediaDeVariasCorrecoes() {
        TipoRegistro tipoRegistro = tipoRegistroDiscursiva();
        RegistroDiscursiva detalhe = new RegistroDiscursiva();
        detalhe.setTipo(TipoDiscursiva.QUESTAO_ABERTA);
        detalhe.setTema("Controle de constitucionalidade");
        detalhe.setNotaMaxima(BigDecimal.TEN);
        detalhe.adicionarCorrecao(correcao("8.00", "10.00", "Primeira correção"));
        detalhe.adicionarCorrecao(correcao("6.00", "10.00", "Segunda correção"));

        Registro registro = new Registro();
        registro.setTipoRegistro(tipoRegistro);
        registro.setDiscursiva(detalhe);

        when(tipoRegistroRepository.findByIdAndAtivoTrue(6L))
                .thenReturn(Optional.of(tipoRegistro));
        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);

        Registro criado = service.criar(registro).orElseThrow();

        assertThat(criado.getDiscursiva().getNotaObtida()).isEqualByComparingTo("7.00");
        assertThat(criado.getDiscursiva().getNotaMaxima()).isEqualByComparingTo("10.00");
        assertThat(criado.getDiscursiva().getCorrecoes()).hasSize(2);
    }

    @Test
    void naoDeveCriarDiscursivaComNotaMaiorQueAMaxima() {
        TipoRegistro tipoRegistro = tipoRegistroDiscursiva();
        RegistroDiscursiva detalhe = new RegistroDiscursiva();
        detalhe.setTipo(TipoDiscursiva.ESTUDO_DE_CASO);
        detalhe.setTema("Responsabilidade civil do Estado");
        detalhe.setNotaObtida(new BigDecimal("11"));
        detalhe.setNotaMaxima(BigDecimal.TEN);

        Registro registro = new Registro();
        registro.setTipoRegistro(tipoRegistro);
        registro.setDiscursiva(detalhe);

        when(tipoRegistroRepository.findByIdAndAtivoTrue(6L))
                .thenReturn(Optional.of(tipoRegistro));

        assertThat(service.criar(registro)).isEmpty();
        verifyNoInteractions(registroRepository);
    }

    @Test
    void naoDeveCriarRegistroComumSemMateriaEAssunto() {
        assertThat(service.criar(new Registro())).isEmpty();
        verifyNoInteractions(registroRepository);
    }

    @Test
    void deveCriarRegistroDeTrabalhoSemMateriaOuAssunto() {
        Categoria trabalho = new Categoria();
        trabalho.setId(4L);
        trabalho.setNome("TRABALHO");
        TipoRegistro atividade = new TipoRegistro();
        atividade.setId(7L);
        atividade.setCodigo("ATIVIDADE");
        atividade.setNome("Atividade");
        atividade.setAtivo(true);

        Registro registro = new Registro();
        registro.setCategoria(trabalho);
        registro.setTipoRegistro(atividade);

        when(categoriaService.resolver(4L)).thenReturn(Optional.of(trabalho));
        when(tipoRegistroRepository.findByIdAndAtivoTrue(7L))
                .thenReturn(Optional.of(atividade));
        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);

        Registro criado = service.criar(registro).orElseThrow();

        assertThat(criado.getCategoria()).isSameAs(trabalho);
        assertThat(criado.getMateria()).isNull();
        assertThat(criado.getAssunto()).isNull();
        assertThat(criado.getTipoRegistro()).isSameAs(atividade);
    }

    @Test
    void deveVincularRegistroAoProjetoEConcluirEtapaSelecionada() {
        Categoria trabalho = new Categoria();
        trabalho.setId(4L);
        trabalho.setNome("TRABALHO");
        TipoRegistro atividade = new TipoRegistro();
        atividade.setId(7L);
        atividade.setCodigo("ATIVIDADE");
        atividade.setNome("Atividade");
        atividade.setAtivo(true);

        Projeto projeto = new Projeto();
        projeto.setId(30L);
        projeto.setCategoria(trabalho);
        ProjetoEtapa etapa = new ProjetoEtapa();
        etapa.setId(40L);
        etapa.setProjeto(projeto);
        etapa.setNome("Entregar protótipo");
        etapa.setStatus("NAO_INICIADA");

        Projeto referenciaProjeto = new Projeto();
        referenciaProjeto.setId(30L);
        ProjetoEtapa referenciaEtapa = new ProjetoEtapa();
        referenciaEtapa.setId(40L);
        Registro registro = new Registro();
        registro.setCategoria(trabalho);
        registro.setTipoRegistro(atividade);
        registro.setProjeto(referenciaProjeto);
        registro.setProjetoEtapa(referenciaEtapa);
        registro.setConcluido(true);

        when(categoriaService.resolver(4L)).thenReturn(Optional.of(trabalho));
        when(tipoRegistroRepository.findByIdAndAtivoTrue(7L))
                .thenReturn(Optional.of(atividade));
        when(projetoRepository.findById(30L)).thenReturn(Optional.of(projeto));
        when(projetoEtapaRepository.findByIdAndProjetoId(40L, 30L))
                .thenReturn(Optional.of(etapa));
        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);

        Registro criado = service.criar(registro).orElseThrow();

        assertThat(criado.getProjeto()).isSameAs(projeto);
        assertThat(criado.getProjetoEtapa()).isSameAs(etapa);
        assertThat(etapa.getStatus()).isEqualTo("CONCLUIDA");
        assertThat(etapa.getConcluidaEm()).isNotNull();
        verify(projetoEtapaRepository).save(etapa);
        ArgumentCaptor<ProjetoEtapaHistorico> historico =
                ArgumentCaptor.forClass(ProjetoEtapaHistorico.class);
        verify(projetoEtapaHistoricoRepository).save(historico.capture());
        assertThat(historico.getValue().getProjeto()).isSameAs(projeto);
        assertThat(historico.getValue().getEtapaNome()).isEqualTo("Entregar protótipo");
    }

    @Test
    void deveRegistrarTarefaDoPlanejamentoEConcluiLaQuandoSolicitado() {
        Categoria concurso = new Categoria();
        concurso.setId(1L);
        concurso.setNome("CONCURSO");
        Projeto projeto = new Projeto();
        projeto.setId(30L);
        projeto.setCategoria(concurso);
        Planejamento planejamento = new Planejamento();
        planejamento.setId(10L);
        planejamento.setAtivo(true);
        planejamento.setCategoria(concurso);
        planejamento.setModoAcompanhamento(PlanejamentoModoAcompanhamento.PROJETO);
        planejamento.setProjeto(projeto);
        PlanejamentoEtapa etapa = new PlanejamentoEtapa();
        etapa.setId(20L);
        etapa.setPlanejamento(planejamento);
        PlanejamentoTarefa tarefa = new PlanejamentoTarefa();
        tarefa.setId(21L);
        tarefa.setEtapa(etapa);
        tarefa.setTitulo("Implementar autenticação");
        TipoRegistro tipo = new TipoRegistro();
        tipo.setId(9L);
        tipo.setNome("Tarefa de projeto");
        tipo.setCodigo("TAREFA_PROJETO");
        tipo.setAtivo(true);

        Registro registro = new Registro();
        registro.setCategoria(concurso);
        registro.setTipoRegistro(tipo);
        Planejamento planejamentoInformado = new Planejamento();
        planejamentoInformado.setId(10L);
        registro.setPlanejamento(planejamentoInformado);
        PlanejamentoEtapa etapaInformada = new PlanejamentoEtapa();
        etapaInformada.setId(20L);
        registro.setPlanejamentoProjetoEtapa(etapaInformada);
        PlanejamentoTarefa tarefaInformada = new PlanejamentoTarefa();
        tarefaInformada.setId(21L);
        registro.setPlanejamentoTarefa(tarefaInformada);
        registro.setConcluido(true);

        when(categoriaService.resolver(1L)).thenReturn(Optional.of(concurso));
        when(tipoRegistroRepository.findByIdAndAtivoTrue(9L)).thenReturn(Optional.of(tipo));
        when(planejamentoRepository.findByIdAndAtivoTrue(10L)).thenReturn(Optional.of(planejamento));
        when(planejamentoProjetoEtapaRepository.findByIdAndPlanejamentoId(20L, 10L))
                .thenReturn(Optional.of(etapa));
        when(planejamentoTarefaRepository.findByIdAndEtapaId(21L, 20L))
                .thenReturn(Optional.of(tarefa));
        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);

        Registro criado = service.criar(registro).orElseThrow();

        assertThat(criado.getPlanejamento()).isSameAs(planejamento);
        assertThat(criado.getProjeto()).isSameAs(projeto);
        assertThat(criado.getPlanejamentoProjetoEtapa()).isSameAs(etapa);
        assertThat(criado.getPlanejamentoTarefa()).isSameAs(tarefa);
        assertThat(criado.getMateria()).isNull();
        assertThat(criado.getAssunto()).isNull();
        verify(planejamentoProjetoService).concluirTarefaPorRegistro(10L, 20L, 21L);
    }

    @Test
    void deveRegistrarEtapaDeMaterialPlanejadoSemAssuntoEConcluiLa() {
        Categoria concurso = new Categoria();
        concurso.setId(1L);
        concurso.setNome("CONCURSO");
        Materia materia = new Materia();
        materia.setId(10L);
        Material material = new Material();
        material.setId(20L);
        material.setNome("Curso completo");
        material.setAtivo(true);
        TipoRegistro tipo = new TipoRegistro();
        tipo.setId(4L);
        tipo.setNome("Leitura");
        tipo.setAtivo(true);
        Planejamento planejamento = new Planejamento();
        planejamento.setId(30L);
        planejamento.setAtivo(true);
        planejamento.setCategoria(concurso);
        planejamento.setModoAcompanhamento(PlanejamentoModoAcompanhamento.MATERIAIS);
        PlanejamentoMateria materiaPlanejada = new PlanejamentoMateria();
        materiaPlanejada.setId(40L);
        materiaPlanejada.setPlanejamento(planejamento);
        materiaPlanejada.setMateria(materia);
        PlanejamentoMaterialEstudo vinculo = new PlanejamentoMaterialEstudo();
        vinculo.setId(50L);
        vinculo.setPlanejamentoMateria(materiaPlanejada);
        vinculo.setMaterial(material);
        vinculo.setTipoRegistro(tipo);
        PlanejamentoMaterialEtapa etapa = new PlanejamentoMaterialEtapa();
        etapa.setId(60L);
        etapa.setPlanejamentoMaterialEstudo(vinculo);
        etapa.setNome("Módulo 1");
        etapa.setOrdem(1);
        etapa.setConcluida(false);

        Registro registro = new Registro();
        registro.setCategoria(concurso);
        registro.setTipoRegistro(tipo);
        Planejamento planejamentoInformado = new Planejamento();
        planejamentoInformado.setId(30L);
        registro.setPlanejamento(planejamentoInformado);
        PlanejamentoMaterialEstudo vinculoInformado = new PlanejamentoMaterialEstudo();
        vinculoInformado.setId(50L);
        registro.setPlanejamentoMaterialEstudo(vinculoInformado);
        PlanejamentoMaterialEtapa etapaInformada = new PlanejamentoMaterialEtapa();
        etapaInformada.setId(60L);
        registro.setPlanejamentoMaterialEtapa(etapaInformada);
        registro.setConcluido(true);
        registro.setDataEstudo(LocalDate.of(2026, 12, 9));

        when(categoriaService.resolver(1L)).thenReturn(Optional.of(concurso));
        when(tipoRegistroRepository.findByIdAndAtivoTrue(4L)).thenReturn(Optional.of(tipo));
        when(vinculoMaterialRepository.findByIdAndPlanejamentoId(50L, 30L))
                .thenReturn(Optional.of(vinculo));
        when(etapaMaterialRepository.findByIdAndPlanejamentoMaterialEstudoId(60L, 50L))
                .thenReturn(Optional.of(etapa));
        when(materialRepository.findById(20L)).thenReturn(Optional.of(material));
        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);

        Registro criado = service.criar(registro).orElseThrow();

        assertThat(criado.getPlanejamento()).isSameAs(planejamento);
        assertThat(criado.getPlanejamentoMateria()).isSameAs(materiaPlanejada);
        assertThat(criado.getPlanejamentoMaterialEstudo()).isSameAs(vinculo);
        assertThat(criado.getPlanejamentoMaterialEtapa()).isSameAs(etapa);
        assertThat(criado.getMaterial()).isSameAs(material);
        assertThat(criado.getMateria()).isSameAs(materia);
        assertThat(criado.getAssunto()).isNull();
        assertThat(etapa.getConcluida()).isTrue();
        assertThat(etapa.getDataConclusao()).isEqualTo(LocalDate.of(2026, 12, 9));
        verify(etapaMaterialRepository).save(etapa);
    }

    @Test
    void deveRegistrarTarefaDiretamenteNoProjetoSemPlanejamento() {
        Categoria trabalho = new Categoria();
        trabalho.setId(4L);
        trabalho.setNome("TRABALHO");
        Projeto projeto = new Projeto();
        projeto.setId(30L);
        projeto.setCategoria(trabalho);
        ProjetoEtapa etapa = new ProjetoEtapa();
        etapa.setId(40L);
        etapa.setProjeto(projeto);
        etapa.setNome("Implementação");
        etapa.setStatus("EM_ANDAMENTO");
        ProjetoTarefa tarefa = new ProjetoTarefa();
        tarefa.setId(50L);
        tarefa.setEtapa(etapa);
        tarefa.setNome("Publicar versão");
        tarefa.setStatus("NAO_INICIADA");
        TipoRegistro tipo = new TipoRegistro();
        tipo.setId(9L);
        tipo.setNome("Tarefa de projeto");
        tipo.setCodigo("TAREFA_PROJETO");
        tipo.setAtivo(true);

        Registro registro = new Registro();
        registro.setCategoria(trabalho);
        registro.setTipoRegistro(tipo);
        Projeto projetoInformado = new Projeto(); projetoInformado.setId(30L);
        ProjetoEtapa etapaInformada = new ProjetoEtapa(); etapaInformada.setId(40L);
        ProjetoTarefa tarefaInformada = new ProjetoTarefa(); tarefaInformada.setId(50L);
        registro.setProjeto(projetoInformado);
        registro.setProjetoEtapa(etapaInformada);
        registro.setProjetoTarefa(tarefaInformada);
        registro.setConcluido(true);

        when(categoriaService.resolver(4L)).thenReturn(Optional.of(trabalho));
        when(tipoRegistroRepository.findByIdAndAtivoTrue(9L)).thenReturn(Optional.of(tipo));
        when(projetoRepository.findById(30L)).thenReturn(Optional.of(projeto));
        when(projetoEtapaRepository.findByIdAndProjetoId(40L, 30L)).thenReturn(Optional.of(etapa));
        when(projetoTarefaRepository.findByIdAndEtapaId(50L, 40L)).thenReturn(Optional.of(tarefa));
        when(registroRepository.saveAndFlush(registro)).thenReturn(registro);

        Registro criado = service.criar(registro).orElseThrow();

        assertThat(criado.getProjeto()).isSameAs(projeto);
        assertThat(criado.getProjetoEtapa()).isSameAs(etapa);
        assertThat(criado.getProjetoTarefa()).isSameAs(tarefa);
        assertThat(criado.getPlanejamento()).isNull();
        assertThat(tarefa.getStatus()).isEqualTo("CONCLUIDA");
        assertThat(tarefa.getConcluidaEm()).isNotNull();
        verify(projetoTarefaRepository).save(tarefa);
        verifyNoInteractions(planejamentoProjetoService);
    }

    private Ciclo ciclo(Long id) {
        Ciclo ciclo = new Ciclo();
        ciclo.setId(id);
        return ciclo;
    }

    private CicloItem item(Ciclo ciclo, int ordem) {
        CicloItem item = new CicloItem();
        item.setCiclo(ciclo);
        item.setOrdem(ordem);
        return item;
    }

    private Assunto assunto(Long id, Materia materia) {
        Assunto assunto = new Assunto();
        assunto.setId(id);
        assunto.setMateria(materia);
        return assunto;
    }

    private TipoRegistro tipoRegistroDiscursiva() {
        TipoRegistro tipoRegistro = new TipoRegistro();
        tipoRegistro.setId(6L);
        tipoRegistro.setNome("Discursiva");
        tipoRegistro.setCodigo("DISCURSIVA");
        tipoRegistro.setAtivo(true);
        return tipoRegistro;
    }

    private CorrecaoDiscursiva correcao(String obtida, String maxima, String feedback) {
        CorrecaoDiscursiva correcao = new CorrecaoDiscursiva();
        correcao.setNotaObtida(new BigDecimal(obtida));
        correcao.setNotaMaxima(new BigDecimal(maxima));
        correcao.setNomeCorretor("Maria Silva");
        correcao.setFeedback(feedback);
        return correcao;
    }
}
