package br.edu.ifpe.oxefood_api_douglas.api.empresa;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import br.edu.ifpe.oxefood_api_douglas.api.acesso.Perfil;
import br.edu.ifpe.oxefood_api_douglas.api.acesso.PerfilRepository;
import br.edu.ifpe.oxefood_api_douglas.api.acesso.Usuario;
import br.edu.ifpe.oxefood_api_douglas.api.acesso.UsuarioService;
import br.edu.ifpe.oxefood_api_douglas.util.EmailSender;
import br.edu.ifpe.oxefood_api_douglas.util.Util;

@Service
public class EmpresaService {

    private final EmpresaRepository repository;
    private final UsuarioService usuarioService;
    private final PerfilRepository perfilUsuarioRepository;
    private final EmailSender emailSender;

    public EmpresaService(
        EmpresaRepository repository,
        UsuarioService usuarioService,
        PerfilRepository perfilUsuarioRepository,
        EmailSender emailSender
    ) {
        this.repository = repository;
        this.usuarioService = usuarioService;
        this.perfilUsuarioRepository = perfilUsuarioRepository;
        this.emailSender = emailSender;
    }

    public Empresa build(EmpresaDTO dto) {

        Empresa empresa = null;

        if (dto.getId() == null) { // Montado para o cadastro

            empresa = new Empresa();

            Usuario usuario = new Usuario();
            usuario.setUsername(dto.getEmail());
            usuario.setPassword(dto.getPassword());
            usuario.getRoles().add(new Perfil(Perfil.ROLE_EMPRESA));
            empresa.setUsuario(usuario);

        } else { // Consultado para a alteração

            empresa = repository.findById(dto.getId()).get();
        }

        empresa.setSite(dto.getSite());
        empresa.setCnpj(dto.getCnpj());
        empresa.setInscricaoEstadual(dto.getInscricaoEstadual());
        empresa.setNomeEmpresarial(dto.getNomeEmpresarial());
        empresa.setNomeFantasia(dto.getNomeFantasia());
        empresa.setFone(dto.getFone());
        empresa.setFoneAlternativo(dto.getFoneAlternativo());

        return empresa;
    }

    @Transactional
    public Empresa cadastrar(EmpresaDTO dto, Usuario usuarioLogado) {

        Empresa empresa = build(dto);

        usuarioService.save(empresa.getUsuario());

        for (Perfil perfil : empresa.getUsuario().getRoles()) {
            perfil.setHabilitado(Boolean.TRUE);
            perfilUsuarioRepository.save(perfil);
        }

        empresa.setCriadoPor(usuarioLogado);
        empresa.setHabilitado(true);

        Empresa empresaSalva = repository.save(empresa);
        emailSender.enviarEmailConfirmacaoCadastroEmpresa(empresaSalva);
        return empresaSalva;
    }

    public List<Empresa> listar() {
        return repository.findAll();
    }

    public Empresa buscarPorId(Long id) {
        return repository.findById(id).get();
    }

    @Transactional
    public Empresa atualizar(EmpresaDTO dto, Usuario usuarioLogado) {

        Empresa empresa = build(dto);
        empresa.setUltimaModificacaoPor(usuarioLogado);
        return repository.save(empresa);
    }

    @Transactional
    public void remover(Long id) {

        Empresa empresa = repository.findById(id).get();
        empresa.setHabilitado(false);

        repository.save(empresa);
    }

    @Transactional
    public Empresa saveLogo(Long id, MultipartFile logo) {

        Empresa empresa = buscarPorId(id);

        String logoUpada = Util.fazerUploadImagem(logo);

        if (logoUpada != null) {
            empresa.setLogo(logoUpada);
        }

        return repository.save(empresa);
    }
}
