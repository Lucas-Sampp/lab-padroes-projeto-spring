package one.digitalinnovation.gof.cep.provedores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.exception.ProvedorCepException;
import one.digitalinnovation.gof.model.Endereco;

class ProvedoresCepAdapterTest {

	@Test
	void viaCepDeveTraduzirRespostaETratarErroLogicoOu500() {
		RestClient.Builder builder = RestClient.builder().baseUrl("https://viacep.test/ws");
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		ViaCepProvedor provedor = new ViaCepProvedor(builder.build());

		server.expect(requestTo("https://viacep.test/ws/01001000/json/"))
				.andRespond(withSuccess("""
						{"cep":"01001-000","logradouro":"Praça da Sé","complemento":"lado ímpar","bairro":"Sé","localidade":"São Paulo","uf":"SP","ibge":"3550308","gia":"1004","ddd":"11","siafi":"7107"}
						""", MediaType.APPLICATION_JSON));
		Endereco endereco = provedor.consultar("01001000");
		assertEquals("01001000", endereco.getCep());
		assertEquals("Praça da Sé", endereco.getLogradouro());
		assertEquals("SP", endereco.getUf());
		server.verify();
		server.reset();

		server.expect(requestTo("https://viacep.test/ws/99999999/json/"))
				.andRespond(withSuccess("{\"erro\":true}", MediaType.APPLICATION_JSON));
		assertThrows(CepNaoEncontradoException.class, () -> provedor.consultar("99999999"));
		server.verify();
		server.reset();

		server.expect(requestTo("https://viacep.test/ws/01001000/json/"))
				.andRespond(withServerError());
		assertThrows(ProvedorCepException.class, () -> provedor.consultar("01001000"));
		server.verify();
	}

	@Test
	void brasilApiDeveTraduzirRespostaETratar404Ou500() {
		RestClient.Builder builder = RestClient.builder().baseUrl("https://brasilapi.test/api/cep/v1");
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		BrasilApiProvedor provedor = new BrasilApiProvedor(builder.build());

		server.expect(requestTo("https://brasilapi.test/api/cep/v1/01310100"))
				.andRespond(withSuccess("""
						{"cep":"01310100","state":"SP","city":"São Paulo","neighborhood":"Bela Vista","street":"Avenida Paulista","service":"open-cep"}
						""", MediaType.APPLICATION_JSON));
		Endereco endereco = provedor.consultar("01310100");
		assertEquals("01310100", endereco.getCep());
		assertEquals("Avenida Paulista", endereco.getLogradouro());
		assertEquals("Bela Vista", endereco.getBairro());
		assertEquals("São Paulo", endereco.getLocalidade());
		assertEquals("SP", endereco.getUf());
		server.verify();
		server.reset();

		server.expect(requestTo("https://brasilapi.test/api/cep/v1/99999999"))
				.andRespond(withResourceNotFound());
		assertThrows(CepNaoEncontradoException.class, () -> provedor.consultar("99999999"));
		server.verify();
		server.reset();

		server.expect(requestTo("https://brasilapi.test/api/cep/v1/01310100"))
				.andRespond(withServerError());
		assertThrows(ProvedorCepException.class, () -> provedor.consultar("01310100"));
		server.verify();
	}

	@Test
	void awesomeApiDeveTraduzirRespostaETratar404Ou500() {
		RestClient.Builder builder = RestClient.builder().baseUrl("https://awesomeapi.test/json");
		MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
		AwesomeApiProvedor provedor = new AwesomeApiProvedor(builder.build());

		server.expect(requestTo("https://awesomeapi.test/json/05424020"))
				.andRespond(withSuccess("""
						{"cep":"05424020","address_type":"Rua","address_name":"Professor Carlos Reis","address":"Rua Professor Carlos Reis","neighborhood":"Pinheiros","city":"São Paulo","state":"SP","ddd":"11","city_ibge":"3550308"}
						""", MediaType.APPLICATION_JSON));
		Endereco endereco = provedor.consultar("05424020");
		assertEquals("05424020", endereco.getCep());
		assertEquals("Rua Professor Carlos Reis", endereco.getLogradouro());
		assertEquals("Pinheiros", endereco.getBairro());
		assertEquals("11", endereco.getDdd());
		assertEquals("3550308", endereco.getIbge());
		server.verify();
		server.reset();

		server.expect(requestTo("https://awesomeapi.test/json/99999999"))
				.andRespond(withResourceNotFound());
		assertThrows(CepNaoEncontradoException.class, () -> provedor.consultar("99999999"));
		server.verify();
		server.reset();

		server.expect(requestTo("https://awesomeapi.test/json/05424020"))
				.andRespond(withServerError());
		assertThrows(ProvedorCepException.class, () -> provedor.consultar("05424020"));
		server.verify();
	}
}
