import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { productsAPI, productComponentsAPI } from "../../services/api";

export interface RawMaterialComponent {
  id?: number;
  rawMaterialId: number;
  quantityRequired: number;
}

export interface Product {
  id?: number;
  code: string;
  name: string;
  price: number;
  components?: RawMaterialComponent[];
}

interface ProductsState {
  items: Product[];
  loading: boolean;
  error: string | null;
}

const initialState: ProductsState = {
  items: [],
  loading: false,
  error: null,
};

export const fetchProducts = createAsyncThunk(
  "products/fetchProducts",
  async (_, { rejectWithValue }) => {
    try {
      const response = await productsAPI.list();
      return response.data;
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data || "Failed to fetch products",
      );
    }
  },
);

export const createProduct = createAsyncThunk(
  "products/createProduct",
  async (product: Product, { rejectWithValue }) => {
    try {
      const response = await productsAPI.create(product);
      return response.data;
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data || "Failed to create product",
      );
    }
  },
);

export const updateProduct = createAsyncThunk(
  "products/updateProduct",
  async ({ id, data }: { id: number; data: Product }, { rejectWithValue }) => {
    try {
      const response = await productsAPI.update(id, data);
      return response.data;
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data || "Failed to update product",
      );
    }
  },
);

export const syncProductComponents = createAsyncThunk(
  "products/syncProductComponents",
  async (
    {
      productId,
      components,
    }: { productId: number; components: RawMaterialComponent[] },
    { rejectWithValue },
  ) => {
    try {
      // Fetch current components from API
      const response = await productComponentsAPI.list(productId);
      const apiComponents: RawMaterialComponent[] = response.data.map(
        (comp: any) => ({
          id: comp.id,
          rawMaterialId: comp.rawMaterial.id,
          quantityRequired: parseFloat(comp.quantityRequired),
        }),
      );

      // Identify which components to create, update, or delete
      const toCreate: RawMaterialComponent[] = [];
      const toUpdate: {
        index: number;
        component: RawMaterialComponent;
        id: number;
      }[] = [];
      const toDelete: number[] = [];

      // Check for new components (no ID) and updates (has ID)
      components.forEach((comp) => {
        if (!comp.id) {
          // New component - create it
          toCreate.push(comp);
        } else {
          // Existing component - check if it changed
          const apiComp = apiComponents.find((c) => c.id === comp.id);
          if (
            apiComp &&
            (apiComp.rawMaterialId !== comp.rawMaterialId ||
              apiComp.quantityRequired !== comp.quantityRequired)
          ) {
            toUpdate.push({
              index: components.indexOf(comp),
              component: comp,
              id: comp.id,
            });
          }
        }
      });

      // Check for deleted components (in API but not in local)
      apiComponents.forEach((apiComp) => {
        if (!components.find((c) => c.id === apiComp.id)) {
          toDelete.push(apiComp.id!);
        }
      });

      // Execute delete operations
      for (const id of toDelete) {
        await productComponentsAPI.delete(productId, id);
      }

      // Execute create operations
      for (const comp of toCreate) {
        await productComponentsAPI.create(productId, {
          rawMaterial: { id: comp.rawMaterialId },
          quantityRequired: comp.quantityRequired,
        });
      }

      // Execute update operations
      for (const { id, component } of toUpdate) {
        await productComponentsAPI.update(productId, id, {
          rawMaterial: { id: component.rawMaterialId },
          quantityRequired: component.quantityRequired,
        });
      }

      return { productId, operations: { toCreate, toUpdate, toDelete } };
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data || "Failed to sync product components",
      );
    }
  },
);

export const deleteProduct = createAsyncThunk(
  "products/deleteProduct",
  async (id: number, { rejectWithValue }) => {
    try {
      await productsAPI.delete(id);
      return id;
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data || "Failed to delete product",
      );
    }
  },
);

const productsSlice = createSlice({
  name: "products",
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchProducts.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchProducts.fulfilled, (state, action) => {
        state.loading = false;
        state.items = action.payload;
      })
      .addCase(fetchProducts.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload as string;
      })
      .addCase(createProduct.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(createProduct.fulfilled, (state, action) => {
        state.loading = false;
        state.items.push(action.payload);
      })
      .addCase(createProduct.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload as string;
      })
      .addCase(updateProduct.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(updateProduct.fulfilled, (state, action) => {
        state.loading = false;
        const index = state.items.findIndex((p) => p.id === action.payload.id);
        if (index !== -1) {
          state.items[index] = action.payload;
        }
      })
      .addCase(updateProduct.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload as string;
      })
      .addCase(syncProductComponents.pending, (state) => {
        state.error = null;
      })
      .addCase(syncProductComponents.fulfilled, (_) => {
        // Components synced successfully
      })
      .addCase(syncProductComponents.rejected, (state, action) => {
        state.error = action.payload as string;
      })
      .addCase(deleteProduct.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(deleteProduct.fulfilled, (state, action) => {
        state.loading = false;
        state.items = state.items.filter((p) => p.id !== action.payload);
      })
      .addCase(deleteProduct.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload as string;
      });
  },
});

export const { clearError } = productsSlice.actions;
export default productsSlice.reducer;
