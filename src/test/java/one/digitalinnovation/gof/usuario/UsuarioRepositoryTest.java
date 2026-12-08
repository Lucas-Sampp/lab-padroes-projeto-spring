package one.digitalinnovation.gof.usuario;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class UsuarioRepositoryTest {

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Test
	void deveSalvarEBuscarUsuarioPorNome() {
		Usuario usuario = new Usuario();
		usuario.setNome("maria");
		usuario.setSenhaHash("$2a$10$hashficticioexemplo123456789012345678901234567890");
		usuario.setPapel(Papel.USER);

		Usuario salvo = usuarioRepository.saveAndFlush(usuario);
		assertNotNull(salvo.getId());
		assertNotNull(salvo.getCriadoEm());

		Usuario encontrado = usuarioRepository.findByNome("maria").orElseThrow();
		assertEquals(Papel.USER, encontrado.getPapel());
	}

	@Test
	void deveRejeitarNomeDuplicado() {
		Usuario u1 = new Usuario();
		u1.setNome("duplicado");
		u1.setSenhaHash("$2a$10$hash1");
		u1.setPapel(Papel.USER);
		usuarioRepository.saveAndFlush(u1);

		Usuario u2 = new Usuario();
		u2.setNome("duplicado");
		u2.setSenhaHash("$2a$10$hash2");
		u2.setPapel(Papel.ADMIN);

		assertThrows(DataIntegrityViolationException.class, () -> usuarioRepository.saveAndFlush(u2));
	}

	@Test
	void deveRejeitarPapelNulo() {
		Usuario semPapel = new Usuario();
		semPapel.setNome("sem-papel");
		semPapel.setSenhaHash("$2a$10$hash");

		assertThrows(DataIntegrityViolationException.class, () -> usuarioRepository.saveAndFlush(semPapel));
	}
}
