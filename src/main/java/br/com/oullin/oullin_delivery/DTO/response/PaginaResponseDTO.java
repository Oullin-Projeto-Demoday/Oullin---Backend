package br.com.oullin.oullin_delivery.DTO.response;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

public record PaginaResponseDTO<T>(
        List<T> content,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas,
        boolean ultima
) {

    public static <E, T> PaginaResponseDTO<T> de(Page<E> page, Function<E, T> mapper) {
        return new PaginaResponseDTO<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}
