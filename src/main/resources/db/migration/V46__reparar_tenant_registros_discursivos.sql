-- Repara instalações em que a V42 não chegou a corrigir os dados, ou em que
-- sua estrutura foi aplicada manualmente sem executar os UPDATEs. O Hibernate
-- 7 lança EntityFilterException ao encontrar uma associação cujo usuario_fk
-- difere do tenant atual.

-- Remove temporariamente as FKs compostas para permitir reparar pai e filhos
-- mesmo se uma instalação já tiver parte da V42 aplicada.
ALTER TABLE public.correcoes_discursivas
    DROP CONSTRAINT IF EXISTS fk_correcoes_discursivas_registro_usuario;

ALTER TABLE public.registros_discursivas
    DROP CONSTRAINT IF EXISTS fk_registros_discursivas_registro_usuario,
    DROP CONSTRAINT IF EXISTS fk_registros_discursivas_questao_usuario;

-- O registro discursivo é parte do registro e deve ter o mesmo tenant.
UPDATE public.registros_discursivas discursiva
SET usuario_fk = registro.usuario_fk
FROM public.registros registro
WHERE registro.id = discursiva.registro_fk
  AND discursiva.usuario_fk IS DISTINCT FROM registro.usuario_fk;

-- As correções também são partes da discursiva.
UPDATE public.correcoes_discursivas correcao
SET usuario_fk = discursiva.usuario_fk
FROM public.registros_discursivas discursiva
WHERE discursiva.id = correcao.registro_discursiva_fk
  AND correcao.usuario_fk IS DISTINCT FROM discursiva.usuario_fk;

-- A questão é opcional. Mantém o snapshot da resposta e remove somente um
-- vínculo que aponte para uma questão pertencente a outro usuário.
UPDATE public.registros_discursivas discursiva
SET questao_discursiva_fk = NULL
FROM public.questoes_discursivas questao
WHERE questao.id = discursiva.questao_discursiva_fk
  AND discursiva.usuario_fk IS DISTINCT FROM questao.usuario_fk;

CREATE UNIQUE INDEX IF NOT EXISTS uk_registros_id_usuario
    ON public.registros (id, usuario_fk);

CREATE UNIQUE INDEX IF NOT EXISTS uk_registros_discursivas_id_usuario
    ON public.registros_discursivas (id, usuario_fk);

CREATE UNIQUE INDEX IF NOT EXISTS uk_questoes_discursivas_id_usuario
    ON public.questoes_discursivas (id, usuario_fk);

-- Substitui também eventuais FKs antigas que validavam apenas o id.
ALTER TABLE public.correcoes_discursivas
    DROP CONSTRAINT IF EXISTS fk_correcoes_discursivas_registro;

ALTER TABLE public.registros_discursivas
    DROP CONSTRAINT IF EXISTS fk_registros_discursivas_registro,
    DROP CONSTRAINT IF EXISTS fk_registros_discursivas_questao;

ALTER TABLE public.registros_discursivas
    ADD CONSTRAINT fk_registros_discursivas_registro_usuario
        FOREIGN KEY (registro_fk, usuario_fk)
        REFERENCES public.registros (id, usuario_fk)
        ON DELETE CASCADE,
    ADD CONSTRAINT fk_registros_discursivas_questao_usuario
        FOREIGN KEY (questao_discursiva_fk, usuario_fk)
        REFERENCES public.questoes_discursivas (id, usuario_fk)
        ON DELETE SET NULL (questao_discursiva_fk);

ALTER TABLE public.correcoes_discursivas
    ADD CONSTRAINT fk_correcoes_discursivas_registro_usuario
        FOREIGN KEY (registro_discursiva_fk, usuario_fk)
        REFERENCES public.registros_discursivas (id, usuario_fk)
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
    ) OR EXISTS (
        SELECT 1
        FROM public.registros_discursivas discursiva
        JOIN public.questoes_discursivas questao
          ON questao.id = discursiva.questao_discursiva_fk
        WHERE discursiva.usuario_fk IS DISTINCT FROM questao.usuario_fk
    ) THEN
        RAISE EXCEPTION 'Ainda existem registros discursivos associados a outro usuario';
    END IF;
END
$$;

ANALYZE public.registros_discursivas;
ANALYZE public.correcoes_discursivas;
