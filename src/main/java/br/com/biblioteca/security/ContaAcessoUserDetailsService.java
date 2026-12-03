package br.com.biblioteca.security;

import br.com.biblioteca.domain.ContaAcesso;
import br.com.biblioteca.domain.PerfilAcesso;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.domain.StatusContaAcesso;
import br.com.biblioteca.repository.ContaAcessoRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ContaAcessoUserDetailsService implements UserDetailsService {

    private final ContaAcessoRepository repository;

    public ContaAcessoUserDetailsService(ContaAcessoRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        ContaAcesso conta = repository.findByLoginIgnoreCase(login)
                .orElseThrow(() -> new UsernameNotFoundException("Conta não encontrada"));
        if (conta.getStatus() != StatusContaAcesso.ATIVA
                || conta.getPessoa().getStatus() != Status.ATIVO) {
            throw new UsernameNotFoundException("Conta não encontrada");
        }
        String[] autoridades = conta.getPerfis().stream()
                .map(PerfilAcesso::name)
                .map(perfil -> "ROLE_" + perfil)
                .toArray(String[]::new);
        return User.withUsername(conta.getLogin())
                .password(conta.getSenhaHash())
                .authorities(autoridades)
                .build();
    }
}
