# Biblioteca Cópia

API REST para administração de um acervo e circulação de livros. O projeto foi ampliado a partir do CRUD inicial para cobrir os conteúdos das aulas 08 a 14: consultas paginadas, documentação OpenAPI, identidade e papéis de biblioteca, empréstimos transacionais, controle de concorrência, autenticação JWT e autorização por perfil.

## Tecnologias

- Java 21 e Spring Boot 4
- Spring Web MVC, Spring Data JPA, Bean Validation e Spring Security
- PostgreSQL e Liquibase
- OpenAPI / Swagger UI

## Preparação local

1. Instale Java 21 e PostgreSQL.
2. Crie um banco `biblioteca_dev` e um usuário `biblioteca_app` com permissão para criar e alterar tabelas. Use os mesmos dados definidos em `.env`.
3. Copie `.env.example` para `.env` e substitua as senhas de banco e a chave JWT. Não publique o arquivo `.env`.
4. Gere uma chave JWT Base64 de 256 bits no PowerShell:

   ```powershell
   $bytes = New-Object byte[] 32
   [Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
   [Convert]::ToBase64String($bytes)
   ```

   Cole o resultado em `JWT_SECRET` no `.env`.

5. No primeiro uso, habilite o administrador inicial em `.env` (`INITIAL_ADMIN_ENABLED=true`) e informe nome, e-mail, CPF válido, login e senha forte (12 a 72 caracteres). Inicie a aplicação uma vez para provisionar a conta; depois volte a opção para `false`.
6. Inicie no perfil de desenvolvimento:

   ```powershell
   $env:SPRING_PROFILES_ACTIVE = "dev"
   .\mvnw.cmd spring-boot:run
   ```

O Liquibase cria as tabelas na primeira execução. A aplicação valida o esquema do banco no início. O perfil e as variáveis do banco de testes estão preparados em `src/test/resources/application-test.properties` e `.env.example`.

## Documentação da API

Com o perfil `dev` ativo:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- Saúde: <http://localhost:8080/api/health>

O Swagger e o documento OpenAPI são desativados no perfil `prod`.

## Modelo da biblioteca

- **Livro** é a obra bibliográfica (título, categoria, editora e metadados).
- **Exemplar** é cada cópia física com código de acervo próprio. Só exemplares disponíveis podem ser emprestados.
- **Pessoa** mantém os dados de identidade; **Leitor** e **Bibliotecário** são papéis associados à pessoa.
- **Empréstimo** pertence a um leitor e é registrado por um bibliotecário. Cada item conserva o exemplar, o prazo e o valor da multa diária vigentes quando foi emprestado.
- **Conta de acesso** e seus perfis são independentes dos papéis de leitor e bibliotecário.

O saldo do livro representa a quantidade disponível e é atualizado na mesma transação da entrada, retirada, empréstimo, devolução ou cancelamento. O banco impede mais de um item de empréstimo em aberto para o mesmo exemplar. Os registros de empréstimo preservam o histórico, então obras com circulação não são apagadas.

## Rotas principais

| Recurso | Rotas |
| --- | --- |
| Autenticação | `POST /api/autenticacao/login` |
| Categorias | `GET/POST /api/categorias`, `GET/PUT/DELETE /api/categorias/{id}`, `PUT /api/categorias/{id}/status` |
| Editoras | `GET/POST /api/editoras`, `GET/PUT/DELETE /api/editoras/{id}`, `PUT /api/editoras/{id}/status` |
| Livros e exemplares | `GET/POST /api/livros`, `GET/PUT/DELETE /api/livros/{id}`, `PUT /api/livros/{id}/status`, `GET /api/livros/{id}/exemplares`, `POST /api/livros/{id}/estoque/entradas`, `POST /api/livros/{id}/estoque/saidas` |
| Pessoas e papéis | `/api/pessoas`, `/api/leitores`, `/api/bibliotecarios` |
| Empréstimos | `GET/POST /api/emprestimos`, `GET /api/emprestimos/{id}`, `POST /api/emprestimos/{id}/itens/{itemId}/devolucoes`, `POST /api/emprestimos/{id}/cancelamentos` |
| Contas | `POST/GET /api/contas`, `GET /api/contas/{id}`, `GET /api/contas/minha`, `PUT /api/contas/minha/senha`, `PUT /api/contas/{id}/perfis`, `PUT /api/contas/{id}/status` |

Listagens aceitam `page`, `size` (máximo 100) e `sort`, com ordenação estável por identificador. Livros também permitem filtros por texto, categoria, editora, situação e disponibilidade; empréstimos podem ser filtrados por leitor, situação e período.

## Segurança

- Senhas são armazenadas com BCrypt.
- Login retorna um token JWT assinado com HS256; envie-o nas rotas protegidas como `Authorization: Bearer <token>`.
- Perfis de conta: `OPERADOR` e `ADMINISTRADOR`. O operador atende circulação e consultas; gestão de usuários, perfis, bibliotecários e exclusões requer administrador.
- Não há cadastro público de contas. A primeira conta administrativa é provisionada uma única vez por configuração local e o recurso deve ser desligado logo após o primeiro acesso.
- JWT é stateless e permanece válido até expirar (padrão de 30 minutos). Desativar uma conta impede novos logins, mas não revoga imediatamente um token já emitido.

## Migrations

O changelog principal está em `src/main/resources/db/changelog/db.changelog-master.yaml`. As migrations 001–003 mantêm o CRUD original; 004 cria pessoas, papéis, exemplares e empréstimos e converte o saldo inteiro existente em exemplares; 005 cria contas e perfis.

**Atenção ao banco já existente:** a migração 004 exige que o saldo inicial de cada livro seja um número inteiro, pois a biblioteca controla unidades físicas. Faça backup antes de aplicar migrations em dados importantes.

## Aulas consideradas

As decisões de implementação seguem as aulas 08 a 14 do material de Suporte a Sistemas de Software, adaptando o exemplo de vendas para o domínio de biblioteca. O mapeamento central é catálogo → livro, item disponível → exemplar, cliente → leitor, venda → empréstimo e item de venda → item de empréstimo.
