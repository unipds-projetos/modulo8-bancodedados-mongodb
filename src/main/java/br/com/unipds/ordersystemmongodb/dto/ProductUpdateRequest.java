package br.com.unipds.ordersystemmongodb.dto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO para atualização de produto no catálogo MongoDB.
 *
 * Inclui o ID do produto para identificação.
 */
public record ProductUpdateRequest(
        String id,
        String name,
        String category,
        BigDecimal price,
        Integer stock,
        String description,
        Map<String, Object> specs,
        Boolean active
) {
}
