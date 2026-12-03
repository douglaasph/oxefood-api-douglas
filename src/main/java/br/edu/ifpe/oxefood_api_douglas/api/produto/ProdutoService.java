package br.edu.ifpe.oxefood_api_douglas.api.produto;

import java.util.List;

import br.edu.ifpe.oxefood_api_douglas.api.acesso.Usuario;
import br.edu.ifpe.oxefood_api_douglas.api.categoria_produto.CategoriaProdutoRepository;
import br.edu.ifpe.oxefood_api_douglas.util.Util;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpe.oxefood_api_douglas.exception.ProdutoException;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProdutoService {
    private final ProdutoRepository repository;

    private final CategoriaProdutoRepository categoriaProdutoRepository;

    public ProdutoService(ProdutoRepository repository, CategoriaProdutoRepository categoriaProdutoRepository) {
        this.repository = repository;
        this.categoriaProdutoRepository = categoriaProdutoRepository;
    }

    public Produto build(ProdutoDTO dto) {
        Produto produto = new Produto();

        if (dto.getId() != null) {
            produto = repository.findById(dto.getId()).get();
        }

        produto.setCategoria(categoriaProdutoRepository.findById(dto.getIdCategoria()).get());
        produto.setCodigo(dto.getCodigo());
        produto.setTitulo(dto.getTitulo());
        produto.setDescricao(dto.getDescricao());
        produto.setValorUnitario(dto.getValorUnitario());
        produto.setTempoEntregaMinimo(dto.getTempoEntregaMinimo());
        produto.setTempoEntregaMaximo(dto.getTempoEntregaMaximo());

        return produto;
    }

    @Transactional
    public Produto cadastrar(ProdutoDTO dto, Usuario usuarioLogado) {
        Produto produto = build(dto);

        if (produto.getValorUnitario() < 10) {
            throw new ProdutoException(ProdutoException.MSG_VALOR_MINIMO_PRODUTO);
        }

        produto.setCriadoPor(usuarioLogado);
        return repository.save(produto);
    }

    public List<Produto> listar() {
        return repository.findAll();
    }

    public Produto buscarPorId(Long id) {
        return repository.findById(id).get();
    }

    @Transactional 
    public Produto atualizar(ProdutoDTO dto, Usuario usuarioLogado) {
        Produto produto = build(dto);
        produto.setUltimaModificacaoPor(usuarioLogado);
        return repository.save(produto);
    }

    @Transactional
    public void remover(Long id) {
        
        Produto produto = repository.findById(id).get();
        produto.setHabilitado(false);

        repository.save(produto);
   }

    public List<Produto> filtrar(String codigo, String titulo, Long idCategoria) {

        List<Produto> listaProdutos = repository.findAll();

        if ((codigo != null && !"".equals(codigo)) &&
                (titulo == null || "".equals(titulo)) &&
                (idCategoria == null)) {
            listaProdutos = repository.consultarPorCodigo(codigo);
        } else if (
                (codigo == null || "".equals(codigo)) &&
                        (titulo != null && !"".equals(titulo)) &&
                        (idCategoria == null)) {
            listaProdutos = repository.findByTituloContainingIgnoreCaseOrderByTituloAsc(titulo);
        } else if (
                (codigo == null || "".equals(codigo)) &&
                        (titulo == null || "".equals(titulo)) &&
                        (idCategoria != null)) {
            listaProdutos = repository.consultarPorCategoria(idCategoria);
        } else if (
                (codigo == null || "".equals(codigo)) &&
                        (titulo != null && !"".equals(titulo)) &&
                        (idCategoria != null)) {
            listaProdutos = repository.consultarPorTituloECategoria(titulo, idCategoria);
        }

        return listaProdutos;
    }

    @Transactional
    public Produto saveImage(Long id, MultipartFile imagem) {

        Produto produto = buscarPorId(id);

        String imagemUpada = Util.fazerUploadImagem(imagem);

        if (imagemUpada != null) {
            produto.setImagem(imagemUpada);
        }

        return repository.save(produto);
    }

}
