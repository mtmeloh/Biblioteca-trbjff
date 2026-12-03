package br.com.biblioteca.config;

import br.com.biblioteca.domain.ContaAcesso;
import br.com.biblioteca.domain.PerfilAcesso;
import br.com.biblioteca.domain.Pessoa;
import br.com.biblioteca.domain.Status;
import br.com.biblioteca.repository.ContaAcessoRepository;
import br.com.biblioteca.repository.PessoaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumSet;

@Component
public class AdministradorInicialRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdministradorInicialRunner.class);

    private final AdministradorInicialProperties properties;
    private final ContaAcessoRepository contaRepository;
    private final PessoaRepository pessoaRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    public AdministradorInicialRunner(
            AdministradorInicialProperties properties,
            ContaAcessoRepository contaRepository,
            PessoaRepository pessoaRepository,
            PasswordEncoder passwordEncoder,
            Clock clock) {
        this.properties = properties;
        this.contaRepository = contaRepository;
        this.pessoaRepository = pessoaRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!properties.enabled()) {
            return;
        }
        if (contaRepository.contarTodas() > 0) {
            log.info("Provisionamento inicial ignorado: já existem contas de acesso.");
            return;
        }
        validarConfiguracao();

        Pessoa pessoa = pessoaRepository.findByCpf(properties.cpf())
                .orElseGet(() -> {
                    if (pessoaRepository.existsByEmailIgnoreCase(properties.email())) {
                        throw new IllegalStateException("E-mail do administrador inicial já pertence a outra pessoa");
                    }
                    return pessoaRepository.save(new Pessoa(
                            properties.nome(),
                            properties.email(),
                            properties.cpf(),
                            LocalDate.now(clock)));
                });
        if (pessoa.getStatus() != Status.ATIVO) {
            throw new IllegalStateException("A pessoa configurada como administradora inicial está inativa");
        }
        if (contaRepository.existsByLoginIgnoreCase(properties.login())
                || contaRepository.existsByPessoaId(pessoa.getId())) {
            throw new IllegalStateException("Login ou pessoa já possui uma conta de acesso");
        }

        ContaAcesso conta = new ContaAcesso(
                pessoa,
                properties.login(),
                passwordEncoder.encode(properties.senha()));
        conta.substituirPerfis(EnumSet.of(
                PerfilAcesso.OPERADOR,
                PerfilAcesso.ADMINISTRADOR));
        contaRepository.save(conta);
        log.warn("Administrador inicial provisionado. Desative INITIAL_ADMIN_ENABLED após o primeiro acesso.");
    }

    private void validarConfiguracao() {
        if (emBranco(properties.nome())
                || emBranco(properties.email())
                || emBranco(properties.cpf())
                || emBranco(properties.login())
                || properties.senha() == null
                || properties.senha().length() < 12
                || properties.senha().length() > 72) {
            throw new IllegalStateException(
                    "Administrador inicial exige nome, e-mail, CPF, login e senha de 12 a 72 caracteres");
        }
    }

    private boolean emBranco(String valor) {
        return valor == null || valor.isBlank();
    }
}
