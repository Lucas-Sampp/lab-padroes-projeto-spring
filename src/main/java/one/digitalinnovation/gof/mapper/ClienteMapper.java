package one.digitalinnovation.gof.mapper;

import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.dto.EnderecoResponse;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;

/**
 * Componente responsável pela conversão explícita entre entidades JPA e DTOs.
 */
@Component
public class ClienteMapper {

	public Cliente toEntity(ClienteRequest request) {
		if (request == null) {
			return null;
		}
		Cliente cliente = new Cliente();
		cliente.setNome(request.nome());
		return cliente;
	}

	public ClienteResponse toResponse(Cliente cliente) {
		if (cliente == null) {
			return null;
		}
		return new ClienteResponse(
				cliente.getId(),
				cliente.getNome(),
				toEnderecoResponse(cliente.getEndereco()));
	}

	public EnderecoResponse toEnderecoResponse(Endereco endereco) {
		if (endereco == null) {
			return null;
		}
		return new EnderecoResponse(
				endereco.getCep(),
				endereco.getLogradouro(),
				endereco.getComplemento(),
				endereco.getBairro(),
				endereco.getLocalidade(),
				endereco.getUf());
	}
}
