# Categorias e metas por categoria

## Regras

- Quando uma criacao nao informa categoria, o cadastro pertence a categoria de
  sistema `SEM CATEGORIA`.
- `GERAL` nao e persistida. Ela corresponde a consultas sem o filtro `categoriaId`.
- As categorias do sistema sao `CONCURSO`, `TECNOLOGIA`, `BASE`, `TRABALHO` e
  `SEM CATEGORIA`.
- Categorias adicionais podem ser cadastradas em `POST /api/categorias`.
- Categorias podem ser ativadas ou desativadas. As desativadas permanecem nos
  dados historicos e na visao Geral, mas nao podem receber novos cadastros.
- Materias podem pertencer a mais de uma categoria.
- Registros, planejamentos e ciclos pertencem a exatamente uma categoria.
- Todo dado legado abrangido pela migration V13 pertence a `CONCURSO`.
- A migration V16 consolida `BASE COMPUTACAO`/`BASE COMPUTAÇÃO` em `BASE`,
  transferindo os vinculos existentes e removendo a categoria duplicada.

## Administracao das categorias

Por padrao, `GET /api/categorias` lista somente categorias ativas. Para a tela
de administracao, use `GET /api/categorias?incluirInativas=true`.

Uma categoria pode ser desativada ou reativada sem apagar seus dados:

```http
PUT /api/categorias/4
Content-Type: application/json
```

```json
{
  "ativo": false
}
```

Categorias desativadas nao sao resolvidas para novos cadastros. Consultas sem
`categoriaId` continuam retornando os registros delas, pois representam o
historico completo da visao Geral.

Cada categoria tambem possui uma cor hexadecimal editavel. A migration V17
define os padroes com contraste reforcado: `CONCURSO` azul (`#2563EB`), `BASE`
lilas (`#7C3AED`), `TECNOLOGIA` verde (`#047857`), `TRABALHO` amarelo-ambar
(`#B45309`) e `SEM CATEGORIA` cinza (`#64748B`).

## Filtros

Os seguintes recursos aceitam `categoriaId` opcional:

- `GET /api/materias`
- `GET /api/planejamentos`
- `GET /api/ciclos`
- `GET /api/registros`
- `GET /api/registros/hoje`
- `GET /api/registros/total`
- `GET /api/registros/recentes`
- `GET /api/metas-diarias/resumo`
- `GET /api/metas-semanais/resumo`
- `GET /api/metas-mensais/resumo`
- `GET /api/metas-materias`
- `GET /api/metas-materias/resumo`

Quando `categoriaId` nao e informado em consultas, o resultado representa a visao Geral.

Planejamentos, ciclos e registros continuam usando as entidades atuais no corpo da requisicao. A categoria e informada assim:

```json
{
  "categoria": { "id": 4 }
}
```

No cadastro de materia, a relacao continua sendo uma lista, pois a mesma materia pode participar de varias categorias:

```json
{
  "nome": "Logica de programacao",
  "categorias": [
    { "id": 2 },
    { "id": 3 }
  ]
}
```

## Meta mensal

Criacao:

```http
POST /api/metas-mensais
Content-Type: application/json
```

```json
{
  "categoriaId": 4,
  "mesReferencia": "2027-01-01",
  "metaMinutos": 6000
}
```

`mesReferencia` deve ser sempre o primeiro dia do mes. Existe no maximo uma meta mensal por categoria e mes.
Quando `categoriaId` nao e informado, a meta pertence a `SEM CATEGORIA`.

Resumo de uma categoria:

```http
GET /api/metas-mensais/resumo?mesReferencia=2027-01-01&categoriaId=4
```

Resumo Geral:

```http
GET /api/metas-mensais/resumo?mesReferencia=2027-01-01
```

O realizado e calculado com os registros da mesma categoria dentro do mes.

## Registros sem materia

Categorias diferentes de `CONCURSO` podem registrar uma atividade sem materia e assunto. Nesse caso, um `tipoRegistro` ativo continua obrigatorio. Isso permite contabilizar atividades de Trabalho, Tecnologia ou Base diretamente nas metas da categoria.
