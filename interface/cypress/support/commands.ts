// Custom commands for API interactions
Cypress.Commands.add("loginUser", (username: string, password: string) => {
  cy.visit("/");
  // Adjust based on your authentication flow
  cy.get('[data-cy="login-email"]').type(username);
  cy.get('[data-cy="login-password"]').type(password);
  cy.get('[data-cy="login-button"]').click();
  cy.url().should("include", "/");
});

Cypress.Commands.add("createProduct", (product: any) => {
  cy.visit("/produtos");
  cy.get('[data-cy="add-product-button"]').click();
  cy.get('[data-cy="product-name"]').type(product.name);
  cy.get('[data-cy="product-description"]').type(product.description);
  cy.get('[data-cy="save-product-button"]').click();
  cy.contains(product.name).should("be.visible");
});

Cypress.Commands.add("createRawMaterial", (material: any) => {
  cy.visit("/materia-prima");
  cy.get('[data-cy="add-material-button"]').click();
  cy.get('[data-cy="material-name"]').type(material.name);
  cy.get('[data-cy="material-quantity"]').type(material.quantity);
  cy.get('[data-cy="save-material-button"]').click();
  cy.contains(material.name).should("be.visible");
});

declare global {
  namespace Cypress {
    interface Chainable {
      loginUser(username: string, password: string): Chainable<void>;
      createProduct(product: any): Chainable<void>;
      createRawMaterial(material: any): Chainable<void>;
    }
  }
}

export {};
