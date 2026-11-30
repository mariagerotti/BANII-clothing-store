# Análise do Projeto e Proposta de Execução — Fase 2

Documento de planejamento para a Fase 2 da disciplina de Banco de Dados.  
**Nenhuma implementação foi iniciada neste documento**; trata-se apenas de análise e proposta.

---

## Contexto

O projeto é uma aplicação Java de loja de roupas (Fase 1), com:

- PostgreSQL como banco relacional
- Maven para gerenciamento de dependências
- JDBC para comunicação com o banco
- Interface em console (menus numerados)

Para a Fase 2, a ideia é substituir o banco relacional por um modelo NoSQL equivalente em **MongoDB Community Server**, adaptando a aplicação (requisições e consultas), e reorganizar o repositório em pastas `Fase 1` e `Fase 2`.

### Tecnologias previstas para a Fase 2

- Java (mantida)
- Maven (mantido)
- MongoDB Community Server (`mongodb://localhost:27017`)
- MongoDB Java Driver
- MongoDB Compass (visualização/administração)

Não será utilizado MongoDB Atlas nem serviços pagos de hospedagem.

### Entrega esperada (Fase 2)

- Código-fonte da aplicação
- Scripts de criação do banco
- Arquivo de texto com instruções de compilação e execução
- Demonstração presencial

---

## 1. Estrutura atual do projeto

```text
BANII-clothing-store/
├── pom.xml
├── database.sql
├── README.md
├── instructions.txt
├── src/main/java/
│   ├── Main.java
│   ├── model/        (9 classes)
│   ├── dao/          (9 classes)
│   ├── service/      (3 classes)
│   └── util/         (ConnectionFactory, InputUtil)
└── target/           (artefatos compilados)
```

| Item | Detalhe |
|------|---------|
| Linguagem | Java 21 |
| Build | Maven (`br.udesc:banII_loja_roupas`) |
| Banco atual | PostgreSQL (`jdbc:postgresql://localhost:5432/loja_roupas`) |
| Interface | Console com menus numerados |
| `.gitignore` | Não existe na raiz hoje |

---

## 2. Classes Java e responsabilidades

| Camada | Classe | Responsabilidade |
|--------|--------|------------------|
| UI | `Main` | Menus e fluxo de interação |
| Model | `Cliente`, `Fornecedor`, `Marca`, `Categoria`, `Produto`, `Venda`, `Compra`, `ItemVenda`, `ItemCompra` | POJOs com atributos e getters/setters |
| DAO | Um DAO por tabela | CRUD via JDBC |
| Service | `VendaService` | Venda com transação + baixa de estoque |
| Service | `CompraService` | Compra com transação + entrada de estoque |
| Service | `RelatorioService` | Relatórios com SQL e JOINs |
| Util | `ConnectionFactory` | Conexão PostgreSQL |
| Util | `InputUtil` | Leitura e validação de entrada (CPF, CNPJ, datas etc.) |

---

## 3. Modelo relacional e comunicação com PostgreSQL

### 3.1 Tabelas (`database.sql`)

1. **marca** — `id_marca`, `nome`
2. **categoria** — `id_categoria`, `nome`, `descricao`
3. **cliente** — `id_cliente`, `nome`, `cpf` (UNIQUE), `telefone`, `email`, `endereco`
4. **fornecedor** — `id_fornecedor`, `nome`, `cnpj` (UNIQUE), `telefone`, `email`, `endereco`
5. **produto** — `id_produto`, `nome`, `descricao`, `preco`, `tamanho`, `quantidade_estoque`, `cor`, FK `marca`, FK `categoria`
6. **venda** — `id_venda`, `data_venda`, `valor_total`, FK `cliente`
7. **compra** — `id_compra`, `data_compra`, `valor_total`, FK `fornecedor`
8. **item_venda** — FK `venda` (CASCADE), FK `produto`, `qtd_vendida`, `preco_unitario`, UNIQUE (`id_venda`, `id_produto`)
9. **item_compra** — FK `compra` (CASCADE), FK `produto`, `qtd_comprada`, `preco_unitario`, UNIQUE (`id_compra`, `id_produto`)

O script também contém dados iniciais (seed) de categorias, marcas, clientes, fornecedores, produtos, vendas, compras e seus itens.

### 3.2 Pontos de comunicação com o banco

| Ponto | Papel |
|-------|-------|
| `ConnectionFactory` | Ponto único de conexão JDBC |
| Todos os DAOs | `PreparedStatement` + operações CRUD |
| `VendaService` / `CompraService` | Transações (`setAutoCommit(false)`, `commit` / `rollback`) |
| `RelatorioService` | SQL direto com JOINs (único lugar fora dos DAOs que acessa o banco) |

### 3.3 Operações SQL principais

- CRUD simples em todas as entidades
- Inserção de venda/compra com `RETURN_GENERATED_KEYS`
- Atualização de estoque dentro da mesma conexão da transação
- Exclusão de venda/compra com cascade nos itens (`ON DELETE CASCADE`)
- Relatórios com `JOIN` + filtros por período, categoria, marca, estoque e fornecedor

---

## 4. Funcionalidades existentes

1. **Clientes** — cadastrar, listar, buscar por ID, atualizar, excluir  
2. **Produtos** — cadastrar, listar, buscar por ID, atualizar, excluir  
3. **Marcas** — CRUD completo  
4. **Categorias** — CRUD completo  
5. **Fornecedores** — CRUD completo  
6. **Compras** — registrar (com entrada de estoque), consultar, atualizar data/fornecedor, excluir  
7. **Vendas** — realizar (com baixa de estoque), consultar, atualizar data/cliente, excluir  
8. **Relatórios**
   - Vendas por período
   - Produtos e estoque (todos / por categoria / por marca / estoque abaixo de…)
   - Compras por fornecedor (por período ou por fornecedor)

**Orientação:** na Fase 2, não inventar funcionalidades novas; preservar o comportamento atual.

---

## 5. O que reaproveitar × o que adaptar

| Pode reaproveitar quase intacto | Precisa adaptar / reescrever |
|--------------------------------|------------------------------|
| `InputUtil` | `ConnectionFactory` → fábrica MongoDB |
| Menus e fluxo de `Main` | Todos os DAOs (JDBC → MongoDB Driver) |
| Lógica de negócio dos services (regras) | Transações (JDBC → `ClientSession`) |
| Models (base dos atributos) | `RelatorioService` (JOINs → Aggregation / consultas em documentos) |
| Validações de console | `pom.xml` (PostgreSQL → `mongodb-driver-sync`) |
| Estrutura de pacotes | Scripts de banco (`database.sql` → script MongoDB) |

---

## 6. Proposta de modelagem MongoDB

A conversão **não** deve ser mecânica (1 tabela = 1 coleção).  
Ideia central:

- **Documentos compostos** onde faz sentido (itens dentro de venda/compra)
- **Referências** onde as entidades têm ciclo de vida próprio (cliente, fornecedor, marca, categoria, produto)
- **Denormalização leve** para facilitar listagens e relatórios sem JOINs

### 6.1 Banco

- Nome: `loja_roupas`
- URI: `mongodb://localhost:27017`

### 6.2 Coleções sugeridas

#### `marcas`

```json
{ "_id": 1, "nome": "Bella Donna" }
```

#### `categorias`

```json
{ "_id": 1, "nome": "Vestidos", "descricao": "Vestidos femininos para diversas ocasiões" }
```

#### `clientes`

```json
{
  "_id": 1,
  "nome": "Maria Silva",
  "cpf": "123.456.789-00",
  "telefone": "(11) 98765-4321",
  "email": "maria.silva@email.com",
  "endereco": "Rua das Flores, 123, São Paulo, SP"
}
```

- Índice único em `cpf`

#### `fornecedores`

Análogo a clientes, com `cnpj` e índice único em `cnpj`.

#### `produtos` — referência + denormalização leve

```json
{
  "_id": 1,
  "nome": "Vestido Floral Longo",
  "descricao": "Vestido longo com estampa floral de verão",
  "preco": 149.90,
  "tamanho": "M",
  "quantidade_estoque": 20,
  "cor": "Azul",
  "marca": { "id": 3, "nome": "Flor de Lis" },
  "categoria": { "id": 1, "nome": "Vestidos" }
}
```

Evita JOINs manuais na listagem de produtos e no relatório de estoque.

#### `vendas` — itens embutidos

```json
{
  "_id": 1,
  "data_venda": "2024-05-10",
  "valor_total": 269.80,
  "cliente": { "id": 1, "nome": "Maria Silva" },
  "itens": [
    {
      "produto_id": 1,
      "produto_nome": "Vestido Floral Longo",
      "qtd_vendida": 1,
      "preco_unitario": 149.90
    },
    {
      "produto_id": 15,
      "produto_nome": "Bolsa Tiracolo Pequena",
      "qtd_vendida": 1,
      "preco_unitario": 119.90
    }
  ]
}
```

- Elimina a coleção `item_venda` e o `ItemVendaDAO` como camada separada.

#### `compras` — mesma lógica

Documento com `fornecedor` (id + nome) e array `itens` embutidos.  
Elimina a coleção `item_compra` e o `ItemCompraDAO` separado.

#### `counters` (opcional, recomendado)

Mantém IDs numéricos sequenciais como na Fase 1, para o menu continuar igual:

```json
{ "_id": "clientes", "seq": 5 }
```

### 6.3 Por que não “1 tabela = 1 coleção”?

| Situação | Abordagem | Motivo |
|----------|-----------|--------|
| Itens de venda/compra | Embedding | Raramente consultados sozinhos; sempre pertencem a um documento pai |
| Marca/categoria no produto | Subdocumento denormalizado | Mudam pouco e são lidas junto com o produto |
| Cliente / fornecedor | Coleções separadas + referência | Têm CRUD próprio e são reutilizados em várias vendas/compras |

### 6.4 Pontos de atenção técnicos

1. **Transações multdocumento** (venda/compra + estoque): no MongoDB Community local, costumam exigir **replica set** (mesmo de um nó). Vale configurar isso na Fase 2.
2. **Integridade referencial**: não há FK automática; validar na aplicação (como a Fase 1 já faz em parte).
3. **Exclusões**: ao excluir venda/compra, os itens saem junto (estão no documento). Na Fase 1 o estoque **não** é revertido na exclusão — manter o mesmo comportamento.
4. **Atualização de nome de marca/categoria**: com denormalização, decidir se atualiza só a coleção pai ou também produtos já gravados. Para o escopo acadêmico, atualizar a coleção pai e (se necessário) produtos sob demanda costuma bastar.

---

## 7. Organização interna proposta para a pasta `Fase 2`

```text
Fase 2/
├── pom.xml
├── database.js              # (ou .mongodb) criação + seed
├── instructions.txt
├── README.md                # opcional, específico da fase
└── src/main/java/
    ├── Main.java
    ├── model/               # POJOs (Produto com Marca/Categoria embutidas; Venda/Compra com List<Item>)
    ├── dao/                 # DAOs MongoDB (sem ItemVendaDAO/ItemCompraDAO separados)
    ├── service/             # mesmas 3 services, adaptadas
    └── util/
        ├── MongoConnectionFactory.java
        └── InputUtil.java   # cópia quase idêntica
```

Dependência Maven sugerida: `org.mongodb:mongodb-driver-sync` (versão estável recente).

### Estrutura desejada do repositório após reorganização

```text
BANII-clothing-store/
│
├── Fase 1/
│   └── [Todo o projeto original, sem alterações internas]
│
├── Fase 2/
│   └── [Nova implementação utilizando MongoDB]
│
├── README.md
└── .gitignore
```

- A pasta `.git` permanece na raiz.
- Histórico do Git deve ser preservado.
- Conteúdo interno da Fase 1 não deve ser modificado nem renomeado.

---

## 8. Plano de execução sugerido (por etapas)

### Etapa 0 — Reorganização do repositório

*(Executar somente após aprovação explícita)*

1. Criar `Fase 1/` e **mover** o projeto atual para dentro (sem alterar conteúdo interno).
2. Criar `Fase 2/` (inicialmente cópia ou esqueleto).
3. Manter `.git` na raiz; criar `.gitignore` na raiz; atualizar README raiz explicando as duas fases.
4. Commit único de reorganização, se solicitado.

### Etapa 1 — Infraestrutura MongoDB

- `pom.xml` com driver MongoDB
- `MongoConnectionFactory`
- Script de criação/seed do banco
- Instruções de compilação e execução

### Etapa 2 — Models + DAOs básicos

- CRUD de marcas, categorias, clientes, fornecedores e produtos

### Etapa 3 — Vendas e compras

- Documentos com itens embutidos
- Atualização de estoque (transação ou estratégia equivalente)

### Etapa 4 — Relatórios

- Aggregation Pipeline / filtros em documentos
- Equivalente aos 3 relatórios atuais

### Etapa 5 — Menus, testes manuais e documentação de entrega

- Garantir paridade de comportamento com a Fase 1
- Preparar a demonstração presencial

---

## 9. Decisões pendentes antes de alterar arquivos

1. **Aprovar a modelagem?**  
   Itens embutidos em vendas/compras + denormalização leve em produtos.

2. **IDs numéricos (`counters`) ou `ObjectId` do MongoDB?**  
   Counters mantêm o menu/UX igual à Fase 1.

3. **Autorizar a Etapa 0 (reorganização)?**  
   Planejar os comandos e executar somente após confirmação explícita.

---

## Orientações de trabalho (resumo)

- Não implementar a Fase 2 antes de analisar o projeto original *(já feito)*.
- Não modificar nem excluir arquivos da Fase 1.
- Não reorganizar ou renomear arquivos internos da Fase 1.
- Não inventar funcionalidades que não existem na aplicação original.
- Preservar o comportamento e as funcionalidades atuais.
- Considerar diferenças entre modelo relacional e orientado a documentos.
- Sempre apresentar o planejamento antes de executar alterações estruturais importantes.
```
