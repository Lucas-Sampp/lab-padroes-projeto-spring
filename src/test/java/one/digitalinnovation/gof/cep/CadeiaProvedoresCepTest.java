package one.digitalinnovation.gof.cep;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import one.digitalinnovation.gof.exception.CepNaoEncontradoException;
import one.digitalinnovation.gof.exception.ProvedorCepException;
import one.digitalinnovation.gof.model.Endereco;

class CadeiaProvedoresCepTest {

	@Test
	void devePararNoPrimeiroProvedorQuandoEleAtende() {
		AtomicInteger chamadasSegundo = new AtomicInteger();
		ProvedorCep primeiro = provedorSucesso("p1", "Rua Um");
		ProvedorCep segundo = new ProvedorCep() {
			@Override
			public String nome() {
				return "p2";
			}

			@Override
			public Endereco consultar(String cep) {
				chamadasSegundo.incrementAndGet();
				return endereco("Rua Dois");
			}
		};

		CadeiaProvedoresCep cadeia = new CadeiaProvedoresCep(List.of(primeiro, segundo));
		Endereco resultado = cadeia.consultar("01001000");

		assertEquals("Rua Um", resultado.getLogradouro());
		assertEquals(0, chamadasSegundo.get());
	}

	@Test
	void deveCairParaProximoQuandoPrimeiroFalhar() {
		ProvedorCep primeiro = provedorFalha("p1");
		ProvedorCep segundo = provedorSucesso("p2", "Rua Dois");

		CadeiaProvedoresCep cadeia = new CadeiaProvedoresCep(List.of(primeiro, segundo));
		assertEquals("Rua Dois", cadeia.consultar("01001000").getLogradouro());
	}

	@Test
	void deveCairParaProximoQuandoPrimeiroNaoEncontrar() {
		ProvedorCep primeiro = provedorNaoEncontrado("p1");
		ProvedorCep segundo = provedorSucesso("p2", "Rua Dois");

		CadeiaProvedoresCep cadeia = new CadeiaProvedoresCep(List.of(primeiro, segundo));
		assertEquals("Rua Dois", cadeia.consultar("01001000").getLogradouro());
	}

	@Test
	void deveLancar502QuandoTodosFalharem() {
		CadeiaProvedoresCep cadeia = new CadeiaProvedoresCep(
				List.of(provedorFalha("p1"), provedorFalha("p2")));

		assertThrows(ProvedorCepException.class, () -> cadeia.consultar("01001000"));
	}

	@Test
	void deveLancar404QuandoTodosNaoEncontrarem() {
		CadeiaProvedoresCep cadeia = new CadeiaProvedoresCep(
				List.of(provedorNaoEncontrado("p1"), provedorNaoEncontrado("p2")));

		assertThrows(CepNaoEncontradoException.class, () -> cadeia.consultar("99999999"));
	}

	private static ProvedorCep provedorSucesso(String nome, String logradouro) {
		return new ProvedorCep() {
			@Override
			public String nome() {
				return nome;
			}

			@Override
			public Endereco consultar(String cep) {
				return endereco(logradouro);
			}
		};
	}

	private static ProvedorCep provedorFalha(String nome) {
		return new ProvedorCep() {
			@Override
			public String nome() {
				return nome;
			}

			@Override
			public Endereco consultar(String cep) {
				throw new ProvedorCepException("falha em " + nome, new RuntimeException("io"));
			}
		};
	}

	private static ProvedorCep provedorNaoEncontrado(String nome) {
		return new ProvedorCep() {
			@Override
			public String nome() {
				return nome;
			}

			@Override
			public Endereco consultar(String cep) {
				throw new CepNaoEncontradoException(cep);
			}
		};
	}

	private static Endereco endereco(String logradouro) {
		Endereco e = new Endereco();
		e.setCep("01001000");
		e.setLogradouro(logradouro);
		return e;
	}
}
