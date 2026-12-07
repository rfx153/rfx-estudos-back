package rfx_estudos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import rfx_estudos.domain.CorrecaoDiscursiva;
import rfx_estudos.dto.CorrecaoDiscursivaResumoDTO;

public interface CorrecaoDiscursivaRepository extends JpaRepository<CorrecaoDiscursiva, Long> {

    @Query("""
            select new rfx_estudos.dto.CorrecaoDiscursivaResumoDTO(
                correcao.id,
                questao.id,
                registro.id,
                registro.dataEstudo,
                correcao.notaObtida,
                correcao.notaMaxima,
                correcao.nomeCorretor,
                correcao.feedback,
                correcao.ordem)
            from CorrecaoDiscursiva correcao
            join correcao.registroDiscursiva discursiva
            join discursiva.registro registro
            join discursiva.questaoDiscursiva questao
            where questao.planejamentoMateria.planejamento.id = :planejamentoId
            order by registro.dataEstudo desc, registro.id desc, correcao.ordem asc
            """)
    List<CorrecaoDiscursivaResumoDTO> buscarPorPlanejamento(
            @Param("planejamentoId") Long planejamentoId);
}
