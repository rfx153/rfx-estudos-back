ALTER TABLE public.tarefas_diarias
    ADD COLUMN categoria_fk integer,
    ADD COLUMN planejamento_grupo_materia_fk bigint;

UPDATE public.tarefas_diarias tarefa
SET categoria_fk = projeto.categoria_fk
FROM public.projetos projeto
WHERE tarefa.projeto_fk = projeto.id;

UPDATE public.tarefas_diarias tarefa
SET categoria_fk = categoria_unica.categoria_id
FROM (
    SELECT materia_id, min(categoria_id) AS categoria_id
    FROM public.materia_categorias
    GROUP BY materia_id
    HAVING count(*) = 1
) categoria_unica
WHERE tarefa.materia_fk = categoria_unica.materia_id
  AND tarefa.categoria_fk IS NULL;

WITH categorias_material AS (
    SELECT vinculo.material_fk, projeto.categoria_fk
    FROM public.projeto_materiais vinculo
    JOIN public.projetos projeto ON projeto.id = vinculo.projeto_fk

    UNION

    SELECT vinculo.material_fk, planejamento.categoria_fk
    FROM public.planejamento_materiais_estudo vinculo
    JOIN public.planejamento_materias materia_planejada
      ON materia_planejada.id = vinculo.planejamento_materia_fk
    JOIN public.planejamentos planejamento
      ON planejamento.id = materia_planejada.planejamento_fk

    UNION

    SELECT vinculo.material_fk, planejamento.categoria_fk
    FROM public.planejamento_materiais_estudo vinculo
    JOIN public.planejamento_grupo_assunto_itens item
      ON item.id = vinculo.planejamento_grupo_assunto_item_fk
    JOIN public.planejamento_grupos_assuntos grupo
      ON grupo.id = item.planejamento_grupo_assunto_fk
    JOIN public.planejamento_materias materia_planejada
      ON materia_planejada.id = grupo.planejamento_materia_fk
    JOIN public.planejamentos planejamento
      ON planejamento.id = materia_planejada.planejamento_fk
), categoria_unica_material AS (
    SELECT material_fk, min(categoria_fk) AS categoria_fk
    FROM categorias_material
    GROUP BY material_fk
    HAVING count(DISTINCT categoria_fk) = 1
)
UPDATE public.tarefas_diarias tarefa
SET categoria_fk = categoria_unica.categoria_fk
FROM categoria_unica_material categoria_unica
WHERE tarefa.material_fk = categoria_unica.material_fk
  AND tarefa.categoria_fk IS NULL;

UPDATE public.tarefas_diarias
SET categoria_fk = (
    SELECT id
    FROM public.categorias
    WHERE lower(btrim(nome)) = 'sem categoria'
    ORDER BY id
    LIMIT 1
)
WHERE categoria_fk IS NULL;

ALTER TABLE public.tarefas_diarias
    ALTER COLUMN categoria_fk SET NOT NULL,
    ADD CONSTRAINT fk_tarefas_diarias_categoria
        FOREIGN KEY (categoria_fk) REFERENCES public.categorias(id) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_tarefas_diarias_grupo_materia
        FOREIGN KEY (planejamento_grupo_materia_fk)
        REFERENCES public.planejamento_grupos_materias(id) ON DELETE RESTRICT,
    DROP CONSTRAINT ck_tarefas_diarias_destino,
    ADD CONSTRAINT ck_tarefas_diarias_destino
        CHECK (num_nonnulls(
            materia_fk,
            projeto_fk,
            material_fk,
            planejamento_grupo_materia_fk
        ) = 1);

CREATE INDEX idx_tarefas_diarias_categoria_data
    ON public.tarefas_diarias (categoria_fk, data, concluida, id);
CREATE INDEX idx_tarefas_diarias_grupo_materia
    ON public.tarefas_diarias (planejamento_grupo_materia_fk);
