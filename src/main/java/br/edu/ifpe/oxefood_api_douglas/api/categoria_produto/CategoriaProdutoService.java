package br.edu.ifpe.oxefood_api_douglas.api.categoria_produto;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpe.oxefood_api_douglas.api.acesso.Usuario;

@Service
public class CategoriaProdutoService {

    private final CategoriaProdutoRepository repository;

    public CategoriaProdutoService(CategoriaProdutoRepository repository) {
        this.repository = repository;
    }

    public CategoriaProduto build(CategoriaProdutoDTO dto) {

        CategoriaProduto categoria = new CategoriaProduto();

        if (dto.getId() != null) {
            categoria = repository.findById(dto.getId()).get();
        }

        categoria.setDescricao(dto.getDescricao());
        return categoria;
    }

    @Transactional
    public CategoriaProduto cadastrar(CategoriaProdutoDTO dto, Usuario usuarioLogado) {

        CategoriaProduto categoria = build(dto);
        categoria.setCriadoPor(usuarioLogado);
        categoria.setHabilitado(true);
        return repository.save(categoria);
    }

    public List<CategoriaProduto> listar() {
        return repository.findAll();
    }

    public CategoriaProduto buscarPorId(Long id) {
        return repository.findById(id).get();
    }

    @Transactional
    public CategoriaProduto atualizar(CategoriaProdutoDTO dto, Usuario usuarioLogado) {

        CategoriaProduto categoria = build(dto);
        categoria.setUltimaModificacaoPor(usuarioLogado);
        return repository.save(categoria);
    }

    @Transactional
    public void remover(Long id) {

        CategoriaProduto categoria = repository.findById(id).get();
        categoria.setHabilitado(false);
        repository.save(categoria);
    }
}
