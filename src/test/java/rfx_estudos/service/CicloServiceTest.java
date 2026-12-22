package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityManager;
import rfx_estudos.domain.Ciclo;
import rfx_estudos.domain.CicloItem;
import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.Registro;
import rfx_estudos.dto.CicloItemDTO;
import rfx_estudos.repository.CicloItemRepository;
import rfx_estudos.repository.CicloRepository;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.repository.PlanejamentoGrupoMateriaRepository;
import rfx_estudos.security.UsuarioAtual;

@ExtendWith(MockitoExtension.class)
class CicloServiceTest {

    @Mock private CicloRepository cicloRepository;
    @Mock private CicloItemRepository cicloItemRepository;
    @Mock private MateriaRepository materiaRepository;
    @Mock private PlanejamentoGrupoMateriaRepository planejamentoGrupoMateriaRepository;
    @Mock private CategoriaService categoriaService;
    @Mock private EntityManager entityManager;
    @Mock private UsuarioAtual usuarioAtual;

    @InjectMocks private CicloService service;

    @Test
    void devePermitirAdicionarMateriaQueJaExisteNoCiclo() {
        Ciclo ciclo = new Ciclo();
        ciclo.setId(1L);
        ciclo.setCategoria(categoria(1L, "CONCURSO"));
        Materia materia = new Materia();
        materia.setId(2L);
        CicloItemDTO dados = new CicloItemDTO();
        dados.setMateriaId(2L);
        dados.setOrdem(3);

        when(cicloRepository.findById(1L)).thenReturn(Optional.of(ciclo));
        when(materiaRepository.findByIdAndAtivoTrue(2L)).thenReturn(Optional.of(materia));
        when(materiaRepository.existsByIdAndCategoriasId(2L, 1L)).thenReturn(true);
        lenient().when(cicloItemRepository.existsByCicloIdAndMateriaId(1L, 2L)).thenReturn(true);
        when(cicloItemRepository.save(any(CicloItem.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        CicloItem item = service.adicionarItem(1L, dados).orElseThrow();

        assertThat(item.getCiclo()).isSameAs(ciclo);
        assertThat(item.getMateria()).isSameAs(materia);
        assertThat(item.getOrdem()).isEqualTo(3);
        verify(cicloItemRepository, never()).existsByCicloIdAndMateriaId(1L, 2L);
        verify(cicloItemRepository).save(item);
    }

    @Test
    void deveListarSomenteCiclosDaCategoriaInformada() {
        Ciclo cicloBase = new Ciclo();
        cicloBase.setId(3L);
        when(cicloRepository.findByCategoriaIdOrderByNomeAsc(3L))
                .thenReturn(List.of(cicloBase));

        assertThat(service.listarTodos(3L)).containsExactly(cicloBase);

        verify(cicloRepository).findByCategoriaIdOrderByNomeAsc(3L);
        verify(cicloRepository, never()).findAllByOrderByNomeAsc();
    }

    @Test
    void deveCriarCicloNaCategoriaInformada() {
        Categoria base = categoria(3L, "BASE");
        Ciclo dados = new Ciclo();
        dados.setNome("Fundamentos");
        dados.setCategoria(base);
        when(categoriaService.resolver(3L)).thenReturn(Optional.of(base));
        when(cicloRepository.save(any(Ciclo.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        Ciclo criado = service.criar(dados);

        assertThat(criado.getCategoria()).isSameAs(base);
        assertThat(criado.getNome()).isEqualTo("Fundamentos");
    }

    @Test
    void naoDeveAdicionarMateriaDeOutraCategoria() {
        Ciclo ciclo = new Ciclo();
        ciclo.setId(1L);
        ciclo.setCategoria(categoria(3L, "BASE"));
        Materia materia = new Materia();
        materia.setId(2L);
        CicloItemDTO dados = new CicloItemDTO();
        dados.setMateriaId(2L);
        dados.setOrdem(1);
        when(cicloRepository.findById(1L)).thenReturn(Optional.of(ciclo));
        when(materiaRepository.findByIdAndAtivoTrue(2L)).thenReturn(Optional.of(materia));
        when(materiaRepository.existsByIdAndCategoriasId(2L, 3L)).thenReturn(false);

        assertThatThrownBy(() -> service.adicionarItem(1L, dados))
                .isInstanceOf(CicloConflitoException.class)
                .hasMessage("A matéria não pertence à categoria do ciclo");

        verify(cicloItemRepository, never()).save(any(CicloItem.class));
    }

    @Test
    void deveConcluirItemManualmente() {
        Ciclo ciclo = new Ciclo();
        ciclo.setId(1L);
        CicloItem item = new CicloItem();
        item.setId(2L);
        item.setCiclo(ciclo);
        when(cicloItemRepository.findByIdAndCicloId(2L, 1L)).thenReturn(Optional.of(item));

        CicloItem concluido = service.concluirItemManualmente(1L, 2L).orElseThrow();

        assertThat(concluido.getConcluidoEm()).isNotNull();
        assertThat(concluido.getRegistroConclusao()).isNull();
        verify(cicloItemRepository).saveAndFlush(item);
        verify(cicloRepository).save(ciclo);
    }

    @Test
    void deveDesmarcarItemSemExcluirRegistroDeEstudo() {
        Ciclo ciclo = new Ciclo();
        ciclo.setId(1L);
        CicloItem item = new CicloItem();
        item.setId(2L);
        item.setCiclo(ciclo);
        item.setConcluidoEm(LocalDateTime.now());
        when(cicloItemRepository.findByIdAndCicloId(2L, 1L)).thenReturn(Optional.of(item));

        CicloItem desmarcado = service.desmarcarItem(1L, 2L).orElseThrow();

        assertThat(desmarcado.getConcluidoEm()).isNull();
        assertThat(desmarcado.getRegistroConclusao()).isNull();
        verify(cicloItemRepository).saveAndFlush(item);
        verify(cicloRepository).save(ciclo);
    }

    @Test
    void deveReiniciarCicloELerRespostaPeloMesmoDtoDaListagem() {
        Ciclo ciclo = new Ciclo();
        ciclo.setId(1L);
        CicloItem itemComRegistro = new CicloItem();
        itemComRegistro.setId(2L);
        itemComRegistro.setCiclo(ciclo);
        itemComRegistro.setRegistroConclusao(new Registro());
        itemComRegistro.setConcluidoEm(LocalDateTime.now());
        CicloItem itemManual = new CicloItem();
        itemManual.setId(3L);
        itemManual.setCiclo(ciclo);
        itemManual.setConcluidoEm(LocalDateTime.now());

        when(cicloRepository.findById(1L)).thenReturn(Optional.of(ciclo));
        when(cicloItemRepository.findByCicloIdOrderByOrdemAsc(1L))
                .thenReturn(List.of(itemComRegistro, itemManual));
        when(usuarioAtual.id()).thenReturn(9L);
        when(cicloItemRepository.listarItensParaLeitura(1L, 9L)).thenReturn(List.of());

        List<?> itensReiniciados = service.reiniciar(1L).orElseThrow();

        assertThat(itensReiniciados).isEmpty();
        assertThat(itemComRegistro.getRegistroConclusao()).isNull();
        assertThat(itemComRegistro.getConcluidoEm()).isNull();
        assertThat(itemManual.getConcluidoEm()).isNull();
        verify(cicloItemRepository).saveAllAndFlush(List.of(itemComRegistro, itemManual));
        verify(cicloItemRepository).listarItensParaLeitura(1L, 9L);
        verify(cicloRepository).save(ciclo);
    }

    private Categoria categoria(Long id, String nome) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome(nome);
        return categoria;
    }
}
