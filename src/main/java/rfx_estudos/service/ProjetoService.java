package rfx_estudos.service;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.repository.*;
import rfx_estudos.security.UsuarioAtual;

@Service
public class ProjetoService {
    private static final Set<String> STATUS_PROJETO = Set.of(
            "NAO_INICIADO", "EM_ANDAMENTO", "PAUSADO", "CONCLUIDO", "CANCELADO");
    private static final Set<String> PRIORIDADES = Set.of("BAIXA", "MEDIA", "ALTA");
    private static final Set<String> STATUS_ETAPA = Set.of("NAO_INICIADA", "EM_ANDAMENTO", "CONCLUIDA");

    private final ProjetoRepository projetoRepository;
    private final ProjetoEtapaRepository etapaRepository;
    private final ProjetoTarefaRepository tarefaRepository;
    private final ProjetoHoraRepository horaRepository;
    private final ProjetoEtapaHistoricoRepository historicoRepository;
    private final ProjetoLinkRepository linkRepository;
    private final ProjetoObservacaoRepository observacaoRepository;
    private final MateriaRepository materiaRepository;
    private final MaterialRepository materialRepository;
    private final CategoriaService categoriaService;
    private final PlanejamentoRepository planejamentoRepository;
    private final RegistroRepository registroRepository;
    private final UsuarioAtual usuarioAtual;

    public ProjetoService(
            ProjetoRepository projetoRepository,
            ProjetoEtapaRepository etapaRepository,
            ProjetoTarefaRepository tarefaRepository,
            ProjetoHoraRepository horaRepository,
            ProjetoEtapaHistoricoRepository historicoRepository,
            ProjetoLinkRepository linkRepository,
            ProjetoObservacaoRepository observacaoRepository,
            MateriaRepository materiaRepository,
            MaterialRepository materialRepository,
            CategoriaService categoriaService,
            PlanejamentoRepository planejamentoRepository,
            RegistroRepository registroRepository,
            UsuarioAtual usuarioAtual) {
        this.projetoRepository = projetoRepository;
        this.etapaRepository = etapaRepository;
        this.tarefaRepository = tarefaRepository;
        this.horaRepository = horaRepository;
        this.historicoRepository = historicoRepository;
        this.linkRepository = linkRepository;
        this.observacaoRepository = observacaoRepository;
        this.materiaRepository = materiaRepository;
        this.materialRepository = materialRepository;
        this.categoriaService = categoriaService;
        this.planejamentoRepository = planejamentoRepository;
        this.registroRepository = registroRepository;
        this.usuarioAtual = usuarioAtual;
    }

    @Transactional(readOnly = true)
    public List<ProjetoDTO> listar(Long categoriaId, Long materiaId, String status, LocalDate prazoAte, String nome) {
        String statusNormalizado = textoOpcional(status) == null ? null : normalizar(status);
        String termo = Optional.ofNullable(textoOpcional(nome)).orElse("").toLowerCase(Locale.ROOT);
        List<Projeto> projetos = categoriaId == null
                ? projetoRepository.findAllByOrderByDataFimAscNomeAsc()
                : projetoRepository.findByCategoriaIdOrderByDataFimAscNomeAsc(categoriaId);
        List<Projeto> projetosFiltrados = projetos.stream()
                .filter(p -> materiaId == null || p.getMaterias().stream().anyMatch(m -> m.getId().equals(materiaId)))
                .filter(p -> statusNormalizado == null || p.getStatus().equals(statusNormalizado))
                .filter(p -> prazoAte == null || (p.getDataFim() != null && !p.getDataFim().isAfter(prazoAte)))
                .filter(p -> termo.isEmpty() || p.getNome().toLowerCase(Locale.ROOT).contains(termo))
                .toList();
        ProjetoAgregados agregados = carregarAgregados(projetosFiltrados);
        return projetosFiltrados.stream()
                .map(projeto -> paraDTO(projeto, agregados))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjetoOpcaoDTO> listarOpcoes(Long categoriaId) {
        return projetoRepository.listarOpcoes(categoriaId);
    }

    @Transactional(readOnly = true)
    public Optional<ProjetoDTO> buscar(Long id) {
        return projetoRepository.findById(id).map(this::paraDTO);
    }

    @Transactional
    public ProjetoDTO criar(ProjetoRequestDTO dados) {
        validarProjeto(dados);
        Projeto projeto = new Projeto();
        aplicarProjeto(projeto, dados);
        return paraDTO(projetoRepository.save(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> atualizar(Long id, ProjetoRequestDTO dados) {
        validarProjeto(dados);
        return projetoRepository.findById(id).map(projeto -> {
            validarAlteracoesRelacionamentos(projeto, dados);
            aplicarProjeto(projeto, dados);
            return paraDTO(projetoRepository.save(projeto));
        });
    }

    @Transactional
    public boolean excluir(Long id) {
        if (!projetoRepository.existsById(id)) return false;
        projetoRepository.deleteById(id);
        return true;
    }

    @Transactional
    public Optional<ProjetoDTO> adicionarEtapa(Long projetoId, ProjetoEtapaRequestDTO dados) {
        Projeto projeto = projetoRepository.findById(projetoId).orElse(null);
        if (projeto == null) return Optional.empty();
        validarEtapa(dados);
        ProjetoEtapa etapa = new ProjetoEtapa();
        etapa.setProjeto(projeto);
        etapa.setOrdem(etapaRepository.findByProjetoIdOrderByOrdemAsc(projetoId).size() + 1);
        aplicarEtapa(etapa, dados);
        etapaRepository.save(etapa);
        if ("CONCLUIDA".equals(etapa.getStatus())) registrarConclusao(etapa);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> atualizarEtapa(Long projetoId, Long etapaId, ProjetoEtapaRequestDTO dados) {
        validarEtapa(dados);
        return etapaRepository.findByIdAndProjetoId(etapaId, projetoId).map(etapa -> {
            boolean jaEstavaConcluida = "CONCLUIDA".equals(etapa.getStatus());
            aplicarEtapa(etapa, dados);
            etapaRepository.save(etapa);
            if (!jaEstavaConcluida && "CONCLUIDA".equals(etapa.getStatus())) registrarConclusao(etapa);
            tocar(etapa.getProjeto());
            return paraDTO(etapa.getProjeto());
        });
    }

    @Transactional
    public Optional<ProjetoDTO> reordenarEtapas(Long projetoId, ProjetoReordenacaoDTO dados) {
        Projeto projeto = projetoRepository.findById(projetoId).orElse(null);
        if (projeto == null) return Optional.empty();
        List<ProjetoEtapa> atuais = etapaRepository.findByProjetoIdOrderByOrdemAsc(projetoId);
        List<Long> ids = dados == null ? null : dados.etapaIds();
        if (ids == null || ids.size() != atuais.size() || new HashSet<>(ids).size() != ids.size()
                || !new HashSet<>(ids).equals(atuais.stream().map(ProjetoEtapa::getId).collect(java.util.stream.Collectors.toSet()))) {
            throw new IllegalArgumentException("A ordem deve conter todas as etapas");
        }
        moverParaOrdensTemporarias(atuais);
        for (int i = 0; i < ids.size(); i++) {
            Long id = ids.get(i);
            atuais.stream().filter(e -> e.getId().equals(id)).findFirst().orElseThrow().setOrdem(i + 1);
        }
        etapaRepository.saveAll(atuais);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> excluirEtapa(Long projetoId, Long etapaId) {
        ProjetoEtapa etapa = etapaRepository.findByIdAndProjetoId(etapaId, projetoId).orElse(null);
        if (etapa == null) return Optional.empty();
        Projeto projeto = etapa.getProjeto();
        etapaRepository.delete(etapa);
        etapaRepository.flush();
        List<ProjetoEtapa> restantes = etapaRepository.findByProjetoIdOrderByOrdemAsc(projetoId);
        moverParaOrdensTemporarias(restantes);
        for (int i = 0; i < restantes.size(); i++) restantes.get(i).setOrdem(i + 1);
        etapaRepository.saveAll(restantes);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> adicionarTarefa(
            Long projetoId, Long etapaId, ProjetoTarefaRequestDTO dados) {
        ProjetoEtapa etapa = etapaRepository.findByIdAndProjetoId(etapaId, projetoId).orElse(null);
        if (etapa == null) return Optional.empty();
        validarTarefa(dados);
        ProjetoTarefa tarefa = new ProjetoTarefa();
        tarefa.setEtapa(etapa);
        tarefa.setOrdem(tarefaRepository.findFirstByEtapaIdOrderByOrdemDesc(etapaId)
                .map(item -> item.getOrdem() + 1).orElse(1));
        aplicarTarefa(tarefa, dados);
        tarefaRepository.save(tarefa);
        tocar(etapa.getProjeto());
        return Optional.of(paraDTO(etapa.getProjeto()));
    }

    @Transactional
    public Optional<ProjetoDTO> atualizarTarefa(
            Long projetoId, Long etapaId, Long tarefaId, ProjetoTarefaRequestDTO dados) {
        if (etapaRepository.findByIdAndProjetoId(etapaId, projetoId).isEmpty()) return Optional.empty();
        validarTarefa(dados);
        return tarefaRepository.findByIdAndEtapaId(tarefaId, etapaId).map(tarefa -> {
            aplicarTarefa(tarefa, dados);
            tarefaRepository.save(tarefa);
            tocar(tarefa.getEtapa().getProjeto());
            return paraDTO(tarefa.getEtapa().getProjeto());
        });
    }

    @Transactional
    public Optional<ProjetoDTO> excluirTarefa(Long projetoId, Long etapaId, Long tarefaId) {
        ProjetoEtapa etapa = etapaRepository.findByIdAndProjetoId(etapaId, projetoId).orElse(null);
        if (etapa == null) return Optional.empty();
        ProjetoTarefa tarefa = tarefaRepository.findByIdAndEtapaId(tarefaId, etapaId).orElse(null);
        if (tarefa == null) return Optional.empty();
        tarefaRepository.delete(tarefa);
        tocar(etapa.getProjeto());
        return Optional.of(paraDTO(etapa.getProjeto()));
    }

    @Transactional
    public Optional<ProjetoDTO> adicionarHora(Long projetoId, ProjetoHoraRequestDTO dados) {
        Projeto projeto = projetoRepository.findById(projetoId).orElse(null);
        if (projeto == null) return Optional.empty();
        if (dados == null || dados.data() == null || dados.minutos() == null || dados.minutos() < 1) {
            throw new IllegalArgumentException("Registro de horas inválido");
        }
        ProjetoHora hora = new ProjetoHora();
        hora.setProjeto(projeto);
        hora.setData(dados.data());
        hora.setMinutos(dados.minutos());
        hora.setDescricao(limitar(textoOpcional(dados.descricao()), 300));
        horaRepository.save(hora);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> excluirHora(Long projetoId, Long id) {
        ProjetoHora hora = horaRepository.findByIdAndProjetoId(id, projetoId).orElse(null);
        if (hora == null) return Optional.empty();
        Projeto projeto = hora.getProjeto();
        horaRepository.delete(hora);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> adicionarLink(Long projetoId, ProjetoLinkRequestDTO dados) {
        Projeto projeto = projetoRepository.findById(projetoId).orElse(null);
        if (projeto == null) return Optional.empty();
        if (dados == null || textoOpcional(dados.titulo()) == null || !linkValido(dados.url())) {
            throw new IllegalArgumentException("Link inválido");
        }
        ProjetoLink link = new ProjetoLink();
        link.setProjeto(projeto);
        link.setTitulo(limitar(dados.titulo().trim(), 180));
        link.setUrl(dados.url().trim());
        linkRepository.save(link);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> excluirLink(Long projetoId, Long id) {
        ProjetoLink link = linkRepository.findByIdAndProjetoId(id, projetoId).orElse(null);
        if (link == null) return Optional.empty();
        Projeto projeto = link.getProjeto();
        linkRepository.delete(link);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> adicionarObservacao(Long projetoId, ProjetoObservacaoRequestDTO dados) {
        Projeto projeto = projetoRepository.findById(projetoId).orElse(null);
        if (projeto == null) return Optional.empty();
        String texto = dados == null ? null : textoOpcional(dados.texto());
        if (texto == null) throw new IllegalArgumentException("Observação inválida");
        ProjetoObservacao observacao = new ProjetoObservacao();
        observacao.setProjeto(projeto);
        observacao.setTexto(texto);
        observacaoRepository.save(observacao);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    @Transactional
    public Optional<ProjetoDTO> excluirObservacao(Long projetoId, Long id) {
        ProjetoObservacao observacao = observacaoRepository.findByIdAndProjetoId(id, projetoId).orElse(null);
        if (observacao == null) return Optional.empty();
        Projeto projeto = observacao.getProjeto();
        observacaoRepository.delete(observacao);
        tocar(projeto);
        return Optional.of(paraDTO(projeto));
    }

    private void validarProjeto(ProjetoRequestDTO dados) {
        if (dados == null || textoOpcional(dados.nome()) == null || dados.nome().trim().length() > 180
                || (dados.dataInicio() != null && dados.dataFim() != null && dados.dataFim().isBefore(dados.dataInicio()))) {
            throw new IllegalArgumentException("Projeto inválido");
        }
        validarOpcao(dados.status(), STATUS_PROJETO, "NAO_INICIADO");
        validarOpcao(dados.prioridade(), PRIORIDADES, "MEDIA");
    }

    private void aplicarProjeto(Projeto projeto, ProjetoRequestDTO dados) {
        Categoria categoria = categoriaService.resolver(dados.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria inválida"));
        projeto.setCategoria(categoria);
        projeto.setNome(dados.nome().trim());
        projeto.setObjetivo(textoOpcional(dados.objetivo()));
        projeto.setDataInicio(dados.dataInicio());
        projeto.setDataFim(dados.dataFim());
        projeto.setStatus(validarOpcao(dados.status(), STATUS_PROJETO, "NAO_INICIADO"));
        projeto.setPrioridade(validarOpcao(dados.prioridade(), PRIORIDADES, "MEDIA"));
        projeto.setMaterias(resolverMaterias(dados.materiaIds(), categoria.getId()));
        projeto.setMateriais(resolverMateriais(dados.materialIds()));
        projeto.setPlanejamentos(resolverPlanejamentos(dados.planejamentoIds(), categoria.getId()));
    }

    private void validarAlteracoesRelacionamentos(Projeto projeto, ProjetoRequestDTO dados) {
        Categoria novaCategoria = categoriaService.resolver(dados.categoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria inválida"));
        if (!projeto.getCategoria().getId().equals(novaCategoria.getId())
                && (registroRepository.existsByProjetoId(projeto.getId())
                        || planejamentoRepository.existsByProjetoId(projeto.getId()))) {
            throw new IllegalArgumentException(
                    "Não é possível alterar a categoria de um projeto com registros ou planejamentos orientados a ele");
        }

        Set<Long> novosPlanejamentos = dados.planejamentoIds() == null
                ? Set.of()
                : new HashSet<>(dados.planejamentoIds());
        projeto.getPlanejamentos().stream()
                .map(Planejamento::getId)
                .filter(id -> !novosPlanejamentos.contains(id))
                .filter(id -> registroRepository.existsByProjetoIdAndPlanejamentoId(projeto.getId(), id)
                        || planejamentoRepository.findById(id)
                                .map(item -> item.getProjeto() != null
                                        && item.getProjeto().getId().equals(projeto.getId()))
                                .orElse(false))
                .findFirst()
                .ifPresent(id -> {
                    throw new IllegalArgumentException(
                            "Não é possível remover um planejamento usado nos registros do projeto");
                });
    }

    private Set<Materia> resolverMaterias(List<Long> ids, Long categoriaId) {
        Set<Long> unicos = ids == null ? Set.of() : new HashSet<>(ids);
        Set<Materia> resultado = new HashSet<>();
        for (Long id : unicos) {
            Materia materia = materiaRepository.findByIdAndAtivoTrue(id)
                    .orElseThrow(() -> new IllegalArgumentException("Matéria inválida"));
            if (!materiaRepository.existsByIdAndCategoriasId(id, categoriaId)) {
                throw new IllegalArgumentException("A matéria não pertence à categoria do projeto");
            }
            resultado.add(materia);
        }
        return resultado;
    }

    private Set<Material> resolverMateriais(List<Long> ids) {
        Set<Long> unicos = ids == null ? Set.of() : new HashSet<>(ids);
        Set<Material> resultado = new HashSet<>();
        for (Long id : unicos) resultado.add(materialRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("Material inválido")));
        return resultado;
    }

    private Set<Planejamento> resolverPlanejamentos(List<Long> ids, Long categoriaId) {
        Set<Long> unicos = ids == null ? Set.of() : new HashSet<>(ids);
        Set<Planejamento> resultado = new HashSet<>();
        for (Long id : unicos) resultado.add(planejamentoRepository
                .findByIdAndAtivoTrue(id)
                .filter(p -> p.getCategoria().getId().equals(categoriaId))
                .orElseThrow(() -> new IllegalArgumentException("Planejamento inválido para a categoria")));
        return resultado;
    }

    private void validarEtapa(ProjetoEtapaRequestDTO dados) {
        if (dados == null || textoOpcional(dados.nome()) == null || dados.nome().trim().length() > 180
                || (dados.estimativaMinutos() != null && dados.estimativaMinutos() < 1)) {
            throw new IllegalArgumentException("Etapa inválida");
        }
        validarOpcao(dados.status(), STATUS_ETAPA, "NAO_INICIADA");
    }

    private void aplicarEtapa(ProjetoEtapa etapa, ProjetoEtapaRequestDTO dados) {
        etapa.setNome(dados.nome().trim());
        etapa.setDescricao(textoOpcional(dados.descricao()));
        etapa.setDataFim(dados.dataFim());
        etapa.setEstimativaMinutos(dados.estimativaMinutos());
        String status = validarOpcao(dados.status(), STATUS_ETAPA, "NAO_INICIADA");
        if ("CONCLUIDA".equals(status) && etapa.getConcluidaEm() == null) etapa.setConcluidaEm(LocalDateTime.now());
        if (!"CONCLUIDA".equals(status)) etapa.setConcluidaEm(null);
        etapa.setStatus(status);
    }

    private void validarTarefa(ProjetoTarefaRequestDTO dados) {
        if (dados == null || textoOpcional(dados.nome()) == null || dados.nome().trim().length() > 180) {
            throw new IllegalArgumentException("Tarefa inválida");
        }
        validarOpcao(dados.status(), STATUS_ETAPA, "NAO_INICIADA");
    }

    private void aplicarTarefa(ProjetoTarefa tarefa, ProjetoTarefaRequestDTO dados) {
        tarefa.setNome(dados.nome().trim());
        tarefa.setDescricao(textoOpcional(dados.descricao()));
        tarefa.setDataFim(dados.dataFim());
        String status = validarOpcao(dados.status(), STATUS_ETAPA, "NAO_INICIADA");
        if ("CONCLUIDA".equals(status) && tarefa.getConcluidaEm() == null) {
            tarefa.setConcluidaEm(LocalDateTime.now());
        }
        if (!"CONCLUIDA".equals(status)) tarefa.setConcluidaEm(null);
        tarefa.setStatus(status);
    }

    private ProjetoDTO paraDTO(Projeto projeto) {
        List<ProjetoEtapa> etapasEntidades = etapaRepository.findByProjetoIdOrderByOrdemAsc(projeto.getId());
        List<ProjetoEtapaDTO> etapas = etapasEntidades.stream().map(this::paraEtapaDTO).toList();
        List<ProjetoHora> horas = horaRepository.findByProjetoIdOrderByDataDescCriadoEmDesc(projeto.getId());
        List<ProjetoRegistroLeituraDTO> registros = carregarRegistros(List.of(projeto.getId()));
        int concluidas = (int) etapasEntidades.stream().filter(e -> "CONCLUIDA".equals(e.getStatus())).count();
        int progresso = etapas.isEmpty() ? 0 : (int) Math.round(concluidas * 100.0 / etapas.size());
        int minutosRegistros = registros.stream().mapToInt(this::minutosDoRegistro).sum();
        int totalMinutos = horas.stream().mapToInt(ProjetoHora::getMinutos).sum() + minutosRegistros;
        return new ProjetoDTO(
                projeto.getId(), projeto.getCategoria(), projeto.getNome(), projeto.getObjetivo(),
                projeto.getDataInicio(), projeto.getDataFim(), projeto.getStatus(), projeto.getPrioridade(),
                projeto.getMaterias().stream().sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome())).toList(),
                projeto.getMateriais().stream().sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome())).toList(),
                projeto.getPlanejamentos().stream().sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome())).toList(),
                etapas, horas, linkRepository.findByProjetoIdOrderByTituloAsc(projeto.getId()),
                observacaoRepository.findByProjetoIdOrderByCriadoEmDesc(projeto.getId()),
                historicoRepository.findByProjetoIdOrderByConcluidaEmDesc(projeto.getId()),
                registros, progresso, minutosRegistros, totalMinutos, projeto.getCriadoEm(), projeto.getAtualizadoEm());
    }

    private ProjetoDTO paraDTO(Projeto projeto, ProjetoAgregados agregados) {
        List<ProjetoEtapa> etapasEntidades = agregados.etapas().getOrDefault(projeto.getId(), List.of());
        List<ProjetoEtapaDTO> etapas = etapasEntidades.stream()
                .map(etapa -> paraEtapaDTO(
                        etapa,
                        agregados.tarefas().getOrDefault(etapa.getId(), List.of())))
                .toList();
        List<ProjetoHora> horas = agregados.horas().getOrDefault(projeto.getId(), List.of());
        List<ProjetoRegistroLeituraDTO> registros = agregados.registros()
                .getOrDefault(projeto.getId(), List.of());
        int concluidas = (int) etapasEntidades.stream().filter(e -> "CONCLUIDA".equals(e.getStatus())).count();
        int progresso = etapas.isEmpty() ? 0 : (int) Math.round(concluidas * 100.0 / etapas.size());
        int minutosRegistros = registros.stream().mapToInt(this::minutosDoRegistro).sum();
        int totalMinutos = horas.stream().mapToInt(ProjetoHora::getMinutos).sum() + minutosRegistros;
        return new ProjetoDTO(
                projeto.getId(), projeto.getCategoria(), projeto.getNome(), projeto.getObjetivo(),
                projeto.getDataInicio(), projeto.getDataFim(), projeto.getStatus(), projeto.getPrioridade(),
                projeto.getMaterias().stream().sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome())).toList(),
                projeto.getMateriais().stream().sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome())).toList(),
                projeto.getPlanejamentos().stream().sorted((a, b) -> a.getNome().compareToIgnoreCase(b.getNome())).toList(),
                etapas, horas,
                agregados.links().getOrDefault(projeto.getId(), List.of()),
                agregados.observacoes().getOrDefault(projeto.getId(), List.of()),
                agregados.historicos().getOrDefault(projeto.getId(), List.of()),
                registros, progresso, minutosRegistros, totalMinutos,
                projeto.getCriadoEm(), projeto.getAtualizadoEm());
    }

    private ProjetoAgregados carregarAgregados(List<Projeto> projetos) {
        if (projetos.isEmpty()) return ProjetoAgregados.vazio();

        List<Long> projetoIds = projetos.stream().map(Projeto::getId).toList();
        List<ProjetoEtapa> etapas = etapaRepository
                .findByProjetoIdInOrderByProjetoIdAscOrdemAsc(projetoIds);
        List<Long> etapaIds = etapas.stream().map(ProjetoEtapa::getId).toList();
        List<ProjetoTarefa> tarefas = etapaIds.isEmpty()
                ? List.of()
                : tarefaRepository.findByEtapaIdInOrderByEtapaIdAscOrdemAsc(etapaIds);

        return new ProjetoAgregados(
                agrupar(etapas, etapa -> etapa.getProjeto().getId()),
                agrupar(tarefas, tarefa -> tarefa.getEtapa().getId()),
                agrupar(horaRepository.findByProjetoIdInOrderByProjetoIdAscDataDescCriadoEmDesc(projetoIds),
                        hora -> hora.getProjeto().getId()),
                agrupar(linkRepository.findByProjetoIdInOrderByProjetoIdAscTituloAsc(projetoIds),
                        link -> link.getProjeto().getId()),
                agrupar(observacaoRepository.findByProjetoIdInOrderByProjetoIdAscCriadoEmDesc(projetoIds),
                        observacao -> observacao.getProjeto().getId()),
                agrupar(historicoRepository.findByProjetoIdInOrderByProjetoIdAscConcluidaEmDesc(projetoIds),
                        historico -> historico.getProjeto().getId()),
                agrupar(carregarRegistros(projetoIds), ProjetoRegistroLeituraDTO::projetoId));
    }

    private List<ProjetoRegistroLeituraDTO> carregarRegistros(List<Long> projetoIds) {
        if (projetoIds.isEmpty()) return List.of();
        return registroRepository
                .listarRegistrosDosProjetos(projetoIds, usuarioAtual.id())
                .stream()
                .map(ProjetoRegistroLeituraDTO::from)
                .toList();
    }

    private <T> Map<Long, List<T>> agrupar(List<T> itens, Function<T, Long> chave) {
        return itens.stream().collect(Collectors.groupingBy(chave, Collectors.toList()));
    }

    private ProjetoEtapaDTO paraEtapaDTO(ProjetoEtapa etapa) {
        return paraEtapaDTO(etapa, tarefaRepository.findByEtapaIdOrderByOrdemAsc(etapa.getId()));
    }

    private ProjetoEtapaDTO paraEtapaDTO(ProjetoEtapa etapa, List<ProjetoTarefa> tarefas) {
        return new ProjetoEtapaDTO(
                etapa.getId(), etapa.getNome(), etapa.getDescricao(), etapa.getOrdem(), etapa.getDataFim(),
                etapa.getStatus(), etapa.getEstimativaMinutos(), etapa.getConcluidaEm(), etapa.getCriadoEm(),
                tarefas);
    }

    private record ProjetoAgregados(
            Map<Long, List<ProjetoEtapa>> etapas,
            Map<Long, List<ProjetoTarefa>> tarefas,
            Map<Long, List<ProjetoHora>> horas,
            Map<Long, List<ProjetoLink>> links,
            Map<Long, List<ProjetoObservacao>> observacoes,
            Map<Long, List<ProjetoEtapaHistorico>> historicos,
            Map<Long, List<ProjetoRegistroLeituraDTO>> registros) {

        static ProjetoAgregados vazio() {
            return new ProjetoAgregados(
                    Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(),
                    Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(),
                    Collections.emptyMap());
        }
    }

    private int minutosDoRegistro(ProjetoRegistroLeituraDTO registro) {
        if (registro.tempoEstudado() == null) return 0;
        return registro.tempoEstudado().getHour() * 60
                + registro.tempoEstudado().getMinute()
                + (registro.tempoEstudado().getSecond() >= 30 ? 1 : 0);
    }

    private void registrarConclusao(ProjetoEtapa etapa) {
        ProjetoEtapaHistorico historico = new ProjetoEtapaHistorico();
        historico.setProjeto(etapa.getProjeto());
        historico.setEtapa(etapa);
        historico.setEtapaNome(etapa.getNome());
        historicoRepository.save(historico);
    }

    private void moverParaOrdensTemporarias(List<ProjetoEtapa> etapas) {
        int maiorOrdem = etapas.stream()
                .map(ProjetoEtapa::getOrdem)
                .filter(java.util.Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);
        for (int i = 0; i < etapas.size(); i++) etapas.get(i).setOrdem(maiorOrdem + i + 1);
        etapaRepository.saveAllAndFlush(etapas);
    }

    private void tocar(Projeto projeto) { projeto.marcarAtualizado(); projetoRepository.save(projeto); }
    private String normalizar(String valor) { return valor.trim().toUpperCase(Locale.ROOT); }
    private String validarOpcao(String valor, Set<String> opcoes, String padrao) {
        String normalizado = textoOpcional(valor) == null ? padrao : normalizar(valor);
        if (!opcoes.contains(normalizado)) throw new IllegalArgumentException("Opção inválida");
        return normalizado;
    }
    private String textoOpcional(String valor) { return valor == null || valor.isBlank() ? null : valor.trim(); }
    private String limitar(String valor, int limite) {
        if (valor == null) return null;
        if (valor.length() > limite) throw new IllegalArgumentException("Texto muito longo");
        return valor;
    }
    private boolean linkValido(String valor) {
        String url = textoOpcional(valor);
        if (url == null) return false;
        try {
            URI uri = URI.create(url);
            return uri.getHost() != null && Arrays.asList("http", "https").contains(uri.getScheme().toLowerCase(Locale.ROOT));
        } catch (Exception ex) { return false; }
    }
}
