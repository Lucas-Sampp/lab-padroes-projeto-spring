package one.digitalinnovation.gof.cep.provedores;

import org.springframework.web.client.RestClient;

import one.digitalinnovation.gof.cep.ProvedorCep;
import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.model.Endereco;

/**
 * <b>Adapter</b> do provedor BrasilAPI ({@code /api/cep/v1/{cep}}).
 */
public class BrasilApiProvedor implements ProvedorCep {

	private final RestClient restClient;

	public BrasilApiProvedor(RestClient restClient) {
		this.restClient = restClient;
	}

	@Override
	public String nome() {
		return "brasilapi";
	}

	@Override
	public Endereco consultar(String cep) {
		BrasilApiResponse payload = HttpProvedorSupport.get(
				restClient, nome(), "/{cep}", cep, BrasilApiResponse.class);
		if (payload == null || payload.cep() == null) {
			throw new CepNaoEncontradoException(cep);
		}
		Endereco endereco = new Endereco();
		endereco.setCep(HttpProvedorSupport.normalizarCep(payload.cep(), cep));
		endereco.setLogradouro(payload.street());
		endereco.setBairro(payload.neighborhood());
		endereco.setLocalidade(payload.city());
		endereco.setUf(payload.state());
		return endereco;
	}

	public record BrasilApiResponse(
			String cep,
			String state,
			String city,
			String neighborhood,
			String street,
			String service) {
	}
}
