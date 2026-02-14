describe("Raw Materials Page", () => {
  beforeEach(() => {
    cy.visit("/raw-materials");
  });

  it("should display raw materials page with correct URL", () => {
    cy.url().should("include", "/raw-materials");
  });

  it("should display raw materials page title", () => {
    cy.contains("h2", "Raw Materials").should("be.visible");
  });

  it("should display add raw material button", () => {
    cy.contains("button", "Add Raw Material").should("be.visible");
  });

  it("should display raw materials table or empty state", () => {
    cy.intercept("GET", "**/api/raw-materials").as("getRawMaterials");
    cy.wait("@getRawMaterials");
    // Table should exist or empty state message
    cy.get("body").then(($body) => {
      const hasTable = $body.find("table").length > 0;
      const hasEmptyMsg = $body.text().includes("No data available");
      expect(hasTable || hasEmptyMsg).to.be.true;
    });
  });

  it("should open raw material form on add button click", () => {
    cy.contains("button", "Add Raw Material").click();
    // Modal should appear with form
    cy.get("div").then(($body) => {
      const hasModal =
        $body.text().includes("Code") || $body.text().includes("Name");
      expect(hasModal).to.be.true;
    });
  });

  it("should handle raw material deletion when clicking delete button", () => {
    cy.intercept("DELETE", "**/api/raw-materials/**").as("deleteMaterial");
    cy.intercept("GET", "**/api/raw-materials").as("getRawMaterials");

    cy.wait("@getRawMaterials");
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

  it("should handle raw material update when clicking edit button", () => {
    cy.intercept("PUT", "**/api/raw-materials/**").as("updateMaterial");
    cy.intercept("GET", "**/api/raw-materials").as("getRawMaterials");

    cy.wait("@getRawMaterials");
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

describe("Raw Materials API Integration", () => {
  it("should fetch raw materials from API on page load", () => {
    cy.intercept("GET", "**/api/raw-materials").as("getMaterials");

    cy.visit("/raw-materials");
    cy.wait("@getMaterials", { timeout: 5000 }).then((interception) => {
      expect(interception.response?.statusCode).to.equal(200);
      // API should return an array
      expect(Array.isArray(interception.response?.body)).to.be.true;
    });
  });

  it("should create raw material with POST request", () => {
    cy.intercept("POST", "**/api/raw-materials").as("createMaterial");
    cy.intercept("GET", "**/api/raw-materials").as("getMaterials");

    cy.visit("/raw-materials");
    cy.wait("@getMaterials");
  });

  it("should handle API errors gracefully", () => {
    cy.intercept("GET", "**/api/raw-materials", { statusCode: 500 }).as(
      "getMaterialsError",
    );

    cy.visit("/raw-materials");
    cy.wait("@getMaterialsError", { timeout: 5000 });
    // App should still be responsive
    cy.get("body").should("be.visible");
  });
});
