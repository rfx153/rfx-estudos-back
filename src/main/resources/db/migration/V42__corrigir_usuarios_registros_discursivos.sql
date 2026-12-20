-- RegistroDiscursiva e CorrecaoDiscursiva são partes do registro, portanto
-- precisam pertencer ao mesmo usuário do respectivo pai. Divergências fazem o
-- Hibernate bloquear a associação pelo filtro multi-tenant.
UPDATE public.questoes_discursivas questao
SET usuario_fk = materia_planejada.usuario_fk
FROM public.planejamento_materias materia_planejada
WHERE materia_planejada.id = questao.planejamento_materia_fk
  AND questao.usuario_fk IS DISTINCT FROM materia_planejada.usuario_fk;

UPDATE public.registros_discursivas discursiva
SET usuario_fk = registro.usuario_fk
FROM public.registros registro
WHERE registro.id = discursiva.registro_fk
  AND discursiva.usuario_fk IS DISTINCT FROM registro.usuario_fk;

UPDATE public.correcoes_discursivas correcao
SET usuario_fk = discursiva.usuario_fk
FROM public.registros_discursivas discursiva
WHERE discursiva.id = correcao.registro_discursiva_fk
  AND correcao.usuario_fk IS DISTINCT FROM discursiva.usuario_fk;

-- A questão planejada é uma referência opcional. Se ela pertencer a outro
-- usuário, o snapshot do registro é preservado e apenas a referência inválida
-- é removida.
UPDATE public.registros_discursivas discursiva
SET questao_discursiva_fk = NULL
FROM public.questoes_discursivas questao
WHERE questao.id = discursiva.questao_discursiva_fk
  AND discursiva.usuario_fk IS DISTINCT FROM questao.usuario_fk;

CREATE UNIQUE INDEX uk_registros_id_usuario
    ON public.registros(id, usuario_fk);

CREATE UNIQUE INDEX uk_registros_discursivas_id_usuario
    ON public.registros_discursivas(id, usuario_fk);

ALTER TABLE public.registros_discursivas
    DROP CONSTRAINT fk_registros_discursivas_registro,
    ADD CONSTRAINT fk_registros_discursivas_registro_usuario
        FOREIGN KEY (registro_fk, usuario_fk)
        REFERENCES public.registros(id, usuario_fk)
        ON DELETE CASCADE;

ALTER TABLE public.correcoes_discursivas
    DROP CONSTRAINT fk_correcoes_discursivas_registro,
    ADD CONSTRAINT fk_correcoes_discursivas_registro_usuario
        FOREIGN KEY (registro_discursiva_fk, usuario_fk)
        REFERENCES public.registros_discursivas(id, usuario_fk)
        ON DELETE CASCADE;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM public.registros_discursivas discursiva
        JOIN public.registros registro ON registro.id = discursiva.registro_fk
        WHERE discursiva.usuario_fk IS DISTINCT FROM registro.usuario_fk
    ) OR EXISTS (
        SELECT 1
        FROM public.correcoes_discursivas correcao
        JOIN public.registros_discursivas discursiva
          ON discursiva.id = correcao.registro_discursiva_fk
        WHERE correcao.usuario_fk IS DISTINCT FROM discursiva.usuario_fk
    ) THEN
        RAISE EXCEPTION 'Ainda existem registros discursivos associados a outro usuario';
    END IF;
END
$$;
