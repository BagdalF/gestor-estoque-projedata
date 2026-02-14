import { createSlice, createAsyncThunk } from "@reduxjs/toolkit";
import { productionAPI } from "../../services/api";

export interface ProductionSuggestion {
  productId: number;
  name: string;
  producibleQuantity: number;
  revenue: number;
}

interface ProductionState {
  suggestions: ProductionSuggestion[];
  loading: boolean;
  error: string | null;
}

const initialState: ProductionState = {
  suggestions: [],
  loading: false,
  error: null,
};

export const fetchProductionSuggestions = createAsyncThunk(
  "production/fetchSuggestions",
  async (_, { rejectWithValue }) => {
    try {
      const response = await productionAPI.suggestions();
      const data = response.data;
      return data.suggestions ?? data;
    } catch (error: any) {
      return rejectWithValue(
        error.response?.data || "Failed to fetch production suggestions",
      );
    }
  },
);

const productionSlice = createSlice({
  name: "production",
  initialState,
  reducers: {
    clearError: (state) => {
      state.error = null;
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchProductionSuggestions.pending, (state) => {
        state.loading = true;
        state.error = null;
      })
      .addCase(fetchProductionSuggestions.fulfilled, (state, action) => {
        state.loading = false;
        state.suggestions = action.payload;
      })
      .addCase(fetchProductionSuggestions.rejected, (state, action) => {
        state.loading = false;
        state.error = action.payload as string;
      });
  },
});

export const { clearError } = productionSlice.actions;
export default productionSlice.reducer;
