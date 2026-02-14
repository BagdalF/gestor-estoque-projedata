import React, { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { Table } from "../../components/Table";
import { ProductForm } from "../../components/ProductForm";
import {
  fetchProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  syncProductComponents,
  type Product,
} from "./productsSlice";
import { fetchRawMaterials } from "../rawMaterials/rawMaterialsSlice";
import { productComponentsAPI } from "../../services/api";
import type { RootState, AppDispatch } from "../../app/store";

export const ProductsPage: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const {
    items: products,
    loading,
    error,
  } = useSelector((state: RootState) => state.products);
  const { items: rawMaterials } = useSelector(
    (state: RootState) => state.rawMaterials,
  );

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedProduct, setSelectedProduct] = useState<Product | null>(null);

  useEffect(() => {
    dispatch(fetchProducts());
    dispatch(fetchRawMaterials());
  }, [dispatch]);

  const handleOpenModal = async (product?: Product) => {
    if (product?.id) {
      // Fetch components for the product
      try {
        const response = await productComponentsAPI.list(product.id);
        const components = response.data.map((comp: any) => ({
          id: comp.id,
          rawMaterialId: comp.rawMaterial.id,
          quantityRequired: parseFloat(comp.quantityRequired),
        }));
        setSelectedProduct({ ...product, components });
      } catch (err) {
        console.error("Error fetching components:", err);
        setSelectedProduct(product);
      }
    } else {
      setSelectedProduct(null);
    }
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setSelectedProduct(null);
  };

  const handleSubmit = async (product: Product) => {
    if (selectedProduct?.id) {
      // First update the product
      await dispatch(updateProduct({ id: selectedProduct.id, data: product }));
      // Then sync components
      if (product.components) {
        await dispatch(
          syncProductComponents({
            productId: selectedProduct.id,
            components: product.components,
          }),
        );
      }
    } else {
      await dispatch(createProduct(product));
    }
  };

  const handleDelete = (product: Product) => {
    if (product.id && window.confirm(`Delete product "${product.name}"?`)) {
      dispatch(deleteProduct(product.id));
    }
  };

  const columns = [
    { header: "Code", accessor: "code" },
    { header: "Name", accessor: "name" },
    {
      header: "Price",
      accessor: "price",
      render: (value: number) => `$${value.toFixed(2)}`,
    },
  ];

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h2 className="text-3xl font-bold text-gray-900">Products</h2>
        <button
          onClick={() => handleOpenModal()}
          className="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition"
        >
          Add Product
        </button>
      </div>

      {error && (
        <div className="p-4 bg-red-100 text-red-700 rounded">{error}</div>
      )}

      <Table
        columns={columns}
        data={products}
        isLoading={loading}
        onEdit={handleOpenModal}
        onDelete={handleDelete}
      />

      <ProductForm
        isOpen={isModalOpen}
        product={selectedProduct}
        rawMaterials={rawMaterials}
        onClose={handleCloseModal}
        onSubmit={handleSubmit}
      />
    </div>
  );
};
