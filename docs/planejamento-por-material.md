# Planejamento por material

Um material vinculado a uma matéria ou assunto pode funcionar de duas formas:

- `APOIO`: apenas fica disponível para consulta e para registros de estudo;
- `DIRECIONADO`: possui etapas próprias e participa do progresso do planejamento.

Todos os vínculos existentes são migrados como `APOIO`. A escolha pertence ao
vínculo no planejamento, portanto o mesmo livro pode ser apoio em um planejamento
e direcionado em outro.

O conteúdo interno do material pode ser cadastrado em árvore (por exemplo,
parte, capítulo, seção, aula e atividade). As etapas de acompanhamento guardam
uma referência para esses itens, sem duplicar a estrutura do material.

## Estrutura do material

```text
GET    /api/materiais/{materialId}/estrutura
POST   /api/materiais/{materialId}/itens
PUT    /api/materiais/{materialId}/itens/{itemId}
DELETE /api/materiais/{materialId}/itens/{itemId}
```

Exemplo de item filho:

```json
{
  "itemPaiId": 10,
  "tipo": "CAPITULO",
  "nome": "Capítulo 1",
  "ordem": 1,
  "descricao": "Conceitos iniciais",
  "link": "https://exemplo.com/capitulo-1",
  "duracaoMinutos": 45
}
```

Os tipos aceitos são `PARTE`, `CAPITULO`, `SECAO`, `AULA`, `VIDEO`,
`ATIVIDADE` e `OUTRO`. A exclusão é lógica e também inativa os descendentes.

## Endpoints

```text
PUT    /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/modo
GET    /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/etapas
POST   /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/etapas
PUT    /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/etapas/{etapaId}
DELETE /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/etapas/{etapaId}
```

Exemplo de etapa vinculada a um item do material:

```json
{
  "materialItemId": 10,
  "concluida": false
}
```

Por compatibilidade, o formato anterior com `nome` e `ordem` continua aceito.
Nesse caso, o backend cria também um item raiz do tipo `OUTRO` na estrutura do
material.

Somente materiais no modo `DIRECIONADO` aceitam criação e atualização de
etapas. As etapas direcionadas são contabilizadas no progresso geral do
planejamento; materiais de apoio não alteram esse progresso.
