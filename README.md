# Projedata Gestor de Estoque

Sistema de gerenciamento de estoque com backend Java/Quarkus e frontend React/TypeScript.

## Visão Geral

Aplicação full-stack para gestão de produtos, matérias-primas e processos de produção. O sistema permite controlar o inventário, rastrear componentes de produtos e gerenciar ordens de produção.

## Arquitetura

### Backend

- **Framework**: Quarkus
- **Linguagem**: Java
- **Banco de Dados**: Suporta múltiplos bancos via configuração
- **Migrações**: Flyway
- **Containerização**: Docker

### Frontend

- **Framework**: React com TypeScript
- **Build**: Vite
- **Estado**: Redux
- **Estilos**: Tailwind CSS
- **Testes E2E**: Cypress

## Estrutura do Projeto

```
├── api/                 # Backend Quarkus
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/   # Código fonte
│   │   │   └── resources/ # Configurações e migrações
│   │   └── test/       # Testes
│   └── pom.xml
├── interface/          # Frontend React
│   ├── src/           # Código fonte do frontend
│   ├── cypress/       # Testes E2E
│   └── package.json
└── package.json       # Gerenciamento do projeto
```

## Requisitos

- Java 17+
- Node.js 18+
- Maven (ou usar o mvnw incluído)
- Docker (opcional)

## Configuração

### Backend

1. Acesse o diretório do API:

```bash
cd api
```

2. Configure o banco de dados em `src/main/resources/application.properties`

3. Execute as migrações:

```bash
./mvnw flyway:migrate
```

4. Inicie o servidor:

```bash
./mvnw quarkus:dev
```

O servidor rodará em `http://localhost:8080`

### Frontend

1. Acesse o diretório da interface:

```bash
cd interface
```

2. Instale as dependências:

```bash
npm install
```

3. Inicie o servidor de desenvolvimento:

```bash
npm run dev
```

A aplicação rodará em `http://localhost:5173`

## Testes

### Testes Unitários

Backend:

```bash
cd api
./mvnw test
```

### Testes E2E

Frontend:

```bash
cd interface
npm run cypress:open
```

Ou executar os testes em modo headless:

```bash
npm run cypress:run
```
