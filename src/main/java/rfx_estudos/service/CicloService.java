package rfx_estudos.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import rfx_estudos.domain.Ciclo;
import rfx_estudos.domain.CicloItem;
import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.PlanejamentoGrupoMateria;
import rfx_estudos.dto.CicloItemDTO;
import rfx_estudos.dto.CicloItemLeituraDTO;
import rfx_estudos.dto.CicloReordenacaoDTO;
import rfx_estudos.repository.CicloItemRepository;
import rfx_estudos.repository.CicloRepository;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.repository.PlanejamentoGrupoMateriaRepository;
import rfx_estudos.security.UsuarioAtual;

@Service
public class CicloService {

    private final CicloRepository cicloRepository;
    private final CicloItemRepository cicloItemRepository;
    private final MateriaRepository materiaRepository;
    private final PlanejamentoGrupoMateriaRepository planejamentoGrupoMateriaRepository;
    private final CategoriaService categoriaService;
    private final EntityManager entityManager;
    private final UsuarioAtual usuarioAtual;

    public CicloService(
            CicloRepository cicloRepository,
            CicloItemRepository cicloItemRepository,
            MateriaRepository materiaRepository,
            PlanejamentoGrupoMateriaRepository planejamentoGrupoMateriaRepository,
            CategoriaService categoriaService,
            EntityManager entityManager,
            UsuarioAtual usuarioAtual) {
        this.cicloRepository = cicloRepository;
        this.cicloItemRepository = cicloItemRepository;
        this.materiaRepository = materiaRepository;
        this.planejamentoGrupoMateriaRepository = planejamentoGrupoMateriaRepository;
        this.categoriaService = categoriaService;
        this.entityManager = entityManager;
        this.usuarioAtual = usuarioAtual;
    }

    @Transactional(readOnly = true)
    public List<Ciclo> listarTodos(Long categoriaId) {
        return categoriaId == null
                ? cicloRepository.findAllByOrderByNomeAsc()
                : cicloRepository.findByCategoriaIdOrderByNomeAsc(categoriaId);
    }

    @Transactional(readOnly = true)
    public Optional<Ciclo> buscarPorId(Long id) {
        return cicloRepository.findById(id);
    }

    @Transactional
    public Ciclo criar(Ciclo dados) {
        Ciclo ciclo = new Ciclo();
        ciclo.setCategoria(resolverCategoria(dados));
        preencherCiclo(ciclo, dados);
        return cicloRepository.save(ciclo);
    }

    @Transactional
    public Optional<Ciclo> atualizar(Long id, Ciclo dados) {
        return cicloRepository.findById(id).map(ciclo -> {
            atualizarCategoria(ciclo, dados);
            preencherCiclo(ciclo, dados);
            return cicloRepository.save(ciclo);
        });
    }

    @Transactional
    public boolean excluir(Long id) {
        return cicloRepository.findById(id).map(ciclo -> {
            cicloRepository.delete(ciclo);
            return true;
        }).orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<List<CicloItemLeituraDTO>> listarItens(Long cicloId) {
        if (!cicloRepository.existsById(cicloId)) {
            return Optional.empty();
        }
        return Optional.of(listarItensParaLeitura(cicloId));
    }

    private List<CicloItemLeituraDTO> listarItensParaLeitura(Long cicloId) {
        return cicloItemRepository
                .listarItensParaLeitura(cicloId, usuarioAtual.id())
                .stream()
                .map(CicloItemLeituraDTO::from)
                .toList();
    }

    @Transactional
    public Optional<List<CicloItemLeituraDTO>> reiniciar(Long cicloId) {
        Optional<Ciclo> ciclo = cicloRepository.findById(cicloId);
        if (ciclo.isEmpty()) return Optional.empty();

        List<CicloItem> itens = cicloItemRepository.findByCicloIdOrderByOrdemAsc(cicloId);
        itens.forEach(item -> {
            item.setRegistroConclusao(null);
            item.setConcluidoEm(null);
        });
        cicloItemRepository.saveAllAndFlush(itens);
        ciclo.get().marcarAtualizado();
        cicloRepository.save(ciclo.get());
        return Optional.of(listarItensParaLeitura(cicloId));
    }

    @Transactional
    public Optional<CicloItem> adicionarItem(Long cicloId, CicloItemDTO dados) {
        Optional<Ciclo> ciclo = cicloRepository.findById(cicloId);
        if (ciclo.isEmpty()) {
            return Optional.empty();
        }

        CicloItem item = new CicloItem();
        item.setCiclo(ciclo.get());
        if (!preencherReferencia(item, dados, ciclo.get(), false)) {
            return Optional.empty();
        }
        preencherItem(item, dados);
        ciclo.get().marcarAtualizado();
        cicloRepository.save(ciclo.get());
        return Optional.of(cicloItemRepository.save(item));
    }

    @Transactional
    public Optional<CicloItem> atualizarItem(Long cicloId, Long id, CicloItemDTO dados) {
        Optional<CicloItem> item = cicloItemRepository.findByIdAndCicloId(id, cicloId);
        if (item.isEmpty()
                || !preencherReferencia(item.get(), dados, item.get().getCiclo(), true)) {
            return Optional.empty();
        }

        preencherItem(item.get(), dados);
        item.get().getCiclo().marcarAtualizado();
        cicloRepository.save(item.get().getCiclo());
        return Optional.of(cicloItemRepository.save(item.get()));
    }

    @Transactional
    public Optional<CicloItem> concluirItemManualmente(Long cicloId, Long id) {
        Optional<CicloItem> item = cicloItemRepository.findByIdAndCicloId(id, cicloId);
        if (item.isEmpty()) return Optional.empty();

        CicloItem concluido = item.get();
        if (concluido.getConcluidoEm() == null) {
            concluido.setRegistroConclusao(null);
            concluido.setConcluidoEm(LocalDateTime.now());
            concluido.getCiclo().marcarAtualizado();
            cicloRepository.save(concluido.getCiclo());
            cicloItemRepository.saveAndFlush(concluido);
        }
        return Optional.of(concluido);
    }

    @Transactional
    public Optional<CicloItem> desmarcarItem(Long cicloId, Long id) {
        Optional<CicloItem> item = cicloItemRepository.findByIdAndCicloId(id, cicloId);
        if (item.isEmpty()) return Optional.empty();

        CicloItem desmarcado = item.get();
        if (desmarcado.getConcluidoEm() != null || desmarcado.getRegistroConclusao() != null) {
            desmarcado.setRegistroConclusao(null);
            desmarcado.setConcluidoEm(null);
            desmarcado.getCiclo().marcarAtualizado();
            cicloRepository.save(desmarcado.getCiclo());
            cicloItemRepository.saveAndFlush(desmarcado);
        }
        return Optional.of(desmarcado);
    }

    private boolean preencherReferencia(
            CicloItem item,
            CicloItemDTO dados,
            Ciclo ciclo,
            boolean atualizacao) {
        if (dados.getMateriaId() != null) {
            Optional<Materia> materia = materiaRepository.findByIdAndAtivoTrue(dados.getMateriaId());
            if (materia.isEmpty()) return false;
            if (!materiaRepository.existsByIdAndCategoriasId(
                    dados.getMateriaId(), ciclo.getCategoria().getId())) {
                throw new CicloConflitoException(
                        "A matéria não pertence à categoria do ciclo");
            }
            item.setMateria(materia.get());
            item.setPlanejamentoGrupoMateria(null);
            return true;
        }

        Optional<PlanejamentoGrupoMateria> grupo = planejamentoGrupoMateriaRepository
                .findByIdAndPlanejamentoAtivoTrue(dados.getPlanejamentoGrupoMateriaId());
        if (grupo.isEmpty()) return false;
        if (!grupo.get().getPlanejamento().getCategoria().getId()
                .equals(ciclo.getCategoria().getId())) {
            throw new CicloConflitoException(
                    "O bloco não pertence à categoria do ciclo");
        }
        boolean mesmoGrupo = atualizacao && item.getPlanejamentoGrupoMateria() != null
                && item.getPlanejamentoGrupoMateria().getId().equals(dados.getPlanejamentoGrupoMateriaId());
        if (!mesmoGrupo && cicloItemRepository.existsByCicloIdAndPlanejamentoGrupoMateriaId(
                ciclo.getId(), dados.getPlanejamentoGrupoMateriaId())) {
            throw new CicloConflitoException("O bloco já pertence a este ciclo");
        }
        item.setMateria(null);
        item.setPlanejamentoGrupoMateria(grupo.get());
        return true;
    }

    @Transactional
    public boolean excluirItem(Long cicloId, Long id) {
        Optional<CicloItem> item = cicloItemRepository.findByIdAndCicloId(id, cicloId);
        if (item.isEmpty()) return false;

        Ciclo ciclo = item.get().getCiclo();
        cicloItemRepository.delete(item.get());
        cicloItemRepository.flush();
        List<CicloItem> restantes = cicloItemRepository.findByCicloIdOrderByOrdemAsc(cicloId);
        reordenarInternamente(cicloId, restantes.stream().map(CicloItem::getId).toList());
        ciclo.marcarAtualizado();
        cicloRepository.save(ciclo);
        return true;
    }

    @Transactional
    public Optional<List<CicloItem>> reordenar(Long cicloId, CicloReordenacaoDTO dados) {
        Optional<Ciclo> ciclo = cicloRepository.findById(cicloId);
        if (ciclo.isEmpty()) return Optional.empty();

        List<CicloItem> atuais = cicloItemRepository.findByCicloIdOrderByOrdemAsc(cicloId);
        validarReordenacao(atuais, dados);
        List<Long> idsOrdenados = dados.getItens().stream()
                .sorted((a, b) -> a.getOrdem().compareTo(b.getOrdem()))
                .map(CicloReordenacaoDTO.Item::getId)
                .toList();
        reordenarInternamente(cicloId, idsOrdenados);
        ciclo.get().marcarAtualizado();
        cicloRepository.save(ciclo.get());
        return Optional.of(cicloItemRepository.findByCicloIdOrderByOrdemAsc(cicloId));
    }

    private void reordenarInternamente(Long cicloId, List<Long> idsOrdenados) {
        if (idsOrdenados.isEmpty()) return;
        Long usuarioId = usuarioAtual.id();
        cicloItemRepository.tornarOrdensTemporarias(cicloId, usuarioId);
        for (int indice = 0; indice < idsOrdenados.size(); indice++) {
            int atualizados = cicloItemRepository.atualizarOrdem(
                    cicloId, idsOrdenados.get(indice), indice + 1, usuarioId);
            if (atualizados != 1) {
                throw new CicloConflitoException("A sequência informada é inválida");
            }
        }
        entityManager.flush();
        entityManager.clear();
    }

    private void validarReordenacao(List<CicloItem> atuais, CicloReordenacaoDTO dados) {
        if (dados == null || dados.getItens() == null || dados.getItens().size() != atuais.size()) {
            throw new IllegalArgumentException("A sequência deve conter todos os itens do ciclo");
        }

        Set<Long> idsAtuais = atuais.stream().map(CicloItem::getId)
                .collect(java.util.stream.Collectors.toSet());
        Set<Long> idsInformados = new HashSet<>();
        Set<Integer> ordens = new HashSet<>();
        for (CicloReordenacaoDTO.Item item : dados.getItens()) {
            if (item == null || item.getId() == null || item.getOrdem() == null
                    || item.getOrdem() < 1 || item.getOrdem() > atuais.size()
                    || !idsInformados.add(item.getId()) || !ordens.add(item.getOrdem())) {
                throw new IllegalArgumentException("A sequência informada é inválida");
            }
        }
        if (!idsAtuais.equals(idsInformados)) {
            throw new IllegalArgumentException("A sequência contém itens de outro ciclo");
        }
    }

    private void preencherCiclo(Ciclo ciclo, Ciclo dados) {
        ciclo.setNome(dados.getNome().trim());
        ciclo.setAtivo(dados.getAtivo() == null ? true : dados.getAtivo());
        ciclo.setObservacoes(limparTexto(dados.getObservacoes()));
    }

    private Categoria resolverCategoria(Ciclo dados) {
        Long categoriaId = dados.getCategoria() == null
                ? null
                : dados.getCategoria().getId();
        return categoriaService.resolver(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException("Categoria inválida"));
    }

    private void atualizarCategoria(Ciclo ciclo, Ciclo dados) {
        if (dados.getCategoria() == null) return;

        Categoria categoria = resolverCategoria(dados);
        if (ciclo.getCategoria().getId().equals(categoria.getId())) return;
        if (cicloItemRepository.existsByCicloId(ciclo.getId())) {
            throw new CicloConflitoException(
                    "Não é possível alterar a categoria de um ciclo com itens");
        }
        ciclo.setCategoria(categoria);
    }

    private void preencherItem(CicloItem item, CicloItemDTO dados) {
        item.setOrdem(dados.getOrdem());
        item.setAtivo(dados.getAtivo() == null ? true : dados.getAtivo());
    }

    private String limparTexto(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
