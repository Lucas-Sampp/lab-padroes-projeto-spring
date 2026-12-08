package one.digitalinnovation.gof.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/**
 * Envelope estável de paginação para evitar expor {@code PageImpl} diretamente na API.
 */
public record PagedResponse<T>(
		List<T> content,
		int page,
		int size,
		long totalElements,
		int totalPages) {

	public static <T> PagedResponse<T> from(Page<T> page) {
		return new PagedResponse<>(
				page.getContent(),
				page.getNumber(),
				page.getSize(),
				page.getTotalElements(),
				page.getTotalPages());
	}
}
