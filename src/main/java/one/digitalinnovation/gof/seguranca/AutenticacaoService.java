package one.digitalinnovation.gof.seguranca;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import one.digitalinnovation.gof.usuario.Usuario;
import one.digitalinnovation.gof.usuario.UsuarioRepository;

/**
 * Autentica credenciais com resposta idêntica para usuário inexistente ou senha incorreta,
 * evitando registrar senha ou token nos logs.
 */
@Service
public class AutenticacaoService {

	private static final Logger log = LoggerFactory.getLogger(AutenticacaoService.class);
	private static final String ERRO_CREDENCIAIS = "Usuário ou senha inválidos.";

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokenService;

	public AutenticacaoService(
			UsuarioRepository usuarioRepository,
			PasswordEncoder passwordEncoder,
			TokenService tokenService) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
	}

	public TokenResponse autenticar(LoginRequest request) {
		String nome = request.nome().strip();
		Usuario usuario = usuarioRepository.findByNome(nome).orElse(null);
		if (usuario == null || !passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
			log.warn("Falha de autenticação na rota de login.");
			throw new BadCredentialsException(ERRO_CREDENCIAIS);
		}
		TokenService.TokenGerado gerado = tokenService.gerarToken(usuario);
		log.info("Autenticação concluída para usuário '{}'.", usuario.getNome());
		return new TokenResponse(gerado.accessToken(), "Bearer", gerado.expiresIn());
	}
}
