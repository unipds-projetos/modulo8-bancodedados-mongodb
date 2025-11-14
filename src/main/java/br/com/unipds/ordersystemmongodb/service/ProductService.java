package br.com.unipds.ordersystemmongodb.service;

import br.com.unipds.ordersystemmongodb.document.Product;
import br.com.unipds.ordersystemmongodb.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Serviço para gerenciar catálogo de produtos no MongoDB.
 *
 * CONCEITOS DEMONSTRADOS:
 * - Operações CRUD com MongoDB
 * - Queries em campos dinâmicos (specs)
 * - Busca por categoria e atributos específicos
 * - Sem transações (MongoDB suporta, mas não é obrigatório para casos simples)
 *
 * DIFERENÇAS vs ProductService (MySQL/JPA):
 * - Sem @Transactional (MongoDB tem transações, mas são opcionais)
 * - IDs são Strings (ObjectId do MongoDB)
 * - Pode buscar dentro de subdocumentos (specs.*)
 * - Mais flexível para dados semi-estruturados
 *
 * CASOS DE USO:
 * 1. E-commerce com produtos variados
 * 2. Catálogos com atributos dinâmicos
 * 3. Sistemas que precisam adicionar campos sem migração de schema
 * 4. Alto volume de leituras com estrutura variável
 *
 * @see Product
 * @see ProductRepository
 */
@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    /**
     * Busca produto por ID.
     *
     * @param id ID do produto (ObjectId como String)
     * @return Optional com produto se encontrado
     */
    public Optional<Product> findById(String id) {
        return repository.findById(id);
    }

    /**
     * Busca todos os produtos ativos.
     *
     * @return Lista de produtos
     */
    public List<Product> findAll() {
        return repository.findByActiveTrue();
    }

    /**
     * Busca produtos por categoria.
     *
     * EXEMPLO:
     * findByCategory("Eletrônicos") → retorna notebooks, celulares, etc.
     *
     * @param category Nome da categoria
     * @return Lista de produtos da categoria
     */
    public List<Product> findByCategory(String category) {
        return repository.findByCategoryAndActiveTrue(category);
    }

    /**
     * Busca produtos por nome (partial match, case-insensitive).
     *
     * EXEMPLO:
     * findByName("nike") → retorna "Tênis Nike Air Zoom", "Nike Revolution", etc.
     *
     * @param name Nome ou parte do nome
     * @return Lista de produtos encontrados
     */
    public List<Product> findByName(String name) {
        return repository.findByNameContaining(name);
    }

    /**
     * Busca produtos por faixa de preço.
     *
     * @param minPrice Preço mínimo
     * @param maxPrice Preço máximo
     * @return Lista de produtos na faixa
     */
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return repository.findByPriceBetweenAndActiveTrue(minPrice, maxPrice);
    }

    /**
     * Busca produtos disponíveis (stock > 0).
     *
     * @return Lista de produtos em estoque
     */
    public List<Product> findAvailable() {
        return repository.findAvailableProducts();
    }

    /**
     * Busca produtos por atributo específico em specs.
     *
     * EXEMPLOS DE USO:
     *
     * 1. Notebooks com 16GB de RAM:
     *    findBySpec("ram", "16GB")
     *
     * 2. Tênis pretos:
     *    findBySpec("color", "Preto")
     *
     * 3. Livros de um autor:
     *    findBySpec("author", "Robert C. Martin")
     *
     * Esta é a grande vantagem do MongoDB: buscar em campos que nem todos
     * os produtos têm, sem precisar de schema fixo ou tabelas auxiliares.
     *
     * @param specKey Chave da especificação
     * @param specValue Valor da especificação
     * @return Lista de produtos que correspondem
     */
    public List<Product> findBySpec(String specKey, Object specValue) {
        return repository.findBySpecValue(specKey, specValue);
    }

    /**
     * Busca produtos por categoria e spec específica.
     *
     * EXEMPLO:
     * Buscar tênis pretos:
     * findByCategoryAndSpec("Moda", "color", "Preto")
     *
     * @param category Categoria
     * @param specKey Chave da spec
     * @param specValue Valor da spec
     * @return Lista de produtos
     */
    public List<Product> findByCategoryAndSpec(String category, String specKey, Object specValue) {
        return repository.findByCategoryAndSpecValue(category, specKey, specValue);
    }

    /**
     * Busca produtos por categoria e faixa de preço.
     *
     * @param category Categoria
     * @param minPrice Preço mínimo
     * @param maxPrice Preço máximo
     * @return Lista de produtos
     */
    public List<Product> findByCategoryAndPriceRange(
            String category, BigDecimal minPrice, BigDecimal maxPrice) {
        return repository.findByCategoryAndPriceRange(category, minPrice, maxPrice);
    }

    /**
     * Cria novo produto no catálogo.
     *
     * EXEMPLO:
     * Product notebook = new Product("Notebook Dell", "Eletrônicos", 4000.00, 10);
     * notebook.setSpecs(Map.of("ram", "32GB", "processor", "Intel i9"));
     * create(notebook);
     *
     * @param product Produto a ser criado
     * @return Produto criado com ID gerado
     */
    public Product create(Product product) {
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        product.setActive(true);
        return repository.save(product);
    }

    /**
     * Atualiza produto existente.
     *
     * @param product Produto com dados atualizados
     * @return Produto atualizado
     */
    public Product update(Product product) {
        product.setUpdatedAt(LocalDateTime.now());
        return repository.save(product);
    }

    /**
     * Atualiza apenas o estoque do produto.
     *
     * @param id ID do produto
     * @param newStock Nova quantidade
     * @return Optional com produto atualizado
     */
    public Optional<Product> updateStock(String id, Integer newStock) {
        Optional<Product> optionalProduct = repository.findById(id);
        if (optionalProduct.isPresent()) {
            Product product = optionalProduct.get();
            product.setStock(newStock);
            product.setUpdatedAt(LocalDateTime.now());
            return Optional.of(repository.save(product));
        }
        return Optional.empty();
    }

    /**
     * Desativa produto (soft delete).
     *
     * Mantemos o produto no banco mas marcamos como inativo.
     * Vantagem: histórico preservado, pode reativar depois.
     *
     * @param id ID do produto
     */
    public void deactivate(String id) {
        repository.findById(id).ifPresent(product -> {
            product.setActive(false);
            product.setUpdatedAt(LocalDateTime.now());
            repository.save(product);
        });
    }

    /**
     * Deleta produto permanentemente (hard delete).
     *
     * Use com cuidado! Perda de dados irreversível.
     *
     * @param id ID do produto
     */
    public void delete(String id) {
        repository.deleteById(id);
    }

    /**
     * Conta produtos por categoria.
     *
     * @param category Categoria
     * @return Quantidade de produtos
     */
    public long countByCategory(String category) {
        return repository.countByCategoryAndActiveTrue(category);
    }
}
