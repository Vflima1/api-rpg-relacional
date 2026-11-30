# Inventário de RPG — API REST Relacional + Interface Gráfica

Trabalho Prático 2 — continuação do Trabalho 1 (API de itens de RPG). Mantém o tema **Itens de RPG** e
acrescenta a segunda entidade **Categoria**, ligada por chave estrangeira. O sistema é Cliente-Servidor:

- **Backend:** Java 17 · Spring Boot 3.5 (Web, Data JPA, Validation) · banco **H2** em arquivo.
- **Frontend (GUI Web):** HTML5 + CSS3 + JavaScript puro, consumindo a API com `fetch`.

```
rpg-inventario/
├── backend/    API REST (Spring Boot)
└── frontend/   Interface gráfica (HTML/CSS/JS)
```

## Como executar

Pré-requisitos: **JDK 17 ou superior (testado a partir do 17; funciona com 21 e 25)** e **Maven 3.8+** (e um navegador). Nenhum banco para instalar: o H2 já vem embutido.

### 1) Subir a API

```bash
cd backend
mvn spring-boot:run
```

- A API sobe em **http://localhost:8081** (rotas em `/api/...`).
- Rode **de dentro da pasta `backend`**: o banco é gravado em `backend/data/rpg-relacional`.
- As tabelas `categorias` e `itens` (com a chave estrangeira) são criadas automaticamente pelo Hibernate.
- Na primeira execução as categorias **Arma, Armadura, Poção, Acessório e Material** (ids 1 a 5) são inseridas.
- Console do H2 (opcional): http://localhost:8081/h2-console — JDBC URL `jdbc:h2:file:./data/rpg-relacional`, usuário `sa`, senha vazia.

> **Atenção:** o banco do Trabalho 1 (`data/rpg`) **não** é reaproveitado. A tabela `itens` antiga não tem a coluna
> `categoria_id`, e o Hibernate não consegue adicionar uma FK `NOT NULL` em uma tabela que já tem linhas. Por isso
> este projeto usa um arquivo novo (`rpg-relacional`). Para zerar os dados, pare a API e apague `backend/data/`.

### 2) Abrir a Interface Gráfica

Com a API rodando, use **uma** das opções:

```bash
# Opção A — servidor estático simples (recomendado)
cd frontend
python3 -m http.server 5500        # depois acesse http://localhost:5500

# Opção B — extensão "Live Server" do VS Code (botão direito em index.html > Open with Live Server)

# Opção C — abrir frontend/index.html diretamente no navegador (duplo clique)
```

Todas funcionam porque a API libera **CORS** para `/api/**` (`CorsConfig`) e os scripts do front não usam ES Modules.
Se a API estiver em outro endereço, defina antes dos scripts no `index.html`:
`<script>window.API_BASE_URL = "http://servidor:8081/api";</script>`.

### O que a GUI faz

| Tela | Funcionalidade |
|---|---|
| **Itens → listagem** | Tabela com **ID, Nome, Raridade, Preço, Nível mín. e Categoria** (dados das duas tabelas unidas) + busca por nome |
| **Itens → Novo item / Editar** | Formulário em janela modal; o `<select>` de **Categoria** é preenchido com `GET /api/categorias` |
| **Itens → Excluir** | Botão por linha, com confirmação |
| **Categorias** | Lista, cria e exclui categorias; excluir uma categoria com itens mostra o erro 409 de forma amigável |

Tratamento de erros: campos obrigatórios marcados com `*`; validação no navegador **e** exibição dos erros `400`
devolvidos pela API, campo a campo; mensagens amigáveis para `404`, `409`, `500`, API fora do ar e timeout (10 s);
botões desabilitados durante a requisição (sem duplo envio) e a tela nunca trava.

## Entidades e relacionamento

**1 Categoria possui N Itens** · cada Item pertence a exatamente 1 Categoria (`@ManyToOne` / `@OneToMany`).

```
categorias                      itens
┌────────────┐ 1         N ┌─────────────────────────┐
│ id (PK)    │◄────────────│ id (PK)                 │
│ nome (UQ)  │             │ nome (UQ)               │
└────────────┘             │ raridade                │
                           │ preco                   │
                           │ nivel_minimo            │
                           │ categoria_id (FK, NN)   │  → fk_item_categoria
                           └─────────────────────────┘
```

**`Categoria`** (secundária — leitura, criação e exclusão protegida)

| Campo | Tipo | Regras |
|---|---|---|
| `id` | Long | PK, gerada automaticamente |
| `nome` | String | **Obrigatório**, 2–50 caracteres, **único** (sem diferenciar maiúsculas/minúsculas) |

**`Item`** (principal — CRUD completo)

| Campo | Tipo | Regras |
|---|---|---|
| `id` | Long | PK, gerada automaticamente |
| `nome` | String | **Obrigatório**, 2–100 caracteres, **único** |
| `raridade` | Enum | **Obrigatório**: `COMUM`, `INCOMUM`, `RARO`, `EPICO`, `LENDARIO` |
| `preco` | Decimal | **Obrigatório**, ≥ 0, até 10 inteiros e 2 decimais |
| `nivelMinimo` | Integer | Opcional (padrão 1), entre 1 e 100 |
| `categoria` | Categoria | **Obrigatória** — FK `categoria_id NOT NULL`; enviada como `{"id": N}` e devolvida completa |

Decisões de projeto:
- O `GET` de itens usa `@EntityGraph` (JOIN FETCH): **uma única consulta SQL** traz o item e sua categoria, e o JSON já
  vem com a categoria aninhada, sem erro de serialização do Hibernate.
- A API trabalha com **DTOs** (`ItemRequest`/`ItemResponse`): o cliente nunca consegue sobrescrever ids nem alterar uma
  categoria pelo corpo de um item.
- Enviar uma categoria que não existe retorna **400** apontando o campo `categoria` (nunca 500).
- Excluir uma categoria que ainda tem itens retorna **409** (além da FK no banco como segunda barreira).

## Rotas

Base: `http://localhost:8081/api`

| Método | Rota | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| GET | `/itens` | Lista itens com categoria (filtro opcional `?nome=termo`) | 200 | – |
| GET | `/itens/{id}` | Busca item por id | 200 | 404 |
| POST | `/itens` | Cria item | 201 (+ `Location`) | 400, 409 |
| PUT | `/itens/{id}` | Atualiza item (completo) | 200 | 400, 404, 409 |
| DELETE | `/itens/{id}` | Remove item | 204 | 404 |
| GET | `/categorias` | Lista categorias (ordem alfabética) | 200 | – |
| GET | `/categorias/{id}` | Busca categoria por id | 200 | 404 |
| POST | `/categorias` | Cria categoria | 201 (+ `Location`) | 400, 409 |
| DELETE | `/categorias/{id}` | Remove categoria **sem itens** | 204 | 404, 409 |

O arquivo `backend/requests.http` tem todas as requisições prontas (extensão REST Client do VS Code; no
Postman/Insomnia basta copiar os corpos abaixo).

## Exemplos de JSON

### POST `/api/itens` → 201 Created
```json
{
  "nome": "Espada Flamejante",
  "raridade": "EPICO",
  "preco": 1500.00,
  "nivelMinimo": 20,
  "categoria": { "id": 1 }
}
```
Resposta:
```json
{
  "id": 1,
  "nome": "Espada Flamejante",
  "raridade": "EPICO",
  "preco": 1500.00,
  "nivelMinimo": 20,
  "categoria": { "id": 1, "nome": "Arma" }
}
```

### GET `/api/itens` → 200 OK
```json
[
  {
    "id": 1,
    "nome": "Espada Flamejante",
    "raridade": "EPICO",
    "preco": 1500.00,
    "nivelMinimo": 20,
    "categoria": { "id": 1, "nome": "Arma" }
  }
]
```

### PUT `/api/itens/1` → 200 OK
```json
{
  "nome": "Espada Flamejante +1",
  "raridade": "LENDARIO",
  "preco": 3000.00,
  "nivelMinimo": 25,
  "categoria": { "id": 1 }
}
```

### POST `/api/categorias` → 201 Created
```json
{ "nome": "Consumível" }
```
Resposta: `{ "id": 6, "nome": "Consumível" }`

### Erros (formato único: `status`, `erro`, `mensagem`, `campos?`, `timestamp`)

**400 — validação** (`POST /api/itens` com `{"nome":"","preco":-5,"nivelMinimo":500}`):
```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Erro de validação nos dados enviados",
  "campos": {
    "nome": "O nome é obrigatório",
    "raridade": "A raridade é obrigatória (COMUM, INCOMUM, RARO, EPICO ou LENDARIO)",
    "preco": "O preço não pode ser negativo",
    "nivelMinimo": "O nível mínimo deve ser no máximo 100",
    "categoria": "A categoria é obrigatória"
  },
  "timestamp": "2026-11-25T10:00:00"
}
```

**400 — categoria inexistente** (`"categoria": {"id": 999}`):
```json
{
  "status": 400, "erro": "Bad Request", "mensagem": "Erro de validação nos dados enviados",
  "campos": { "categoria": "Categoria não encontrada com id 999" },
  "timestamp": "2026-11-25T10:00:00"
}
```

**404:** `{ "status": 404, "erro": "Not Found", "mensagem": "Item não encontrado(a) com id 999", "timestamp": "..." }`

**409 — nome duplicado:** `{ "status": 409, "erro": "Conflict", "mensagem": "Já existe um item com o nome 'Espada Flamejante'", "timestamp": "..." }`

**409 — categoria em uso** (`DELETE /api/categorias/1`):
`{ "status": 409, "erro": "Conflict", "mensagem": "Não é possível excluir a categoria 'Arma': existem 3 item(ns) vinculado(s) a ela", "timestamp": "..." }`

## Estrutura do código (MVC + camadas)

```
backend/src/main/java/com/exemplo/rpg/
├── controller/   ItemController, CategoriaController       (rotas HTTP)
├── service/      ItemService, CategoriaService             (regras de negócio)
├── repository/   ItemRepository, CategoriaRepository       (JpaRepository)
├── model/        Item, Categoria, Raridade                 (@Entity)
├── dto/          ItemRequest/Response, CategoriaRequest/Response/Ref
├── exception/    GlobalExceptionHandler, ApiError, exceções de negócio
└── config/       CorsConfig, DataLoader (seed das categorias)

frontend/
├── index.html    telas (listagem, formulário modal, categorias)
├── css/style.css
└── js/           api.js (HTTP/fetch) · ui.js (componentes/alertas) · app.js (controlador)
```