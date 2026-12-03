package br.edu.ifpe.oxefood_api_douglas.api.funcionario;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpe.oxefood_api_douglas.api.acesso.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/funcionario")
@Tag(
        name = "API Funcionário",
        description = "API responsável pelos serviços de funcionário no sistema"
)
public class FuncionarioController {

    private final FuncionarioService funcionarioService;
    private final UsuarioService usuarioService;

    public FuncionarioController(FuncionarioService service, UsuarioService usuarioService) {

        this.funcionarioService = service;
        this.usuarioService = usuarioService;
    }

    @Operation(
            summary = "Serviço responsável por salvar um funcionário no sistema.",
            description = "Cadastra um funcionário e cria o usuário de acesso com o perfil conforme o tipo (Administrador ou Operador)."
    )
    @PostMapping
    public ResponseEntity<Funcionario> cadastrar(@RequestBody @Valid FuncionarioDTO dto, HttpServletRequest request) {

        Funcionario funcionarioCadastrado = funcionarioService.cadastrar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(funcionarioCadastrado);
    }

    @Operation(
            summary = "Serviço responsável por listar todos os funcionários do sistema.",
            description = "Retorna a lista de funcionários habilitados."
    )
    @GetMapping
    public ResponseEntity<List<Funcionario>> listar() {

        return ResponseEntity.ok(funcionarioService.listar());
    }

    @Operation(
            summary = "Serviço responsável por obter um funcionário pelo ID.",
            description = "Retorna os dados de um funcionário a partir do seu ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<Funcionario> buscarPorId(@PathVariable Long id) {

        return ResponseEntity.ok(funcionarioService.buscarPorId(id));
    }

    @Operation(
            summary = "Serviço responsável por alterar um funcionário no sistema.",
            description = "Altera os dados de um funcionário já cadastrado e registra o usuário que fez a alteração."
    )
    @PutMapping
    public ResponseEntity<Funcionario> atualizar(@RequestBody FuncionarioDTO dto, HttpServletRequest request) {

        Funcionario funcionarioAtualizado = funcionarioService.atualizar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.ok(funcionarioAtualizado);
    }

    @Operation(
            summary = "Serviço responsável por remover um funcionário do sistema.",
            description = "Faz a exclusão lógica (desabilita) de um funcionário a partir do seu ID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {

        funcionarioService.remover(id);
        return ResponseEntity.noContent().build();
    }

}
