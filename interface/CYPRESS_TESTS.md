# Testes de Integração com Cypress

Este documento descreve como executar os testes de integração usando Cypress.

## Instalação

Cypress já está instalado como dependência de desenvolvimento. Para instalar as dependências:

```bash
npm install
```

## Estrutura de Testes

Os testes estão organizados em: `cypress/e2e/`

### Arquivos de Teste:

1. **app.cy.ts** - Testes de layout e navegação principal
   - Testes de exibição do layout
   - Testes de navegação entre páginas
   - Testes de responsividade

2. **products.cy.ts** - Testes da página de produtos
   - Testes de exibição da tabela de produtos
   - Testes de criação de produtos
   - Testes de deleção de produtos
   - Testes de atualização de produtos
   - Testes de integração com API

3. **raw-materials.cy.ts** - Testes da página de matéria prima
   - Testes de exibição da tabela de matérias primas
   - Testes de criação de matérias primas
   - Testes de deleção de matérias primas
   - Testes de atualização de quantidade
   - Testes de paginação

4. **production.cy.ts** - Testes da página de sugestões de produção
   - Testes de exibição de sugestões
   - Testes de cálculo de sugestões
   - Testes de integração com API
   - Testes de fluxo de trabalho

## Executar Testes

### Modo Interativo (Cypress UI):

```bash
npm run test
```

Abre o Cypress Test Runner onde você pode visualizar e executar testes em tempo real.

### Modo Headless (sem interface gráfica):

```bash
npm run test:e2e:headless
```

Executa todos os testes sem exibir a interface gráfica, ideal para CI/CD.

### Testes em navegadores específicos:

```bash
# Chrome
npm run test:e2e:chrome

# Firefox
npm run test:e2e:firefox
```

### Executar arquivo de teste específico:

```bash
npx cypress run --spec "cypress/e2e/products.cy.ts"
```

## Configuração

O arquivo `cypress.config.ts` contém a configuração do Cypress:

```typescript
- baseUrl: http://localhost:5173 (URL da aplicação)
- Framework: React
- Bundler: Vite
```

## Pré-requisitos para rodar os testes

1. **Servidor de desenvolvimento rodando:**

```bash
npm run dev
```

A aplicação deve estar disponível em `http://localhost:5173`.

2. **API Backend disponível:**

Os testes fazem requisições para as APIs:

- `GET /api/products`
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`
- `GET /api/raw-materials`
- `POST /api/raw-materials`
- `PUT /api/raw-materials/{id}`
- `DELETE /api/raw-materials/{id}`
- `GET /api/production-suggestions`

Certifique-se que o backend (API Java/Quarkus) está rodando na porta correta.

## Arquivos de Suporte

- **cypress/support/e2e.ts** - Configuração global dos testes
- **cypress/support/commands.ts** - Comandos customizados do Cypress

### Comandos Customizados Disponíveis:

```typescript
// Login
cy.loginUser("username", "password");

// Criar Produto
cy.createProduct({
  name: "Produto de Teste",
  description: "Descrição do produto",
});

// Criar Matéria Prima
cy.createRawMaterial({
  name: "Material de Teste",
  quantity: 100,
});
```

## Boas Práticas

1. **data-cy attributes**: Os testes usam atributos `data-cy` para localizar elementos. Considere adicionar esses atributos aos seus componentes:

```typescript
// Nos componentes React:
<button data-cy="add-product-button">Adicionar Produto</button>
<input data-cy="product-name" type="text" />
```

2. **Aguardar respostas de API**: Os testes usam `cy.intercept()` para monitorar requisições HTTP:

```typescript
cy.intercept("GET", "**/api/products").as("getProducts");
cy.wait("@getProducts");
```

3. **Fallbacks**: Como nem todos os componentes têm `data-cy`, os testes incluem fallbacks para localizar elementos por texto ou tipo.

## Saída de Testes

Os testes geram:

- **Videos**: `cypress/videos/` (quando em modo headless)
- **Screenshots**: `cypress/screenshots/` (em caso de falha)

Esses diretórios são ignorados pelo `git` automaticamente.

## Integração com CI/CD

Para integrar com pipelines CI/CD (GitHub Actions, GitLab CI, etc.):

```bash
# Instalar dependências
npm install

# Iniciar servidor em background
npm run dev &

# Aguardar servidor iniciar (ajuste o comando conforme necessário)
sleep 3

# Rodar testes headless
npm run test:e2e:headless
```

## Troubleshooting

### Porta 5173 já em uso:

Se a porta já estiver em uso, altere em `vite.config.ts`:

```typescript
export default defineConfig({
  server: {
    port: 3000,
  },
});
```

E atualize `cypress.config.ts`:

```typescript
export default defineConfig({
  e2e: {
    baseUrl: "http://localhost:3000",
  },
});
```

### Testes falhando por timeout:

Aumente o timeout em `cypress.config.ts`:

```typescript
export default defineConfig({
  requestTimeout: 10000,
  responseTimeout: 10000,
});
```

### Elementos não encontrados:

Use o Cypress Debugger para inspecionar o DOM:

```bash
npm run test
# No Cypress UI, clique no X para abrir o debugger
```

## Links Úteis

- [Documentação Cypress](https://docs.cypress.io)
- [Melhores Práticas](https://docs.cypress.io/guides/references/best-practices)
- [API Cypress](https://docs.cypress.io/api/table-of-contents)
