package br.edu.ifpe.oxefood_api_douglas.api.empresa;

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
import org.springframework.web.multipart.MultipartFile;

import br.edu.ifpe.oxefood_api_douglas.api.acesso.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/empresa")
@Tag(
        name = "API Empresa",
        description = "API responsável pelos serviços de empresa no sistema"
)
public class EmpresaController {

    private final EmpresaService empresaService;
    private final UsuarioService usuarioService;

    public EmpresaController(EmpresaService empresaService, UsuarioService usuarioService) {

        this.empresaService = empresaService;
        this.usuarioService = usuarioService;
    }

    @Operation(
            summary = "Serviço responsável por salvar uma empresa no sistema.",
            description = "Cadastra uma empresa, cria o usuário de acesso (e-mail/senha) e envia um e-mail de boas vindas."
    )
    @PostMapping
    public ResponseEntity<Empresa> cadastrar(@RequestBody @Valid EmpresaDTO dto, HttpServletRequest request) {

        Empresa empresaCadastrada = empresaService.cadastrar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(empresaCadastrada);
    }

    @Operation(
            summary = "Serviço responsável por listar todas as empresas do sistema.",
            description = "Retorna a lista de empresas habilitadas."
    )
    @GetMapping
    public ResponseEntity<List<Empresa>> listar() {

        return ResponseEntity.ok(empresaService.listar());
    }

    @Operation(
            summary = "Serviço responsável por obter uma empresa pelo ID.",
            description = "Retorna os dados de uma empresa a partir do seu ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<Empresa> buscarPorId(@PathVariable Long id) {

        return ResponseEntity.ok(empresaService.buscarPorId(id));
    }

    @Operation(
            summary = "Serviço responsável por alterar uma empresa no sistema.",
            description = "Altera os dados de uma empresa já cadastrada e registra o usuário que fez a alteração."
    )
    @PutMapping
    public ResponseEntity<Empresa> atualizar(@RequestBody @Valid EmpresaDTO dto, HttpServletRequest request) {

        Empresa empresaAtualizada = empresaService.atualizar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.ok(empresaAtualizada);
    }

    @Operation(
            summary = "Serviço responsável por remover uma empresa do sistema.",
            description = "Faz a exclusão lógica (desabilita) de uma empresa a partir do seu ID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {

        empresaService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Serviço responsável por salvar a logo de uma empresa.",
            description = "Recebe um arquivo de imagem (multipart, campo 'logo') e o associa à empresa informada."
    )
    @PostMapping("/{id}")
    public ResponseEntity<Empresa> saveLogo(@PathVariable Long id,
            @RequestParam(value = "logo", required = true) MultipartFile logo) {

        Empresa empresa = empresaService.saveLogo(id, logo);
        return ResponseEntity.status(HttpStatus.CREATED).body(empresa);
    }
}
