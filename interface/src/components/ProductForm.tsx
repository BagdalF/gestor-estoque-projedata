import React, { useEffect, useState } from "react";
import { Modal } from "./Modal";
import type {
  Product,
  RawMaterialComponent,
} from "../features/products/productsSlice";
import type { RawMaterial } from "../features/rawMaterials/rawMaterialsSlice";

interface ProductFormProps {
  isOpen: boolean;
  product?: Product | null;
  rawMaterials: RawMaterial[];
  onClose: () => void;
  onSubmit: (product: Product) => Promise<void>;
}

export const ProductForm: React.FC<ProductFormProps> = ({
  isOpen,
  product,
  rawMaterials,
  onClose,
  onSubmit,
}) => {
  const [formData, setFormData] = useState<Product>({
    code: "",
    name: "",
    price: 0,
    components: [],
  });
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (product) {
      setFormData({
        ...product,
        components: product.components || [],
      });
    } else {
      setFormData({
        code: "",
        name: "",
        price: 0,
        components: [],
      });
    }
    setError(null);
  }, [product, isOpen]);

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: name === "price" ? parseFloat(value) : value,
    }));
  };

  const handleAddComponent = () => {
    setFormData((prev) => ({
      ...prev,
      components: [
        ...(prev.components || []),
        { rawMaterialId: 0, quantityRequired: 0 },
      ],
    }));
  };

  const handleRemoveComponent = (index: number) => {
    setFormData((prev) => ({
      ...prev,
      components: (prev.components || []).filter((_, i) => i !== index),
    }));
  };

  const handleComponentChange = (
    index: number,
    field: keyof RawMaterialComponent,
    value: any,
  ) => {
    setFormData((prev) => ({
      ...prev,
      components: (prev.components || []).map((comp, i) =>
        i === index ? { ...comp, [field]: value } : comp,
      ),
    }));
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsSubmitting(true);
    setError(null);

    try {
      if (!formData.code.trim() || !formData.name.trim()) {
        throw new Error("Code and name are required");
      }
      if (formData.price < 0) {
        throw new Error("Price must be non-negative");
      }

      await onSubmit(formData);
      onClose();
    } catch (err: any) {
      setError(err.message || "An error occurred");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <Modal
      isOpen={isOpen}
      title={product ? "Edit Product" : "Create Product"}
      onClose={onClose}
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="p-4 bg-red-100 text-red-700 rounded">{error}</div>
        )}

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Code
          </label>
          <input
            type="text"
            name="code"
            value={formData.code}
            onChange={handleInputChange}
            required
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Name
          </label>
          <input
            type="text"
            name="name"
            value={formData.name}
            onChange={handleInputChange}
            required
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">
            Price
          </label>
          <input
            type="number"
            name="price"
            value={formData.price}
            onChange={handleInputChange}
            step="0.01"
            min="0"
            required
            className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        {/* Raw Materials Components */}
        <div className="border-t pt-4">
          <div className="flex justify-between items-center mb-3">
            <h3 className="text-lg font-semibold text-gray-900">
              Raw Materials
            </h3>
            <button
              type="button"
              onClick={handleAddComponent}
              className="px-3 py-1 bg-green-600 text-white rounded text-sm hover:bg-green-700 transition"
            >
              Add Material
            </button>
          </div>

          {(formData.components || []).map((component, index) => (
            <div key={index} className="flex gap-2 mb-3 items-end">
              <div className="flex-1">
                <label className="block text-xs font-medium text-gray-600 mb-1">
                  Material
                </label>
                <select
                  value={component.rawMaterialId || ""}
                  onChange={(e) =>
                    handleComponentChange(
                      index,
                      "rawMaterialId",
                      parseInt(e.target.value),
                    )
                  }
                  className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="">Select a material</option>
                  {rawMaterials.map((rm) => (
                    <option key={rm.id} value={rm.id || 0}>
                      {rm.name}
                    </option>
                  ))}
                </select>
              </div>
              <div className="w-24">
                <label className="block text-xs font-medium text-gray-600 mb-1">
                  Quantity
                </label>
                <input
                  type="number"
                  value={component.quantityRequired || 0}
                  onChange={(e) =>
                    handleComponentChange(
                      index,
                      "quantityRequired",
                      parseFloat(e.target.value),
                    )
                  }
                  min="0"
                  step="0.01"
                  className="w-full px-3 py-2 border border-gray-300 rounded-md text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                />
              </div>
              <button
                type="button"
                onClick={() => handleRemoveComponent(index)}
                className="px-3 py-2 bg-red-600 text-white rounded text-sm hover:bg-red-700 transition"
              >
                Remove
              </button>
            </div>
          ))}
        </div>

        {/* Form Actions */}
        <div className="flex justify-end gap-3 border-t pt-4">
          <button
            type="button"
            onClick={onClose}
            className="px-4 py-2 border border-gray-300 text-gray-700 rounded-md hover:bg-gray-50 transition"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={isSubmitting}
            className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 transition disabled:bg-gray-400"
          >
            {isSubmitting ? "Saving..." : "Save"}
          </button>
        </div>
      </form>
    </Modal>
  );
};
