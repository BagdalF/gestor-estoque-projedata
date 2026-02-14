import React, { useEffect } from "react";
import { useDispatch, useSelector } from "react-redux";
import { Table } from "../../components/Table";
import { fetchProductionSuggestions } from "./productionSlice";
import type { RootState, AppDispatch } from "../../app/store";

export const ProductionPage: React.FC = () => {
  const dispatch = useDispatch<AppDispatch>();
  const { suggestions, loading, error } = useSelector(
    (state: RootState) => state.production,
  );

  useEffect(() => {
    dispatch(fetchProductionSuggestions());
  }, [dispatch]);

  const columns = [
    { header: "Product Name", accessor: "name" },
    {
      header: "Producible Quantity",
      accessor: "producibleQuantity",
      render: (value: number) => Math.floor(value).toFixed(2),
    },
    {
      header: "Price",
      accessor: "price",
      render: (value: number) => `$${value.toFixed(2)}`,
    },
    {
      header: "Revenue per Product",
      accessor: "revenue",
      render: (value: number) => `$${value.toFixed(2)}`,
    },
  ];

  const totalRevenue = suggestions.reduce(
    (sum: number, s) => sum + s.revenue,
    0,
  );

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-3xl font-bold text-gray-900 mb-2">
          Production Suggestions
        </h2>
        <p className="text-gray-600">
          View production recommendations based on current raw material
          inventory.
        </p>
      </div>

      {error && (
        <div className="p-4 bg-red-100 text-red-700 rounded">{error}</div>
      )}

      {/* Summary Card */}
      {!loading && suggestions.length > 0 && (
        <div className="bg-white rounded-lg shadow p-6">
          <div className="text-center">
            <p className="text-gray-600 text-sm font-medium">
              Total Revenue Potential
            </p>
            <p className="text-4xl font-bold text-green-600">
              ${totalRevenue.toFixed(2)}
            </p>
          </div>
        </div>
      )}

      {/* Production Table */}
      <Table columns={columns} data={suggestions} isLoading={loading} />
    </div>
  );
};
