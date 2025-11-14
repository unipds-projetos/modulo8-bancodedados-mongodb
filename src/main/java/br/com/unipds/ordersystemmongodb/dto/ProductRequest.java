package br.com.unipds.ordersystemmongodb.dto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO para requisição de criação/atualização de produto no catálogo MongoDB.
 *
 * Demonstra como receber dados dinâmicos via API REST.
 *
 * EXEMPLO DE REQUEST JSON:
 *
 * Notebook:
 * {
 *   "name": "Notebook Lenovo IdeaPad",
 *   "category": "Eletrônicos",
 *   "price": 3500.00,
 *   "stock": 15,
 *   "description": "Notebook para uso profissional",
 *   "specs": {
 *     "ram": "16GB",
 *     "processor": "Intel i7 11th Gen",
 *     "storage": "512GB SSD",
 *     "screenSize": "15.6 polegadas",
 *     "os": "Windows 11"
 *   }
 * }
 *
 * Tênis:
 * {
 *   "name": "Tênis Nike Air Zoom Pegasus",
 *   "category": "Moda",
 *   "price": 599.90,
 *   "stock": 30,
 *   "description": "Tênis esportivo para corrida",
 *   "specs": {
 *     "color": "Preto",
 *     "size": 42,
 *     "gender": "Masculino",
 *     "material": "Mesh e borracha"
 *   }
 * }
 *
 * Livro:
 * {
 *   "name": "Clean Code",
 *   "category": "Livros",
 *   "price": 89.90,
 *   "stock": 50,
 *   "description": "Guia de boas práticas de programação",
 *   "specs": {
 *     "author": "Robert C. Martin",
 *     "isbn": "978-0132350884",
 *     "pages": 464,
 *     "publisher": "Prentice Hall",
 *     "language": "Inglês"
 *   }
 * }
 */
public record ProductRequest(
        String name,
        String category,
        BigDecimal price,
        Integer stock,
        String description,
        Map<String, Object> specs
) {
}
