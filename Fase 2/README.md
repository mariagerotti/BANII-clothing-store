# Fase 2 - Loja de Roupas (MongoDB)

Versão NoSQL do projeto acadêmico BANII, equivalente à Fase 1 (PostgreSQL).

## Status - aplicação completa

| Etapa | Conteúdo |
|-------|----------|
| 0 | Reorganização do repositório |
| 1 | Infraestrutura MongoDB (`pom`, conexão, utils, `database.js`) |
| 2 | Models + DAOs básicos |
| 3 | Vendas/compras com itens embutidos e transações |
| 4 | Relatórios |
| 5 | Menus (`Main`) |

## Decisões técnicas

| Tema | Decisão |
|------|---------|
| IDs | Numéricos via coleção `counters` (`findOneAndUpdate` atômico) |
| Transações | Replica set de 1 nó + transações multdocumento |
| Dinheiro | `BigDecimal` / `Decimal128` |
| Datas | Tipo `Date` do MongoDB |
| Histórico | Snapshots em vendas/compras (nome e preço no momento da operação) |

## Início rápido

1. Configure o replica set (`rs0`) - veja `instructions.txt`
2. Execute o seed: `mongosh "mongodb://localhost:27017/?replicaSet=rs0" database.js`
3. Compile e execute:

```bash
mvn clean compile
mvn exec:java
```

## Estrutura

```text
Fase 2/
├── pom.xml
├── database.js
├── instructions.txt
├── README.md
└── src/main/java/
    ├── Main.java
    ├── model/
    ├── dao/
    ├── service/
    └── util/
```
