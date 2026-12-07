package rfx_estudos.service;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.domain.QuestaoDiscursiva;
import rfx_estudos.domain.CorrecaoDiscursiva;
import rfx_estudos.domain.RegistroDiscursiva;
import rfx_estudos.dto.CorrecaoDiscursivaRequestDTO;
import rfx_estudos.dto.QuestaoDiscursivaRequestDTO;
import rfx_estudos.dto.CorrecaoDiscursivaResumoDTO;
import rfx_estudos.repository.CorrecaoDiscursivaRepository;
import rfx_estudos.repository.RegistroDiscursivaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.QuestaoDiscursivaRepository;

@Service
public class QuestaoDiscursivaService {

    private final QuestaoDiscursivaRepository questaoDiscursivaRepository;
    private final PlanejamentoRepository planejamentoRepository;
    private final PlanejamentoMateriaRepository planejamentoMateriaRepository;
    private final CorrecaoDiscursivaRepository correcaoDiscursivaRepository;
    private final RegistroDiscursivaRepository registroDiscursivaRepository;

    public QuestaoDiscursivaService(
            QuestaoDiscursivaRepository questaoDiscursivaRepository,
            PlanejamentoRepository planejamentoRepository,
            PlanejamentoMateriaRepository planejamentoMateriaRepository,
            CorrecaoDiscursivaRepository correcaoDiscursivaRepository,
            RegistroDiscursivaRepository registroDiscursivaRepository) {
        this.questaoDiscursivaRepository = questaoDiscursivaRepository;
        this.planejamentoRepository = planejamentoRepository;
        this.planejamentoMateriaRepository = planejamentoMateriaRepository;
        this.correcaoDiscursivaRepository = correcaoDiscursivaRepository;
        this.registroDiscursivaRepository = registroDiscursivaRepository;
    }

    @Transactional(readOnly = true)
    public Optional<List<CorrecaoDiscursivaResumoDTO>> listarCorrecoes(Long planejamentoId) {
        if (!planejamentoRepository.existsByIdAndAtivoTrue(planejamentoId)) {
            return Optional.empty();
        }
        return Optional.of(correcaoDiscursivaRepository.buscarPorPlanejamento(planejamentoId));
    }

    @Transactional
    public Optional<CorrecaoDiscursivaResumoDTO> adicionarCorrecao(
            Long planejamentoId,
            Long questaoId,
            CorrecaoDiscursivaRequestDTO dados) {
        if (dados == null
                || dados.notaObtida() == null
                || dados.notaMaxima() == null
                || textoObrigatorio(dados.nomeCorretor(), 150) == null
                || dados.notaObtida().signum() < 0
                || dados.notaMaxima().signum() <= 0
                || dados.notaObtida().compareTo(dados.notaMaxima()) > 0) {
            return Optional.empty();
        }

        Optional<QuestaoDiscursiva> questao = questaoDiscursivaRepository
                .findByIdAndPlanejamentoMateriaPlanejamentoIdAndAtivaTrue(
                        questaoId,
                        planejamentoId);
        Optional<RegistroDiscursiva> registroDiscursiva = registroDiscursivaRepository
                .findFirstByQuestaoDiscursivaIdAndQuestaoDiscursivaPlanejamentoMateriaPlanejamentoIdOrderByRegistroDataEstudoDescRegistroIdDesc(
                        questaoId,
                        planejamentoId);
        if (questao.isEmpty() || registroDiscursiva.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal notaMaximaEsperada = questao.get().getNotaMaxima();
        if (notaMaximaEsperada == null && !registroDiscursiva.get().getCorrecoes().isEmpty()) {
            notaMaximaEsperada = registroDiscursiva.get().getCorrecoes().get(0).getNotaMaxima();
        }
        if (notaMaximaEsperada != null
                && dados.notaMaxima().compareTo(notaMaximaEsperada) != 0) {
            return Optional.empty();
        }

        RegistroDiscursiva registro = registroDiscursiva.get();
        CorrecaoDiscursiva correcao = new CorrecaoDiscursiva();
        correcao.setNotaObtida(dados.notaObtida());
        correcao.setNotaMaxima(dados.notaMaxima());
        correcao.setNomeCorretor(dados.nomeCorretor().trim());
        correcao.setFeedback(textoOpcional(dados.feedback(), null).valor());
        correcao.setOrdem(registro.getCorrecoes().size() + 1);
        registro.adicionarCorrecao(correcao);
        atualizarMedia(registro);
        registroDiscursivaRepository.saveAndFlush(registro);

        return Optional.of(new CorrecaoDiscursivaResumoDTO(
                correcao.getId(),
                questaoId,
                registro.getRegistro().getId(),
                registro.getRegistro().getDataEstudo(),
                correcao.getNotaObtida(),
                correcao.getNotaMaxima(),
                correcao.getNomeCorretor(),
                correcao.getFeedback(),
                correcao.getOrdem()));
    }

    private void atualizarMedia(RegistroDiscursiva registro) {
        BigDecimal quantidade = BigDecimal.valueOf(registro.getCorrecoes().size());
        BigDecimal mediaObtida = registro.getCorrecoes().stream()
                .map(CorrecaoDiscursiva::getNotaObtida)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(quantidade, 2, RoundingMode.HALF_UP);
        BigDecimal mediaMaxima = registro.getCorrecoes().stream()
                .map(CorrecaoDiscursiva::getNotaMaxima)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(quantidade, 2, RoundingMode.HALF_UP);
        registro.setNotaObtida(mediaObtida);
        registro.setNotaMaxima(mediaMaxima);
        registro.setFeedbackCorrecao(registro.getCorrecoes().stream()
                .map(CorrecaoDiscursiva::getFeedback)
                .filter(feedback -> feedback != null)
                .reduce((anterior, atual) -> atual)
                .orElse(null));
    }

    @Transactional(readOnly = true)
    public Optional<List<QuestaoDiscursiva>> listar(
            Long planejamentoId,
            boolean incluirInativas) {
        if (!planejamentoRepository.existsByIdAndAtivoTrue(planejamentoId)) {
            return Optional.empty();
        }

        return Optional.of(incluirInativas
                ? questaoDiscursivaRepository
                        .findByPlanejamentoMateriaPlanejamentoIdOrderByOrdemAscIdAsc(
                        planejamentoId)
                : questaoDiscursivaRepository
                        .findByPlanejamentoMateriaPlanejamentoIdAndAtivaTrueOrderByOrdemAscIdAsc(
                                planejamentoId));
    }

    @Transactional(readOnly = true)
    public Optional<QuestaoDiscursiva> buscar(Long planejamentoId, Long id) {
        if (!planejamentoRepository.existsByIdAndAtivoTrue(planejamentoId)) {
            return Optional.empty();
        }
        return questaoDiscursivaRepository
                .findByIdAndPlanejamentoMateriaPlanejamentoIdAndAtivaTrue(
                id,
                planejamentoId);
    }

    @Transactional
    public Optional<QuestaoDiscursiva> criar(
            Long planejamentoId,
            QuestaoDiscursivaRequestDTO dados) {
        Optional<Planejamento> planejamento = planejamentoRepository
                .findByIdAndAtivoTrue(planejamentoId);
        Optional<PlanejamentoMateria> planejamentoMateria = validarDados(planejamentoId, dados);
        if (planejamento.isEmpty() || planejamentoMateria.isEmpty()) {
            return Optional.empty();
        }

        QuestaoDiscursiva questao = new QuestaoDiscursiva();
        questao.setPlanejamentoMateria(planejamentoMateria.get());
        questao.setAtiva(true);
        aplicarDados(questao, dados);
        return Optional.of(questaoDiscursivaRepository.save(questao));
    }

    @Transactional
    public Optional<QuestaoDiscursiva> atualizar(
            Long planejamentoId,
            Long id,
            QuestaoDiscursivaRequestDTO dados) {
        Optional<QuestaoDiscursiva> questao = questaoDiscursivaRepository
                .findByIdAndPlanejamentoMateriaPlanejamentoIdAndAtivaTrue(id, planejamentoId);
        Optional<PlanejamentoMateria> planejamentoMateria = validarDados(planejamentoId, dados);
        if (questao.isEmpty() || planejamentoMateria.isEmpty()) {
            return Optional.empty();
        }

        questao.get().setPlanejamentoMateria(planejamentoMateria.get());
        aplicarDados(questao.get(), dados);
        return Optional.of(questaoDiscursivaRepository.save(questao.get()));
    }

    @Transactional
    public boolean inativar(Long planejamentoId, Long id) {
        return questaoDiscursivaRepository
                .findByIdAndPlanejamentoMateriaPlanejamentoIdAndAtivaTrue(id, planejamentoId)
                .map(questao -> {
                    questao.setAtiva(false);
                    questaoDiscursivaRepository.save(questao);
                    return true;
                })
                .orElse(false);
    }

    private Optional<PlanejamentoMateria> validarDados(
            Long planejamentoId,
            QuestaoDiscursivaRequestDTO dados) {
        if (dados == null
                || dados.getTipo() == null
                || dados.getPlanejamentoMateriaId() == null
                || textoObrigatorio(dados.getTema(), 200) == null
                || (dados.getOrdem() != null && dados.getOrdem() <= 0)
                || (dados.getNotaMaxima() != null
                        && dados.getNotaMaxima().signum() <= 0)) {
            return Optional.empty();
        }

        return planejamentoMateriaRepository.findByIdAndPlanejamentoId(
                dados.getPlanejamentoMateriaId(),
                planejamentoId);
    }

    private void aplicarDados(
            QuestaoDiscursiva questao,
            QuestaoDiscursivaRequestDTO dados) {
        questao.setTema(dados.getTema().trim());
        questao.setEnunciado(textoOpcional(dados.getEnunciado(), null).valor());
        questao.setTipo(dados.getTipo());
        questao.setNotaMaxima(dados.getNotaMaxima());
        questao.setOrdem(dados.getOrdem());
        questao.setObservacoes(textoOpcional(dados.getObservacoes(), null).valor());
    }

    private String textoObrigatorio(String valor, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) return null;
        String texto = valor.trim();
        return texto.length() <= tamanhoMaximo ? texto : null;
    }

    private TextoOpcional textoOpcional(String valor, Integer tamanhoMaximo) {
        if (valor == null || valor.isBlank()) return new TextoOpcional(false, null);
        String texto = valor.trim();
        return new TextoOpcional(
                tamanhoMaximo != null && texto.length() > tamanhoMaximo,
                texto);
    }

    private record TextoOpcional(boolean invalido, String valor) {}
}
