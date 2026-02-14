import React from "react";

interface Column<T> {
  header: string;
  accessor: keyof T | string;
  render?: (value: any, row: T) => React.ReactNode;
}

interface TableProps<T> {
  columns: Column<T>[];
  data: T[];
  isLoading?: boolean;
  onEdit?: (row: T) => void;
  onDelete?: (row: T) => void;
}

export const Table = React.forwardRef<HTMLTableElement, TableProps<any>>(
  ({ columns, data, isLoading, onEdit, onDelete }, ref) => {
    if (isLoading) {
      return (
        <div className="flex justify-center items-center py-8">
          <div className="text-lg text-gray-600">Loading...</div>
        </div>
      );
    }

    if (data.length === 0) {
      return (
        <div className="text-center py-8">
          <p className="text-gray-500">No data available</p>
        </div>
      );
    }

    return (
      <div className="overflow-x-auto">
        <table
          ref={ref}
          className="min-w-full bg-white border border-gray-200 rounded-lg overflow-hidden"
        >
          <thead className="bg-gray-100 border-b border-gray-200">
            <tr>
              {columns.map((column, idx) => (
                <th
                  key={idx}
                  className="px-6 py-3 text-left text-sm font-semibold text-gray-700"
                >
                  {column.header}
                </th>
              ))}
              {(onEdit || onDelete) && (
                <th className="px-6 py-3 text-left text-sm font-semibold text-gray-700">
                  Actions
                </th>
              )}
            </tr>
          </thead>
          <tbody>
            {data.map((row, rowIdx) => (
              <tr
                key={rowIdx}
                className="border-b border-gray-200 hover:bg-gray-50 transition"
              >
                {columns.map((column, colIdx) => (
                  <td key={colIdx} className="px-6 py-3 text-sm text-gray-700">
                    {column.render
                      ? column.render(
                          row[column.accessor as keyof typeof row],
                          row,
                        )
                      : row[column.accessor as keyof typeof row]}
                  </td>
                ))}
                {(onEdit || onDelete) && (
                  <td className="px-6 py-3 text-sm space-x-2">
                    {onEdit && (
                      <button
                        onClick={() => onEdit(row)}
                        className="px-3 py-1 bg-blue-600 text-white rounded hover:bg-blue-700 transition"
                      >
                        Edit
                      </button>
                    )}
                    {onDelete && (
                      <button
                        onClick={() => onDelete(row)}
                        className="px-3 py-1 bg-red-600 text-white rounded hover:bg-red-700 transition"
                      >
                        Delete
                      </button>
                    )}
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    );
  },
);

Table.displayName = "Table";
