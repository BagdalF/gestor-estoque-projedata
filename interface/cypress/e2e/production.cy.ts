describe("Production Page", () => {
  beforeEach(() => {
    cy.visit("/production");
  });

  it("should display production page with correct URL", () => {
    cy.url().should("include", "/production");
  });

  it("should display production page title", () => {
    cy.contains("h2", "Production Suggestions").should("be.visible");
  });

  it("should fetch production suggestions from API", () => {
    cy.intercept("GET", "**/api/production/suggestions").as(
      "getProductionSuggestions",
    );

    cy.visit("/production");
    cy.wait("@getProductionSuggestions", { timeout: 10000 }).then(
      (interception) => {
        expect(interception.response?.statusCode).to.equal(200);
        // API should return an array
        expect(Array.isArray(interception.response?.body)).to.be.true;
      },
    );
  });

  it("should display production table or empty state", () => {
    cy.intercept("GET", "**/api/production/suggestions").as("getSuggestions");

    cy.visit("/production");
    cy.wait("@getSuggestions", { timeout: 10000 });

    // Check if table or empty state is displayed
    cy.get("body").then(($body) => {
      const hasTable = $body.find("table").length > 0;
      const hasEmptyMsg = $body.text().includes("No data available");
      expect(hasTable || hasEmptyMsg).to.be.true;
    });
  });
});

describe("Production API Integration", () => {
  it("should handle API error for production suggestions gracefully", () => {
    cy.intercept("GET", "**/api/production/suggestions", {
      statusCode: 500,
    }).as("getProductionSuggestionsError");

    cy.visit("/production");
    cy.wait("@getProductionSuggestionsError", { timeout: 10000 });

    // App should remain functional
    cy.get("body").should("be.visible");
    // Error message should be displayed
    cy.get("body").then(($body) => {
      const hasError =
        $body.text().includes("error") || $body.find(".text-red").length > 0;
      expect(hasError).to.be.true;
    });
  });

  it("should display production suggestions with correct data structure", () => {
    cy.intercept("GET", "**/api/production/suggestions").as("getSuggestions");

    cy.visit("/production");
    cy.wait("@getSuggestions", { timeout: 10000 }).then((interception) => {
      // Check that response is an array
      expect(Array.isArray(interception.response?.body)).to.be.true;

      // If suggestions exist, check for expected columns
      const body = interception.response?.body;
      if (Array.isArray(body) && body.length > 0) {
        cy.get("table").should("be.visible");
        // Check for expected column headers
        cy.contains("th", "Product Name").should("exist");
        cy.contains("th", "Producible Quantity").should("exist");
        cy.contains("th", "Price").should("exist");
        cy.contains("th", "Revenue per Product").should("exist");
      }
    });
  });

  it("should display total revenue potential when suggestions exist", () => {
    cy.intercept("GET", "**/api/production/suggestions").as("getSuggestions");

    cy.visit("/production");
    cy.wait("@getSuggestions", { timeout: 10000 }).then((interception) => {
      const body = interception.response?.body;
      if (Array.isArray(body) && body.length > 0) {
        // Revenue summary should be visible
        cy.contains("Total Revenue Potential").should("be.visible");
        cy.get("body").then(($body) => {
          const hasRevenueSummary = $body.find(".text-green").length > 0;
          expect(hasRevenueSummary).to.be.true;
        });
      }
    });
  });
});

describe("Production Navigation Workflow", () => {
  it("should navigate between pages using navigation menu", () => {
    // Start at production page
    cy.visit("/production");
    cy.url().should("include", "/production");

    // Navigate to products page using nav link
    cy.contains("a", "Products").click();
    cy.url().should("include", "/products");

    // Navigate to raw materials page using nav link
    cy.contains("a", "Raw Materials").click();
    cy.url().should("include", "/raw-materials");

    // Navigate back to production using nav link
    cy.contains("a", "Production").click();
    cy.url().should("include", "/production");
  });

  it("should load production suggestions when navigated from other pages", () => {
    cy.intercept("GET", "**/api/production/suggestions").as("getSuggestions");
    cy.intercept("GET", "**/api/products").as("getProducts");

    // Start at products page
    cy.visit("/products");
    cy.wait("@getProducts");

    // Navigate to production page
    cy.contains("a", "Production").click();
    cy.url().should("include", "/production");

    // Production suggestions should be fetched
    cy.wait("@getSuggestions", { timeout: 10000 }).then((interception) => {
      expect(interception.response?.statusCode).to.equal(200);
    });
  });
});
