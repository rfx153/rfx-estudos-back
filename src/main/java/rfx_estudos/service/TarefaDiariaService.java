package rfx_estudos.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.PlanejamentoGrupoMateria;
import rfx_estudos.domain.Projeto;
import rfx_estudos.domain.Registro;
import rfx_estudos.domain.TarefaDiaria;
import rfx_estudos.domain.TarefaDiariaTipo;
import rfx_estudos.dto.TarefaDiariaBlocoOpcaoDTO;
import rfx_estudos.dto.TarefaDiariaCategoriaDTO;
import rfx_estudos.dto.TarefaDiariaConclusaoDTO;
import rfx_estudos.dto.TarefaDiariaDTO;
import rfx_estudos.dto.TarefaDiariaRequestDTO;
import rfx_estudos.dto.TarefasDiariasResumoDTO;
import rfx_estudos.repository.CategoriaRepository;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.repository.PlanejamentoGrupoMateriaRepository;
import rfx_estudos.repository.ProjetoRepository;
import rfx_estudos.repository.TarefaDiariaRepository;

@Service
public class TarefaDiariaService {

    private final TarefaDiariaRepository tarefaRepository;
    private final MateriaRepository materiaRepository;
    private final ProjetoRepository projetoRepository;
    private final MaterialRepository materialRepository;
    private final CategoriaRepository categoriaRepository;
    private final PlanejamentoGrupoMateriaRepository grupoMateriaRepository;

    public TarefaDiariaService(
            TarefaDiariaRepository tarefaRepository,
            MateriaRepository materiaRepository,
            ProjetoRepository projetoRepository,
            MaterialRepository materialRepository,
            CategoriaRepository categoriaRepository,
            PlanejamentoGrupoMateriaRepository grupoMateriaRepository) {
        this.tarefaRepository = tarefaRepository;
        this.materiaRepository = materiaRepository;
        this.projetoRepository = projetoRepository;
        this.materialRepository = materialRepository;
        this.categoriaRepository = categoriaRepository;
        this.grupoMateriaRepository = grupoMateriaRepository;
    }

    @Transactional(readOnly = true)
    public TarefasDiariasResumoDTO resumir(LocalDate data, Long categoriaId) {
        if (data == null) throw new IllegalArgumentException("A data é obrigatória");

        List<TarefaDiariaDTO> tarefas = tarefaRepository.listarPorData(data, categoriaId).stream()
                .map(this::paraDTO)
                .toList();
        long concluidas = tarefas.stream()
                .filter(tarefa -> Boolean.TRUE.equals(tarefa.concluida()))
                .count();
        return new TarefasDiariasResumoDTO(
                data,
                tarefas.size(),
                concluidas,
                tarefas.size() - concluidas,
                tarefas);
    }

    @Transactional(readOnly = true)
    public List<TarefaDiariaBlocoOpcaoDTO> listarBlocos(Long categoriaId) {
        return grupoMateriaRepository.listarOpcoesTarefas(categoriaId);
    }

    @Transactional
    public TarefaDiariaDTO criar(TarefaDiariaRequestDTO dados) {
        Categoria categoria = validar(dados);
        TarefaDiaria tarefa = new TarefaDiaria();
        tarefa.setCategoria(categoria);
        tarefa.setData(dados.getData());
        tarefa.setHorarioPrevisto(dados.getHorarioPrevisto());
        tarefa.setConcluida(false);
        aplicarDestino(tarefa, dados, categoria);
        return paraDTO(tarefaRepository.save(tarefa));
    }

    @Transactional
    public Optional<TarefaDiariaDTO> atualizar(Long id, TarefaDiariaRequestDTO dados) {
        Categoria categoria = validar(dados);
        return tarefaRepository.buscarDetalhada(id).map(tarefa -> {
            tarefa.setCategoria(categoria);
            tarefa.setData(dados.getData());
            tarefa.setHorarioPrevisto(dados.getHorarioPrevisto());
            aplicarDestino(tarefa, dados, categoria);
            return paraDTO(tarefaRepository.save(tarefa));
        });
    }

    @Transactional
    public Optional<TarefaDiariaDTO> atualizarConclusao(
            Long id,
            TarefaDiariaConclusaoDTO dados) {
        if (dados == null || dados.getConcluida() == null) {
            throw new IllegalArgumentException("A conclusão é obrigatória");
        }
        return tarefaRepository.buscarDetalhada(id).map(tarefa -> {
            tarefa.setConcluida(dados.getConcluida());
            return paraDTO(tarefaRepository.save(tarefa));
        });
    }

    @Transactional
    public boolean excluir(Long id) {
        return tarefaRepository.findById(id).map(tarefa -> {
            tarefaRepository.delete(tarefa);
            return true;
        }).orElse(false);
    }

    @Transactional
    public int concluirPorRegistro(Registro registro) {
        if (registro == null || registro.getDataEstudo() == null
                || registro.getCategoria() == null) return 0;
        Long materiaId = registro.getMateria() == null ? null : registro.getMateria().getId();
        Long projetoId = registro.getProjeto() == null ? null : registro.getProjeto().getId();
        Long materialId = registro.getMaterial() == null ? null : registro.getMaterial().getId();
        Long grupoMateriaId = grupoMateriaId(registro);
        if (materiaId == null && projetoId == null
                && materialId == null && grupoMateriaId == null) return 0;
        return tarefaRepository.concluirCorrespondentes(
                registro.getDataEstudo(),
                registro.getCategoria().getId(),
                materiaId,
                projetoId,
                materialId,
                grupoMateriaId);
    }

    private Categoria validar(TarefaDiariaRequestDTO dados) {
        if (dados == null || dados.getData() == null || dados.getTipo() == null) {
            throw new IllegalArgumentException("Data e tipo são obrigatórios");
        }
        if (dados.getTipo() == TarefaDiariaTipo.AVULSA) {
            if (normalizarTitulo(dados.getTitulo()) == null) {
                throw new IllegalArgumentException("O título da tarefa avulsa é obrigatório");
            }
            return null;
        }
        if (dados.getCategoriaId() == null || dados.getEntidadeId() == null) {
            if (dados.getCategoriaId() == null) {
                throw new IllegalArgumentException("A categoria da tarefa é obrigatória");
            }
            throw new IllegalArgumentException("A entidade da tarefa é obrigatória");
        }
        return categoriaRepository.findByIdAndAtivoTrue(dados.getCategoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Categoria não encontrada ou inativa"));
    }

    private void aplicarDestino(
            TarefaDiaria tarefa,
            TarefaDiariaRequestDTO dados,
            Categoria categoria) {
        tarefa.setMateria(null);
        tarefa.setProjeto(null);
        tarefa.setMaterial(null);
        tarefa.setPlanejamentoGrupoMateria(null);
        tarefa.setTitulo(null);
        switch (dados.getTipo()) {
            case MATERIA -> tarefa.setMateria(resolverMateria(dados.getEntidadeId(), categoria));
            case PROJETO -> tarefa.setProjeto(resolverProjeto(dados.getEntidadeId(), categoria));
            case MATERIAL -> tarefa.setMaterial(materialRepository
                    .findByIdAndAtivoTrue(dados.getEntidadeId())
                    .orElseThrow(() -> new IllegalArgumentException("Material não encontrado ou inativo")));
            case BLOCO_MATERIAS -> tarefa.setPlanejamentoGrupoMateria(
                    resolverGrupoMateria(dados.getEntidadeId(), categoria));
            case AVULSA -> tarefa.setTitulo(normalizarTitulo(dados.getTitulo()));
        }
    }

    private String normalizarTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) return null;
        String normalizado = titulo.trim();
        if (normalizado.length() > 180) {
            throw new IllegalArgumentException("O título deve ter no máximo 180 caracteres");
        }
        return normalizado;
    }

    private Materia resolverMateria(Long materiaId, Categoria categoria) {
        Materia materia = materiaRepository.findByIdAndAtivoTrue(materiaId)
                .orElseThrow(() -> new IllegalArgumentException("Matéria não encontrada ou inativa"));
        boolean pertenceCategoria = materia.getCategorias().stream()
                .anyMatch(item -> item.getId().equals(categoria.getId()));
        boolean semCategoria = materia.getCategorias().isEmpty()
                && CategoriaService.CATEGORIA_SEM_CATEGORIA.equalsIgnoreCase(categoria.getNome());
        if (!pertenceCategoria && !semCategoria) {
            throw new IllegalArgumentException("A matéria não pertence à categoria informada");
        }
        return materia;
    }

    private Projeto resolverProjeto(Long projetoId, Categoria categoria) {
        Projeto projeto = projetoRepository.findById(projetoId)
                .orElseThrow(() -> new IllegalArgumentException("Projeto não encontrado"));
        if (!projeto.getCategoria().getId().equals(categoria.getId())) {
            throw new IllegalArgumentException("O projeto não pertence à categoria informada");
        }
        return projeto;
    }

    private PlanejamentoGrupoMateria resolverGrupoMateria(Long grupoId, Categoria categoria) {
        PlanejamentoGrupoMateria grupo = grupoMateriaRepository
                .findByIdAndPlanejamentoAtivoTrue(grupoId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Bloco de matérias não encontrado ou inativo"));
        if (!grupo.getPlanejamento().getCategoria().getId().equals(categoria.getId())) {
            throw new IllegalArgumentException("O bloco não pertence à categoria informada");
        }
        return grupo;
    }

    private Long grupoMateriaId(Registro registro) {
        if (registro.getPlanejamentoMateria() == null
                || registro.getPlanejamentoMateria().getPlanejamentoGrupoMateria() == null) {
            return null;
        }
        return registro.getPlanejamentoMateria().getPlanejamentoGrupoMateria().getId();
    }

    private TarefaDiariaDTO paraDTO(TarefaDiaria tarefa) {
        TarefaDiariaTipo tipo;
        Long entidadeId;
        String nome;
        String contexto = null;
        if (tarefa.getMateria() != null) {
            tipo = TarefaDiariaTipo.MATERIA;
            entidadeId = tarefa.getMateria().getId();
            nome = tarefa.getMateria().getNome();
        } else if (tarefa.getProjeto() != null) {
            tipo = TarefaDiariaTipo.PROJETO;
            entidadeId = tarefa.getProjeto().getId();
            nome = tarefa.getProjeto().getNome();
        } else if (tarefa.getMaterial() != null) {
            tipo = TarefaDiariaTipo.MATERIAL;
            entidadeId = tarefa.getMaterial().getId();
            nome = tarefa.getMaterial().getNome();
        } else if (tarefa.getPlanejamentoGrupoMateria() != null) {
            tipo = TarefaDiariaTipo.BLOCO_MATERIAS;
            entidadeId = tarefa.getPlanejamentoGrupoMateria().getId();
            nome = tarefa.getPlanejamentoGrupoMateria().getNome();
            contexto = tarefa.getPlanejamentoGrupoMateria().getPlanejamento().getNome();
        } else {
            tipo = TarefaDiariaTipo.AVULSA;
            entidadeId = null;
            nome = tarefa.getTitulo();
        }
        Categoria categoria = tarefa.getCategoria();
        return new TarefaDiariaDTO(
                tarefa.getId(), tarefa.getData(), tarefa.getHorarioPrevisto(),
                tarefa.getConcluida(),
                tipo, entidadeId, nome, contexto,
                categoria == null ? null : new TarefaDiariaCategoriaDTO(
                        categoria.getId(), categoria.getNome(), categoria.getCor()));
    }
}
