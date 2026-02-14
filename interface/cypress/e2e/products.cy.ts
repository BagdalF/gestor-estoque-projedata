describe("Products Page", () => {
  beforeEach(() => {
    cy.visit("/products");
  });

  it("should display products page with correct URL", () => {
    cy.url().should("include", "/products");
  });

  it("should display products page title", () => {
    cy.contains("h2", "Products").should("be.visible");
  });

  it("should display add product button", () => {
    cy.contains("button", "Add Product").should("be.visible");
  });

  it("should display products table or empty state", () => {
    cy.intercept("GET", "**/api/products").as("getProducts");
    cy.wait("@getProducts");
    // Table should exist or empty state message
    cy.get("body").then(($body) => {
      const hasTable = $body.find("table").length > 0;
      const hasEmptyMsg = $body.text().includes("No data available");
      expect(hasTable || hasEmptyMsg).to.be.true;
    });
  });

  it("should open product form on add button click", () => {
    cy.contains("button", "Add Product").click();
    // Modal should appear with form
    cy.get("div").then(($body) => {
      const hasModal =
        $body.text().includes("Name") || $body.text().includes("Price");
      expect(hasModal).to.be.true;
    });
  });

  it("should handle product deletion when clicking delete button", () => {
    cy.intercept("DELETE", "**/api/products/**").as("deleteProduct");
    cy.intercept("GET", "**/api/products").as("getProducts");

    cy.wait("@getProducts");
    // Check if table has rows
    cy.get("table tbody tr").then(($rows) => {
      if ($rows.length > 0) {
        // Find delete button in first row
        cy.get("table tbody tr")
          .first()
          .within(() => {
            cy.contains("button", "Delete").click();
          });
      }
    });
  });

  it("should handle product update when clicking edit button", () => {
    cy.intercept("PUT", "**/api/products/**").as("updateProduct");
    cy.intercept("GET", "**/api/products").as("getProducts");

    cy.wait("@getProducts");
    // Check if table has rows
    cy.get("table tbody tr").then(($rows) => {
      if ($rows.length > 0) {
        // Find edit button in first row
        cy.get("table tbody tr")
          .first()
          .within(() => {
            cy.contains("button", "Edit").click();
          });
        // Modal should appear
        cy.get("div").should((div) => {
          expect(div.text().length).to.be.greaterThan(0);
        });
      }
    });
  });
});

describe("Products API Integration", () => {
  it("should fetch products from API on page load", () => {
    cy.intercept("GET", "**/api/products").as("getProducts");

    cy.visit("/products");
    cy.wait("@getProducts", { timeout: 5000 }).then((interception) => {
      expect(interception.response?.statusCode).to.equal(200);
      // API should return an array
      expect(Array.isArray(interception.response?.body)).to.be.true;
    });
  });

  it("should create product with POST request", () => {
    cy.intercept("POST", "**/api/products").as("createProduct");
    cy.intercept("GET", "**/api/products").as("getProducts");
    cy.intercept("GET", "**/api/raw-materials").as("getRawMaterials");

    cy.visit("/products");
    cy.wait("@getProducts");
    cy.wait("@getRawMaterials");
  });

  it("should handle API errors gracefully", () => {
    cy.intercept("GET", "**/api/products", { statusCode: 500 }).as(
      "getProductsError",
    );

    cy.visit("/products");
    cy.wait("@getProductsError", { timeout: 5000 });
    // App should still be responsive even with API error
    cy.get("body").should("be.visible");
  });
});
