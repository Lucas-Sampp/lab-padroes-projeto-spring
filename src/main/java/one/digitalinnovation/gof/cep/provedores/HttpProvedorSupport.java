package one.digitalinnovation.gof.cep.provedores;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.exception.ProvedorCepException;

/**
 * Utilitário compartilhado pelos adapters HTTP para execução e tradução uniforme de falhas.
 */
final class HttpProvedorSupport {

	private HttpProvedorSupport() {
	}

	static <T> T get(RestClient restClient, String nomeProvedor, String uriTemplate, String cep, Class<T> responseType) {
		try {
			return restClient.get()
					.uri(uriTemplate, cep)
					.retrieve()
					.body(responseType);
		} catch (HttpClientErrorException.NotFound ex) {
			throw new CepNaoEncontradoException(cep);
		} catch (RestClientException ex) {
			throw new ProvedorCepException("Falha ao consultar provedor " + nomeProvedor + ".", ex);
		}
	}

	static String normalizarCep(String cepRetornado, String cepFallback) {
		String base = cepRetornado != null && !cepRetornado.isBlank() ? cepRetornado : cepFallback;
		return base == null ? null : base.replace("-", "").strip();
	}
}
