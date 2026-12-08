package one.digitalinnovation.gof.cep.provedores;

import org.springframework.web.client.RestClient;

import one.digitalinnovation.gof.cep.ProvedorCep;
import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.model.Endereco;

/**
 * <b>Adapter</b> do provedor ViaCEP ({@code /{cep}/json/}).
 */
public class ViaCepProvedor implements ProvedorCep {

	private final RestClient restClient;

	public ViaCepProvedor(RestClient restClient) {
		this.restClient = restClient;
	}

	@Override
	public String nome() {
		return "viacep";
	}

	@Override
	public Endereco consultar(String cep) {
		ViaCepResponse payload = HttpProvedorSupport.get(
				restClient, nome(), "/{cep}/json/", cep, ViaCepResponse.class);
		if (payload == null || Boolean.TRUE.equals(payload.erro()) || payload.cep() == null) {
			throw new CepNaoEncontradoException(cep);
		}
		Endereco endereco = new Endereco();
		endereco.setCep(HttpProvedorSupport.normalizarCep(payload.cep(), cep));
		endereco.setLogradouro(payload.logradouro());
		endereco.setComplemento(payload.complemento());
		endereco.setBairro(payload.bairro());
		endereco.setLocalidade(payload.localidade());
		endereco.setUf(payload.uf());
		endereco.setIbge(payload.ibge());
		endereco.setGia(payload.gia());
		endereco.setDdd(payload.ddd());
		endereco.setSiafi(payload.siafi());
		return endereco;
	}

	public record ViaCepResponse(
			String cep,
			String logradouro,
			String complemento,
			String bairro,
			String localidade,
			String uf,
			String ibge,
			String gia,
			String ddd,
			String siafi,
			Boolean erro) {
	}
}
