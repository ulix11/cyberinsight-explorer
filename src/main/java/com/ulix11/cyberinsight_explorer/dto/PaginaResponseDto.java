package com.ulix11.cyberinsight_explorer.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/**
 * Envelope de resposta paginada com os metadados expostos pela API.
 */
public record PaginaResponseDto<T>(
        List<T> content,
        long totalElements,
        int totalPages,
        int number,
        int size) {

    public static <T> PaginaResponseDto<T> from(Page<T> page) {
        return new PaginaResponseDto<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize());
    }
}
