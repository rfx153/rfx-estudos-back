package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Categoria;
import rfx_estudos.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock private CategoriaRepository categoriaRepository;

    @InjectMocks private CategoriaService service;

    @Test
    void deveResolverCategoriaOmitidaComoSemCategoria() {
        Categoria semCategoria = new Categoria();
        semCategoria.setId(5L);
        semCategoria.setNome("SEM CATEGORIA");
        when(categoriaRepository.findByNomeIgnoreCaseAndAtivoTrue("SEM CATEGORIA"))
                .thenReturn(Optional.of(semCategoria));

        assertThat(service.resolver(null)).contains(semCategoria);

        verify(categoriaRepository).findByNomeIgnoreCaseAndAtivoTrue("SEM CATEGORIA");
    }

    @Test
    void naoDeveResolverCategoriaDesativada() {
        when(categoriaRepository.findByIdAndAtivoTrue(8L)).thenReturn(Optional.empty());

        assertThat(service.resolver(8L)).isEmpty();

        verify(categoriaRepository).findByIdAndAtivoTrue(8L);
    }
}
