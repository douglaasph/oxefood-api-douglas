package br.edu.ifpe.oxefood_api_douglas.api.acesso;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpe.oxefood_api_douglas.api.seguranca.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(
        name = "API Autenticação",
        description = "API responsável pelo login (geração do token JWT) no sistema"
)
public class AuthenticationController {

    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    public AuthenticationController(JwtService jwtService, UsuarioService usuarioService) {

        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

    @Operation(
            summary = "Serviço responsável por autenticar um usuário no sistema.",
            description = "Recebe usuário (e-mail) e senha e devolve o token JWT e a data de expiração do token."
    )
    @PostMapping
    public Map<Object, Object> signin(@RequestBody AuthenticationDTO dto) {

        Usuario authenticatedUser = usuarioService.authenticate(dto.getUsername(), dto.getPassword());

        String jwtToken = jwtService.generateToken(authenticatedUser);

        Map<Object, Object> loginResponse = new HashMap<>();
        loginResponse.put("username", authenticatedUser.getUsername());
        loginResponse.put("token", jwtToken);

        // O front-end usa esta data para saber quando o token expira
        Date tokenExpiresIn = new Date(System.currentTimeMillis() + jwtService.getExpirationTime());
        loginResponse.put("tokenExpiresIn", tokenExpiresIn);

        return loginResponse;
    }

}
