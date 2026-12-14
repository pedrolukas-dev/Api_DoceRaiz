# API Doce Raiz

**Back-end do sistema Doce Raiz — Tradição e receitas familiares.**

## Sobre o projeto

O Doce Raiz é um projeto acadêmico de desenvolvimento Full Stack voltado para uma confeitaria artesanal especializada na produção de bolos e tortas.

Esta API tem como objetivo fornecer os serviços necessários para a comunicação entre o banco de dados e a aplicação Front-end, permitindo o gerenciamento de produtos, categorias, clientes e encomendas.

O sistema também contará com autenticação de usuários, controle de permissões e acompanhamento dos pedidos realizados pelos clientes.

## Tecnologias utilizadas

- Java 21
- Spring Boot 4.2.0
- Spring Web
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Lombok
- Bean Validation
- JWT (autenticação)
- Swagger / OpenAPI (documentação da API)

## Funcionalidades previstas

### Autenticação e usuários

- Cadastro de clientes.
- Login e autenticação.
- Controle de acesso por perfil.
- Gerenciamento de permissões.

### Produtos e categorias

- Cadastro de produtos.
- Consulta de produtos.
- Atualização de informações.
- Controle de disponibilidade.
- Gerenciamento de categorias.

### Clientes

- Cadastro e consulta de clientes.
- Atualização de dados.
- Consulta do perfil.

### Encomendas

- Solicitação de encomendas.
- Consulta de pedidos.
- Atualização de status.
- Histórico de alterações.
- Acompanhamento pelo cliente.

### Administração

- Gerenciamento de produtos.
- Gerenciamento de categorias.
- Consulta de clientes.
- Gerenciamento de encomendas.
- Indicadores administrativos.

## Perfis de acesso

| Perfil  | Permissões                                                    |
| ------- | ------------------------------------------------------------- |
| ADMIN   | Gerenciamento geral do sistema                                |
| CLIENTE | Cadastro, consulta de produtos e acompanhamento de encomendas |

## Banco de dados

O projeto utilizará MySQL para armazenamento e gerenciamento das informações.

Banco de dados previsto:

`db_doceraiz`

As entidades previstas incluem:

- Usuario
- Cliente
- Produto
- Categoria
- Encomenda
- ItemEncomenda
- HistoricoEncomenda

Os relacionamentos serão implementados utilizando JPA e Hibernate.

## Arquitetura

A aplicação será organizada em camadas, separando responsabilidades:

```text
src/main/java/com/doceraiz/
├── config/
├── security/
├── controller/
├── service/
├── repository/
├── entity/
├── dto/
├── exception/
├── enums/
└── DoceRaizApplication.java

src/main/resources/
├── application.properties
└── db/migration/
```

## Integração com o Front-end

A API será integrada ao Front-end desenvolvido em Angular 21, utilizando comunicação HTTP por meio de endpoints REST e transferência de dados no formato JSON.

Endereço local previsto:

`http://localhost:8080`

Origem do Front-end para configuração CORS:

`http://localhost:4200`

Prefixo previsto para os endpoints:

`/api/v1`

## Como executar o projeto

### Pré-requisitos

- Java JDK 21.
- MySQL Server.
- IDE IntelliJ IDEA ou equivalente.
- Maven ou Gradle, conforme o gerenciador de dependências utilizado.

### 1. Clonar o repositório

```bash
git clone https://github.com/SEU-USUARIO/Api_DoceRaiz.git
```

### 2. Entrar na pasta

```bash
cd Api_DoceRaiz
```

### 3. Configurar o banco de dados

No MySQL, executar:

```sql
CREATE DATABASE db_doceraiz;
```

### 4. Configurar a conexão

No arquivo `application.properties`, configurar as credenciais e a conexão com o MySQL.

Não compartilhar senhas ou credenciais no repositório.

### 5. Executar a aplicação

**Se o projeto utilizar Maven:**

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

**Se o projeto utilizar Gradle:**

Windows:

```powershell
.\gradlew.bat bootRun
```

## Documentação da API

A documentação será disponibilizada por meio do Swagger/OpenAPI após sua configuração.

## Identidade do projeto

**Doce Raiz — Tradição e receitas familiares.**

Projeto desenvolvido com finalidade acadêmica, aplicando conceitos de desenvolvimento Back-end, APIs REST, persistência de dados, autenticação e integração entre aplicações.

## Autor

Desenvolvido como parte do projeto acadêmico Doce Raiz.
