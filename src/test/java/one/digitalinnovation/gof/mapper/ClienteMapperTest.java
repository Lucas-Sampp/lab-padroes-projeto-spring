package one.digitalinnovation.gof.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import one.digitalinnovation.gof.dto.ClienteRequest;
import one.digitalinnovation.gof.dto.ClienteResponse;
import one.digitalinnovation.gof.model.Cliente;
import one.digitalinnovation.gof.model.Endereco;

class ClienteMapperTest {

	private final ClienteMapper mapper = new ClienteMapper();

	@Test
	void deveConverterEntidadeParaResponseSemCamposInternos() {
		Endereco endereco = new Endereco();
		endereco.setCep("01001000");
		endereco.setLogradouro("Praça da Sé");
		endereco.setComplemento("lado ímpar");
		endereco.setBairro("Sé");
		endereco.setLocalidade("São Paulo");
		endereco.setUf("SP");
		endereco.setIbge("3550308");
		endereco.setGia("1004");
		endereco.setDdd("11");
		endereco.setSiafi("7107");

		Cliente cliente = new Cliente();
		cliente.setId(1L);
		cliente.setNome("Lucas");
		cliente.setEndereco(endereco);

		ClienteResponse response = mapper.toResponse(cliente);

		assertEquals(1L, response.id());
		assertEquals("Lucas", response.nome());
		assertEquals("01001000", response.endereco().cep());
		assertEquals("Praça da Sé", response.endereco().logradouro());
		assertEquals("SP", response.endereco().uf());
	}

	@Test
	void deveConverterRequestParaEntidadeELidarComEnderecoNulo() {
		Cliente entity = mapper.toEntity(new ClienteRequest("Ana", "01001-000"));
		entity.setId(2L);

		ClienteResponse response = mapper.toResponse(entity);

		assertEquals(2L, response.id());
		assertEquals("Ana", response.nome());
		assertNull(response.endereco());
	}
}
