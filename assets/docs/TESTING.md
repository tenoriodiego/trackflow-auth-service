# 🧪 Testing — TrackFlow Auth Service

Este documento descreve a estratégia de testes utilizada no **TrackFlow Auth Service**, incluindo os testes implementados, ferramentas utilizadas e instruções para execução da suíte.

> **Status:** Suíte de testes em evolução. O projeto possui testes unitários e de integração para cadastro de usuários, autenticação JWT, gerenciamento de tokens e segurança dos endpoints.

---

## 1. 🎯 Objetivo

Os testes têm como objetivo garantir o comportamento esperado das regras de negócio e dos mecanismos de segurança do serviço de autenticação.

A estratégia contempla testes unitários, testes de camada web e testes de integração, buscando validar tanto os fluxos de sucesso quanto os cenários de erro.

### Escopo atual

- Testes unitários do `UserService`.
- Testes unitários do `AuthenticationService`.
- Testes unitários do `JwtService`.
- Testes de configuração de segurança.
- Testes de integração dos mecanismos de autenticação.
- Validação das regras de cadastro.
- Validação da geração e extração de claims JWT.
- Validação de autenticação e autorização.
- Tratamento de exceções de negócio.
- Verificação das interações com repositories e dependências.

---

## 2. 🛠️ Ferramentas utilizadas

### JUnit 5

Framework utilizado para criação e execução dos testes automatizados.

### Mockito

Utilizado para simular dependências e validar interações entre os componentes.

### AssertJ

Utilizado para realizar asserções dos resultados dos testes de maneira legível.

### Spring Boot Test

Utilizado para testes que necessitam do contexto e dos recursos de teste do Spring Boot.

### MockMvc

Utilizado para simular requisições HTTP e validar respostas dos endpoints e regras de segurança sem iniciar um servidor HTTP real.

---

## 3. 🧩 Estratégia de testes

Os testes são organizados de acordo com a responsabilidade de cada componente.

### Testes unitários

Validam regras de negócio isoladamente, utilizando Mockito para simular dependências externas.

Exemplo:

```text
UserService
    │
    ├── UserRepository       → Mock
    ├── RoleRepository       → Mock
    └── PasswordEncoder      → Mock
```

### Testes de camada web

Utilizam `@WebMvcTest` e `MockMvc` para validar o comportamento HTTP e as regras de segurança.

### Testes de integração

Utilizam o contexto Spring Boot para verificar o funcionamento integrado dos componentes de autenticação e segurança.

---

## 4. 🧪 UserServiceTest

Arquivo:

```text
src/test/java/br/com/trackflow/auth/user/service/UserServiceTest.java
```

São documentados 6 cenários de teste:

| Cenário | Descrição |
|---|---|
| `shouldRegisterUserSuccessfully` | Cadastro de usuário com dados válidos |
| `shouldThrowExceptionWhenEmailAlreadyExists` | Rejeição de e-mail duplicado |
| `shouldThrowExceptionWhenCustomerRoleDoesNotExist` | Tratamento de role inexistente |
| `shouldEncodePasswordBeforeSaving` | Criptografia da senha antes da persistência |
| `shouldNormalizeEmailBeforeSaving` | Normalização do e-mail |
| `shouldAssignCustomerRoleToNewUser` | Atribuição da role padrão |

### Principais validações

- Cadastro com dados válidos.
- Normalização do e-mail.
- Busca da `ROLE_CUSTOMER`.
- Criptografia da senha.
- Persistência do usuário.
- Retorno correto do `UserResponse`.
- Tratamento de exceções de negócio.

---

## 5. 🔐 AuthenticationServiceTest

Arquivo:

```text
src/test/java/br/com/trackflow/auth/authentication/service/AuthenticationServiceTest.java
```

Os testes validam as principais operações de autenticação e gerenciamento de tokens.

### Cenários contemplados

- Login com credenciais válidas.
- Geração de Access Token e Refresh Token.
- Inclusão do identificador do usuário na geração do JWT.
- Renovação de tokens.
- Rejeição de Refresh Token inválido.
- Recuperação dos dados do usuário autenticado.

A geração do Access Token considera o e-mail do usuário e seu identificador numérico (`Long`), permitindo que outros microsserviços identifiquem o usuário autenticado.

---

## 6. 🔑 JwtServiceTest

Arquivo:

```text
src/test/java/br/com/trackflow/auth/authentication/service/JwtServiceTest.java
```

Valida a geração, extração e verificação dos tokens JWT.

### Cenários contemplados

- Geração de Access Token.
- Extração do e-mail armazenado na claim `sub`.
- Extração do identificador numérico armazenado na claim `userId`.
- Validação da assinatura e validade do token.
- Rejeição de identificador nulo.
- Rejeição de identificador igual ou inferior a zero.
- Tratamento de token sem a claim `userId`.
- Rejeição de token com assinatura inválida.

Esses testes ajudam a garantir que o token carregue as informações necessárias para autenticação e integração entre microsserviços.

---

## 7. 🛡️ SecurityConfigTest

Arquivo:

```text
src/test/java/br/com/trackflow/auth/authentication/security/SecurityConfigTest.java
```

Utiliza `@WebMvcTest` e `MockMvc` para validar as regras de segurança configuradas no Spring Security.

### Cenários contemplados

- Requisição a endpoint protegido sem token.
- Acesso a endpoint protegido com JWT válido.

O objetivo é verificar que endpoints protegidos não sejam acessados sem autenticação e que usuários autenticados consigam acessar os recursos autorizados.

---

## 8. 🔄 SecurityIntegrationTest

Arquivo:

```text
src/test/java/br/com/trackflow/auth/authentication/security/SecurityIntegrationTest.java
```

Utiliza o contexto de integração do Spring Boot para validar o comportamento da segurança em conjunto com os componentes da aplicação.

### Cenários contemplados

- Acesso a endpoint protegido sem token.
- Acesso a endpoint protegido com token inválido.
- Validação do comportamento de autenticação dos endpoints protegidos.

Esses testes verificam o funcionamento integrado do filtro JWT e da configuração de segurança.

---

## 9. 📊 Cenários de testes

| Componente | Cobertura funcional |
|---|---|
| `UserServiceTest` | Cadastro, e-mail duplicado, role, senha e normalização |
| `AuthenticationServiceTest` | Login, renovação de tokens e usuário autenticado |
| `JwtServiceTest` | Geração, validação e extração de claims |
| `SecurityConfigTest` | Proteção e autenticação de endpoints |
| `SecurityIntegrationTest` | Comportamento integrado da segurança |

A quantidade de cenários pode evoluir conforme novos testes forem adicionados.

---

## 10. 🧱 Padrão utilizado nos testes

Os testes seguem, sempre que possível, a estrutura:

```text
Arrange
   ↓
Act
   ↓
Assert
```

### Arrange

Configuração dos dados e comportamentos dos mocks.

### Act

Execução do método que está sendo testado.

### Assert

Validação do resultado obtido e das interações realizadas.

Também são utilizadas verificações do Mockito, como:

```java
verify(...)
```

e:

```java
verify(..., never())
```

para garantir que determinadas dependências sejam ou não acionadas durante cada cenário.

---

## 11. ▶️ Executando os testes

### Executar todos os testes

Windows:

```powershell
.\mvnw.cmd clean test
```

Linux/macOS:

```bash
./mvnw clean test
```

### Executar uma classe específica

Exemplo:

```powershell
.\mvnw.cmd -Dtest=UserServiceTest test
```

Para executar os testes de segurança:

```powershell
.\mvnw.cmd "-Dtest=SecurityIntegrationTest,SecurityConfigTest" test
```

### Verificação completa

Para executar a fase de verificação do Maven:

```powershell
.\mvnw.cmd clean verify
```

Testes que utilizam banco de dados ou Testcontainers podem exigir uma instância PostgreSQL ou Docker disponível, conforme a configuração da suíte.

---

## 12. 📈 Status atual

Os seguintes grupos de testes possuem implementação:

```text
UserServiceTest
├── Cadastro de usuário
├── E-mail duplicado
├── Role inexistente
├── Criptografia da senha
├── Normalização do e-mail
└── Atribuição da ROLE_CUSTOMER

AuthenticationServiceTest
├── Login
├── Renovação de tokens
├── Refresh Token inválido
└── Usuário autenticado

JwtServiceTest
├── Geração de token
├── Extração do subject
├── Extração do userId
├── Validação do token
├── Identificador inválido
├── Claim ausente
└── Assinatura inválida

SecurityConfigTest
├── Endpoint protegido sem token
└── Endpoint protegido com token válido

SecurityIntegrationTest
├── Endpoint protegido sem token
├── Token inválido
└── Autenticação integrada
```

**Importante:** a listagem representa os cenários documentados. A quantidade efetiva de testes aprovados deve ser confirmada pela execução completa da suíte.

---

## 13. 🗺️ Roadmap de testes

### Implementado

```text
[x] UserServiceTest
    [x] Cadastro
    [x] E-mail duplicado
    [x] Role inexistente
    [x] Criptografia da senha
    [x] Normalização do e-mail
    [x] Atribuição da ROLE_CUSTOMER

[x] AuthenticationServiceTest
    [x] Login
    [x] Renovação de tokens
    [x] Refresh Token inválido
    [x] Usuário autenticado

[x] JwtServiceTest
    [x] Geração de token
    [x] Extração de claims
    [x] Validação de token
    [x] Identificador de usuário
    [x] Assinatura inválida

[x] SecurityConfigTest
    [x] Endpoint protegido sem token
    [x] Endpoint protegido com token válido

[x] SecurityIntegrationTest
    [x] Endpoint protegido sem token
    [x] Token inválido
    [x] Autenticação integrada
```

### Próximas etapas

```text
[ ] UserControllerTest
    [ ] Cadastro com sucesso
    [ ] Validação de dados
    [ ] E-mail duplicado
    [ ] Respostas HTTP

[ ] Repository Tests
    [ ] Consultas personalizadas
    [ ] Persistência
    [ ] Constraints

[ ] Integration Tests
    [ ] Testcontainers
    [ ] PostgreSQL

[ ] Test Coverage
    [ ] JaCoCo
```

---

## 14. 📌 Princípios

A estratégia de testes do TrackFlow busca priorizar:

- Testes legíveis.
- Testes determinísticos.
- Isolamento das regras de negócio.
- Cobertura de cenários de sucesso e erro.
- Validação do comportamento, não apenas da implementação.
- Feedback rápido durante o desenvolvimento.
- Testes que representem comportamentos reais da aplicação.

A suíte será evoluída junto com o projeto, evitando a criação de testes artificiais apenas para aumentar métricas de cobertura.