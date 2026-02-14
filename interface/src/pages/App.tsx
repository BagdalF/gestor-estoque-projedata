import {
  BrowserRouter as Router,
  Routes,
  Route,
  Navigate,
} from "react-router-dom";
import { Layout } from "../components/Layout";
import { ProductsPage } from "../features/products/ProductsPage";
import { RawMaterialsPage } from "../features/rawMaterials/RawMaterialsPage";
import { ProductionPage } from "../features/production/ProductionPage";

function App() {
  return (
    <Router>
      <Layout>
        <Routes>
          <Route path="/products" element={<ProductsPage />} />
          <Route path="/raw-materials" element={<RawMaterialsPage />} />
          <Route path="/production" element={<ProductionPage />} />
          <Route path="/" element={<Navigate to="/products" replace />} />
        </Routes>
      </Layout>
    </Router>
  );
}

export default App;
