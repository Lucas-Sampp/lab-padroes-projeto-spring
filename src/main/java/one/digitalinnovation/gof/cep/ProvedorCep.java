package one.digitalinnovation.gof.cep;

import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.exception.ProvedorCepException;
import one.digitalinnovation.gof.model.Endereco;

/**
 * Contrato <b>Strategy</b> para resolução de CEP.
 * Permite trocar ou combinar provedores sem alterar quem consome o endereço.
 */
public interface ProvedorCep {

	String nome();

	Endereco consultar(String cep) throws CepNaoEncontradoException, ProvedorCepException;
}
