# Questões discursivas

Cada discursiva pertence obrigatoriamente a uma matéria já incluída no
planejamento. O uso esperado é cadastrar a matéria `Discursiva` e organizar
todos os temas dentro dela.

## Modalidades iniciais

- `REDACAO`
- `ESTUDO_DE_CASO`
- `QUESTAO_ABERTA`
- `PECA_PRATICA`
- `OUTRO`

As modalidades disponíveis também podem ser consultadas em:

```text
GET /api/tipos-discursiva
```

## Discursivas do planejamento

```text
GET    /api/planejamentos/{planejamentoId}/discursivas
GET    /api/planejamentos/{planejamentoId}/discursivas/{id}
GET    /api/planejamentos/{planejamentoId}/discursivas/correcoes
POST   /api/planejamentos/{planejamentoId}/discursivas/{id}/correcoes
POST   /api/planejamentos/{planejamentoId}/discursivas
PUT    /api/planejamentos/{planejamentoId}/discursivas/{id}
DELETE /api/planejamentos/{planejamentoId}/discursivas/{id}
```

O `DELETE` inativa a questão para preservar os registros já realizados.

Exemplo de cadastro:

```json
{
  "tema": "Responsabilidade civil do Estado",
  "enunciado": "Analise a responsabilidade estatal por omissão e apresente seus fundamentos.",
  "tipo": "ESTUDO_DE_CASO",
  "planejamentoMateriaId": 12,
  "notaMaxima": 10,
  "ordem": 1,
  "observacoes": null
}
```

`planejamentoMateriaId` é obrigatório e deve pertencer ao planejamento da URL.
O `enunciado` é opcional e aceita texto livre.

## Registro de uma discursiva planejada

O endpoint continua sendo `POST /api/registros`. A presença do bloco
`discursiva` faz matéria e assunto deixarem de ser obrigatórios. O tipo de
registro `Discursiva` é associado automaticamente quando `tipoRegistro` não é
enviado.

```json
{
  "planejamento": { "id": 3 },
  "dataEstudo": "2026-12-05",
  "tempoEstudado": "01:20:00",
  "concluido": true,
  "discursiva": {
    "questaoDiscursiva": { "id": 7 },
    "correcoes": [
      {
        "nomeCorretor": "Maria Silva",
        "notaObtida": 8.5,
        "notaMaxima": 10,
        "feedback": "A fundamentação ficou boa, mas faltou concluir o segundo item."
      },
      {
        "nomeCorretor": "João Souza",
        "notaObtida": 9,
        "notaMaxima": 10,
        "feedback": "A conclusão foi aprimorada."
      }
    ]
  }
}
```

Tema, modalidade, nota máxima e matéria planejada são obtidos da questão.
Uma tentativa pode ter zero, uma ou várias correções. A nota consolidada é a
média aritmética das correções; todas devem usar a mesma nota máxima. O
endpoint de correções retorna o histórico usado na visualização do planejamento.
O `POST` de correção adiciona o nome do corretor, a nota e o feedback à tentativa mais recente da
discursiva, permitindo corrigir pelo modal do planejamento sem criar outro
registro de estudo.

## Registro de uma discursiva avulsa

```json
{
  "materia": { "id": 12 },
  "assunto": { "id": 48 },
  "dataEstudo": "2026-12-05",
  "tempoEstudado": "00:50:00",
  "concluido": true,
  "discursiva": {
    "tipo": "REDACAO",
    "tema": "Inteligência artificial no serviço público",
    "notaObtida": 9,
    "notaMaxima": 10,
    "feedbackCorrecao": "Revisar a proposta de intervenção."
  }
}
```

Se `notaObtida` for informada, `notaMaxima` também será obrigatória. A nota não
pode ser negativa nem maior que a nota máxima.
