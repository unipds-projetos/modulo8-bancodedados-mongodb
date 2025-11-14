package br.com.unipds.ordersystemmongodb.repository;

import br.com.unipds.ordersystemmongodb.document.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository MongoDB para Product.
 *
 * CONCEITOS DEMONSTRADOS:
 * - MongoRepository: Interface do Spring Data MongoDB
 * - Queries derivadas: findByCategory, findByName, etc.
 * - @Query com JSON nativo do MongoDB
 * - Queries em campos aninhados (specs.*)
 *
 * DIFERENÇAS vs JPA Repository:
 * - Sem SQL, usa queries MongoDB (JSON)
 * - Pode buscar dentro de subdocumentos (specs.ram, specs.color, etc.)
 * - Sem necessidade de JOINs
 * - Operadores MongoDB: $regex, $gte, $lte, $and, $or, etc.
 *
 * EXEMPLOS DE USO:
 *
 * 1. Buscar todos notebooks:
 *    findByCategory("Eletrônicos")
 *
 * 2. Buscar produtos com RAM específica:
 *    findBySpecValue("ram", "16GB")
 *
 * 3. Buscar por faixa de preço:
 *    findByPriceBetween(100.00, 500.00)
 *
 * @see Product
 */
@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    /**
     * Busca produtos por categoria.
     *
     * Query derivada - Spring Data MongoDB gera automaticamente:
     * db.products.find({ "category": category, "active": true })
     *
     * @param category Nome da categoria
     * @return Lista de produtos da categoria
     */
    List<Product> findByCategoryAndActiveTrue(String category);

    /**
     * Busca produtos por nome (case-insensitive, partial match).
     *
     * Usa regex do MongoDB para busca textual flexível.
     *
     * @param name Nome ou parte do nome
     * @return Lista de produtos encontrados
     */
    @Query("{ 'name': { $regex: ?0, $options: 'i' }, 'active': true }")
    List<Product> findByNameContaining(String name);

    /**
     * Busca produtos por faixa de preço.
     *
     * Query derivada:
     * db.products.find({ "price": { $gte: minPrice, $lte: maxPrice }, "active": true })
     *
     * @param minPrice Preço mínimo
     * @param maxPrice Preço máximo
     * @return Lista de produtos na faixa
     */
    List<Product> findByPriceBetweenAndActiveTrue(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Busca produtos com estoque maior que zero.
     *
     * @return Lista de produtos disponíveis
     */
    @Query("{ 'stock': { $gt: 0 }, 'active': true }")
    List<Product> findAvailableProducts();

    /**
     * Busca produtos por valor específico em specs.
     *
     * EXEMPLO DE QUERY EM CAMPO DINÂMICO:
     * Para buscar notebooks com "16GB" de RAM:
     * findBySpecValue("ram", "16GB")
     *
     * MongoDB query:
     * db.products.find({ "specs.ram": "16GB", "active": true })
     *
     * IMPORTANTE: O campo especificado em specKey deve existir no subdocumento specs.
     * Esta é a grande vantagem do MongoDB - buscar em campos dinâmicos sem schema fixo.
     *
     * @param specKey Chave da especificação (ex: "ram", "color", "author")
     * @param specValue Valor da especificação (ex: "16GB", "Preto", "Robert Martin")
     * @return Lista de produtos que correspondem
     */
    @Query("{ 'specs.?0': ?1, 'active': true }")
    List<Product> findBySpecValue(String specKey, Object specValue);

    /**
     * Busca produtos por categoria e valor de spec.
     *
     * EXEMPLO:
     * Buscar tênis pretos:
     * findByCategoryAndSpecValue("Moda", "color", "Preto")
     *
     * @param category Categoria do produto
     * @param specKey Chave da especificação
     * @param specValue Valor da especificação
     * @return Lista de produtos encontrados
     */
    @Query("{ 'category': ?0, 'specs.?1': ?2, 'active': true }")
    List<Product> findByCategoryAndSpecValue(String category, String specKey, Object specValue);

    /**
     * Busca produtos por múltiplos critérios: categoria e faixa de preço.
     *
     * @param category Categoria
     * @param minPrice Preço mínimo
     * @param maxPrice Preço máximo
     * @return Lista de produtos
     */
    @Query("{ 'category': ?0, 'price': { $gte: ?1, $lte: ?2 }, 'active': true }")
    List<Product> findByCategoryAndPriceRange(String category, BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * Conta produtos por categoria.
     *
     * @param category Categoria
     * @return Quantidade de produtos
     */
    long countByCategoryAndActiveTrue(String category);

    /**
     * Busca todas as categorias distintas.
     *
     * Nota: Para agregações mais complexas, use MongoTemplate diretamente.
     *
     * @return Lista de produtos ativos
     */
    List<Product> findByActiveTrue();
}
