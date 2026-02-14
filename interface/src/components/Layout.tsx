import React from "react";
import { Link } from "react-router-dom";

interface LayoutProps {
  children: React.ReactNode;
}

export const Layout: React.FC<LayoutProps> = ({ children }) => {
  return (
    <div className="flex flex-col min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white shadow">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <h1 className="text-3xl font-bold text-gray-900">
            Inventory Manager
          </h1>
        </div>
      </header>

      {/* Navigation */}
      <nav className="bg-blue-600 text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex space-x-4 py-3">
            <Link
              to="/products"
              className="px-3 py-2 rounded-md text-sm font-medium hover:bg-blue-700 transition"
            >
              Products
            </Link>
            <Link
              to="/raw-materials"
              className="px-3 py-2 rounded-md text-sm font-medium hover:bg-blue-700 transition"
            >
              Raw Materials
            </Link>
            <Link
              to="/production"
              className="px-3 py-2 rounded-md text-sm font-medium hover:bg-blue-700 transition"
            >
              Production
            </Link>
          </div>
        </div>
      </nav>

      {/* Main Content */}
      <main className="flex-1 max-w-7xl mx-auto w-full px-4 sm:px-6 lg:px-8 py-8">
        {children}
      </main>

      {/* Footer */}
      <footer className="bg-gray-800 text-white mt-auto">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4 text-center">
          <p>&copy; 2026 Inventory Manager. All rights reserved.</p>
        </div>
      </footer>
    </div>
  );
};
