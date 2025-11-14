package br.com.unipds.ordersystemmongodb.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Documento MongoDB para catálogo de produtos com schema flexível.
 *
 * CONCEITO DEMONSTRADO: FLEXIBILIDADE DE SCHEMA
 *
 * No modelo relacional (MySQL), precisaríamos criar várias tabelas:
 * - product_attributes
 * - attribute_values
 * - product_attribute_values (tabela de junção)
 *
 * Com MongoDB, cada produto pode ter sua própria estrutura de atributos
 * armazenados no campo "specs" como um Map dinâmico.
 *
 * EXEMPLOS:
 *
 * Notebook:
 * {
 *   "_id": "101",
 *   "name": "Notebook Lenovo",
 *   "category": "Eletrônicos",
 *   "price": 3500.00,
 *   "specs": {
 *     "ram": "16GB",
 *     "processor": "Intel i7",
 *     "storage": "512GB SSD"
 *   }
 * }
 *
 * Tênis:
 * {
 *   "_id": "102",
 *   "name": "Tênis Nike Air Zoom",
 *   "category": "Moda",
 *   "price": 599.90,
 *   "specs": {
 *     "color": "Preto",
 *     "size": 42
 *   }
 * }
 *
 * Livro:
 * {
 *   "_id": "103",
 *   "name": "Clean Code",
 *   "category": "Livros",
 *   "price": 89.90,
 *   "specs": {
 *     "author": "Robert C. Martin",
 *     "isbn": "978-0132350884",
 *     "pages": 464
 *   }
 * }
 *
 * VANTAGENS:
 * - Schema flexível: cada produto pode ter atributos diferentes
 * - Sem necessidade de JOINs complexos
 * - Fácil adicionar novos tipos de produtos
 * - Performance superior para leituras (dados desnormalizados)
 *
 * QUANDO USAR:
 * - Catálogos com produtos muito heterogêneos
 * - Necessidade de adicionar atributos dinamicamente
 * - Alto volume de leituras vs escritas
 * - Estruturas de dados variáveis por categoria
 *
 * @see br.com.unipds.ordersystemmongodb.repository.ProductRepository
 */
@Document(collection = "products")
public class Product {

    @Id
    private String id;

    @Indexed
    private String name;

    @Indexed
    private String category;

    private BigDecimal price;

    private Integer stock;

    private String description;

    /**
     * Campo dinâmico que armazena especificações/atributos específicos
     * de cada tipo de produto.
     *
     * Este Map pode conter qualquer combinação de chave-valor:
     * - Para eletrônicos: ram, processor, storage, etc.
     * - Para roupas: color, size, material, etc.
     * - Para livros: author, isbn, pages, etc.
     *
     * MongoDB armazena isso como um subdocumento BSON.
     */
    private Map<String, Object> specs;

    @Indexed
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private boolean active;

    public Product() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.active = true;
    }

    public Product(String name, String category, BigDecimal price, Integer stock) {
        this();
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    // Getters e Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, Object> getSpecs() {
        return specs;
    }

    public void setSpecs(Map<String, Object> specs) {
        this.specs = specs;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", specs=" + specs +
                ", active=" + active +
                '}';
    }
}
