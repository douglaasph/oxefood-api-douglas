package br.edu.ifpe.oxefood_api_douglas.api.produto;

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

@RestController
@RequestMapping("api/produto")
@Tag(
        name = "API Produto",
        description = "API responsável pelos serviços de produto no sistema"
)
public class ProdutoController {

    private final ProdutoService produtoService;
    private final UsuarioService usuarioService;

    public ProdutoController(ProdutoService produtoService, UsuarioService usuarioService) {

        this.produtoService = produtoService;
        this.usuarioService = usuarioService;
    }

    @Operation(
            summary = "Serviço responsável por salvar um produto no sistema.",
            description = "Cadastra um produto. Não é permitido cadastrar produtos com valor unitário inferior a R$ 10."
    )
    @PostMapping
    public ResponseEntity<Produto> cadastrar(@RequestBody ProdutoDTO dto, HttpServletRequest request) {

        Produto produtoCadastrado = produtoService.cadastrar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(produtoCadastrado);
    }

    @Operation(
            summary = "Serviço responsável por listar todos os produtos do sistema.",
            description = "Retorna a lista de produtos habilitados."
    )
    @GetMapping
    public ResponseEntity<List<Produto>> listar() {

        return ResponseEntity.ok(produtoService.listar());
    }

    @Operation(
            summary = "Serviço responsável por obter um produto pelo ID.",
            description = "Retorna os dados de um produto a partir do seu ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscarPorId(@PathVariable Long id) {

        return ResponseEntity.ok(produtoService.buscarPorId(id));
    }

    @Operation(
            summary = "Serviço responsável por alterar um produto no sistema.",
            description = "Altera os dados de um produto já cadastrado e registra o usuário que fez a alteração."
    )
    @PutMapping
    public ResponseEntity<Produto> atualizar(@RequestBody ProdutoDTO dto, HttpServletRequest request) {

        Produto produtoAtualizado = produtoService.atualizar(dto, usuarioService.obterUsuarioLogado(request));
        return ResponseEntity.ok(produtoAtualizado);
    }

    @Operation(
            summary = "Serviço responsável por remover um produto do sistema.",
            description = "Faz a exclusão lógica (desabilita) de um produto a partir do seu ID."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {

        produtoService.remover(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Serviço responsável por filtrar produtos.",
            description = "Filtra os produtos por código, título e/ou categoria."
    )
    @PostMapping("/filtrar")
    public List<Produto> filtrar(
            @RequestParam(value = "codigo", required = false) String codigo,
            @RequestParam(value = "titulo", required = false) String titulo,
            @RequestParam(value = "idCategoria", required = false) Long idCategoria) {

        return produtoService.filtrar(codigo, titulo, idCategoria);
    }

    @Operation(
            summary = "Serviço responsável por salvar a imagem de um produto.",
            description = "Recebe um arquivo de imagem (multipart, campo 'imagem') e o associa ao produto informado."
    )
    @PostMapping("/{id}")
    public ResponseEntity<Produto> saveImage(@PathVariable Long id,
            @RequestParam(value = "imagem", required = true) MultipartFile imagem) {

        Produto produto = produtoService.saveImage(id, imagem);
        return ResponseEntity.status(HttpStatus.CREATED).body(produto);
    }

}
