package br.edu.ifpe.oxefood_api_douglas.api.categoria_produto;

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
@RequestMapping("/api/categoriaproduto")
@Tag(
        name = "API Categoria de Produto",
        description = "API responsável pelos serviços de categoria de produto no sistema"
)
public class CategoriaProdutoController {

    private final CategoriaProdutoService categoriaService;
    private final UsuarioService usuarioService;

    public CategoriaProdutoController(CategoriaProdutoService categoriaService, UsuarioService usuarioService) {

        this.categoriaService = categoriaService;
        this.usuarioService = usuarioService;
    }

    @Operation(
            summary = "Serviço responsável por salvar uma categoria de produto no sistema.",
            description = "Cadastra uma nova categoria de produto."
    )
    @PostMapping
    public ResponseEntity<CategoriaProduto> cadastrar(@RequestBody @Valid CategoriaProdutoDTO dto, HttpServletRequest request) {

        CategoriaProduto categoria = categoriaService.cadastrar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(categoria);
    }

    @Operation(
            summary = "Serviço responsável por listar todas as categorias de produto.",
            description = "Retorna a lista de categorias de produto habilitadas."
    )
    @GetMapping
    public ResponseEntity<List<CategoriaProduto>> listar() {

        return ResponseEntity.ok(categoriaService.listar());
    }

    @Operation(
            summary = "Serviço responsável por obter uma categoria de produto pelo ID.",
            description = "Retorna os dados de uma categoria de produto a partir do seu ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaProduto> buscarPorId(@PathVariable Long id) {

        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    @Operation(
            summary = "Serviço responsável por alterar uma categoria de produto.",
            description = "Altera a descrição de uma categoria de produto já cadastrada."
    )
    @PutMapping
    public ResponseEntity<CategoriaProduto> atualizar(@RequestBody @Valid CategoriaProdutoDTO dto, HttpServletRequest request) {

        CategoriaProduto categoria = categoriaService.atualizar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.ok(categoria);
    }

    @Operation(
            summary = "Serviço responsável por remover uma categoria de produto.",
            description = "Faz a exclusão lógica (desabilita) de uma categoria de produto a partir do seu ID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {

        categoriaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
