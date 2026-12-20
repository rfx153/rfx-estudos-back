package rfx_estudos.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.PlanejamentoItemEtapa;
import rfx_estudos.domain.CicloItem;
import rfx_estudos.domain.CorrecaoDiscursiva;
import rfx_estudos.domain.Material;
import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.PlanejamentoGrupoAssuntoItem;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.domain.PlanejamentoModoAcompanhamento;
import rfx_estudos.domain.PlanejamentoMaterialEtapa;
import rfx_estudos.domain.PlanejamentoMaterialEstudo;
import rfx_estudos.domain.PlanejamentoMaterialModo;
import rfx_estudos.domain.PlanejamentoEtapa;
import rfx_estudos.domain.PlanejamentoTarefa;
import rfx_estudos.domain.QuestaoDiscursiva;
import rfx_estudos.domain.Registro;
import rfx_estudos.domain.RegistroDiscursiva;
import rfx_estudos.domain.TipoRegistro;
import rfx_estudos.repository.CicloItemRepository;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.repository.PlanejamentoGrupoAssuntoItemRepository;
import rfx_estudos.repository.PlanejamentoItemEtapaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.PlanejamentoMaterialEstudoRepository;
import rfx_estudos.repository.PlanejamentoMaterialEtapaRepository;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.PlanejamentoEtapaRepository;
import rfx_estudos.repository.PlanejamentoTarefaRepository;
import rfx_estudos.repository.RegistroRepository;
import rfx_estudos.repository.QuestaoDiscursivaRepository;
import rfx_estudos.repository.TipoRegistroRepository;
import rfx_estudos.repository.ProjetoRepository;
import rfx_estudos.repository.ProjetoEtapaRepository;
import rfx_estudos.repository.ProjetoEtapaHistoricoRepository;
import rfx_estudos.repository.ProjetoTarefaRepository;
import rfx_estudos.domain.ProjetoEtapaHistorico;
import rfx_estudos.domain.ProjetoEtapa;
import rfx_estudos.domain.ProjetoTarefa;
import rfx_estudos.security.UsuarioAtual;

@Service
public class RegistroService {

    private final RegistroRepository registroRepository;
    private final PlanejamentoItemEtapaRepository planejamentoItemEtapaRepository;
    private final PlanejamentoRepository planejamentoRepository;
    private final CicloItemRepository cicloItemRepository;
    private final PlanejamentoMateriaRepository planejamentoMateriaRepository;
    private final PlanejamentoGrupoAssuntoItemRepository itemRepository;
    private final MaterialRepository materialRepository;
    private final MateriaRepository materiaRepository;
    private final PlanejamentoMaterialEstudoRepository vinculoMaterialRepository;
    private final PlanejamentoMaterialEtapaRepository etapaMaterialRepository;
    private final QuestaoDiscursivaRepository questaoDiscursivaRepository;
    private final TipoRegistroRepository tipoRegistroRepository;
    private final CategoriaService categoriaService;
    private final ProjetoRepository projetoRepository;
    private final ProjetoEtapaRepository projetoEtapaRepository;
    private final ProjetoEtapaHistoricoRepository projetoEtapaHistoricoRepository;
    private final ProjetoTarefaRepository projetoTarefaRepository;
    private final PlanejamentoEtapaRepository planejamentoProjetoEtapaRepository;
    private final PlanejamentoTarefaRepository planejamentoTarefaRepository;
    private final PlanejamentoProjetoService planejamentoProjetoService;
    private final TarefaDiariaService tarefaDiariaService;
    private final UsuarioAtual usuarioAtual;

    public RegistroService(
            RegistroRepository registroRepository,
            PlanejamentoItemEtapaRepository planejamentoItemEtapaRepository,
            PlanejamentoRepository planejamentoRepository,
            CicloItemRepository cicloItemRepository,
            PlanejamentoMateriaRepository planejamentoMateriaRepository,
            PlanejamentoGrupoAssuntoItemRepository itemRepository,
            MaterialRepository materialRepository,
            MateriaRepository materiaRepository,
            PlanejamentoMaterialEstudoRepository vinculoMaterialRepository,
            PlanejamentoMaterialEtapaRepository etapaMaterialRepository,
            QuestaoDiscursivaRepository questaoDiscursivaRepository,
            TipoRegistroRepository tipoRegistroRepository,
            CategoriaService categoriaService,
            ProjetoRepository projetoRepository,
            ProjetoEtapaRepository projetoEtapaRepository,
            ProjetoEtapaHistoricoRepository projetoEtapaHistoricoRepository,
            ProjetoTarefaRepository projetoTarefaRepository,
            PlanejamentoEtapaRepository planejamentoProjetoEtapaRepository,
            PlanejamentoTarefaRepository planejamentoTarefaRepository,
            PlanejamentoProjetoService planejamentoProjetoService,
            TarefaDiariaService tarefaDiariaService,
            UsuarioAtual usuarioAtual) {
        this.registroRepository = registroRepository;
        this.planejamentoItemEtapaRepository = planejamentoItemEtapaRepository;
        this.planejamentoRepository = planejamentoRepository;
        this.cicloItemRepository = cicloItemRepository;
        this.planejamentoMateriaRepository = planejamentoMateriaRepository;
        this.itemRepository = itemRepository;
        this.materialRepository = materialRepository;
        this.materiaRepository = materiaRepository;
        this.vinculoMaterialRepository = vinculoMaterialRepository;
        this.etapaMaterialRepository = etapaMaterialRepository;
        this.questaoDiscursivaRepository = questaoDiscursivaRepository;
        this.tipoRegistroRepository = tipoRegistroRepository;
        this.categoriaService = categoriaService;
        this.projetoRepository = projetoRepository;
        this.projetoEtapaRepository = projetoEtapaRepository;
        this.projetoEtapaHistoricoRepository = projetoEtapaHistoricoRepository;
        this.projetoTarefaRepository = projetoTarefaRepository;
        this.planejamentoProjetoEtapaRepository = planejamentoProjetoEtapaRepository;
        this.planejamentoTarefaRepository = planejamentoTarefaRepository;
        this.planejamentoProjetoService = planejamentoProjetoService;
        this.tarefaDiariaService = tarefaDiariaService;
        this.usuarioAtual = usuarioAtual;
    }

    @Transactional
    public Optional<Registro> criar(Registro registro) {
        if (!prepararDiscursiva(registro)
                || !prepararCategoria(registro, null)
                || !prepararTipoRegistroSemMateria(registro)
                || !materiaEAssuntoValidos(registro)) {
            return Optional.empty();
        }

        boolean tarefaProjeto = ehRegistroTarefaProjeto(registro);
        boolean materialPlanejado = ehRegistroMaterialPlanejado(registro);
        EtapaInformada etapaInformada = tarefaProjeto
                ? new EtapaInformada(true, null)
                : materialPlanejado
                    ? new EtapaInformada(true, null)
                    : buscarEtapaDoPlanejamento(registro);
        if (!etapaInformada.valida()) {
            return Optional.empty();
        }

        if (!(tarefaProjeto
                    ? prepararRegistroTarefaProjeto(registro)
                    : materialPlanejado
                        ? prepararRegistroMaterialPlanejado(registro)
                        : prepararContextoDoPlanejamento(registro, etapaInformada.etapa()))
                || !prepararMaterial(registro, null)
                || (!tarefaProjeto && !prepararProjeto(registro))) {
            return Optional.empty();
        }

        registro.setId(null);
        registro.setConcluido(Boolean.TRUE.equals(registro.getConcluido()));
        registro.setPlanejamentoEtapa(etapaInformada.etapa());
        if (!tarefaProjeto) {
            registro.setPlanejamentoProjetoEtapa(null);
            registro.setPlanejamentoTarefa(null);
        }
        if (registro.getDiscursiva() != null) {
            registro.getDiscursiva().setId(null);
            registro.getDiscursiva().setRegistro(registro);
        }

        Registro criado = registroRepository.saveAndFlush(registro);
        marcarItensDoCiclo(criado);
        concluirEtapaSeSolicitado(
                etapaInformada.etapa(),
                Boolean.TRUE.equals(criado.getConcluido()),
                criado.getDataEstudo());
        concluirEtapaMaterialSeSolicitado(criado);
        concluirEtapaProjetoSeSolicitado(criado);
        concluirTarefaProjetoSeSolicitado(criado);
        concluirTarefaPlanejamentoSeSolicitado(criado);
        tarefaDiariaService.concluirPorRegistro(criado);
        return Optional.of(criado);
    }

    @Transactional
    public Optional<Registro> atualizar(Long id, Registro dados) {
        Optional<Registro> registroExistente = registroRepository.findById(id);
        if (registroExistente.isEmpty()
                || !prepararDiscursiva(dados)
                || !prepararCategoria(dados, registroExistente.get())
                || !prepararTipoRegistroSemMateria(dados)
                || !materiaEAssuntoValidos(dados)) {
            return Optional.empty();
        }

        boolean tarefaProjeto = ehRegistroTarefaProjeto(dados);
        boolean materialPlanejado = ehRegistroMaterialPlanejado(dados);
        EtapaInformada etapaNova = tarefaProjeto
                ? new EtapaInformada(true, null)
                : materialPlanejado
                    ? new EtapaInformada(true, null)
                    : buscarEtapaDoPlanejamento(dados);

        if (!etapaNova.valida()) {
            return Optional.empty();
        }

        if (!(tarefaProjeto
                    ? prepararRegistroTarefaProjeto(dados)
                    : materialPlanejado
                        ? prepararRegistroMaterialPlanejado(dados)
                        : prepararContextoDoPlanejamento(dados, etapaNova.etapa()))
                || !prepararMaterial(dados, registroExistente.get())
                || (!tarefaProjeto && !prepararProjeto(dados))) {
            return Optional.empty();
        }

        Registro registro = registroExistente.get();
        registro.setCategoria(dados.getCategoria());
        registro.setMateria(dados.getMateria());
        registro.setAssunto(dados.getAssunto());
        atualizarDiscursiva(registro, dados.getDiscursiva());
        registro.setMaterial(dados.getMaterial());
        registro.setPlanejamento(dados.getPlanejamento());
        registro.setProjeto(dados.getProjeto());
        registro.setProjetoEtapa(dados.getProjetoEtapa());
        registro.setProjetoTarefa(dados.getProjetoTarefa());
        registro.setPlanejamentoMateria(dados.getPlanejamentoMateria());
        registro.setPlanejamentoGrupoAssuntoItem(dados.getPlanejamentoGrupoAssuntoItem());
        registro.setPlanejamentoMaterialEstudo(dados.getPlanejamentoMaterialEstudo());
        registro.setPlanejamentoMaterialEtapa(dados.getPlanejamentoMaterialEtapa());
        registro.setTipoRegistro(dados.getTipoRegistro());
        registro.setConcluido(Boolean.TRUE.equals(dados.getConcluido()));
        registro.setPlanejamentoEtapa(etapaNova.etapa());
        registro.setPlanejamentoProjetoEtapa(tarefaProjeto ? dados.getPlanejamentoProjetoEtapa() : null);
        registro.setPlanejamentoTarefa(tarefaProjeto ? dados.getPlanejamentoTarefa() : null);
        registro.setQuestoesFeitas(dados.getQuestoesFeitas());
        registro.setQuestoesAcertadas(dados.getQuestoesAcertadas());
        registro.setDataEstudo(dados.getDataEstudo());
        registro.setHorarioInicio(dados.getHorarioInicio());
        registro.setTempoEstudado(dados.getTempoEstudado());
        registro.setObservacoes(dados.getObservacoes());

        Registro atualizado = registroRepository.saveAndFlush(registro);
        limparConclusoesDoRegistro(atualizado.getId());
        marcarItensDoCiclo(atualizado);
        concluirEtapaSeSolicitado(
                etapaNova.etapa(),
                Boolean.TRUE.equals(atualizado.getConcluido()),
                atualizado.getDataEstudo());
        concluirEtapaMaterialSeSolicitado(atualizado);
        concluirEtapaProjetoSeSolicitado(atualizado);
        concluirTarefaProjetoSeSolicitado(atualizado);
        concluirTarefaPlanejamentoSeSolicitado(atualizado);
        tarefaDiariaService.concluirPorRegistro(atualizado);
        return Optional.of(atualizado);
    }

    private boolean ehRegistroTarefaProjeto(Registro registro) {
        return registro.getTipoRegistro() != null
                && "TAREFA_PROJETO".equalsIgnoreCase(registro.getTipoRegistro().getCodigo());
    }

    private boolean ehRegistroMaterialPlanejado(Registro registro) {
        return registro.getPlanejamentoMaterialEstudo() != null
                || registro.getPlanejamentoMaterialEtapa() != null;
    }

    private boolean prepararRegistroTarefaProjeto(Registro registro) {
        if (registro.getPlanejamentoTarefa() == null
                && registro.getPlanejamentoProjetoEtapa() == null) {
            return prepararRegistroDiretoDoProjeto(registro);
        }

        Long planejamentoId = registro.getPlanejamento() != null
                ? registro.getPlanejamento().getId() : null;
        Long etapaId = registro.getPlanejamentoProjetoEtapa() != null
                ? registro.getPlanejamentoProjetoEtapa().getId() : null;
        Long tarefaId = registro.getPlanejamentoTarefa() != null
                ? registro.getPlanejamentoTarefa().getId() : null;
        if (planejamentoId == null || etapaId == null || tarefaId == null
                || registro.getCategoria() == null) return false;

        var planejamento = planejamentoRepository.findByIdAndAtivoTrue(planejamentoId).orElse(null);
        if (planejamento == null
                || planejamento.getModoAcompanhamento() != PlanejamentoModoAcompanhamento.PROJETO
                || planejamento.getProjeto() == null
                || !planejamento.getCategoria().getId().equals(registro.getCategoria().getId())) {
            return false;
        }
        PlanejamentoEtapa etapa = planejamentoProjetoEtapaRepository
                .findByIdAndPlanejamentoId(etapaId, planejamentoId).orElse(null);
        if (etapa == null) return false;
        PlanejamentoTarefa tarefa = planejamentoTarefaRepository
                .findByIdAndEtapaId(tarefaId, etapaId).orElse(null);
        if (tarefa == null) return false;

        registro.setPlanejamento(planejamento);
        registro.setProjeto(planejamento.getProjeto());
        registro.setPlanejamentoProjetoEtapa(etapa);
        registro.setPlanejamentoTarefa(tarefa);
        registro.setProjetoEtapa(null);
        registro.setProjetoTarefa(null);
        registro.setMateria(null);
        registro.setAssunto(null);
        registro.setPlanejamentoEtapa(null);
        registro.setPlanejamentoMateria(null);
        registro.setPlanejamentoGrupoAssuntoItem(null);
        registro.setPlanejamentoMaterialEstudo(null);
        registro.setPlanejamentoMaterialEtapa(null);
        registro.setDiscursiva(null);
        return true;
    }

    private boolean prepararRegistroDiretoDoProjeto(Registro registro) {
        if (registro.getProjeto() == null || registro.getProjeto().getId() == null
                || registro.getCategoria() == null) return false;

        var projeto = projetoRepository.findById(registro.getProjeto().getId()).orElse(null);
        if (projeto == null || !projeto.getCategoria().getId().equals(registro.getCategoria().getId())) {
            return false;
        }

        ProjetoEtapa etapa = null;
        if (registro.getProjetoEtapa() != null) {
            if (registro.getProjetoEtapa().getId() == null) return false;
            etapa = projetoEtapaRepository
                    .findByIdAndProjetoId(registro.getProjetoEtapa().getId(), projeto.getId())
                    .orElse(null);
            if (etapa == null) return false;
        }

        ProjetoTarefa tarefa = null;
        if (registro.getProjetoTarefa() != null) {
            if (etapa == null || registro.getProjetoTarefa().getId() == null) return false;
            tarefa = projetoTarefaRepository
                    .findByIdAndEtapaId(registro.getProjetoTarefa().getId(), etapa.getId())
                    .orElse(null);
            if (tarefa == null) return false;
        }

        registro.setProjeto(projeto);
        registro.setProjetoEtapa(etapa);
        registro.setProjetoTarefa(tarefa);
        registro.setPlanejamento(null);
        registro.setPlanejamentoProjetoEtapa(null);
        registro.setPlanejamentoTarefa(null);
        registro.setMateria(null);
        registro.setAssunto(null);
        registro.setPlanejamentoEtapa(null);
        registro.setPlanejamentoMateria(null);
        registro.setPlanejamentoGrupoAssuntoItem(null);
        registro.setPlanejamentoMaterialEstudo(null);
        registro.setPlanejamentoMaterialEtapa(null);
        registro.setDiscursiva(null);
        return true;
    }

    private void concluirTarefaPlanejamentoSeSolicitado(Registro registro) {
        if (!Boolean.TRUE.equals(registro.getConcluido())
                || registro.getPlanejamento() == null
                || registro.getPlanejamentoProjetoEtapa() == null
                || registro.getPlanejamentoTarefa() == null) return;
        planejamentoProjetoService.concluirTarefaPorRegistro(
                registro.getPlanejamento().getId(),
                registro.getPlanejamentoProjetoEtapa().getId(),
                registro.getPlanejamentoTarefa().getId());
    }

    private void concluirTarefaProjetoSeSolicitado(Registro registro) {
        if (!Boolean.TRUE.equals(registro.getConcluido()) || registro.getProjetoTarefa() == null
                || "CONCLUIDA".equals(registro.getProjetoTarefa().getStatus())) return;
        ProjetoTarefa tarefa = registro.getProjetoTarefa();
        tarefa.setStatus("CONCLUIDA");
        tarefa.setConcluidaEm(LocalDateTime.now());
        projetoTarefaRepository.save(tarefa);
    }

    @Transactional
    public boolean excluir(Long id) {
        Optional<Registro> registro = registroRepository.findById(id);
        if (registro.isEmpty()) {
            return false;
        }

        limparConclusoesDoRegistro(id);
        registroRepository.delete(registro.get());
        registroRepository.flush();
        return true;
    }

    private void marcarItensDoCiclo(Registro registro) {
        if (registro.getDiscursiva() != null
                || registro.getMateria() == null
                || registro.getMateria().getId() == null) return;

        Long planejamentoId = registro.getPlanejamento() != null
                ? registro.getPlanejamento().getId()
                : null;
        Long usuarioId = usuarioAtual.id();
        List<CicloItem> itens = cicloItemRepository.buscarPendentesDoRegistro(
                registro.getMateria().getId(),
                planejamentoId,
                registro.getCategoria().getId(),
                usuarioId);
        List<CicloItem> primeirosPorCiclo = itens.stream()
                .collect(Collectors.toMap(
                        item -> item.getCiclo().getId(),
                        Function.identity(),
                        (primeiro, outro) -> Comparator.comparing(CicloItem::getOrdem)
                                .compare(primeiro, outro) <= 0 ? primeiro : outro,
                        LinkedHashMap::new))
                .values()
                .stream()
                .toList();
        List<CicloItem> itensParaMarcar = primeirosPorCiclo.stream()
                .filter(item -> cicloItemRepository
                        .buscarUltimoConcluidoDoUsuario(
                                item.getCiclo().getId(),
                                usuarioId)
                        .map(ultimo -> !mesmaAtividade(ultimo, item, registro))
                        .orElse(true))
                .toList();
        LocalDateTime concluidoEm = LocalDateTime.now();
        itensParaMarcar.forEach(item -> {
            item.setRegistroConclusao(registro);
            item.setConcluidoEm(concluidoEm);
        });
        cicloItemRepository.saveAllAndFlush(itensParaMarcar);
    }

    private void limparConclusoesDoRegistro(Long registroId) {
        List<CicloItem> itens = cicloItemRepository.findByRegistroConclusaoId(registroId);
        itens.forEach(item -> {
            item.setRegistroConclusao(null);
            item.setConcluidoEm(null);
        });
        cicloItemRepository.saveAllAndFlush(itens);
    }

    private boolean mesmaAtividade(CicloItem ultimo, CicloItem candidato, Registro registroAtual) {
        Registro registroAnterior = ultimo.getRegistroConclusao();
        if (registroAnterior != null) {
            boolean mesmaMateria = registroAnterior.getMateria() != null
                    && registroAtual.getMateria() != null
                    && registroAnterior.getMateria().getId().equals(registroAtual.getMateria().getId());
            Long grupoAnteriorId = grupoId(registroAnterior);
            Long grupoAtualId = grupoId(registroAtual);
            return mesmaMateria || (grupoAnteriorId != null && grupoAnteriorId.equals(grupoAtualId));
        }

        if (ultimo.getMateria() != null && candidato.getMateria() != null) {
            return ultimo.getMateria().getId().equals(candidato.getMateria().getId());
        }
        if (ultimo.getPlanejamentoGrupoMateria() != null
                && candidato.getPlanejamentoGrupoMateria() != null) {
            return ultimo.getPlanejamentoGrupoMateria().getId()
                    .equals(candidato.getPlanejamentoGrupoMateria().getId());
        }
        return false;
    }

    private Long grupoId(Registro registro) {
        if (registro.getPlanejamentoMateria() == null
                || registro.getPlanejamentoMateria().getPlanejamentoGrupoMateria() == null) {
            return null;
        }
        return registro.getPlanejamentoMateria().getPlanejamentoGrupoMateria().getId();
    }

    private boolean prepararContextoDoPlanejamento(
            Registro registro,
            PlanejamentoItemEtapa etapa) {
        registro.setPlanejamentoMaterialEstudo(null);
        registro.setPlanejamentoMaterialEtapa(null);
        if (registro.getPlanejamento() == null) {
            registro.setPlanejamentoMateria(null);
            registro.setPlanejamentoGrupoAssuntoItem(null);
            return true;
        }

        Long planejamentoId = registro.getPlanejamento().getId();
        if (planejamentoId == null) return false;

        if (etapa != null) {
            PlanejamentoGrupoAssuntoItem itemDaEtapa = etapa.getPlanejamentoGrupoAssuntoItem();
            PlanejamentoMateria materiaDaEtapa = itemDaEtapa
                    .getPlanejamentoGrupoAssunto()
                    .getPlanejamentoMateria();

            if (registro.getPlanejamentoMateria() != null
                    && registro.getPlanejamentoMateria().getId() != null
                    && !registro.getPlanejamentoMateria().getId().equals(materiaDaEtapa.getId())) {
                return false;
            }
            if (registro.getPlanejamentoGrupoAssuntoItem() != null
                    && registro.getPlanejamentoGrupoAssuntoItem().getId() != null
                    && !registro.getPlanejamentoGrupoAssuntoItem().getId().equals(itemDaEtapa.getId())) {
                return false;
            }

            registro.setPlanejamentoMateria(materiaDaEtapa);
            registro.setPlanejamentoGrupoAssuntoItem(itemDaEtapa);
            return true;
        }

        if (registro.getPlanejamentoMateria() == null
                || registro.getPlanejamentoMateria().getId() == null
                || registro.getPlanejamentoGrupoAssuntoItem() == null
                || registro.getPlanejamentoGrupoAssuntoItem().getId() == null) {
            return true;
        }

        Optional<PlanejamentoMateria> materia = planejamentoMateriaRepository
                .findByIdAndPlanejamentoId(
                        registro.getPlanejamentoMateria().getId(),
                        planejamentoId);
        Optional<PlanejamentoGrupoAssuntoItem> item = itemRepository.findById(
                registro.getPlanejamentoGrupoAssuntoItem().getId());
        if (materia.isEmpty() || item.isEmpty()) return false;

        boolean corresponde = item.get().getPlanejamentoGrupoAssunto()
                        .getPlanejamentoMateria().getId().equals(materia.get().getId())
                && registro.getAssunto() != null
                && registro.getAssunto().getId() != null
                && item.get().getAssunto().getId().equals(registro.getAssunto().getId())
                && registro.getMateria() != null
                && registro.getMateria().getId() != null
                && materia.get().getMateria().getId().equals(registro.getMateria().getId());
        if (!corresponde) return false;

        registro.setPlanejamentoMateria(materia.get());
        registro.setPlanejamentoGrupoAssuntoItem(item.get());
        return true;
    }

    private boolean prepararRegistroMaterialPlanejado(Registro registro) {
        Long planejamentoId = registro.getPlanejamento() != null
                ? registro.getPlanejamento().getId() : null;
        Long vinculoId = registro.getPlanejamentoMaterialEstudo() != null
                ? registro.getPlanejamentoMaterialEstudo().getId() : null;
        if (planejamentoId == null || vinculoId == null || registro.getCategoria() == null) {
            return false;
        }

        PlanejamentoMaterialEstudo vinculo = vinculoMaterialRepository
                .findByIdAndPlanejamentoId(vinculoId, planejamentoId)
                .orElse(null);
        if (vinculo == null) return false;

        PlanejamentoMateria materiaPlanejada = materiaPlanejadaDoVinculo(vinculo);
        Planejamento planejamento = materiaPlanejada != null
                ? materiaPlanejada.getPlanejamento()
                : vinculo.getPlanejamento();
        if (planejamento == null
                || !Boolean.TRUE.equals(planejamento.getAtivo())
                || !planejamento.getCategoria().getId().equals(registro.getCategoria().getId())) {
            return false;
        }

        PlanejamentoModoAcompanhamento modo = planejamento.getModoAcompanhamento();
        boolean acompanhado = modo == PlanejamentoModoAcompanhamento.MATERIAIS
                || (modo == PlanejamentoModoAcompanhamento.HIBRIDO
                    && vinculo.getModo() == PlanejamentoMaterialModo.DIRECIONADO);
        if (!acompanhado || vinculo.getMaterial() == null
                || !Boolean.TRUE.equals(vinculo.getMaterial().getAtivo())) {
            return false;
        }

        if (vinculo.getTipoRegistro() != null) {
            if (registro.getTipoRegistro() != null
                    && registro.getTipoRegistro().getId() != null
                    && !registro.getTipoRegistro().getId()
                            .equals(vinculo.getTipoRegistro().getId())) {
                return false;
            }
            registro.setTipoRegistro(vinculo.getTipoRegistro());
        }
        if (registro.getTipoRegistro() == null || registro.getTipoRegistro().getId() == null) {
            return false;
        }

        PlanejamentoMaterialEtapa etapa = null;
        if (registro.getPlanejamentoMaterialEtapa() != null) {
            Long etapaId = registro.getPlanejamentoMaterialEtapa().getId();
            if (etapaId == null) return false;
            etapa = etapaMaterialRepository
                    .findByIdAndPlanejamentoMaterialEstudoId(etapaId, vinculoId)
                    .orElse(null);
            if (etapa == null) return false;
        }

        PlanejamentoGrupoAssuntoItem item = vinculo.getPlanejamentoGrupoAssuntoItem();
        if (item == null && registro.getPlanejamentoGrupoAssuntoItem() != null
                && registro.getPlanejamentoGrupoAssuntoItem().getId() != null) {
            item = itemRepository.findById(registro.getPlanejamentoGrupoAssuntoItem().getId())
                    .orElse(null);
            if (item == null) return false;
        }

        if (materiaPlanejada == null && registro.getPlanejamentoMateria() != null
                && registro.getPlanejamentoMateria().getId() != null) {
            materiaPlanejada = planejamentoMateriaRepository.findByIdAndPlanejamentoId(
                    registro.getPlanejamentoMateria().getId(), planejamentoId).orElse(null);
            if (materiaPlanejada == null) return false;
        }
        if (item != null) {
            PlanejamentoMateria materiaDoItem = item.getPlanejamentoGrupoAssunto()
                    .getPlanejamentoMateria();
            if (!materiaDoItem.getPlanejamento().getId().equals(planejamentoId)
                    || (materiaPlanejada != null
                        && !materiaDoItem.getId().equals(materiaPlanejada.getId()))) {
                return false;
            }
            materiaPlanejada = materiaDoItem;
        }

        registro.setPlanejamento(planejamento);
        registro.setPlanejamentoMateria(materiaPlanejada);
        registro.setPlanejamentoMaterialEstudo(vinculo);
        registro.setPlanejamentoMaterialEtapa(etapa);
        registro.setMaterial(vinculo.getMaterial());
        registro.setPlanejamentoEtapa(null);
        registro.setPlanejamentoGrupoAssuntoItem(item);
        if (materiaPlanejada != null) {
            registro.setMateria(materiaPlanejada.getMateria());
        }
        if (item != null) {
            registro.setAssunto(item.getAssunto());
        }
        return true;
    }

    private PlanejamentoMateria materiaPlanejadaDoVinculo(
            PlanejamentoMaterialEstudo vinculo) {
        if (vinculo.getPlanejamentoMateria() != null) {
            return vinculo.getPlanejamentoMateria();
        }
        PlanejamentoGrupoAssuntoItem item = vinculo.getPlanejamentoGrupoAssuntoItem();
        return item == null || item.getPlanejamentoGrupoAssunto() == null
                ? null
                : item.getPlanejamentoGrupoAssunto().getPlanejamentoMateria();
    }

    private boolean prepararMaterial(Registro dados, Registro registroExistente) {
        if (dados.getMaterial() == null) return true;
        if (dados.getMaterial().getId() == null) return false;

        Optional<Material> material = materialRepository.findById(dados.getMaterial().getId());
        if (material.isEmpty()) return false;

        boolean materialMantido = registroExistente != null
                && registroExistente.getMaterial() != null
                && registroExistente.getMaterial().getId().equals(material.get().getId());
        if (materialMantido) {
            dados.setMaterial(material.get());
            return true;
        }

        if (!Boolean.TRUE.equals(material.get().getAtivo())) return false;

        if (dados.getPlanejamento() != null
                && dados.getPlanejamentoMateria() != null
                && dados.getPlanejamentoMateria().getId() != null
                && dados.getPlanejamentoGrupoAssuntoItem() != null
                && dados.getPlanejamentoGrupoAssuntoItem().getId() != null
                && !vinculoMaterialRepository.materialDisponivel(
                        dados.getPlanejamentoMateria().getId(),
                        dados.getPlanejamentoGrupoAssuntoItem().getId(),
                        material.get().getId())) {
            return false;
        }

        dados.setMaterial(material.get());
        return true;
    }

    private boolean prepararProjeto(Registro registro) {
        if (registro.getProjeto() == null) {
            if (registro.getProjetoEtapa() != null || registro.getProjetoTarefa() != null) return false;
            registro.setProjetoEtapa(null);
            registro.setProjetoTarefa(null);
            return true;
        }
        if (registro.getProjeto().getId() == null || registro.getCategoria() == null) return false;

        var projeto = projetoRepository.findById(registro.getProjeto().getId()).orElse(null);
        if (projeto == null || !projeto.getCategoria().getId().equals(registro.getCategoria().getId())) {
            return false;
        }
        if (registro.getPlanejamento() != null
                && projeto.getPlanejamentos().stream().noneMatch(p -> p.getId().equals(registro.getPlanejamento().getId()))) {
            return false;
        }

        if (registro.getProjetoEtapa() != null) {
            if (registro.getProjetoEtapa().getId() == null) return false;
            var etapa = projetoEtapaRepository
                    .findByIdAndProjetoId(registro.getProjetoEtapa().getId(), projeto.getId())
                    .orElse(null);
            if (etapa == null) return false;
            registro.setProjetoEtapa(etapa);
        }
        if (registro.getProjetoTarefa() != null) {
            if (registro.getProjetoEtapa() == null || registro.getProjetoTarefa().getId() == null) return false;
            var tarefa = projetoTarefaRepository
                    .findByIdAndEtapaId(registro.getProjetoTarefa().getId(), registro.getProjetoEtapa().getId())
                    .orElse(null);
            if (tarefa == null) return false;
            registro.setProjetoTarefa(tarefa);
        }
        registro.setProjeto(projeto);
        return true;
    }

    private void concluirEtapaProjetoSeSolicitado(Registro registro) {
        if (!Boolean.TRUE.equals(registro.getConcluido()) || registro.getProjetoEtapa() == null
                || registro.getProjetoTarefa() != null
                || "CONCLUIDA".equals(registro.getProjetoEtapa().getStatus())) return;
        var etapa = registro.getProjetoEtapa();
        etapa.setStatus("CONCLUIDA");
        etapa.setConcluidaEm(LocalDateTime.now());
        projetoEtapaRepository.save(etapa);
        ProjetoEtapaHistorico historico = new ProjetoEtapaHistorico();
        historico.setProjeto(etapa.getProjeto());
        historico.setEtapa(etapa);
        historico.setEtapaNome(etapa.getNome());
        projetoEtapaHistoricoRepository.save(historico);
    }

    private EtapaInformada buscarEtapaDoPlanejamento(Registro registro) {
        if (registro.getDiscursiva() != null) {
            if (registro.getPlanejamento() == null) {
                return new EtapaInformada(true, null);
            }

            Long planejamentoId = registro.getPlanejamento().getId();
            boolean planejamentoValido = planejamentoId != null
                    && planejamentoRepository.existsByIdAndAtivoTrueAndCategoriaId(
                            planejamentoId, registro.getCategoria().getId());
            return new EtapaInformada(planejamentoValido, null);
        }

        if (registro.getPlanejamento() == null) {
            return new EtapaInformada(true, null);
        }

        Long planejamentoId = registro.getPlanejamento().getId();
        Long assuntoId = registro.getAssunto() != null
                ? registro.getAssunto().getId()
                : null;
        Long tipoRegistroId = registro.getTipoRegistro() != null
                ? registro.getTipoRegistro().getId()
                : null;

        if (planejamentoId == null || assuntoId == null || tipoRegistroId == null) {
            return new EtapaInformada(false, null);
        }

        if (!planejamentoRepository.existsByIdAndAtivoTrueAndCategoriaId(
                planejamentoId, registro.getCategoria().getId())) {
            return new EtapaInformada(false, null);
        }

        if (registro.getPlanejamentoEtapa() != null
                && registro.getPlanejamentoEtapa().getId() != null) {
            Optional<PlanejamentoItemEtapa> etapaInformada = planejamentoItemEtapaRepository
                    .findById(registro.getPlanejamentoEtapa().getId());
            if (etapaInformada.isEmpty()) {
                return new EtapaInformada(false, null);
            }

            PlanejamentoItemEtapa etapa = etapaInformada.get();
            boolean correspondeAoRegistro = etapa.getTipoRegistro().getId().equals(tipoRegistroId)
                    && etapa.getPlanejamentoGrupoAssuntoItem().getAssunto().getId()
                            .equals(assuntoId)
                    && etapa.getPlanejamentoGrupoAssuntoItem()
                            .getPlanejamentoGrupoAssunto()
                            .getPlanejamentoMateria()
                            .getPlanejamento()
                            .getId()
                            .equals(planejamentoId);
            return new EtapaInformada(correspondeAoRegistro, correspondeAoRegistro ? etapa : null);
        }

        List<PlanejamentoItemEtapa> etapas = planejamentoItemEtapaRepository
                .findByPlanejamentoAssuntoETipoRegistro(
                        planejamentoId,
                        assuntoId,
                        tipoRegistroId);

        if (etapas.isEmpty()) {
            return new EtapaInformada(true, null);
        }

        if (etapas.size() > 1) {
            return new EtapaInformada(false, null);
        }

        return new EtapaInformada(true, etapas.get(0));
    }

    private void concluirEtapaSeSolicitado(
            PlanejamentoItemEtapa etapa,
            boolean sessaoConcluida,
            LocalDate dataConclusao) {
        if (etapa == null || !sessaoConcluida || Boolean.TRUE.equals(etapa.getConcluida())) {
            return;
        }

        etapa.setConcluida(true);
        etapa.setDataConcluida(dataConclusao);
        planejamentoItemEtapaRepository.save(etapa);
    }

    private void concluirEtapaMaterialSeSolicitado(Registro registro) {
        PlanejamentoMaterialEtapa etapa = registro.getPlanejamentoMaterialEtapa();
        if (etapa == null || !Boolean.TRUE.equals(registro.getConcluido())
                || Boolean.TRUE.equals(etapa.getConcluida())) {
            return;
        }
        etapa.setConcluida(true);
        etapa.setDataConclusao(registro.getDataEstudo());
        etapaMaterialRepository.save(etapa);
    }

    private boolean prepararDiscursiva(Registro registro) {
        RegistroDiscursiva discursiva = registro.getDiscursiva();
        if (discursiva == null) return true;

        Optional<TipoRegistro> tipoRegistro = buscarTipoRegistroDiscursiva(
                registro.getTipoRegistro());
        if (tipoRegistro.isEmpty()) return false;
        registro.setTipoRegistro(tipoRegistro.get());

        if (discursiva.getQuestaoDiscursiva() != null) {
            Long questaoId = discursiva.getQuestaoDiscursiva().getId();
            if (questaoId == null) return false;

            Optional<QuestaoDiscursiva> questao = questaoDiscursivaRepository
                    .findByIdAndAtivaTrue(questaoId);
            if (questao.isEmpty() || !aplicarQuestaoPlanejada(registro, discursiva, questao.get())) {
                return false;
            }
        } else {
            String tema = textoOpcional(discursiva.getTema());
            if (discursiva.getTipo() == null || tema == null || tema.length() > 200) {
                return false;
            }
            discursiva.setTema(tema);
        }

        registro.setPlanejamentoEtapa(null);
        if (discursiva.getQuestaoDiscursiva() == null) {
            registro.setPlanejamentoMateria(null);
        }
        registro.setPlanejamentoGrupoAssuntoItem(null);
        registro.setPlanejamentoMaterialEstudo(null);
        registro.setPlanejamentoMaterialEtapa(null);
        discursiva.setRegistro(registro);
        return prepararCorrecoes(discursiva);
    }

    private Optional<TipoRegistro> buscarTipoRegistroDiscursiva(TipoRegistro informado) {
        Optional<TipoRegistro> tipo = informado != null && informado.getId() != null
                ? tipoRegistroRepository.findByIdAndAtivoTrue(informado.getId())
                : tipoRegistroRepository.findByCodigoAndAtivoTrue("DISCURSIVA");
        return tipo.filter(valor -> "DISCURSIVA".equals(valor.getCodigo()));
    }

    private boolean aplicarQuestaoPlanejada(
            Registro registro,
            RegistroDiscursiva discursiva,
            QuestaoDiscursiva questao) {
        Long planejamentoQuestaoId = questao.getPlanejamento().getId();
        if (registro.getPlanejamento() != null
                && (registro.getPlanejamento().getId() == null
                        || !registro.getPlanejamento().getId().equals(planejamentoQuestaoId))) {
            return false;
        }

        registro.setPlanejamento(questao.getPlanejamento());
        registro.setPlanejamentoMateria(questao.getPlanejamentoMateria());
        registro.setMateria(questao.getPlanejamentoMateria().getMateria());
        registro.setAssunto(null);
        discursiva.setQuestaoDiscursiva(questao);
        discursiva.setTipo(questao.getTipo());
        discursiva.setTema(questao.getTema());
        discursiva.setNotaMaxima(questao.getNotaMaxima());
        return true;
    }

    private boolean prepararCorrecoes(RegistroDiscursiva discursiva) {
        List<CorrecaoDiscursiva> correcoes = new ArrayList<>(discursiva.getCorrecoes());
        if (correcoes.isEmpty() && discursiva.getNotaObtida() != null) {
            CorrecaoDiscursiva correcaoLegada = new CorrecaoDiscursiva();
            correcaoLegada.setNotaObtida(discursiva.getNotaObtida());
            correcaoLegada.setNotaMaxima(discursiva.getNotaMaxima());
            correcaoLegada.setNomeCorretor("Não informado");
            correcaoLegada.setFeedback(textoOpcional(discursiva.getFeedbackCorrecao()));
            correcaoLegada.setOrdem(1);
            correcoes.add(correcaoLegada);
        }

        BigDecimal notaMaximaPadrao = discursiva.getNotaMaxima();
        if (notaMaximaPadrao == null && !correcoes.isEmpty()) {
            notaMaximaPadrao = correcoes.get(0).getNotaMaxima();
        }
        for (int indice = 0; indice < correcoes.size(); indice++) {
            CorrecaoDiscursiva correcao = correcoes.get(indice);
            if (correcao == null) return false;
            if (correcao.getNotaMaxima() == null) {
                correcao.setNotaMaxima(notaMaximaPadrao);
            }
            if (!notasValidas(correcao.getNotaObtida(), correcao.getNotaMaxima())
                    || correcao.getNotaObtida() == null
                    || notaMaximaPadrao == null
                    || correcao.getNotaMaxima().compareTo(notaMaximaPadrao) != 0) {
                return false;
            }
            String nomeCorretor = textoOpcional(correcao.getNomeCorretor());
            if (nomeCorretor == null || nomeCorretor.length() > 150) return false;
            correcao.setId(null);
            correcao.setOrdem(indice + 1);
            correcao.setNomeCorretor(nomeCorretor);
            correcao.setFeedback(textoOpcional(correcao.getFeedback()));
        }

        discursiva.setCorrecoes(correcoes);
        if (correcoes.isEmpty()) {
            discursiva.setNotaObtida(null);
            discursiva.setFeedbackCorrecao(null);
            return notaMaximaPadrao == null || notaMaximaPadrao.signum() > 0;
        }

        BigDecimal quantidade = BigDecimal.valueOf(correcoes.size());
        BigDecimal mediaObtida = correcoes.stream()
                .map(CorrecaoDiscursiva::getNotaObtida)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(quantidade, 2, RoundingMode.HALF_UP);
        BigDecimal mediaMaxima = correcoes.stream()
                .map(CorrecaoDiscursiva::getNotaMaxima)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(quantidade, 2, RoundingMode.HALF_UP);
        String ultimoFeedback = correcoes.stream()
                .map(CorrecaoDiscursiva::getFeedback)
                .filter(feedback -> feedback != null)
                .reduce((anterior, atual) -> atual)
                .orElse(null);
        discursiva.setNotaObtida(mediaObtida);
        discursiva.setNotaMaxima(mediaMaxima);
        discursiva.setFeedbackCorrecao(ultimoFeedback);
        return true;
    }

    private boolean materiaEAssuntoValidos(Registro registro) {
        if (ehRegistroTarefaProjeto(registro)) {
            return registro.getMateria() == null && registro.getAssunto() == null;
        }
        if (ehRegistroMaterialPlanejado(registro)) {
            return registro.getCategoria() != null
                    && registro.getPlanejamento() != null
                    && registro.getPlanejamento().getId() != null
                    && registro.getPlanejamentoMaterialEstudo() != null
                    && registro.getPlanejamentoMaterialEstudo().getId() != null;
        }
        if (registro.getDiscursiva() != null) {
            return (registro.getAssunto() == null || registro.getMateria() != null)
                    && materiaPertenceCategoria(registro);
        }
        if (registro.getMateria() == null) {
            return registro.getAssunto() == null
                    && registro.getCategoria() != null
                    && !CategoriaService.CATEGORIA_CONCURSO.equalsIgnoreCase(
                            registro.getCategoria().getNome())
                    && registro.getTipoRegistro() != null
                    && registro.getTipoRegistro().getId() != null;
        }
        return registro.getMateria() != null
                && registro.getMateria().getId() != null
                && registro.getAssunto() != null
                && registro.getAssunto().getId() != null
                && materiaPertenceCategoria(registro);
    }

    private boolean prepararCategoria(Registro dados, Registro registroExistente) {
        Long categoriaId = dados.getCategoria() != null
                ? dados.getCategoria().getId()
                : null;
        if (categoriaId == null && dados.getProjeto() != null && dados.getProjeto().getId() != null) {
            var projeto = projetoRepository.findById(dados.getProjeto().getId()).orElse(null);
            if (projeto == null) return false;
            dados.setCategoria(projeto.getCategoria());
            return true;
        }
        if (categoriaId == null && registroExistente != null) {
            dados.setCategoria(registroExistente.getCategoria());
            return true;
        }

        return categoriaService.resolver(categoriaId)
                .map(categoria -> {
                    dados.setCategoria(categoria);
                    return true;
                })
                .orElse(false);
    }

    private boolean materiaPertenceCategoria(Registro registro) {
        if (registro.getMateria() == null) return true;
        return registro.getMateria().getId() != null
                && registro.getCategoria() != null
                && registro.getCategoria().getId() != null
                && materiaRepository.existsByIdAndCategoriasId(
                        registro.getMateria().getId(), registro.getCategoria().getId());
    }

    private boolean prepararTipoRegistroSemMateria(Registro registro) {
        if (registro.getDiscursiva() != null || registro.getMateria() != null) {
            return true;
        }
        if (registro.getTipoRegistro() == null
                || registro.getTipoRegistro().getId() == null) {
            return false;
        }

        return tipoRegistroRepository
                .findByIdAndAtivoTrue(registro.getTipoRegistro().getId())
                .map(tipo -> {
                    registro.setTipoRegistro(tipo);
                    return true;
                })
                .orElse(false);
    }

    private boolean notasValidas(BigDecimal notaObtida, BigDecimal notaMaxima) {
        if (notaObtida != null && notaObtida.signum() < 0) return false;
        if (notaMaxima != null && notaMaxima.signum() <= 0) return false;
        if (notaObtida != null && notaMaxima == null) return false;
        return notaObtida == null || notaObtida.compareTo(notaMaxima) <= 0;
    }

    private void atualizarDiscursiva(Registro registro, RegistroDiscursiva dados) {
        if (dados == null) {
            registro.setDiscursiva(null);
            return;
        }

        RegistroDiscursiva existente = registro.getDiscursiva();
        if (existente == null) {
            dados.setId(null);
            registro.setDiscursiva(dados);
            return;
        }

        existente.setQuestaoDiscursiva(dados.getQuestaoDiscursiva());
        existente.setTipo(dados.getTipo());
        existente.setTema(dados.getTema());
        existente.setNotaObtida(dados.getNotaObtida());
        existente.setNotaMaxima(dados.getNotaMaxima());
        existente.setFeedbackCorrecao(dados.getFeedbackCorrecao());
        existente.setCorrecoes(dados.getCorrecoes());
    }

    private String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private record EtapaInformada(boolean valida, PlanejamentoItemEtapa etapa) {}
}
