# Planejamento por material

Um material vinculado a uma matéria ou assunto pode funcionar de duas formas:

- `APOIO`: apenas fica disponível para consulta e para registros de estudo;
- `DIRECIONADO`: possui etapas próprias e participa do progresso do planejamento.

Todos os vínculos existentes são migrados como `APOIO`. A escolha pertence ao
vínculo no planejamento, portanto o mesmo livro pode ser apoio em um planejamento
e direcionado em outro.

## Endpoints

```text
PUT    /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/modo
GET    /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/etapas
POST   /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/etapas
PUT    /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/etapas/{etapaId}
DELETE /api/planejamentos/{planejamentoId}/materiais/{vinculoId}/etapas/{etapaId}
```

Exemplo de etapa:

```json
{
  "nome": "Capítulos 1 a 3",
  "ordem": 1,
  "concluida": false
}
```

Somente materiais no modo `DIRECIONADO` aceitam criação e atualização de
etapas. As etapas direcionadas são contabilizadas no progresso geral do
planejamento; materiais de apoio não alteram esse progresso.
