package rfx_estudos.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Proteção de inicialização para instalações que executaram a estrutura
 * multiusuário sem aplicar os reparos de dados da V42/V46.
 *
 * A migration continua sendo a fonte da estrutura e das constraints. Este
 * reparo idempotente garante que dados legados não derrubem todas as consultas
 * de ciclos e projetos caso o Flyway tenha sido desabilitado no provedor.
 */
@Component
public class RegistroDiscursivaTenantRepair implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(RegistroDiscursivaTenantRepair.class);

    private final JdbcTemplate jdbcTemplate;

    public RegistroDiscursivaTenantRepair(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int discursivas = jdbcTemplate.update("""
                UPDATE registros_discursivas discursiva
                   SET usuario_fk = registro.usuario_fk
                  FROM registros registro
                 WHERE registro.id = discursiva.registro_fk
                   AND discursiva.usuario_fk IS DISTINCT FROM registro.usuario_fk
                """);

        int correcoes = jdbcTemplate.update("""
                UPDATE correcoes_discursivas correcao
                   SET usuario_fk = discursiva.usuario_fk
                  FROM registros_discursivas discursiva
                 WHERE discursiva.id = correcao.registro_discursiva_fk
                   AND correcao.usuario_fk IS DISTINCT FROM discursiva.usuario_fk
                """);

        int questoes = jdbcTemplate.update("""
                UPDATE registros_discursivas discursiva
                   SET questao_discursiva_fk = NULL
                  FROM questoes_discursivas questao
                 WHERE questao.id = discursiva.questao_discursiva_fk
                   AND discursiva.usuario_fk IS DISTINCT FROM questao.usuario_fk
                """);

        Long divergencias = jdbcTemplate.queryForObject("""
                SELECT
                    (SELECT count(*)
                       FROM registros_discursivas discursiva
                       JOIN registros registro ON registro.id = discursiva.registro_fk
                      WHERE discursiva.usuario_fk IS DISTINCT FROM registro.usuario_fk)
                  + (SELECT count(*)
                       FROM correcoes_discursivas correcao
                       JOIN registros_discursivas discursiva
                         ON discursiva.id = correcao.registro_discursiva_fk
                      WHERE correcao.usuario_fk IS DISTINCT FROM discursiva.usuario_fk)
                  + (SELECT count(*)
                       FROM registros_discursivas discursiva
                       JOIN questoes_discursivas questao
                         ON questao.id = discursiva.questao_discursiva_fk
                      WHERE discursiva.usuario_fk IS DISTINCT FROM questao.usuario_fk)
                """, Long.class);

        if (divergencias == null || divergencias != 0) {
            throw new IllegalStateException(
                    "Falha ao reparar tenants dos registros discursivos; divergencias restantes: "
                            + divergencias);
        }

        if (discursivas + correcoes + questoes > 0) {
            LOG.warn(
                    "Reparo de tenant aplicado: {} registros discursivos, {} correcoes e {} referencias de questao",
                    discursivas, correcoes, questoes);
        }
    }
}
