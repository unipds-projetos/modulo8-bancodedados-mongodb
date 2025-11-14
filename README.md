# OrderSystem - MongoDB

Sistema de pedidos utilizando MongoDB como banco de dados NoSQL orientado a documentos, demonstrando a flexibilidade de schema para catálogo de produtos heterogêneos.

## Tecnologias Utilizadas

- **Spring Boot 3.5.7** - Framework principal
- **Spring Data MongoDB** - Persistência e queries
- **MongoDB 8.0** - Banco de dados NoSQL orientado a documentos
- **Docker Compose** - Orquestração de containers
- **Java 21** - Linguagem de programação
- **Maven** - Gerenciamento de dependências

## Estrutura do Projeto

```
src/main/java/br/com/unipds/ordersystemmongodb/
├── document/
│   └── Product.java              # Documento MongoDB com schema flexível
├── repository/
│   └── ProductRepository.java    # Interface com queries MongoDB
├── service/
│   └── ProductService.java       # Lógica de negócio
├── controller/
│   └── ProductController.java    # API REST
├── dto/
│   ├── ProductRequest.java       # DTO para criação
│   └── ProductUpdateRequest.java # DTO para atualização
└── enums/
    └── OrderStatus.java          # Enum de status de pedido
```

## Schema Flexível do MongoDB

### Conceito Demonstrado: FLEXIBILIDADE DE SCHEMA

No modelo relacional (MySQL), precisaríamos criar várias tabelas:
- `product_attributes`
- `attribute_values`
- `product_attribute_values` (tabela de junção)

Com MongoDB, cada produto pode ter sua própria estrutura de atributos armazenados no campo `specs` como um Map dinâmico.

### Exemplos de Documentos

#### Notebook:
```json
{
  "_id": "507f1f77bcf86cd799439011",
  "name": "Notebook Dell Inspiron",
  "category": "Eletrônicos",
  "price": 3500.00,
  "stock": 12,
  "description": "Notebook Dell para uso profissional",
  "specs": {
    "ram": "16GB",
    "processor": "Intel i7",
    "storage": "512GB SSD",
    "screenSize": "15.6",
    "os": "Windows 11"
  },
  "createdAt": "2025-01-15T10:30:00",
  "updatedAt": "2025-01-15T10:30:00",
  "active": true
}
```

#### Tênis:
```json
{
  "_id": "507f1f77bcf86cd799439012",
  "name": "Tênis Nike Air Zoom",
  "category": "Moda",
  "price": 599.90,
  "stock": 25,
  "description": "Tênis premium para corrida",
  "specs": {
    "color": "Preto",
    "size": 42,
    "gender": "Masculino",
    "material": "Mesh"
  },
  "createdAt": "2025-01-15T10:35:00",
  "updatedAt": "2025-01-15T10:35:00",
  "active": true
}
```

#### Livro:
```json
{
  "_id": "507f1f77bcf86cd799439013",
  "name": "Clean Code",
  "category": "Livros",
  "price": 89.90,
  "stock": 50,
  "description": "Guia de boas práticas de programação",
  "specs": {
    "author": "Robert C. Martin",
    "isbn": "978-0132350884",
    "pages": 464,
    "publisher": "Prentice Hall"
  },
  "createdAt": "2025-01-15T10:40:00",
  "updatedAt": "2025-01-15T10:40:00",
  "active": true
}
```

### Vantagens do Schema Flexível

- **Schema flexível**: Cada produto pode ter atributos diferentes
- **Sem necessidade de JOINs complexos**: Dados desnormalizados em um único documento
- **Fácil adicionar novos tipos de produtos**: Sem migração de schema
- **Performance superior para leituras**: Dados relacionados em um único documento
- **Queries em campos dinâmicos**: Buscar por `specs.ram`, `specs.color`, etc.

### Quando Usar MongoDB

- Catálogos com produtos muito heterogêneos
- Necessidade de adicionar atributos dinamicamente
- Alto volume de leituras vs escritas
- Estruturas de dados variáveis por categoria
- Dados hierárquicos ou aninhados
- Escalabilidade horizontal (sharding)

## Configuração do MongoDB

### application.yml

```yaml
spring:
  application:
    name: ordersystem-mongodb

  data:
    mongodb:
      host: localhost
      port: 27017
      database: ordersystem_db
      username: admin
      password: admin123
      authentication-database: admin
      auto-index-creation: true
```

### Índices Criados Automaticamente

O Spring Data MongoDB cria índices automaticamente para campos anotados com `@Indexed`:

- `name` - Busca rápida por nome de produto
- `category` - Busca rápida por categoria
- `createdAt` - Ordenação por data de criação

## Como Executar

### 1. Subir MongoDB via Docker Compose

```bash
docker-compose up -d
```

Isso irá criar:
- Container MongoDB 8.0 na porta 27017
- Usuário admin com senha admin123
- Volumes persistentes para dados
- Healthcheck automático

### 2. Verificar saúde do container

```bash
# Verificar status
docker-compose ps

# Logs do MongoDB
docker-compose logs mongodb

# Testar conectividade
docker exec -it ordersystem-mongodb mongosh --eval "db.adminCommand('ping')"
```

### 3. Executar a aplicação

```bash
mvn spring-boot:run
```

A aplicação estará disponível em `http://localhost:8080`

### 4. Verificar dados no MongoDB

```bash
# Entrar no container MongoDB
docker exec -it ordersystem-mongodb mongosh -u admin -p admin123

# Usar o banco de dados
use ordersystem_db

# Listar coleções
show collections

# Contar produtos
db.products.countDocuments()

# Visualizar produtos
db.products.find().pretty()

# Buscar produtos por categoria
db.products.find({ "category": "Eletrônicos" })

# Buscar produtos por spec específica
db.products.find({ "specs.ram": "16GB" })
```

## API REST

### Endpoints Disponíveis

| Método | Endpoint | Descrição | Exemplo |
|--------|----------|-----------|---------|
| GET | `/api/products` | Lista todos os produtos | - |
| GET | `/api/products/{id}` | Busca por ID | `507f1f77bcf86cd799439011` |
| GET | `/api/products/category/{category}` | Busca por categoria | `Eletrônicos` |
| GET | `/api/products/search?name=X` | Busca por nome | `nike` |
| GET | `/api/products/available` | Lista produtos disponíveis | stock > 0 |
| GET | `/api/products/price-range?min=X&max=Y` | Busca por faixa de preço | `min=100&max=500` |
| GET | `/api/products/spec?key=X&value=Y` | Busca por spec dinâmica | `key=ram&value=16GB` |
| GET | `/api/products/category-spec?...` | Busca por categoria e spec | `category=Moda&key=color&value=Preto` |
| GET | `/api/products/category-price?...` | Busca por categoria e preço | `category=Eletrônicos&min=1000&max=5000` |
| GET | `/api/products/category/{category}/count` | Conta produtos por categoria | `Eletrônicos` |
| POST | `/api/products` | Cria novo produto | Ver exemplo abaixo |
| PUT | `/api/products/{id}` | Atualiza produto | Ver exemplo abaixo |
| PATCH | `/api/products/{id}/stock?quantity=X` | Atualiza estoque | `quantity=50` |
| DELETE | `/api/products/{id}` | Desativa produto (soft delete) | - |
| DELETE | `/api/products/{id}/permanent` | Deleta permanentemente | - |

### Exemplos de Requisições

#### 1. Criar Notebook

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "MacBook Pro M3",
    "category": "Eletrônicos",
    "price": 12999.00,
    "stock": 5,
    "description": "MacBook Pro com chip M3",
    "specs": {
      "ram": "32GB",
      "processor": "Apple M3 Pro",
      "storage": "1TB SSD",
      "screenSize": "16 polegadas",
      "os": "macOS Sonoma"
    }
  }'
```

#### 2. Criar Tênis

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Tênis Adidas Ultraboost",
    "category": "Moda",
    "price": 799.90,
    "stock": 25,
    "description": "Tênis premium para corrida",
    "specs": {
      "color": "Branco",
      "size": 42,
      "gender": "Masculino",
      "material": "Primeknit"
    }
  }'
```

#### 3. Criar Livro

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Domain-Driven Design",
    "category": "Livros",
    "price": 125.00,
    "stock": 30,
    "description": "Atacando as complexidades no coração do software",
    "specs": {
      "author": "Eric Evans",
      "isbn": "978-8550800653",
      "pages": 528,
      "publisher": "Alta Books"
    }
  }'
```

#### 4. Buscar notebooks com 16GB RAM

```bash
curl "http://localhost:8080/api/products/spec?key=ram&value=16GB"
```

#### 5. Buscar tênis pretos

```bash
curl "http://localhost:8080/api/products/spec?key=color&value=Preto"
```

#### 6. Buscar produtos na categoria Eletrônicos entre R$ 1000 e R$ 5000

```bash
curl "http://localhost:8080/api/products/category-price?category=Eletrônicos&min=1000&max=5000"
```

#### 7. Atualizar estoque

```bash
curl -X PATCH "http://localhost:8080/api/products/{id}/stock?quantity=50"
```

#### 8. Desativar produto (soft delete)

```bash
curl -X DELETE http://localhost:8080/api/products/{id}
```

## Queries MongoDB Avançadas

### 1. Busca por Specs Dinâmicas

O grande diferencial do MongoDB é a capacidade de buscar em campos que nem todos os documentos possuem:

```java
@Query("{ 'specs.?0': ?1, 'active': true }")
List<Product> findBySpecValue(String specKey, Object specValue);
```

Exemplo de query gerada:
```javascript
db.products.find({ "specs.ram": "16GB", "active": true })
```

### 2. Busca por Categoria e Spec

```java
@Query("{ 'category': ?0, 'specs.?1': ?2, 'active': true }")
List<Product> findByCategoryAndSpecValue(String category, String specKey, Object specValue);
```

Exemplo de query gerada:
```javascript
db.products.find({
  "category": "Moda",
  "specs.color": "Preto",
  "active": true
})
```

### 3. Busca com Regex (Case-Insensitive)

```java
@Query("{ 'name': { $regex: ?0, $options: 'i' }, 'active': true }")
List<Product> findByNameContaining(String name);
```

Exemplo de query gerada:
```javascript
db.products.find({
  "name": { $regex: "nike", $options: "i" },
  "active": true
})
```

### 4. Busca por Faixa de Preço

```java
@Query("{ 'category': ?0, 'price': { $gte: ?1, $lte: ?2 }, 'active': true }")
List<Product> findByCategoryAndPriceRange(String category, BigDecimal minPrice, BigDecimal maxPrice);
```

Exemplo de query gerada:
```javascript
db.products.find({
  "category": "Eletrônicos",
  "price": { $gte: 1000, $lte: 5000 },
  "active": true
})
```

## MongoDB vs MySQL - Comparação

| Aspecto | MongoDB | MySQL |
|---------|---------|-------|
| **Tipo** | NoSQL Orientado a Documentos | SQL Relacional |
| **Schema** | Flexível (schemaless) | Rígido (definido) |
| **Estrutura** | Documentos JSON (BSON) | Tabelas com linhas |
| **Relacionamentos** | Subdocumentos ou referências | JOINs entre tabelas |
| **Escalabilidade** | Horizontal (sharding nativo) | Vertical (mais recursos) |
| **Transações** | Multi-documento (desde v4.0) | ACID completo |
| **Queries** | JSON/BSON queries | SQL |
| **Alteração de Schema** | Sem migração | Requer migrations |
| **Performance Leitura** | Muito rápida (dados desnormalizados) | Rápida (com índices) |
| **Uso Ideal** | Dados semi-estruturados, catálogos | Dados estruturados, finanças |

## Casos de Uso Ideais

### Quando usar MongoDB

- **E-commerce com produtos variados**
Produtos de categorias diferentes com atributos únicos

- **Catálogos flexíveis**
Necessidade de adicionar campos dinamicamente

- **Content Management Systems (CMS)**
Estruturas de conteúdo variáveis

- **Real-time Analytics**
Alto volume de leituras, dados desnormalizados

- **IoT e Logs**
Grande volume de dados de sensores/eventos

- **Mobile e Gaming**
Dados hierárquicos, schemas evolutivos

### Quando NÃO usar MongoDB

- **Transações financeiras complexas**
Use PostgreSQL ou MySQL

- **Relacionamentos complexos e normalizados**
SQL é melhor para muitos JOINs

- **Agregações complexas**
SQL tem sintaxe mais madura

- **Schemas muito estáveis**
MySQL é mais eficiente se schema não muda

## Arquitetura do Sistema

```
┌─────────────┐      ┌─────────────┐      ┌─────────────┐
│   Client    │─────▶│   Spring    │─────▶│   MongoDB   │
│  (Browser)  │      │    Boot     │      │   Database  │
└─────────────┘      └─────────────┘      └─────────────┘
                            │
                            ▼
                  ┌──────────────────┐
                  │  Spring Data     │
                  │  MongoDB         │
                  │  - MongoTemplate │
                  │  - Repositories  │
                  └──────────────────┘
```

## Operadores MongoDB Úteis

### Comparação
- `$eq` - Igual
- `$ne` - Diferente
- `$gt` - Maior que
- `$gte` - Maior ou igual
- `$lt` - Menor que
- `$lte` - Menor ou igual
- `$in` - Valor está em array
- `$nin` - Valor não está em array

### Lógicos
- `$and` - E lógico
- `$or` - Ou lógico
- `$not` - Negação
- `$nor` - NOR lógico

### Texto
- `$regex` - Busca com regex
- `$text` - Busca full-text
- `$search` - Busca textual

### Array
- `$all` - Todos os elementos
- `$elemMatch` - Elemento que corresponde
- `$size` - Tamanho do array

### Subdocumentos
- `specs.ram` - Campo em subdocumento
- `specs.color` - Acesso direto a campo aninhado

## Comandos Úteis MongoDB

### Conectar ao MongoDB

```bash
# Via Docker
docker exec -it ordersystem-mongodb mongosh -u admin -p admin123

# Local
mongosh "mongodb://admin:admin123@localhost:27017/ordersystem_db?authSource=admin"
```

### Queries Básicas

```javascript
// Usar banco de dados
use ordersystem_db

// Listar coleções
show collections

// Contar documentos
db.products.countDocuments()

// Listar todos produtos
db.products.find().pretty()

// Buscar por categoria
db.products.find({ "category": "Eletrônicos" })

// Buscar por spec específica
db.products.find({ "specs.ram": "16GB" })

// Buscar por faixa de preço
db.products.find({ "price": { $gte: 100, $lte: 500 } })

// Buscar por nome (regex case-insensitive)
db.products.find({ "name": { $regex: "nike", $options: "i" } })

// Projeção (retornar apenas campos específicos)
db.products.find({}, { "name": 1, "price": 1, "category": 1 })

// Ordenar por preço
db.products.find().sort({ "price": -1 })

// Limitar resultados
db.products.find().limit(10)

// Agregar por categoria
db.products.aggregate([
  { $group: { _id: "$category", total: { $sum: 1 } } }
])
```

### Operações de Manutenção

```javascript
// Criar índice
db.products.createIndex({ "category": 1 })

// Listar índices
db.products.getIndexes()

// Remover índice
db.products.dropIndex("category_1")

// Estatísticas da coleção
db.products.stats()

// Verificar tamanho
db.products.totalSize()

// Backup de coleção
mongodump --db ordersystem_db --collection products --out /backup

// Restore de coleção
mongorestore --db ordersystem_db --collection products /backup/ordersystem_db/products.bson
```

## Soft Delete vs Hard Delete

### Soft Delete (Recomendado)

```bash
DELETE /api/products/{id}
```

- Marca o produto como `active: false`
- Mantém histórico no banco
- Pode ser reativado posteriormente
- Queries filtram automaticamente por `active: true`

### Hard Delete (Use com cuidado!)

```bash
DELETE /api/products/{id}/permanent
```

- Remove permanentemente do banco
- Perda de dados irreversível
- Use apenas quando necessário

## Monitoramento

### Verificar Performance

```javascript
// Explicar query (plan de execução)
db.products.find({ "category": "Eletrônicos" }).explain("executionStats")

// Estatísticas do servidor
db.serverStatus()

// Status de replicação
rs.status()

// Conexões ativas
db.currentOp()
```

### Logs do MongoDB

```bash
# Via Docker
docker logs ordersystem-mongodb

# Com filtro
docker logs ordersystem-mongodb | grep "slow query"
```

## Boas Práticas

### Recomendações

- Usar índices para campos pesquisados frequentemente
- Desnormalizar dados quando apropriado (evitar JOINs)
- Limitar tamanho de documentos (máx 16MB)
- Usar projeções para retornar apenas campos necessários
- Implementar soft delete para preservar histórico
- Usar agregação para queries complexas
- Monitorar slow queries
- Fazer backup regularmente

### O que evitar

- Subdocumentos muito grandes (> 100 elementos)
- Arrays que crescem indefinidamente
- Muitos índices (impacta writes)
- Queries sem índices em produção
- Documentos com muitos níveis de aninhamento (> 3 níveis)
- Hard deletes sem necessidade real

## Troubleshooting

### MongoDB não conecta

```bash
# 1. Verificar se container está rodando
docker-compose ps

# 2. Verificar logs
docker logs ordersystem-mongodb

# 3. Testar conectividade
docker exec -it ordersystem-mongodb mongosh --eval "db.adminCommand('ping')"

# 4. Verificar credenciais
# Verifique application.yml e docker-compose.yml
```

### Aplicação não inicia

```bash
# 1. Verificar se MongoDB está acessível
telnet localhost 27017

# 2. Verificar configurações em application.yml
# 3. Verificar logs da aplicação
mvn spring-boot:run

# 4. Testar autenticação manual
mongosh "mongodb://admin:admin123@localhost:27017/?authSource=admin"
```

### Query muito lenta

```javascript
// 1. Verificar se existe índice
db.products.getIndexes()

// 2. Analisar query
db.products.find({ "category": "Eletrônicos" }).explain("executionStats")

// 3. Criar índice se necessário
db.products.createIndex({ "category": 1 })

// 4. Verificar tamanho da coleção
db.products.stats()
```

## Recursos Adicionais

- [MongoDB Documentation](https://docs.mongodb.com/)
- [Spring Data MongoDB Reference](https://docs.spring.io/spring-data/mongodb/reference/)
- [MongoDB University](https://university.mongodb.com/)
- [MongoDB Query Operators](https://docs.mongodb.com/manual/reference/operator/query/)
- [Spring Boot with MongoDB Tutorial](https://spring.io/guides/gs/accessing-data-mongodb/)

## Autor

Projeto desenvolvido para fins educacionais - Pós-graduação Java - UniPDS

**Rodrigo Fernandes - RAMBO**

---

## Licença

Este projeto é livre para uso educacional.