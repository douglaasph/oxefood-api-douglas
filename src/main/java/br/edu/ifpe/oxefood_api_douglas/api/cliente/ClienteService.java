package br.edu.ifpe.oxefood_api_douglas.api.cliente;

import java.util.List;

import br.edu.ifpe.oxefood_api_douglas.api.acesso.Perfil;
import br.edu.ifpe.oxefood_api_douglas.api.acesso.PerfilRepository;
import br.edu.ifpe.oxefood_api_douglas.api.acesso.Usuario;
import br.edu.ifpe.oxefood_api_douglas.api.acesso.UsuarioService;
import br.edu.ifpe.oxefood_api_douglas.util.EmailSender;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository repository;
    private final UsuarioService usuarioService;
    private final PerfilRepository perfilUsuarioRepository;
    private final EmailSender emailSender;


    public ClienteService(
        ClienteRepository repository,
        UsuarioService usuarioService,
        PerfilRepository perfilUsuarioRepository,
        EmailSender emailSender
    ) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
        this.emailSender = emailSender;
    }

    public Cliente build(ClienteDTO dto) {
        Cliente cliente = new Cliente();
        
        if (dto.getId() != null) { // Consultado para a alteração
            cliente = repository.findById(dto.getId()).get();

            Usuario usuario = new Usuario();
            usuario.setUsername(dto.getEmail());
            usuario.setPassword(dto.getPassword());
            usuario.getRoles().add(new Perfil(Perfil.ROLE_CLIENTE));
            cliente.setUsuario(usuario);

        }

        cliente.setNome(dto.getNome());
        cliente.setDataNascimento(dto.getDataNascimento());
        cliente.setCpf(dto.getCpf());
        cliente.setFoneCelular(dto.getFoneCelular());
        cliente.setFoneFixo(dto.getFoneFixo());

        return cliente;
    }

    @Transactional
    public Cliente cadastrar(ClienteDTO dto, Usuario usuarioLogado) {

        Cliente cliente = build(dto);

        usuarioService.save(cliente.getUsuario());

        for (Perfil perfil : cliente.getUsuario().getRoles()) {
            perfil.setHabilitado(Boolean.TRUE);
            perfilUsuarioRepository.save(perfil);
        }

        cliente.setCriadoPor(usuarioLogado.getId());
        cliente.setHabilitado(true);
        
        Cliente clienteSalvo = repository.save(cliente);
        emailSender.enviarEmailConfirmacaoCadastroCliente(clienteSalvo);
        return clienteSalvo;
    }

    public List<Cliente> listar() {
        return repository.findAll();
    }

    public Cliente buscarPorId(Long id) {
        return repository.findById(id).get();
    }

    @Transactional
    public Cliente atualizar(ClienteDTO dto, Usuario usuarioLogado) {

        Cliente cliente = build(dto);
        cliente.setUltimaModificacaoPor(usuarioLogado.getId());
        return repository.save(cliente);
    }


    @Transactional
   public void remover(Long id) {

        Cliente cliente = repository.findById(id).get();
        cliente.setHabilitado(false);

        repository.save(cliente);
   }

}
