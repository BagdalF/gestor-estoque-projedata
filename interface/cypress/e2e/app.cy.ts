describe("App Layout and Navigation", () => {
  beforeEach(() => {
    cy.visit("/");
  });

  it("should display the main layout with header", () => {
    cy.contains("h1", "Inventory Manager").should("be.visible");
  });

  it("should display navigation menu", () => {
    cy.get("nav").should("be.visible");
    cy.contains("a", "Products").should("be.visible");
    cy.contains("a", "Raw Materials").should("be.visible");
    cy.contains("a", "Production").should("be.visible");
  });

  it("should navigate to products page", () => {
    cy.contains("a", "Products").click();
    cy.url().should("include", "/products");
    cy.contains("h2", "Products").should("be.visible");
  });

  it("should navigate to raw materials page", () => {
    cy.contains("a", "Raw Materials").click();
    cy.url().should("include", "/raw-materials");
    cy.contains("h2", "Raw Materials").should("be.visible");
  });

  it("should navigate to production page", () => {
    cy.contains("a", "Production").click();
    cy.url().should("include", "/production");
    cy.contains("h2", "Production Suggestions").should("be.visible");
  });

  it("should display footer", () => {
    cy.get("footer").should("be.visible");
    cy.contains("footer", "Inventory Manager").should("be.visible");
  });
});

describe("App Default Route", () => {
  it("should redirect root path to products", () => {
    cy.visit("/");
    cy.url().should("include", "/products");
    cy.contains("h2", "Products").should("be.visible");
  });
});

describe("App Rendering and Responsiveness", () => {
  it("should render without crashing", () => {
    cy.visit("/products");
    cy.get("body").should("be.visible");
    cy.get("header").should("exist");
    cy.get("nav").should("exist");
    cy.get("main").should("exist");
    cy.get("footer").should("exist");
  });

  it("should handle viewport changes gracefully", () => {
    cy.visit("/products");

    // Test mobile
    cy.viewport("iphone-x");
    cy.contains("a", "Products").should("be.visible");

    // Test tablet
    cy.viewport("ipad-2");
    cy.contains("h2", "Products").should("be.visible");

    // Test desktop
    cy.viewport("macbook-15");
    cy.get("header").should("be.visible");
  });
});
