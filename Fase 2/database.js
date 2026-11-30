// ============================================================
// BANII - Loja de Roupas - Fase 2 (MongoDB)
// Criação do banco, índices, counters e dados iniciais
//
// Pré-requisito: MongoDB em replica set (ex.: rs0) em localhost:27017
//
// Execução:
//   mongosh "mongodb://localhost:27017/?replicaSet=rs0" database.js
//
// ATENÇÃO: este script APAGA e recria as coleções do banco loja_roupas.
// ============================================================

const DB_NAME = "loja_roupas";

print("==> Conectando ao banco: " + DB_NAME);
const dbRef = db.getSiblingDB(DB_NAME);

print("==> Removendo coleções existentes (se houver)...");
["marcas", "categorias", "clientes", "fornecedores", "produtos", "vendas", "compras", "counters"]
  .forEach(nome => {
    dbRef[nome].drop();
  });

// ------------------------------------------------------------
// Índices
// ------------------------------------------------------------
print("==> Criando índices...");

dbRef.clientes.createIndex({ cpf: 1 }, { unique: true, name: "uk_clientes_cpf" });
dbRef.fornecedores.createIndex({ cnpj: 1 }, { unique: true, name: "uk_fornecedores_cnpj" });

dbRef.produtos.createIndex({ "marca.id": 1 }, { name: "idx_produtos_marca" });
dbRef.produtos.createIndex({ "categoria.id": 1 }, { name: "idx_produtos_categoria" });
dbRef.produtos.createIndex({ quantidade_estoque: 1 }, { name: "idx_produtos_estoque" });
dbRef.produtos.createIndex({ nome: 1 }, { name: "idx_produtos_nome" });

dbRef.vendas.createIndex({ data_venda: 1 }, { name: "idx_vendas_data" });
dbRef.vendas.createIndex({ "cliente.id": 1 }, { name: "idx_vendas_cliente" });
dbRef.vendas.createIndex({ data_venda: 1, "cliente.id": 1 }, { name: "idx_vendas_data_cliente" });

dbRef.compras.createIndex({ data_compra: 1 }, { name: "idx_compras_data" });
dbRef.compras.createIndex({ "fornecedor.id": 1 }, { name: "idx_compras_fornecedor" });
dbRef.compras.createIndex({ data_compra: 1, "fornecedor.id": 1 }, { name: "idx_compras_data_fornecedor" });

// ------------------------------------------------------------
// Seed - equivalentes aos dados da Fase 1
// ------------------------------------------------------------
print("==> Inserindo marcas...");
dbRef.marcas.insertMany([
  { _id: 1, nome: "Bella Donna" },
  { _id: 2, nome: "Rosa Chic" },
  { _id: 3, nome: "Flor de Lis" },
  { _id: 4, nome: "Elegance" },
  { _id: 5, nome: "Donna Moda" }
]);

print("==> Inserindo categorias...");
dbRef.categorias.insertMany([
  { _id: 1, nome: "Vestidos", descricao: "Vestidos femininos para diversas ocasiões" },
  { _id: 2, nome: "Blusas", descricao: "Blusas e camisetas femininas" },
  { _id: 3, nome: "Calças", descricao: "Calças femininas de diversos modelos" },
  { _id: 4, nome: "Saias", descricao: "Saias femininas" },
  { _id: 5, nome: "Jaquetas", descricao: "Jaquetas e casacos femininos" },
  { _id: 6, nome: "Acessórios", descricao: "Acessórios femininos como bolsas, cintos e lenços" }
]);

print("==> Inserindo clientes...");
dbRef.clientes.insertMany([
  {
    _id: 1,
    nome: "Maria Silva",
    cpf: "123.456.789-00",
    telefone: "(11) 98765-4321",
    email: "maria.silva@email.com",
    endereco: "Rua das Flores, 123, São Paulo, SP"
  },
  {
    _id: 2,
    nome: "Ana Oliveira",
    cpf: "234.567.890-11",
    telefone: "(11) 97654-3210",
    email: "ana.oli@email.com",
    endereco: "Av. Paulista, 456, São Paulo, SP"
  },
  {
    _id: 3,
    nome: "Juliana Santos",
    cpf: "345.678.901-22",
    telefone: "(21) 96543-2109",
    email: "juh.santos@email.com",
    endereco: "Rua Copacabana, 789, Rio de Janeiro, RJ"
  },
  {
    _id: 4,
    nome: "Camila Ferreira",
    cpf: "456.789.012-33",
    telefone: "(31) 95432-1098",
    email: "camila.fer@email.com",
    endereco: "Av. Afonso Pena, 321, Belo Horizonte, MG"
  },
  {
    _id: 5,
    nome: "Beatriz Costa",
    cpf: "567.890.123-44",
    telefone: "(41) 94321-0987",
    email: "bia.costa@email.com",
    endereco: "Rua XV de Novembro, 654, Curitiba, PR"
  }
]);

print("==> Inserindo fornecedores...");
dbRef.fornecedores.insertMany([
  {
    _id: 1,
    nome: "Distribuidora Fashion Ltda",
    cnpj: "12.345.678/0001-90",
    telefone: "(11) 3333-4444",
    email: "contato@distfashion.com.br",
    endereco: "Rua do Brás, 100, São Paulo, SP"
  },
  {
    _id: 2,
    nome: "Tecidos & Confecções Brasil",
    cnpj: "98.765.432/0001-10",
    telefone: "(47) 3222-1111",
    email: "vendas@tecbrasil.com.br",
    endereco: "Av. Industrial, 500, Blumenau, SC"
  },
  {
    _id: 3,
    nome: "Moda Atacado S.A.",
    cnpj: "45.678.901/0001-55",
    telefone: "(85) 3111-2222",
    email: "comercial@modaatacado.com.br",
    endereco: "Rua das Confecções, 800, Fortaleza, CE"
  }
]);

print("==> Inserindo produtos...");
dbRef.produtos.insertMany([
  {
    _id: 1,
    nome: "Vestido Floral Longo",
    descricao: "Vestido longo com estampa floral de verão",
    preco: NumberDecimal("149.90"),
    tamanho: "M",
    quantidade_estoque: 20,
    cor: "Azul",
    marca: { id: 3, nome: "Flor de Lis" },
    categoria: { id: 1, nome: "Vestidos" }
  },
  {
    _id: 2,
    nome: "Vestido de Festa Preto",
    descricao: "Vestido de festa clássico",
    preco: NumberDecimal("299.90"),
    tamanho: "P",
    quantidade_estoque: 10,
    cor: "Preto",
    marca: { id: 4, nome: "Elegance" },
    categoria: { id: 1, nome: "Vestidos" }
  },
  {
    _id: 3,
    nome: "Vestido Midi Canelado",
    descricao: "Vestido midi ajustado ao corpo",
    preco: NumberDecimal("89.90"),
    tamanho: "G",
    quantidade_estoque: 30,
    cor: "Vermelho",
    marca: { id: 1, nome: "Bella Donna" },
    categoria: { id: 1, nome: "Vestidos" }
  },
  {
    _id: 4,
    nome: "Blusa de Seda Básica",
    descricao: "Blusa manga curta em seda sintética",
    preco: NumberDecimal("79.90"),
    tamanho: "M",
    quantidade_estoque: 45,
    cor: "Branco",
    marca: { id: 2, nome: "Rosa Chic" },
    categoria: { id: 2, nome: "Blusas" }
  },
  {
    _id: 5,
    nome: "T-shirt Algodão Estampada",
    descricao: "Camiseta de algodão com estampa frontal",
    preco: NumberDecimal("49.90"),
    tamanho: "P",
    quantidade_estoque: 50,
    cor: "Amarelo",
    marca: { id: 5, nome: "Donna Moda" },
    categoria: { id: 2, nome: "Blusas" }
  },
  {
    _id: 6,
    nome: "Blusa Gola Alta Inverno",
    descricao: "Blusa manga longa com gola alta",
    preco: NumberDecimal("119.90"),
    tamanho: "GG",
    quantidade_estoque: 15,
    cor: "Preto",
    marca: { id: 4, nome: "Elegance" },
    categoria: { id: 2, nome: "Blusas" }
  },
  {
    _id: 7,
    nome: "Calça Jeans Skinny",
    descricao: "Calça jeans modelo skinny com elastano",
    preco: NumberDecimal("159.90"),
    tamanho: "M",
    quantidade_estoque: 25,
    cor: "Jeans Azul",
    marca: { id: 1, nome: "Bella Donna" },
    categoria: { id: 3, nome: "Calças" }
  },
  {
    _id: 8,
    nome: "Calça Pantalona Alfaiataria",
    descricao: "Calça elegante de corte amplo",
    preco: NumberDecimal("189.90"),
    tamanho: "G",
    quantidade_estoque: 12,
    cor: "Bege",
    marca: { id: 4, nome: "Elegance" },
    categoria: { id: 3, nome: "Calças" }
  },
  {
    _id: 9,
    nome: "Calça Legging Esportiva",
    descricao: "Calça legging para atividades diárias",
    preco: NumberDecimal("69.90"),
    tamanho: "M",
    quantidade_estoque: 40,
    cor: "Preto",
    marca: { id: 5, nome: "Donna Moda" },
    categoria: { id: 3, nome: "Calças" }
  },
  {
    _id: 10,
    nome: "Saia Plissada Midi",
    descricao: "Saia midi com tecido plissado",
    preco: NumberDecimal("129.90"),
    tamanho: "P",
    quantidade_estoque: 18,
    cor: "Rosa",
    marca: { id: 2, nome: "Rosa Chic" },
    categoria: { id: 4, nome: "Saias" }
  },
  {
    _id: 11,
    nome: "Saia Jeans Curta",
    descricao: "Saia jeans básica para o dia a dia",
    preco: NumberDecimal("89.90"),
    tamanho: "M",
    quantidade_estoque: 22,
    cor: "Jeans Claro",
    marca: { id: 3, nome: "Flor de Lis" },
    categoria: { id: 4, nome: "Saias" }
  },
  {
    _id: 12,
    nome: "Jaqueta de Couro Fake",
    descricao: "Jaqueta feminina estilo biker",
    preco: NumberDecimal("259.90"),
    tamanho: "M",
    quantidade_estoque: 8,
    cor: "Preto",
    marca: { id: 4, nome: "Elegance" },
    categoria: { id: 5, nome: "Jaquetas" }
  },
  {
    _id: 13,
    nome: "Casaco de Lã Alongado",
    descricao: "Casaco de inverno elegante",
    preco: NumberDecimal("399.90"),
    tamanho: "G",
    quantidade_estoque: 5,
    cor: "Vinho",
    marca: { id: 4, nome: "Elegance" },
    categoria: { id: 5, nome: "Jaquetas" }
  },
  {
    _id: 14,
    nome: "Jaqueta Jeans Oversized",
    descricao: "Jaqueta ampla de lavagem média",
    preco: NumberDecimal("179.90"),
    tamanho: "P",
    quantidade_estoque: 14,
    cor: "Jeans Azul",
    marca: { id: 1, nome: "Bella Donna" },
    categoria: { id: 5, nome: "Jaquetas" }
  },
  {
    _id: 15,
    nome: "Bolsa Tiracolo Pequena",
    descricao: "Bolsa de ombro em couro sintético",
    preco: NumberDecimal("119.90"),
    tamanho: "Único",
    quantidade_estoque: 30,
    cor: "Caramelo",
    marca: { id: 2, nome: "Rosa Chic" },
    categoria: { id: 6, nome: "Acessórios" }
  },
  {
    _id: 16,
    nome: "Cinto Fino de Couro",
    descricao: "Cinto fino com fivela dourada",
    preco: NumberDecimal("39.90"),
    tamanho: "Único",
    quantidade_estoque: 45,
    cor: "Preto",
    marca: { id: 5, nome: "Donna Moda" },
    categoria: { id: 6, nome: "Acessórios" }
  },
  {
    _id: 17,
    nome: "Lenço de Seda Estampado",
    descricao: "Lenço leve para o pescoço ou cabelo",
    preco: NumberDecimal("29.90"),
    tamanho: "Único",
    quantidade_estoque: 25,
    cor: "Multicolor",
    marca: { id: 3, nome: "Flor de Lis" },
    categoria: { id: 6, nome: "Acessórios" }
  }
]);

print("==> Inserindo vendas (itens embutidos + snapshot histórico)...");
dbRef.vendas.insertMany([
  {
    _id: 1,
    data_venda: ISODate("2024-05-10T00:00:00Z"),
    valor_total: NumberDecimal("269.80"),
    cliente: { id: 1, nome: "Maria Silva" },
    itens: [
      {
        produto_id: 1,
        produto_nome: "Vestido Floral Longo",
        qtd_vendida: 1,
        preco_unitario: NumberDecimal("149.90")
      },
      {
        produto_id: 15,
        produto_nome: "Bolsa Tiracolo Pequena",
        qtd_vendida: 1,
        preco_unitario: NumberDecimal("119.90")
      }
    ]
  },
  {
    _id: 2,
    data_venda: ISODate("2024-05-12T00:00:00Z"),
    valor_total: NumberDecimal("99.80"),
    cliente: { id: 2, nome: "Ana Oliveira" },
    itens: [
      {
        produto_id: 5,
        produto_nome: "T-shirt Algodão Estampada",
        qtd_vendida: 2,
        preco_unitario: NumberDecimal("49.90")
      }
    ]
  },
  {
    _id: 3,
    data_venda: ISODate("2024-06-01T00:00:00Z"),
    valor_total: NumberDecimal("269.80"),
    cliente: { id: 3, nome: "Juliana Santos" },
    itens: [
      {
        produto_id: 8,
        produto_nome: "Calça Pantalona Alfaiataria",
        qtd_vendida: 1,
        preco_unitario: NumberDecimal("189.90")
      },
      {
        produto_id: 4,
        produto_nome: "Blusa de Seda Básica",
        qtd_vendida: 1,
        preco_unitario: NumberDecimal("79.90")
      }
    ]
  },
  {
    _id: 4,
    data_venda: ISODate("2025-01-15T00:00:00Z"),
    valor_total: NumberDecimal("399.90"),
    cliente: { id: 4, nome: "Camila Ferreira" },
    itens: [
      {
        produto_id: 13,
        produto_nome: "Casaco de Lã Alongado",
        qtd_vendida: 1,
        preco_unitario: NumberDecimal("399.90")
      }
    ]
  }
]);

print("==> Inserindo compras (itens embutidos + snapshot histórico)...");
dbRef.compras.insertMany([
  {
    _id: 1,
    data_compra: ISODate("2024-04-20T00:00:00Z"),
    valor_total: NumberDecimal("1400.00"),
    fornecedor: { id: 1, nome: "Distribuidora Fashion Ltda" },
    itens: [
      {
        produto_id: 1,
        produto_nome: "Vestido Floral Longo",
        qtd_comprada: 10,
        preco_unitario: NumberDecimal("80.00")
      },
      {
        produto_id: 15,
        produto_nome: "Bolsa Tiracolo Pequena",
        qtd_comprada: 10,
        preco_unitario: NumberDecimal("60.00")
      }
    ]
  },
  {
    _id: 2,
    data_compra: ISODate("2024-05-05T00:00:00Z"),
    valor_total: NumberDecimal("1700.00"),
    fornecedor: { id: 2, nome: "Tecidos & Confecções Brasil" },
    itens: [
      {
        produto_id: 5,
        produto_nome: "T-shirt Algodão Estampada",
        qtd_comprada: 20,
        preco_unitario: NumberDecimal("25.00")
      },
      {
        produto_id: 7,
        produto_nome: "Calça Jeans Skinny",
        qtd_comprada: 15,
        preco_unitario: NumberDecimal("80.00")
      }
    ]
  },
  {
    _id: 3,
    data_compra: ISODate("2024-12-10T00:00:00Z"),
    valor_total: NumberDecimal("1000.00"),
    fornecedor: { id: 3, nome: "Moda Atacado S.A." },
    itens: [
      {
        produto_id: 13,
        produto_nome: "Casaco de Lã Alongado",
        qtd_comprada: 5,
        preco_unitario: NumberDecimal("200.00")
      }
    ]
  }
]);

print("==> Inicializando counters (próximo ID = max atual)...");
dbRef.counters.insertMany([
  { _id: "marcas", seq: 5 },
  { _id: "categorias", seq: 6 },
  { _id: "clientes", seq: 5 },
  { _id: "fornecedores", seq: 3 },
  { _id: "produtos", seq: 17 },
  { _id: "vendas", seq: 4 },
  { _id: "compras", seq: 3 }
]);

print("==> Resumo:");
print("  marcas:       " + dbRef.marcas.countDocuments());
print("  categorias:   " + dbRef.categorias.countDocuments());
print("  clientes:     " + dbRef.clientes.countDocuments());
print("  fornecedores: " + dbRef.fornecedores.countDocuments());
print("  produtos:     " + dbRef.produtos.countDocuments());
print("  vendas:       " + dbRef.vendas.countDocuments());
print("  compras:      " + dbRef.compras.countDocuments());
print("  counters:     " + dbRef.counters.countDocuments());
print("==> database.js concluído com sucesso.");
