package one.digitalinnovation.gof.dto;

public record ClienteResponse(
        Long id,
        String nome,
        EnderecoResponse endereco
) {
}
