package one.digitalinnovation.gof.usuario;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import one.digitalinnovation.gof.seguranca.SecurityProperties;

/**
 * Carga inicial de usuários de demonstração restrita ao perfil {@code local}.
 */
@Component
@Profile("local")
public class DemoUsersInitializer implements ApplicationRunner {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;
	private final SecurityProperties properties;

	public DemoUsersInitializer(
			UsuarioRepository usuarioRepository,
			PasswordEncoder passwordEncoder,
			SecurityProperties properties) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
		this.properties = properties;
	}

	@Override
	public void run(ApplicationArguments args) {
		SecurityProperties.DemoConfig demo = properties.demo();
		if (!demo.enabled()) {
			return;
		}
		criarSeAusente(demo.adminUsername(), demo.adminPassword(), Papel.ADMIN);
		criarSeAusente(demo.userUsername(), demo.userPassword(), Papel.USER);
	}

	private void criarSeAusente(String nome, String senha, Papel papel) {
		if (nome == null || nome.isBlank() || senha == null || senha.isBlank()) {
			return;
		}
		if (!usuarioRepository.existsByNome(nome)) {
			Usuario usuario = new Usuario();
			usuario.setNome(nome);
			usuario.setSenhaHash(passwordEncoder.encode(senha));
			usuario.setPapel(papel);
			usuarioRepository.save(usuario);
		}
	}
}
