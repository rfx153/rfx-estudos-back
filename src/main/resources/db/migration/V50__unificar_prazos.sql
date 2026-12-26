-- Um único prazo pode ser compartilhado pelo item e por suas metas.
CREATE TABLE prazos (
    id BIGSERIAL PRIMARY KEY,
    usuario_fk BIGINT NOT NULL REFERENCES usuarios(id),
    data_prevista DATE,
    UNIQUE (id, usuario_fk)
);
CREATE INDEX idx_prazos_usuario_data ON prazos (usuario_fk, data_prevista);

-- Guarda as datas originais das metas para auditoria de conflitos da migração.
CREATE TABLE prazos_migracao_v50 (
    meta_id BIGINT PRIMARY KEY,
    usuario_fk BIGINT NOT NULL REFERENCES usuarios(id),
    data_limite_anterior DATE,
    data_origem_anterior DATE
);
CREATE TEMP TABLE mapa_prazos_v50 (tipo TEXT NOT NULL, origem_id BIGINT NOT NULL, prazo_id BIGINT NOT NULL, PRIMARY KEY(tipo, origem_id)) ON COMMIT DROP;

ALTER TABLE planejamentos ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamentos', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamentos;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_fim_prevista
  FROM planejamentos origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamentos' AND mapa.origem_id = origem.id;
UPDATE planejamentos origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'planejamentos' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_materias ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_materias', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_materias;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_finalizar_prevista
  FROM planejamento_materias origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_materias' AND mapa.origem_id = origem.id;
UPDATE planejamento_materias origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'planejamento_materias' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_grupos_materias ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_grupos_materias', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_grupos_materias;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_prevista
  FROM planejamento_grupos_materias origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_grupos_materias' AND mapa.origem_id = origem.id;
UPDATE planejamento_grupos_materias origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'planejamento_grupos_materias' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_grupos_assuntos ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_grupos_assuntos', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_grupos_assuntos;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_prevista
  FROM planejamento_grupos_assuntos origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_grupos_assuntos' AND mapa.origem_id = origem.id;
UPDATE planejamento_grupos_assuntos origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'planejamento_grupos_assuntos' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_grupo_assunto_itens ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_grupo_assunto_itens', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_grupo_assunto_itens;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_prevista
  FROM planejamento_grupo_assunto_itens origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_grupo_assunto_itens' AND mapa.origem_id = origem.id;
UPDATE planejamento_grupo_assunto_itens origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'planejamento_grupo_assunto_itens' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_item_etapas ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_item_etapas', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_item_etapas;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_prevista
  FROM planejamento_item_etapas origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_item_etapas' AND mapa.origem_id = origem.id;
UPDATE planejamento_item_etapas origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'planejamento_item_etapas' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_etapas ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_etapas', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_etapas;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_fim
  FROM planejamento_etapas origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_etapas' AND mapa.origem_id = origem.id;
UPDATE planejamento_etapas origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'planejamento_etapas' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_tarefas ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_tarefas', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_tarefas;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_fim
  FROM planejamento_tarefas origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_tarefas' AND mapa.origem_id = origem.id;
UPDATE planejamento_tarefas origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'planejamento_tarefas' AND mapa.origem_id = origem.id;

ALTER TABLE projetos ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'projetos', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM projetos;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_fim
  FROM projetos origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'projetos' AND mapa.origem_id = origem.id;
UPDATE projetos origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'projetos' AND mapa.origem_id = origem.id;

ALTER TABLE projeto_etapas ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'projeto_etapas', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM projeto_etapas;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_fim
  FROM projeto_etapas origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'projeto_etapas' AND mapa.origem_id = origem.id;
UPDATE projeto_etapas origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'projeto_etapas' AND mapa.origem_id = origem.id;

ALTER TABLE projeto_tarefas ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'projeto_tarefas', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM projeto_tarefas;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, origem.data_fim
  FROM projeto_tarefas origem JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'projeto_tarefas' AND mapa.origem_id = origem.id;
UPDATE projeto_tarefas origem SET prazo_fk = mapa.prazo_id
  FROM mapa_prazos_v50 mapa WHERE mapa.tipo = 'projeto_tarefas' AND mapa.origem_id = origem.id;

ALTER TABLE materias ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'materias', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM materias;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, NULL FROM materias origem
JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'materias' AND mapa.origem_id = origem.id;
UPDATE materias origem SET prazo_fk = mapa.prazo_id FROM mapa_prazos_v50 mapa
WHERE mapa.tipo = 'materias' AND mapa.origem_id = origem.id;

ALTER TABLE assuntos ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'assuntos', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM assuntos;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, NULL FROM assuntos origem
JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'assuntos' AND mapa.origem_id = origem.id;
UPDATE assuntos origem SET prazo_fk = mapa.prazo_id FROM mapa_prazos_v50 mapa
WHERE mapa.tipo = 'assuntos' AND mapa.origem_id = origem.id;

ALTER TABLE materiais ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'materiais', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM materiais;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, NULL FROM materiais origem
JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'materiais' AND mapa.origem_id = origem.id;
UPDATE materiais origem SET prazo_fk = mapa.prazo_id FROM mapa_prazos_v50 mapa
WHERE mapa.tipo = 'materiais' AND mapa.origem_id = origem.id;

ALTER TABLE material_itens ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'material_itens', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM material_itens;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, NULL FROM material_itens origem
JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'material_itens' AND mapa.origem_id = origem.id;
UPDATE material_itens origem SET prazo_fk = mapa.prazo_id FROM mapa_prazos_v50 mapa
WHERE mapa.tipo = 'material_itens' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_materiais_estudo ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_materiais_estudo', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_materiais_estudo;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, NULL FROM planejamento_materiais_estudo origem
JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_materiais_estudo' AND mapa.origem_id = origem.id;
UPDATE planejamento_materiais_estudo origem SET prazo_fk = mapa.prazo_id FROM mapa_prazos_v50 mapa
WHERE mapa.tipo = 'planejamento_materiais_estudo' AND mapa.origem_id = origem.id;

ALTER TABLE planejamento_material_etapas ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
INSERT INTO mapa_prazos_v50 (tipo, origem_id, prazo_id)
SELECT 'planejamento_material_etapas', id, nextval(pg_get_serial_sequence('prazos', 'id')) FROM planejamento_material_etapas;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT mapa.prazo_id, origem.usuario_fk, NULL FROM planejamento_material_etapas origem
JOIN mapa_prazos_v50 mapa ON mapa.tipo = 'planejamento_material_etapas' AND mapa.origem_id = origem.id;
UPDATE planejamento_material_etapas origem SET prazo_fk = mapa.prazo_id FROM mapa_prazos_v50 mapa
WHERE mapa.tipo = 'planejamento_material_etapas' AND mapa.origem_id = origem.id;

ALTER TABLE metas_conclusao ADD COLUMN prazo_fk BIGINT REFERENCES prazos(id);
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamentos origem WHERE meta.planejamento_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamento_materias origem WHERE meta.planejamento_materia_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamento_grupos_assuntos origem WHERE meta.planejamento_bloco_assuntos_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamento_grupo_assunto_itens origem WHERE meta.planejamento_assunto_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamento_item_etapas origem WHERE meta.planejamento_assunto_etapa_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamento_etapas origem WHERE meta.planejamento_etapa_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamento_tarefas origem WHERE meta.planejamento_tarefa_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM projetos origem WHERE meta.projeto_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM projeto_etapas origem WHERE meta.projeto_etapa_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM projeto_tarefas origem WHERE meta.projeto_tarefa_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;

UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM materias origem WHERE meta.materia_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM assuntos origem WHERE meta.assunto_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM materiais origem WHERE meta.material_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM material_itens origem WHERE meta.material_item_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamento_materiais_estudo origem WHERE meta.planejamento_material_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;
UPDATE metas_conclusao meta SET prazo_fk = origem.prazo_fk FROM planejamento_material_etapas origem WHERE meta.planejamento_material_etapa_fk = origem.id AND meta.usuario_fk = origem.usuario_fk;

INSERT INTO prazos_migracao_v50 (meta_id, usuario_fk, data_limite_anterior, data_origem_anterior)
SELECT m.id, m.usuario_fk, m.data_limite, p.data_prevista
  FROM metas_conclusao m JOIN prazos p ON p.id = m.prazo_fk
 WHERE m.data_limite IS DISTINCT FROM p.data_prevista;

-- Na ausência de data na origem, utiliza a meta mais antiga com data.
UPDATE prazos p SET data_prevista = escolhida.data_limite
FROM (
    SELECT DISTINCT ON (prazo_fk) prazo_fk, data_limite
    FROM metas_conclusao WHERE prazo_fk IS NOT NULL AND data_limite IS NOT NULL
    ORDER BY prazo_fk, id
) escolhida
WHERE p.id = escolhida.prazo_fk AND p.data_prevista IS NULL;

-- Vínculos sem data própria compartilham um prazo por item; metas avulsas mantêm prazo individual.
CREATE TEMP TABLE metas_sem_prazo_v50 ON COMMIT DROP AS
SELECT m.id, m.usuario_fk, m.data_limite,
       COALESCE('materia:' || m.materia_fk, 'assunto:' || m.assunto_fk,
                'material:' || m.material_fk, 'material_item:' || m.material_item_fk,
                'material_planejado:' || m.planejamento_material_fk,
                'etapa_material:' || m.planejamento_material_etapa_fk,
                'meta:' || m.id) AS chave
FROM metas_conclusao m WHERE m.prazo_fk IS NULL;
CREATE TEMP TABLE prazos_restantes_v50 ON COMMIT DROP AS
SELECT usuario_fk, chave, nextval(pg_get_serial_sequence('prazos', 'id')) AS prazo_id
FROM metas_sem_prazo_v50 GROUP BY usuario_fk, chave;
INSERT INTO prazos (id, usuario_fk, data_prevista)
SELECT p.prazo_id, p.usuario_fk,
       (SELECT m.data_limite FROM metas_sem_prazo_v50 m
        WHERE m.usuario_fk = p.usuario_fk AND m.chave = p.chave AND m.data_limite IS NOT NULL
        ORDER BY m.id LIMIT 1)
FROM prazos_restantes_v50 p;
INSERT INTO prazos_migracao_v50 (meta_id, usuario_fk, data_limite_anterior, data_origem_anterior)
SELECT m.id, m.usuario_fk, m.data_limite, p.data_prevista
FROM metas_sem_prazo_v50 m JOIN prazos_restantes_v50 mapa USING (usuario_fk, chave)
JOIN prazos p ON p.id = mapa.prazo_id
WHERE m.data_limite IS DISTINCT FROM p.data_prevista
ON CONFLICT (meta_id) DO NOTHING;
UPDATE metas_conclusao m SET prazo_fk = p.prazo_id
FROM metas_sem_prazo_v50 anterior JOIN prazos_restantes_v50 p USING (usuario_fk, chave)
WHERE m.id = anterior.id AND m.usuario_fk = anterior.usuario_fk;

ALTER TABLE projetos DROP CONSTRAINT ck_projetos_datas;
ALTER TABLE metas_conclusao DROP CONSTRAINT ck_meta_conclusao_datas;
ALTER TABLE planejamentos DROP COLUMN data_fim_prevista;
ALTER TABLE planejamento_materias DROP COLUMN data_finalizar_prevista;
ALTER TABLE planejamento_grupos_materias DROP COLUMN data_prevista;
ALTER TABLE planejamento_grupos_assuntos DROP COLUMN data_prevista;
ALTER TABLE planejamento_grupo_assunto_itens DROP COLUMN data_prevista;
ALTER TABLE planejamento_item_etapas DROP COLUMN data_prevista;
ALTER TABLE planejamento_etapas DROP COLUMN data_fim;
ALTER TABLE planejamento_tarefas DROP COLUMN data_fim;
ALTER TABLE projetos DROP COLUMN data_fim;
ALTER TABLE projeto_etapas DROP COLUMN data_fim;
ALTER TABLE projeto_tarefas DROP COLUMN data_fim;
ALTER TABLE metas_conclusao DROP COLUMN data_limite;

ALTER TABLE planejamentos ADD CONSTRAINT fk_planejamentos_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_materias ADD CONSTRAINT fk_planejamento_materias_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_grupos_materias ADD CONSTRAINT fk_planejamento_grupos_materias_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_grupos_assuntos ADD CONSTRAINT fk_planejamento_grupos_assuntos_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_grupo_assunto_itens ADD CONSTRAINT fk_planejamento_grupo_assunto_itens_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_item_etapas ADD CONSTRAINT fk_planejamento_item_etapas_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_etapas ADD CONSTRAINT fk_planejamento_etapas_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_tarefas ADD CONSTRAINT fk_planejamento_tarefas_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE projetos ADD CONSTRAINT fk_projetos_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE projeto_etapas ADD CONSTRAINT fk_projeto_etapas_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE projeto_tarefas ADD CONSTRAINT fk_projeto_tarefas_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE metas_conclusao ADD CONSTRAINT fk_metas_conclusao_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE materias ADD CONSTRAINT fk_materias_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE assuntos ADD CONSTRAINT fk_assuntos_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE materiais ADD CONSTRAINT fk_materiais_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE material_itens ADD CONSTRAINT fk_material_itens_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_materiais_estudo ADD CONSTRAINT fk_planejamento_materiais_estudo_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
ALTER TABLE planejamento_material_etapas ADD CONSTRAINT fk_planejamento_material_etapas_prazo_usuario FOREIGN KEY (prazo_fk, usuario_fk) REFERENCES prazos(id, usuario_fk);
