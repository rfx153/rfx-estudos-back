# Módulo de ciclos de estudo

> Implementado em 9 de novembro de 2026 para cadastro dos ciclos e ordenação
> de suas matérias.

> Este conceito não deve ser confundido com o material-guia. Cadastros como
> `SEFAZ SC Estratégia` e `Guruja Pós-edital` são materiais-guia; um ciclo é a
> sequência de matérias que serão alternadas.

## Objetivo

Permitir que o usuário organize matérias em ciclos de alternância. Cada ciclo tem
uma sequência própria de matérias e pode representar uma frente de estudo.

Exemplo:

```text
Ciclo PT / Matemática
├── Português
└── Matemática

Ciclo Administrativo / Constitucional
├── Direito Administrativo
└── Direito Constitucional

Ciclo TI
├── AFO
├── Banco de Dados
├── Infraestrutura
└── Desenvolvimento
```

O usuário poderá montar quantos ciclos quiser. Nesta primeira versão, o objetivo
é somente cadastrar e ordenar as matérias de cada ciclo.

## Estrutura proposta

```text
ciclos
└── ciclo_materias
```

`nome` é uma coluna de `ciclos`; não é necessária uma tabela chamada
`ciclo_nome`.

## Ciclos

```text
ciclos
------
id              BIGSERIAL PRIMARY KEY
categoria_fk    INTEGER NOT NULL
nome            VARCHAR(150) NOT NULL
ativo           BOOLEAN NOT NULL DEFAULT TRUE
observacoes     TEXT
criado_em       TIMESTAMP NOT NULL
atualizado_em   TIMESTAMP NOT NULL
```

Cada ciclo pertence a uma categoria e possui um nome que explique a combinação
de matérias, como `PT / Matemática` ou `TI`. Matérias e blocos adicionados ao
ciclo devem pertencer à mesma categoria.

## Matérias do ciclo

```text
ciclo_materias
--------------
id              BIGSERIAL PRIMARY KEY
ciclo_fk        BIGINT NOT NULL
materia_fk      BIGINT NOT NULL
ordem           INTEGER NOT NULL
ativo           BOOLEAN NOT NULL DEFAULT TRUE

UNIQUE (ciclo_fk, ordem)
```

Cada linha representa uma matéria na sequência do ciclo. A coluna `ordem`
define a alternância: ao concluir uma matéria, a próxima será a que tiver a
ordem seguinte.

Uma matéria pode ser incluída mais de uma vez no mesmo ciclo. A restrição de
ordem continua garantindo que dois itens não ocupem a mesma posição.

## Fora do escopo inicial

Os ciclos não obrigam o usuário a estudar todos eles em um dia. Eles serão
independentes: caso o usuário não estude um ciclo hoje, ele poderá retomá-lo no
dia seguinte de onde parou.

Por enquanto, não serão implementados:

- metas diárias ou quantidade de matérias por ciclo;
- horários;
- indicação da matéria atual/próxima;
- histórico das passagens pelo ciclo.

Ao salvar um registro, o backend conclui somente o primeiro item ativo e pendente
de cada ciclo da mesma categoria cuja matéria corresponda ao registro, mesmo que
existam itens anteriores ainda pendentes. Se a mesma matéria aparecer mais de
uma vez, cada registro conclui apenas a primeira ocorrência correspondente ainda
pendente.

## API implementada

```text
GET    /api/ciclos?categoriaId={categoriaId}
GET    /api/ciclos/{id}
POST   /api/ciclos
PUT    /api/ciclos/{id}
DELETE /api/ciclos/{id}

GET    /api/ciclos/{cicloId}/materias
POST   /api/ciclos/{cicloId}/materias
PUT    /api/ciclos/{cicloId}/materias/{id}
DELETE /api/ciclos/{cicloId}/materias/{id}
PUT    /api/ciclos/{cicloId}/materias/ordem
```

A reordenação recebe todos os itens do ciclo e atualiza as posições em uma
única transação, evitando conflitos temporários com a restrição de ordem única.
