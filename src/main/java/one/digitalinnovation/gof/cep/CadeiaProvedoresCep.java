package one.digitalinnovation.gof.cep;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.exception.ProvedorCepException;
import one.digitalinnovation.gof.model.Endereco;
import one.digitalinnovation.gof.observabilidade.CepMetricas;

/**
 * <b>Chain of Responsibility</b> que consulta provedores de CEP na ordem configurada
 * e para no primeiro que retornar um endereço válido.
 */
public class CadeiaProvedoresCep implements ProvedorCep {

	private static final Logger log = LoggerFactory.getLogger(CadeiaProvedoresCep.class);

	private final List<ProvedorCep> provedores;
	private final CepMetricas metricas;

	public CadeiaProvedoresCep(List<ProvedorCep> provedores) {
		this(provedores, CepMetricas.noop());
	}

	public CadeiaProvedoresCep(List<ProvedorCep> provedores, CepMetricas metricas) {
		if (provedores == null || provedores.isEmpty()) {
			throw new IllegalArgumentException("A cadeia de provedores de CEP precisa de ao menos um provedor.");
		}
		this.provedores = List.copyOf(provedores);
		this.metricas = metricas == null ? CepMetricas.noop() : metricas;
	}

	@Override
	public String nome() {
		return "cadeia";
	}

	public List<ProvedorCep> getProvedores() {
		return provedores;
	}

	@Override
	public Endereco consultar(String cep) {
		ProvedorCepException ultimaFalha = null;
		boolean algumNaoEncontrou = false;

		for (ProvedorCep provedor : provedores) {
			try {
				Endereco endereco = provedor.consultar(cep);
				metricas.registrarChamadaProvedor(provedor.nome(), "sucesso");
				return endereco;
			} catch (CepNaoEncontradoException ex) {
				algumNaoEncontrou = true;
				metricas.registrarChamadaProvedor(provedor.nome(), "nao_encontrado");
				log.debug("Provedor {} não encontrou o CEP {}", provedor.nome(), cep);
			} catch (ProvedorCepException ex) {
				ultimaFalha = ex;
				metricas.registrarChamadaProvedor(provedor.nome(), "falha");
				log.warn("Falha ao consultar provedor {} para o CEP {}: {}", provedor.nome(), cep, ex.getMessage());
			}
		}

		if (ultimaFalha != null) {
			throw ultimaFalha;
		}
		if (algumNaoEncontrou) {
			throw new CepNaoEncontradoException(cep);
		}
		throw new CepNaoEncontradoException(cep);
	}
}
