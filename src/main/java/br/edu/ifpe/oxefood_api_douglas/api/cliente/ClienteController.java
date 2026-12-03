package br.edu.ifpe.oxefood_api_douglas.api.cliente;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.edu.ifpe.oxefood_api_douglas.api.acesso.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cliente")
@Tag(
        name = "API Cliente",
        description = "API responsável pelos servidos de cliente no sistema"
)
public class ClienteController {

    private final ClienteService clienteService;
    private final UsuarioService usuarioService;

    public ClienteController(ClienteService service, UsuarioService usuarioService) {

        this.clienteService = service;
        this.usuarioService = usuarioService;
    }

    @Operation(
            summary = "Serviço responsável por salvar um cliente no sistema.",
            description = "Exemplo de descrição de um endpoint responsável por inserir um cliente no sistema."
    )
    @PostMapping
    public ResponseEntity<Cliente> cadastrar(@RequestBody @Valid ClienteDTO dto, HttpServletRequest request) {

        Cliente clienteCadastrado = clienteService.cadastrar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteCadastrado);
    }

    @Operation(
            summary = "Serviço responsável por listar todos os clientes do sistema.",
            description = "Retorna a lista de clientes habilitados."
    )
    @GetMapping
    public ResponseEntity<List<Cliente>> listar() {

        return ResponseEntity.ok(clienteService.listar());
    }

    @Operation(
            summary = "Serviço responsável por obter um cliente pelo ID.",
            description = "Retorna os dados de um cliente a partir do seu ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {

        return ResponseEntity.ok(clienteService.buscarPorId(id));
    }

    @Operation(
            summary = "Serviço responsável por alterar um cliente no sistema.",
            description = "Altera os dados de um cliente já cadastrado e registra o usuário que fez a alteração."
    )
    @PutMapping
    public ResponseEntity<Cliente> atualizar(@RequestBody @Valid ClienteDTO dto, HttpServletRequest request) {

        Cliente clienteAtualizado = clienteService.atualizar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.ok(clienteAtualizado);
    }

    @Operation(
            summary = "Serviço responsável por remover um cliente do sistema.",
            description = "Faz a exclusão lógica (desabilita) de um cliente a partir do seu ID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {

        clienteService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Serviço responsável por filtrar clientes.",
            description = "Filtra os clientes pelo nome (busca aproximada) e/ou pelo CPF (busca exata)."
    )
    @PostMapping("/filtrar")
    public List<Cliente> filtrar(
            @RequestParam(value = "nome", required = false) String nome,
            @RequestParam(value = "cpf", required = false) String cpf) {

        return clienteService.filtrar(nome, cpf);
    }

}
