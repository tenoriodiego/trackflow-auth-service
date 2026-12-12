# 🔐 TrackFlow Auth Service

Microsserviço de autenticação e gerenciamento de usuários do **TrackFlow**, projeto de portfólio desenvolvido com Java 21 e Spring Boot.

O serviço é responsável pelo cadastro de usuários, autenticação, emissão e renovação de tokens JWT e consulta dos dados do usuário autenticado.

> **Status:** MVP implementado, com preparação para produção e deploy em ambiente cloud.

O projeto faz parte de uma arquitetura baseada em microsserviços e está sendo desenvolvido de forma incremental, priorizando boas práticas de desenvolvimento backend, segurança, organização de código e escalabilidade.

---

## 📌 Sobre o TrackFlow

O TrackFlow é um projeto de portfólio voltado à demonstração prática de desenvolvimento backend Java, utilizando uma arquitetura distribuída baseada em microsserviços.

O ecossistema está organizado nos seguintes serviços:

- **Auth Service:** autenticação e gerenciamento de usuários.
- **Order Service:** gerenciamento de pedidos e endereços.
- **Delivery Service:** gerenciamento e acompanhamento de entregas.
- **Notification Service:** processamento e envio de notificações.
- **API Gateway:** ponto de entrada para comunicação com os microsserviços.

Cada serviço possui responsabilidades específicas e pode evoluir e ser implantado independentemente.

## 🛠️ Tecnologias

- Java 21
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Security
- Spring Data JPA
- Hibernate
- Bean Validation
- PostgreSQL
- Flyway
- BCrypt para hash de senhas
- JWT com JJWT 0.12.6
- Springdoc OpenAPI / Swagger UI
- Spring Boot Actuator
- JUnit 5
- Mockito
- Spring Boot Test
- Maven
- Docker
- Render
- Neon PostgreSQL

## 🏗️ Organização do código

O projeto utiliza organização por funcionalidades/domínios, separando responsabilidades de autenticação, usuários, roles e componentes compartilhados.

```text
br.com.trackflow.auth
├── authentication
│   ├── controller
│   ├── dto
│   ├── security
│   └── service
├── role
│   ├── entity
│   └── repository
├── shared
│   ├── config
│   └── exception
└── user
    ├── controller
    ├── dto
    ├── entity
    ├── repository
    └── service
```

A estrutura representa os principais pacotes do projeto. Classes adicionais podem existir conforme a implementação evolui.

## 🔐 Funcionalidades

- Cadastro de usuários com validação de entrada.
- Normalização do e-mail para letras minúsculas.
- Verificação de e-mail duplicado.
- Hash de senha utilizando BCrypt.
- Atribuição automática da role padrão `ROLE_CUSTOMER`.
- Autenticação com Spring Security.
- Emissão de Access Token JWT.
- Emissão e renovação de Refresh Tokens.
- Rotação e revogação de Refresh Tokens.
- Identificação do usuário por meio da claim `userId`.
- Endpoint protegido para consulta dos dados do usuário autenticado.
- Filtro JWT para proteção de endpoints.
- Tratamento centralizado de exceções.
- Documentação OpenAPI / Swagger.
- Monitoramento da aplicação com Spring Boot Actuator.

## 👤 Usuários e roles

O cadastro de usuários contempla:

- Nome.
- E-mail.
- Senha.

A senha é armazenada utilizando BCrypt e não deve ser retornada nas respostas da API.

Roles utilizadas no serviço:

- `ROLE_ADMIN`
- `ROLE_OPERATOR`
- `ROLE_CUSTOMER`

Novos usuários recebem automaticamente a role `ROLE_CUSTOMER`.

## 🔑 Autenticação JWT

O serviço utiliza JWT (JSON Web Token) para autenticação e autorização das requisições.

### Access Token

O Access Token contém as seguintes claims:

| Claim | Descrição |
|---|---|
| `sub` | E-mail do usuário autenticado |
| `userId` | Identificador numérico do usuário |
| `iat` | Data de emissão do token |
| `exp` | Data de expiração do token |

O identificador `userId` é do tipo `Long` no Auth Service.

Essa informação permite que os demais microsserviços identifiquem o usuário autenticado a partir do token validado, sem depender de identificadores enviados pelo cliente.

### Refresh Token

O Refresh Token permite renovar a autenticação sem exigir que o usuário informe novamente suas credenciais.

O serviço implementa:

- Persistência dos Refresh Tokens.
- Armazenamento de hash do token.
- Rotação dos tokens durante a renovação.
- Revogação de tokens anteriores.
- Validação de tokens inválidos ou expirados.

### Tempo de expiração

Valores padrão configurados:

| Token | Validade |
|---|---|
| Access Token | 1 hora |
| Refresh Token | 7 dias |

Os períodos podem ser configurados por variáveis de ambiente.

## 🌐 Endpoints

| Método | Endpoint | Descrição | Acesso |
|---|---|---|---|
| POST | `/api/users` | Cadastrar usuário | Público |
| POST | `/api/auth/login` | Autenticar e obter tokens | Público |
| POST | `/api/auth/refresh` | Renovar tokens | Público |
| GET | `/api/auth/me` | Consultar usuário autenticado | JWT obrigatório |
| GET | `/actuator/health` | Verificar saúde da aplicação | Público |

### Cadastrar usuário

`POST /api/users`

Exemplo de requisição:

```json
{
  "name": "José Diego",
  "email": "diego@trackflow.com",
  "password": "SenhaForte123"
}
```

Resposta esperada: `201 Created`.

```json
{
  "id": 1,
  "name": "José Diego",
  "email": "diego@trackflow.com",
  "enabled": true
}
```

Os valores são ilustrativos. O identificador e os dados retornados dependem da execução.

### Login

`POST /api/auth/login`

Exemplo de requisição:

```json
{
  "email": "diego@trackflow.com",
  "password": "SenhaForte123"
}
```

Resposta esperada:

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer"
}
```

O Access Token deve ser enviado no cabeçalho das requisições protegidas:

```http
Authorization: Bearer <access_token>
```

### Renovar tokens

`POST /api/auth/refresh`

Exemplo de requisição:

```json
{
  "refreshToken": "<refresh_token>"
}
```

Envie um Refresh Token válido para solicitar um novo conjunto de tokens.

Tokens inválidos, expirados ou revogados devem ser rejeitados.

### Consultar usuário autenticado

`GET /api/auth/me`

Requer o cabeçalho:

```http
Authorization: Bearer <access_token>
```

Retorna os dados do usuário associado ao token, incluindo suas roles.

### Health Check

`GET /actuator/health`

Endpoint disponibilizado pelo Spring Boot Actuator para verificar a saúde da aplicação.

Resposta esperada:

```json
{
  "status": "UP"
}
```

Esse endpoint pode ser utilizado por plataformas de hospedagem e ferramentas de monitoramento para verificar a disponibilidade do serviço.

## ⚠️ Validações e erros

O cadastro valida campos obrigatórios, formato do e-mail e limites definidos no DTO de registro.

O serviço também realiza:

- Normalização do e-mail para lowercase.
- Verificação de unicidade do e-mail.
- Validação das credenciais.
- Verificação da assinatura e expiração dos JWTs.
- Validação dos Refresh Tokens.

Principais códigos HTTP utilizados:

| Código | Descrição |
|---|---|
| `200 OK` | Operação realizada com sucesso |
| `201 Created` | Usuário cadastrado |
| `400 Bad Request` | Dados de entrada inválidos |
| `401 Unauthorized` | Credenciais inválidas ou acesso não autorizado |
| `409 Conflict` | E-mail já cadastrado |

As respostas específicas dependem do tipo de erro tratado pela aplicação.

## 🗄️ Banco de dados e migrations

O serviço utiliza PostgreSQL para persistência dos dados.

O Flyway é responsável pelo versionamento e controle das alterações no schema do banco.

As migrations ficam em:

```text
src/main/resources/db/migration
```

O Hibernate utiliza a estratégia `ddl-auto=validate`, validando a estrutura existente em vez de criar ou modificar tabelas automaticamente.

## ⚙️ Configuração local

### Pré-requisitos

- Java 21
- PostgreSQL
- Maven Wrapper (incluído no repositório)

### Variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto:

```properties
DB_URL=jdbc:postgresql://localhost:5432/trackflow_auth
DB_USERNAME=postgres
DB_PASSWORD=altere_esta_senha
DB_DRIVER=org.postgresql.Driver

SERVER_PORT=8081

JWT_SECRET=substitua_por_um_segredo_forte
JWT_EXPIRATION=3600000
JWT_REFRESH_TOKEN_EXPIRATION=604800000
```

Os valores de expiração são expressos em milissegundos.

> **Segurança:** não versione o arquivo `.env` nem segredos reais. Utilize um segredo JWT forte e mantenha as credenciais em variáveis de ambiente ou em um gerenciador de segredos.

O arquivo `.env.example` pode ser utilizado como referência para a configuração local.

## 🚀 Como executar

### 1. Clonar o repositório

```bash
git clone https://github.com/tenoriodiego/trackflow-auth-service
cd trackflow-auth-service
```

Substitua `<URL_DO_REPOSITORIO>` pela URL real do repositório.

### 2. Criar o banco de dados

No PostgreSQL, execute:

```sql
CREATE DATABASE trackflow_auth;
```

### 3. Configurar o ambiente

Crie o arquivo `.env` na raiz do projeto e configure as variáveis apresentadas anteriormente.

### 4. Executar a aplicação

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

A aplicação estará disponível, por padrão, em:

```text
http://localhost:8081
```

## 🐳 Docker

O projeto possui configuração Docker para empacotamento e execução da aplicação.

Para gerar a imagem:

```bash
docker build -t trackflow-auth-service .
```

Para executar o container:

```bash
docker run -p 8080:8080 \
  -e DB_URL=<DATABASE_URL> \
  -e DB_USERNAME=<DATABASE_USERNAME> \
  -e DB_PASSWORD=<DATABASE_PASSWORD> \
  -e DB_DRIVER=org.postgresql.Driver \
  -e JWT_SECRET=<JWT_SECRET> \
  -e JWT_EXPIRATION=3600000 \
  -e JWT_REFRESH_TOKEN_EXPIRATION=604800000 \
  trackflow-auth-service
```

Substitua os valores pelos dados do ambiente utilizado.

Não inclua credenciais reais diretamente no Dockerfile ou no repositório.

## ☁️ Deploy

O serviço possui configuração para implantação em ambiente cloud utilizando Docker.

Tecnologias utilizadas na infraestrutura:

- **Render:** hospedagem da aplicação.
- **Neon PostgreSQL:** banco de dados gerenciado.
- **Docker:** empacotamento e execução.
- **Variáveis de ambiente:** configuração de banco de dados e segredos.

O ambiente de produção utiliza o perfil `prod` do Spring Boot.

O endpoint `/actuator/health` é disponibilizado para monitoramento da aplicação.

## 📚 Swagger / OpenAPI

Com a aplicação em execução local, a documentação pode ser acessada pelos seguintes endereços:

**Swagger UI**

```text
http://localhost:8081/swagger-ui/index.html
```

**OpenAPI JSON**

```text
http://localhost:8081/v3/api-docs
```

A autenticação dos endpoints protegidos pode ser testada pelo Swagger utilizando o esquema Bearer JWT, após obter um Access Token pelo login.

## 🧪 Testes

O projeto utiliza JUnit 5, Mockito e Spring Boot Test para validar as funcionalidades e regras de negócio.

Executar todos os testes:

Windows:

```powershell
.\mvnw.cmd clean test
```

Linux/macOS:

```bash
./mvnw clean test
```

Executar uma classe específica:

```powershell
.\mvnw.cmd -Dtest=UserServiceTest test
```

Mais detalhes sobre estratégia, classes e cenários de testes estão disponíveis em [`TESTING.md`](TESTING.md).

Testes que utilizam Testcontainers podem exigir Docker disponível e em execução, conforme a configuração da suíte.

## 🗺️ Roadmap

- [x] Cadastro de usuários
- [x] Persistência com PostgreSQL
- [x] Versionamento do banco com Flyway
- [x] Hash de senha com BCrypt
- [x] Tratamento centralizado de exceções
- [x] Autenticação com Spring Security e JWT
- [x] Access Token com claim `userId`
- [x] Refresh Token com rotação e revogação
- [x] Endpoint de consulta do usuário autenticado
- [x] Testes automatizados
- [x] Documentação OpenAPI / Swagger
- [x] Configuração Docker
- [x] Configuração para ambiente de produção
- [x] Endpoint de saúde com Spring Boot Actuator
- [ ] Análise de cobertura de testes com JaCoCo
- [ ] Rate limiting para autenticação
- [ ] Recuperação de senha
- [ ] Verificação de e-mail
- [ ] Integração com API Gateway
- [ ] Integração com os demais microsserviços do TrackFlow

## 🧩 Ecossistema TrackFlow

O Auth Service é um dos componentes do ecossistema TrackFlow.

Sua responsabilidade é centralizar a autenticação e fornecer a identidade dos usuários para os demais microsserviços.

Os outros serviços serão desenvolvidos e mantidos em repositórios independentes, permitindo evolução e implantação separadas.

## 👨‍💻 Autor

**José Diego Tenório** — Desenvolvedor Backend Java

- GitHub: [@tenoriodiego](https://github.com/tenoriodiego)
- LinkedIn: [@tjdiegoss](https://linkedin.com/in/tjdiegoss)

## 📄 Licença

Projeto desenvolvido para estudo, portfólio e demonstração de conhecimentos em desenvolvimento backend Java.

Uma licença específica poderá ser adicionada ao repositório quando definida.