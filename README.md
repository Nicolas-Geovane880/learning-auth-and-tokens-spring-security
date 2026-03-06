# 🛡️ Spring Security Advanced Auth API

![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.6-brightgreen.svg)
![Spring Security](https://img.shields.io/badge/Spring_Security-6-green.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.4-blue.svg)
![Flyway](https://img.shields.io/badge/Flyway-Database_Migrations-red.svg)
![Testcontainers](https://img.shields.io/badge/Testcontainers-Integration_Tests-lightgrey.svg)

Uma API RESTful robusta desenvolvida para demonstrar a implementação de um sistema de autenticação e autorização seguro utilizando **Spring Security** e **JWT (JSON Web Tokens)**.

Este projeto foi construído com foco em **boas práticas de mercado**, arquitetura limpa e mecanismos avançados de segurança (como detecção de reuso de tokens), indo além do escopo básico de tutoriais padrão.

## ✨ Principais Funcionalidades e Decisões Arquiteturais

### 1. Autenticação JWT com Refresh Token Seguro
* **Access Token & Refresh Token:** Implementação de tokens de acesso de curta duração e tokens de atualização de longa duração.
* **Armazenamento com Hash (SHA-256):** Os Refresh Tokens não são salvos em texto plano no banco de dados. Eles passam por um algoritmo de hash (SHA-256) antes da persistência, garantindo que, em caso de vazamento do banco de dados, os tokens não possam ser utilizados.
* **Detecção de Reuso de Refresh Token (Mitigação de Roubo):** O sistema monitora se um *refresh token* já foi utilizado. Caso um token reutilizado seja interceptado na API, **todos os tokens daquele utilizador são revogados imediatamente**, forçando um novo login e protegendo a conta.

### 2. Tratamento Global de Exceções
* Utilização de `@RestControllerAdvice` para capturar exceções globalmente.
* Retorno padronizado de erros (`ExceptionResponse`), fornecendo ao *client-side* (Front-end) respostas consistentes com *timestamp*, *status HTTP*, *path* e mensagens detalhadas de validação de formulários (`MethodArgumentNotValidException`).

### 3. Migrações de Banco de Dados com Flyway
* Abandono do uso de `hibernate.ddl-auto` (que é desencorajado em produção).
* O esquema do banco de dados e os dados iniciais (como Roles) são geridos de forma segura e controlada através de scripts do **Flyway** (ex: `V1__creating_schema.sql`).

### 4. Testes de Integração com Testcontainers
* Cobertura de testes de integração reais em repositórios e serviços.
* Utilização do **Testcontainers** para subir uma instância de banco de dados MySQL via Docker estritamente durante a execução dos testes (`IntegrationTestConfig`). Isso garante que os testes ocorram num ambiente idêntico ao de produção, sem a necessidade de simular (mockar) o banco de dados.

### 5. Exclusão Lógica e Anonimização de Dados (Soft Delete)
* Ao deletar uma conta, o sistema realiza a exclusão física dos dados vinculados (Pessoa e Tokens), mas faz um "Soft Delete" do Utilizador. O e-mail e a senha originais são substituídos por dados de exclusão genéricos, permitindo rastreabilidade futura sem violar a retenção indevida de dados pessoais sensíveis.

## 🛠️ Tecnologias Utilizadas

* **Linguagem:** Java 21
* **Framework:** Spring Boot 3.3.6
* **Segurança:** Spring Security, Java-JWT (Auth0)
* **Persistência:** Spring Data JPA, Hibernate, MySQL Driver
* **Migração de BD:** Flyway
* **Mapeamento de DTOs:** MapStruct, Lombok
* **Testes:** JUnit 5, Mockito, Testcontainers

## 🚀 Como Executar o Projeto

### Pré-requisitos
* Java 21 instalado
* Maven instalado (ou use o `mvnw` incluso)
* Docker em execução (necessário para rodar os Testcontainers)
* MySQL local ou num contentor (para rodar a aplicação)

### Configuração de Ambiente
Antes de rodar a aplicação, é recomendável substituir
as credenciais configuradas no `application.yaml` por variáveis de ambiente
ou preencher as configurações do seu banco local (ou caso não queira rodar em um banco de dados real, 
a aplicação rodará sobre o h2 (banco de dados baseado em memória). Todo o ambiente do h2 já está previamente configurado):

```yaml
spring:
  datasource:
  
    #Crie um arquivo .env com suas credenciais do banco de dados ou defina diretamente aqui.
    #Ou não mexa em nada e rode sobre o h2 (os dados são apagados quando o programa
    #encerra, perdendo muito das funcionalidades da aplicação).
    url: ${DATABASE_URL:jdbc:h2:mem:spring-auth-security;MODE=MySQL;DATABASE_TO_LOWER=TRUE}
    username: ${DATABASE_USERNAME:sa}
    password: ${DATABASE_PASSWORD:}

security:
  jwt:
    token:
      secret-key: ${SECRET_KEY:O4wum*7NS8V9gA%5X&l2#3xpioGqjtzD}