import { useState, useCallback } from 'react';
import axios from 'axios';
import { apiClient } from '../services/api';
import type {
  Product,
  CreateProductRequest,
} from '../types';
import {
  ProductCategory,
  CookingNeed,
} from '../types';

export const useProducts = () => {
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const extractErrorMessage = (err: unknown, fallback: string) => {
    if (axios.isAxiosError(err)) {
      const data = err.response?.data as
        | { error?: string; message?: string; usedInDishNames?: string[] }
        | undefined;

      if (data?.error === 'PRODUCT_IN_USE') {
        const dishNames = data.usedInDishNames ?? [];
        if (dishNames.length > 0) {
          return `Cannot delete product. It is used in dishes: ${dishNames.join(', ')}`;
        }
        return 'Cannot delete product. It is used in one or more dishes.';
      }

      if (typeof data?.message === 'string' && data.message.trim()) {
        return data.message;
      }
    }

    return err instanceof Error ? err.message : fallback;
  };

  const fetchProducts = useCallback(
    async (filters: {
      category?: ProductCategory;
      cookingNeed?: CookingNeed;
      vegan?: boolean;
      noGluten?: boolean;
      noSugar?: boolean;
      search?: string;
      sortBy?: string;
      sortDir?: 'asc' | 'desc';
    } = {}) => {
      setLoading(true);
      setError(null);
      try {
        const data = await apiClient.listProducts(filters);
        setProducts(data);
        return data;
      } catch (err) {
        const message = extractErrorMessage(err, 'Failed to fetch products');
        setError(message);
        throw err;
      } finally {
        setLoading(false);
      }
    },
    []
  );

  const fetchProduct = useCallback(async (id: number) => {
    setLoading(true);
    setError(null);
    try {
      const data = await apiClient.getProduct(id);
      return data;
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to fetch product');
      setError(message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  const createProduct = useCallback(async (data: CreateProductRequest) => {
    setLoading(true);
    setError(null);
    try {
      const newProduct = await apiClient.createProduct(data);
      setProducts([...products, newProduct]);
      return newProduct;
    } catch (err) {
      const message = extractErrorMessage(err, 'Failed to create product');
      setError(message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, [products]);

  const updateProduct = useCallback(
    async (id: number, data: CreateProductRequest) => {
      setLoading(true);
      setError(null);
      try {
        const updated = await apiClient.updateProduct(id, data);
        setProducts(products.map((p) => (p.id === id ? updated : p)));
        return updated;
      } catch (err) {
        const message = extractErrorMessage(err, 'Failed to update product');
        setError(message);
        throw err;
      } finally {
        setLoading(false);
      }
    },
    [products]
  );

  const deleteProduct = useCallback(
    async (id: number) => {
      setLoading(true);
      setError(null);
      try {
        await apiClient.deleteProduct(id);
        setProducts(products.filter((p) => p.id !== id));
      } catch (err) {
        const message = extractErrorMessage(err, 'Failed to delete product');
        setError(message);
        throw err;
      } finally {
        setLoading(false);
      }
    },
    [products]
  );

  return {
    products,
    loading,
    error,
    fetchProducts,
    fetchProduct,
    createProduct,
    updateProduct,
    deleteProduct,
  };
};
