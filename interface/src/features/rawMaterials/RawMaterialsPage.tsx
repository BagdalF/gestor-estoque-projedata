import React, { useEffect, useState } from "react";
import { useDispatch, useSelector } from "react-redux";
import { Table } from "../../components/Table";
import { RawMaterialForm } from "../../components/RawMaterialForm";
import {
  fetchRawMaterials,
  createRawMaterial,
  updateRawMaterial,
  deleteRawMaterial,
  type RawMaterial,
} from "./rawMaterialsSlice";
import type { RootState, AppDispatch } from "../../app/store";

export const RawMaterialsPage: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const {
    items: rawMaterials,
    loading,
    error,
  } = useSelector((state: RootState) => state.rawMaterials);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedMaterial, setSelectedMaterial] = useState<RawMaterial | null>(
    null,
  );

  useEffect(() => {
    dispatch(fetchRawMaterials());
  }, [dispatch]);

  const handleOpenModal = (material?: RawMaterial) => {
    setSelectedMaterial(material || null);
    setIsModalOpen(true);
  };

  const handleCloseModal = () => {
    setIsModalOpen(false);
    setSelectedMaterial(null);
  };

  const handleSubmit = async (material: RawMaterial) => {
    if (selectedMaterial?.id) {
      await dispatch(
        updateRawMaterial({ id: selectedMaterial.id, data: material }),
      );
    } else {
      await dispatch(createRawMaterial(material));
    }
  };

  const handleDelete = (material: RawMaterial) => {
    if (material.id && window.confirm(`Delete material "${material.name}"?`)) {
      dispatch(deleteRawMaterial(material.id));
    }
  };

  const columns = [
    { header: "Code", accessor: "code" },
    { header: "Name", accessor: "name" },
    {
      header: "Stock Quantity",
      accessor: "stockQuantity",
      render: (value: number) => value.toFixed(2),
    },
  ];

  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <h2 className="text-3xl font-bold text-gray-900">Raw Materials</h2>
        <button
          onClick={() => handleOpenModal()}
          className="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition"
        >
          Add Raw Material
        </button>
      </div>

      {error && (
        <div className="p-4 bg-red-100 text-red-700 rounded">{error}</div>
      )}

      <Table
        columns={columns}
        data={rawMaterials}
        isLoading={loading}
        onEdit={handleOpenModal}
        onDelete={handleDelete}
      />

      <RawMaterialForm
        isOpen={isModalOpen}
        material={selectedMaterial}
        onClose={handleCloseModal}
        onSubmit={handleSubmit}
      />
    </div>
  );
};
