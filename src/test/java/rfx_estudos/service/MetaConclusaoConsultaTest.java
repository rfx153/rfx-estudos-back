package rfx_estudos.service;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.test.util.ReflectionTestUtils;

import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.MetaConclusaoVinculo;
import rfx_estudos.dto.MetaConclusaoDTO;
import org.junit.jupiter.api.Test;
import rfx_estudos.repository.MetaConclusaoRepository;
import rfx_estudos.security.UsuarioAtual;

class MetaConclusaoConsultaTest {
    private static StandardServiceRegistry registry;
    private static SessionFactoryImplementor factory;

    @BeforeAll
    static void carregarMapeamentoSemConectarAoBanco() throws ClassNotFoundException {
        registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.boot.allow_jdbc_metadata_access", false)
                .applySetting("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
                .applySetting("hibernate.hbm2ddl.auto", "none")
                .applySetting("hibernate.connection.provider_class",
                        "org.hibernate.engine.jdbc.connections.internal.UserSuppliedConnectionProviderImpl")
                .build();
        MetadataSources sources = new MetadataSources(registry);
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(Entity.class));
        for (var classe : scanner.findCandidateComponents("rfx_estudos.domain")) {
            sources.addAnnotatedClass(Class.forName(classe.getBeanClassName()));
        }
        factory = (SessionFactoryImplementor) sources.buildMetadata().buildSessionFactory();
    }

    @AfterAll
    static void fecharMapeamento() {
        if (factory != null) factory.close();
        if (registry != null) StandardServiceRegistryBuilder.destroy(registry);
    }

    @ParameterizedTest
    @EnumSource(value = MetaConclusaoVinculo.class, names = "SEM_VINCULO", mode = EnumSource.Mode.EXCLUDE)
    @SuppressWarnings("unchecked")
    void validaConsultasDeVinculosContraOsMapeamentosReais(MetaConclusaoVinculo tipo) {
        Categoria categoria = new Categoria();
        categoria.setId(3L);
        categoria.setNome("Pesquisa");
        ReflectionTestUtils.setField(categoria, "usuarioId", 7L);
        CategoriaService categorias = mock(CategoriaService.class);
        when(categorias.resolver(3L)).thenReturn(Optional.of(categoria));
        UsuarioAtual usuario = mock(UsuarioAtual.class);
        when(usuario.id()).thenReturn(7L);
        EntityManager entityManager = mock(EntityManager.class);
        TypedQuery query = mock(TypedQuery.class);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());
        when(entityManager.createQuery(anyString(), any(Class.class))).thenAnswer(invocacao -> {
            factory.getQueryEngine().getHqlTranslator().translate(invocacao.getArgument(0), invocacao.getArgument(1));
            return query;
        });
        MetaConclusaoService service = new MetaConclusaoService(
                mock(MetaConclusaoRepository.class), categorias, usuario, new MetaConclusaoVinculosService(entityManager, usuario));

        service.listarOpcoes(tipo, 3L);
        categoria.setNome("SEM CATEGORIA");
        service.listarOpcoes(tipo, 3L);

        verify(query, times(2)).setParameter("usuarioId", 7L);
        verify(query, times(2)).setParameter("categoriaId", 3L);

        if (List.of(MetaConclusaoVinculo.MATERIA_PLANEJAMENTO, MetaConclusaoVinculo.ASSUNTO_PLANEJAMENTO,
                MetaConclusaoVinculo.MATERIAL_PLANEJAMENTO, MetaConclusaoVinculo.ETAPA_MATERIAL_PLANEJAMENTO,
                MetaConclusaoVinculo.ITEM_MATERIAL, MetaConclusaoVinculo.ETAPA_PROJETO).contains(tipo)) {
            new MetaConclusaoVinculosService(entityManager, usuario).consultar(tipo, categoria, false, null, 42L);
            verify(query).setParameter("contextoId", 42L);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void validaConsultasDePrazosComUsuarioECategoria() {
        EntityManager entityManager = mock(EntityManager.class);
        TypedQuery<Object[]> query = mock(TypedQuery.class);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());
        when(entityManager.createQuery(anyString(), eq(Object[].class))).thenAnswer(invocacao -> {
            factory.getQueryEngine().getHqlTranslator().translate(invocacao.getArgument(0), Object[].class);
            return query;
        });
        UsuarioAtual usuario = mock(UsuarioAtual.class);
        when(usuario.id()).thenReturn(7L);
        var metas = mock(MetaConclusaoService.class);
        when(metas.listar(3L)).thenReturn(List.of());
        new MetaConclusaoPrazosService(entityManager, usuario, metas,
                new MetaConclusaoVinculosService(entityManager, usuario)).listar(3L);
        verify(query, times(10)).setParameter("usuarioId", 7L);
        verify(query, times(10)).setParameter("categoriaId", 3L);
    }
}
