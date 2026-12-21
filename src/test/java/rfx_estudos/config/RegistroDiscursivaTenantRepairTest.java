package rfx_estudos.config;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;

class RegistroDiscursivaTenantRepairTest {

    @Test
    void deveRepararEValidarTodasAsAssociacoes() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.update(anyString())).thenReturn(1);
        when(jdbcTemplate.queryForObject(anyString(), org.mockito.ArgumentMatchers.eq(Long.class)))
                .thenReturn(0L);

        new RegistroDiscursivaTenantRepair(jdbcTemplate)
                .run(mock(ApplicationArguments.class));

        verify(jdbcTemplate, times(3)).update(anyString());
        verify(jdbcTemplate).queryForObject(
                anyString(), org.mockito.ArgumentMatchers.eq(Long.class));
    }

    @Test
    void deveImpedirInicializacaoSeAindaExistirDivergencia() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject(anyString(), org.mockito.ArgumentMatchers.eq(Long.class)))
                .thenReturn(1L);

        RegistroDiscursivaTenantRepair repair = new RegistroDiscursivaTenantRepair(jdbcTemplate);

        assertThatThrownBy(() -> repair.run(mock(ApplicationArguments.class)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("divergencias restantes: 1");
    }
}
