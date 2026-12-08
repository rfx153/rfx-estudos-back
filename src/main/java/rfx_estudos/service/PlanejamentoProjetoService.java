package rfx_estudos.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.PlanejamentoEtapa;
import rfx_estudos.domain.PlanejamentoModoAcompanhamento;
import rfx_estudos.domain.PlanejamentoTarefa;
import rfx_estudos.dto.PlanejamentoEtapaProjetoDTO;
import rfx_estudos.dto.PlanejamentoEtapaProjetoRequestDTO;
import rfx_estudos.dto.PlanejamentoTarefaRequestDTO;
import rfx_estudos.repository.PlanejamentoEtapaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.PlanejamentoTarefaRepository;

@Service
public class PlanejamentoProjetoService {
    private static final Set<String> STATUS = Set.of(
            "NAO_INICIADA", "EM_ANDAMENTO", "CONCLUIDA");

    private final PlanejamentoRepository planejamentoRepository;
    private final PlanejamentoEtapaRepository etapaRepository;
    private final PlanejamentoTarefaRepository tarefaRepository;

    public PlanejamentoProjetoService(
            PlanejamentoRepository planejamentoRepository,
            PlanejamentoEtapaRepository etapaRepository,
            PlanejamentoTarefaRepository tarefaRepository) {
        this.planejamentoRepository = planejamentoRepository;
        this.etapaRepository = etapaRepository;
        this.tarefaRepository = tarefaRepository;
    }

    @Transactional(readOnly = true)
    public Optional<List<PlanejamentoEtapaProjetoDTO>> listar(Long planejamentoId) {
        if (!planejamentoOrientadoExiste(planejamentoId)) return Optional.empty();
        return Optional.of(etapaRepository.findByPlanejamentoIdOrderByOrdemAsc(planejamentoId)
                .stream().map(this::paraDTO).toList());
    }

    @Transactional
    public Optional<PlanejamentoEtapaProjetoDTO> adicionarEtapa(
            Long planejamentoId,
            PlanejamentoEtapaProjetoRequestDTO dados) {
        var planejamento = planejamentoRepository.findByIdAndAtivoTrue(planejamentoId).orElse(null);
        if (planejamento == null
                || planejamento.getModoAcompanhamento() != PlanejamentoModoAcompanhamento.PROJETO
                || planejamento.getProjeto() == null) return Optional.empty();
        validarEtapa(dados);
        PlanejamentoEtapa etapa = new PlanejamentoEtapa();
        etapa.setPlanejamento(planejamento);
        etapa.setOrdem(proximaOrdemEtapa(planejamentoId));
        aplicarEtapa(etapa, dados);
        return Optional.of(paraDTO(etapaRepository.save(etapa)));
    }

    @Transactional
    public Optional<PlanejamentoEtapaProjetoDTO> atualizarEtapa(
            Long planejamentoId,
            Long etapaId,
            PlanejamentoEtapaProjetoRequestDTO dados) {
        validarEtapa(dados);
        return etapaRepository.findByIdAndPlanejamentoId(etapaId, planejamentoId)
                .map(etapa -> {
                    aplicarEtapa(etapa, dados);
                    return paraDTO(etapaRepository.save(etapa));
                });
    }

    @Transactional
    public boolean excluirEtapa(Long planejamentoId, Long etapaId) {
        return etapaRepository.findByIdAndPlanejamentoId(etapaId, planejamentoId)
                .map(etapa -> {
                    etapaRepository.delete(etapa);
                    return true;
                }).orElse(false);
    }

    @Transactional
    public Optional<PlanejamentoEtapaProjetoDTO> adicionarTarefa(
            Long planejamentoId,
            Long etapaId,
            PlanejamentoTarefaRequestDTO dados) {
        PlanejamentoEtapa etapa = etapaRepository
                .findByIdAndPlanejamentoId(etapaId, planejamentoId).orElse(null);
        if (etapa == null) return Optional.empty();
        validarTarefa(dados);
        PlanejamentoTarefa tarefa = new PlanejamentoTarefa();
        tarefa.setEtapa(etapa);
        tarefa.setOrdem(proximaOrdemTarefa(etapaId));
        aplicarTarefa(tarefa, dados);
        tarefaRepository.save(tarefa);
        atualizarStatusPelasTarefas(etapa);
        return Optional.of(paraDTO(etapa));
    }

    @Transactional
    public Optional<PlanejamentoEtapaProjetoDTO> atualizarTarefa(
            Long planejamentoId,
            Long etapaId,
            Long tarefaId,
            PlanejamentoTarefaRequestDTO dados) {
        if (etapaRepository.findByIdAndPlanejamentoId(etapaId, planejamentoId).isEmpty()) {
            return Optional.empty();
        }
        validarTarefa(dados);
        return tarefaRepository.findByIdAndEtapaId(tarefaId, etapaId).map(tarefa -> {
            aplicarTarefa(tarefa, dados);
            tarefaRepository.save(tarefa);
            atualizarStatusPelasTarefas(tarefa.getEtapa());
            return paraDTO(tarefa.getEtapa());
        });
    }

    @Transactional
    public Optional<PlanejamentoEtapaProjetoDTO> excluirTarefa(
            Long planejamentoId,
            Long etapaId,
            Long tarefaId) {
        PlanejamentoEtapa etapa = etapaRepository
                .findByIdAndPlanejamentoId(etapaId, planejamentoId).orElse(null);
        if (etapa == null) return Optional.empty();
        PlanejamentoTarefa tarefa = tarefaRepository.findByIdAndEtapaId(tarefaId, etapaId).orElse(null);
        if (tarefa == null) return Optional.empty();
        tarefaRepository.delete(tarefa);
        tarefaRepository.flush();
        atualizarStatusPelasTarefas(etapa);
        return Optional.of(paraDTO(etapa));
    }

    @Transactional
    public boolean concluirTarefaPorRegistro(Long planejamentoId, Long etapaId, Long tarefaId) {
        PlanejamentoEtapa etapa = etapaRepository
                .findByIdAndPlanejamentoId(etapaId, planejamentoId).orElse(null);
        if (etapa == null) return false;
        PlanejamentoTarefa tarefa = tarefaRepository.findByIdAndEtapaId(tarefaId, etapaId).orElse(null);
        if (tarefa == null) return false;
        if (!Boolean.TRUE.equals(tarefa.getConcluida())) {
            tarefa.setConcluida(true);
            tarefa.setConcluidaEm(LocalDateTime.now());
            tarefaRepository.save(tarefa);
        }
        atualizarStatusPelasTarefas(etapa);
        return true;
    }

    private boolean planejamentoOrientadoExiste(Long id) {
        return planejamentoRepository.findByIdAndAtivoTrue(id)
                .map(item -> item.getModoAcompanhamento() == PlanejamentoModoAcompanhamento.PROJETO
                        && item.getProjeto() != null)
                .orElse(false);
    }

    private int proximaOrdemEtapa(Long planejamentoId) {
        return etapaRepository.findFirstByPlanejamentoIdOrderByOrdemDesc(planejamentoId)
                .map(item -> item.getOrdem() + 1).orElse(1);
    }

    private int proximaOrdemTarefa(Long etapaId) {
        return tarefaRepository.findFirstByEtapaIdOrderByOrdemDesc(etapaId)
                .map(item -> item.getOrdem() + 1).orElse(1);
    }

    private void validarEtapa(PlanejamentoEtapaProjetoRequestDTO dados) {
        if (dados == null || dados.nome() == null || dados.nome().isBlank()
                || dados.nome().trim().length() > 180) {
            throw new IllegalArgumentException("Etapa inválida");
        }
        String status = dados.status() == null ? "NAO_INICIADA" : dados.status();
        if (!STATUS.contains(status)) throw new IllegalArgumentException("Status inválido");
    }

    private void aplicarEtapa(PlanejamentoEtapa etapa, PlanejamentoEtapaProjetoRequestDTO dados) {
        etapa.setNome(dados.nome().trim());
        etapa.setDescricao(texto(dados.descricao()));
        etapa.setDataFim(dados.dataFim());
        etapa.setStatus(dados.status() == null ? "NAO_INICIADA" : dados.status());
    }

    private void validarTarefa(PlanejamentoTarefaRequestDTO dados) {
        if (dados == null || dados.titulo() == null || dados.titulo().isBlank()
                || dados.titulo().trim().length() > 180) {
            throw new IllegalArgumentException("Tarefa inválida");
        }
    }

    private void aplicarTarefa(PlanejamentoTarefa tarefa, PlanejamentoTarefaRequestDTO dados) {
        tarefa.setTitulo(dados.titulo().trim());
        tarefa.setDescricao(texto(dados.descricao()));
        tarefa.setDataFim(dados.dataFim());
        boolean concluida = Boolean.TRUE.equals(dados.concluida());
        tarefa.setConcluida(concluida);
        tarefa.setConcluidaEm(concluida
                ? Optional.ofNullable(tarefa.getConcluidaEm()).orElse(LocalDateTime.now())
                : null);
    }

    private void atualizarStatusPelasTarefas(PlanejamentoEtapa etapa) {
        List<PlanejamentoTarefa> tarefas = tarefaRepository.findByEtapaIdOrderByOrdemAsc(etapa.getId());
        String status = tarefas.isEmpty() ? "NAO_INICIADA"
                : tarefas.stream().allMatch(item -> Boolean.TRUE.equals(item.getConcluida()))
                        ? "CONCLUIDA"
                        : tarefas.stream().anyMatch(item -> Boolean.TRUE.equals(item.getConcluida()))
                                ? "EM_ANDAMENTO"
                                : "NAO_INICIADA";
        etapa.setStatus(status);
        etapaRepository.save(etapa);
    }

    private PlanejamentoEtapaProjetoDTO paraDTO(PlanejamentoEtapa etapa) {
        return new PlanejamentoEtapaProjetoDTO(
                etapa.getId(), etapa.getNome(), etapa.getDescricao(), etapa.getOrdem(),
                etapa.getDataFim(), etapa.getStatus(), etapa.getCriadoEm(),
                tarefaRepository.findByEtapaIdOrderByOrdemAsc(etapa.getId()));
    }

    private String texto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
