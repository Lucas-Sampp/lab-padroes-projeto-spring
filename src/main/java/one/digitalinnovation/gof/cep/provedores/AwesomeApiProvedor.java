package one.digitalinnovation.gof.cep.provedores;

import org.springframework.web.client.RestClient;

import one.digitalinnovation.gof.cep.ProvedorCep;
import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.model.Endereco;

/**
 * <b>Adapter</b> do provedor AwesomeAPI ({@code /json/{cep}}).
 */
public class AwesomeApiProvedor implements ProvedorCep {

	private final RestClient restClient;

	public AwesomeApiProvedor(RestClient restClient) {
		this.restClient = restClient;
	}

	@Override
	public String nome() {
		return "awesomeapi";
	}

	@Override
	public Endereco consultar(String cep) {
		AwesomeApiResponse payload = HttpProvedorSupport.get(
				restClient, nome(), "/{cep}", cep, AwesomeApiResponse.class);
		if (payload == null || payload.cep() == null) {
			throw new CepNaoEncontradoException(cep);
		}
		Endereco endereco = new Endereco();
		endereco.setCep(HttpProvedorSupport.normalizarCep(payload.cep(), cep));
		endereco.setLogradouro(payload.address());
		endereco.setBairro(payload.neighborhood());
		endereco.setLocalidade(payload.city());
		endereco.setUf(payload.state());
		endereco.setDdd(payload.ddd());
		endereco.setIbge(payload.city_ibge());
		return endereco;
	}

	public record AwesomeApiResponse(
			String cep,
			String address_type,
			String address_name,
			String address,
			String neighborhood,
			String city,
			String state,
			String ddd,
			String city_ibge) {
	}
}
