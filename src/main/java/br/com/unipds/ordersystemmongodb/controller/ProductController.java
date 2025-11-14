package br.com.unipds.ordersystemmongodb.controller;

import br.com.unipds.ordersystemmongodb.document.Product;
import br.com.unipds.ordersystemmongodb.dto.ProductRequest;
import br.com.unipds.ordersystemmongodb.dto.ProductUpdateRequest;
import br.com.unipds.ordersystemmongodb.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller para produtos com MongoDB.
 *
 * CONCEITO DEMONSTRADO: FLEXIBILIDADE DE SCHEMA
 *
 * Este controller gerencia produtos com atributos dinâmicos,
 * demonstrando a principal vantagem do MongoDB sobre bancos relacionais.
 *
 * ENDPOINTS PRINCIPAIS:
 *
 * GET /api/products - Lista todos
 * GET /api/products/{id} - Busca por ID
 * GET /api/products/category/{category} - Busca por categoria
 * GET /api/products/search?name=X - Busca por nome
 * GET /api/products/available - Produtos em estoque
 * GET /api/products/spec?key=ram&value=16GB - Busca por spec dinâmica
 * POST /api/products - Cria produto
 * PUT /api/products/{id} - Atualiza produto
 * PATCH /api/products/{id}/stock?quantity=X - Atualiza estoque
 * DELETE /api/products/{id} - Desativa produto
 *
 * EXEMPLOS DE TESTES:
 *
 * 1. Criar Notebook:
 * POST /api/products
 * {
 *   "name": "Notebook Dell Inspiron",
 *   "category": "Eletrônicos",
 *   "price": 3800.00,
 *   "stock": 12,
 *   "description": "Notebook Dell para uso profissional",
 *   "specs": {
 *     "ram": "16GB",
 *     "processor": "Intel i7",
 *     "storage": "512GB SSD",
 *     "screenSize": "15.6",
 *     "os": "Windows 11"
 *   }
 * }
 *
 * 2. Criar Tênis:
 * POST /api/products
 * {
 *   "name": "Tênis Adidas Ultraboost",
 *   "category": "Moda",
 *   "price": 799.90,
 *   "stock": 25,
 *   "description": "Tênis premium para corrida",
 *   "specs": {
 *     "color": "Branco",
 *     "size": 42,
 *     "gender": "Masculino",
 *     "material": "Primeknit"
 *   }
 * }
 *
 * 3. Buscar notebooks com 16GB RAM:
 * GET /api/products/spec?key=ram&value=16GB
 *
 * 4. Buscar tênis pretos:
 * GET /api/products/spec?key=color&value=Preto
 *
 * @see Product
 * @see ProductService
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    /**
     * Lista todos os produtos ativos.
     *
     * GET /api/products
     *
     * @return Lista de produtos
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = service.findAll();
        return ResponseEntity.ok(products);
    }

    /**
     * Busca produto por ID.
     *
     * GET /api/products/{id}
     *
     * @param id ID do produto (ObjectId como String)
     * @return Produto encontrado ou 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable String id) {
        Optional<Product> product = service.findById(id);
        return product.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Busca produtos por categoria.
     *
     * GET /api/products/category/Eletrônicos
     *
     * @param category Nome da categoria
     * @return Lista de produtos da categoria
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        List<Product> products = service.findByCategory(category);
        return ResponseEntity.ok(products);
    }

    /**
     * Busca produtos por nome (partial match, case-insensitive).
     *
     * GET /api/products/search?name=notebook
     *
     * @param name Nome ou parte do nome
     * @return Lista de produtos encontrados
     */
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String name) {
        List<Product> products = service.findByName(name);
        return ResponseEntity.ok(products);
    }

    /**
     * Busca produtos disponíveis (stock > 0).
     *
     * GET /api/products/available
     *
     * @return Lista de produtos em estoque
     */
    @GetMapping("/available")
    public ResponseEntity<List<Product>> getAvailableProducts() {
        List<Product> products = service.findAvailable();
        return ResponseEntity.ok(products);
    }

    /**
     * Busca produtos por faixa de preço.
     *
     * GET /api/products/price-range?min=100&max=500
     *
     * @param min Preço mínimo
     * @param max Preço máximo
     * @return Lista de produtos na faixa
     */
    @GetMapping("/price-range")
    public ResponseEntity<List<Product>> getProductsByPriceRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        List<Product> products = service.findByPriceRange(min, max);
        return ResponseEntity.ok(products);
    }

    /**
     * Busca produtos por especificação dinâmica.
     *
     * ESTE É O ENDPOINT QUE DEMONSTRA A FLEXIBILIDADE DO MONGODB!
     *
     * Exemplos de uso:
     * - Notebooks com 16GB RAM: GET /api/products/spec?key=ram&value=16GB
     * - Tênis pretos: GET /api/products/spec?key=color&value=Preto
     * - Livros de autor: GET /api/products/spec?key=author&value=Robert Martin
     *
     * Funciona para QUALQUER campo em specs, sem precisar alterar schema!
     *
     * @param key Chave da especificação (ex: ram, color, author)
     * @param value Valor da especificação
     * @return Lista de produtos que correspondem
     */
    @GetMapping("/spec")
    public ResponseEntity<List<Product>> getProductsBySpec(
            @RequestParam String key,
            @RequestParam String value) {
        List<Product> products = service.findBySpec(key, value);
        return ResponseEntity.ok(products);
    }

    /**
     * Busca produtos por categoria e spec.
     *
     * GET /api/products/category-spec?category=Moda&key=color&value=Preto
     *
     * @param category Categoria
     * @param key Chave da spec
     * @param value Valor da spec
     * @return Lista de produtos
     */
    @GetMapping("/category-spec")
    public ResponseEntity<List<Product>> getProductsByCategoryAndSpec(
            @RequestParam String category,
            @RequestParam String key,
            @RequestParam String value) {
        List<Product> products = service.findByCategoryAndSpec(category, key, value);
        return ResponseEntity.ok(products);
    }

    /**
     * Busca produtos por categoria e faixa de preço.
     *
     * GET /api/products/category-price?category=Eletrônicos&min=1000&max=5000
     *
     * @param category Categoria
     * @param min Preço mínimo
     * @param max Preço máximo
     * @return Lista de produtos
     */
    @GetMapping("/category-price")
    public ResponseEntity<List<Product>> getProductsByCategoryAndPrice(
            @RequestParam String category,
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        List<Product> products = service.findByCategoryAndPriceRange(category, min, max);
        return ResponseEntity.ok(products);
    }

    /**
     * Cria novo produto no catálogo.
     *
     * POST /api/products
     *
     * Body exemplo (Notebook):
     * {
     *   "name": "MacBook Pro M3",
     *   "category": "Eletrônicos",
     *   "price": 12999.00,
     *   "stock": 5,
     *   "description": "MacBook Pro com chip M3",
     *   "specs": {
     *     "ram": "32GB",
     *     "processor": "Apple M3 Pro",
     *     "storage": "1TB SSD",
     *     "screenSize": "16 polegadas"
     *   }
     * }
     *
     * @param request Dados do produto
     * @return Produto criado com ID
     */
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody ProductRequest request) {
        Product product = new Product(
                request.name(),
                request.category(),
                request.price(),
                request.stock()
        );
        product.setDescription(request.description());
        product.setSpecs(request.specs());

        Product created = service.create(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Atualiza produto existente.
     *
     * PUT /api/products/{id}
     *
     * @param id ID do produto
     * @param request Dados atualizados
     * @return Produto atualizado ou 404
     */
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable String id,
            @RequestBody ProductUpdateRequest request) {

        if (!id.equals(request.id())) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Product> existingProduct = service.findById(id);
        if (existingProduct.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Product product = existingProduct.get();
        product.setName(request.name());
        product.setCategory(request.category());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setDescription(request.description());
        product.setSpecs(request.specs());
        if (request.active() != null) {
            product.setActive(request.active());
        }

        Product updated = service.update(product);
        return ResponseEntity.ok(updated);
    }

    /**
     * Atualiza apenas o estoque do produto.
     *
     * PATCH /api/products/{id}/stock?quantity=50
     *
     * @param id ID do produto
     * @param quantity Nova quantidade
     * @return Produto atualizado ou 404
     */
    @PatchMapping("/{id}/stock")
    public ResponseEntity<Product> updateStock(
            @PathVariable String id,
            @RequestParam Integer quantity) {
        Optional<Product> updated = service.updateStock(id, quantity);
        return updated.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Desativa produto (soft delete).
     *
     * DELETE /api/products/{id}
     *
     * @param id ID do produto
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateProduct(@PathVariable String id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deleta produto permanentemente (hard delete).
     *
     * DELETE /api/products/{id}/permanent
     *
     * Use com cuidado!
     *
     * @param id ID do produto
     * @return 204 No Content
     */
    @DeleteMapping("/{id}/permanent")
    public ResponseEntity<Void> deleteProductPermanently(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Conta produtos por categoria.
     *
     * GET /api/products/category/Eletrônicos/count
     *
     * @param category Categoria
     * @return Contagem
     */
    @GetMapping("/category/{category}/count")
    public ResponseEntity<CountResponse> countByCategory(@PathVariable String category) {
        long count = service.countByCategory(category);
        return ResponseEntity.ok(new CountResponse(category, count));
    }

    /**
     * DTO para resposta de contagem
     */
    public record CountResponse(String category, long count) {}
}
