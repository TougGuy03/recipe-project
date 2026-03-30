import { useState, useCallback } from 'react';
import { apiClient } from '../services/api';
import type {
  Dish,
  CreateDishRequest,
} from '../types';
import { DishCategory } from '../types';

export const useDishes = () => {
  const [dishes, setDishes] = useState<Dish[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchDishes = useCallback(
    async (filters: {
      category?: DishCategory;
      vegan?: boolean;
      noGluten?: boolean;
      noSugar?: boolean;
      search?: string;
    } = {}) => {
      setLoading(true);
      setError(null);
      try {
        const data = await apiClient.listDishes(filters);
        setDishes(data);
        return data;
      } catch (err) {
        const message = err instanceof Error ? err.message : 'Failed to fetch dishes';
        setError(message);
        throw err;
      } finally {
        setLoading(false);
      }
    },
    []
  );

  const fetchDish = useCallback(async (id: number) => {
    setLoading(true);
    setError(null);
    try {
      const data = await apiClient.getDish(id);
      return data;
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Failed to fetch dish';
      setError(message);
      throw err;
    } finally {
      setLoading(false);
    }
  }, []);

  const createDish = useCallback(
    async (data: CreateDishRequest) => {
      setLoading(true);
      setError(null);
      try {
        const newDish = await apiClient.createDish(data);
        setDishes([...dishes, newDish]);
        return newDish;
      } catch (err) {
        const message = err instanceof Error ? err.message : 'Failed to create dish';
        setError(message);
        throw err;
      } finally {
        setLoading(false);
      }
    },
    [dishes]
  );

  const updateDish = useCallback(
    async (id: number, data: CreateDishRequest) => {
      setLoading(true);
      setError(null);
      try {
        const updated = await apiClient.updateDish(id, data);
        setDishes(dishes.map((d) => (d.id === id ? updated : d)));
        return updated;
      } catch (err) {
        const message = err instanceof Error ? err.message : 'Failed to update dish';
        setError(message);
        throw err;
      } finally {
        setLoading(false);
      }
    },
    [dishes]
  );

  const deleteDish = useCallback(
    async (id: number) => {
      setLoading(true);
      setError(null);
      try {
        await apiClient.deleteDish(id);
        setDishes(dishes.filter((d) => d.id !== id));
      } catch (err) {
        const message = err instanceof Error ? err.message : 'Failed to delete dish';
        setError(message);
        throw err;
      } finally {
        setLoading(false);
      }
    },
    [dishes]
  );

  return {
    dishes,
    loading,
    error,
    fetchDishes,
    fetchDish,
    createDish,
    updateDish,
    deleteDish,
  };
};
