import axios from 'axios';
import type { AxiosInstance } from 'axios';
import type {
  Product,
  Dish,
  CreateProductRequest,
  CreateDishRequest,
} from '../types';
import {
  ProductCategory,
  CookingNeed,
  DishCategory,
} from '../types';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080/api';

class ApiClient {
  private instance: AxiosInstance;

  constructor() {
    this.instance = axios.create({
      baseURL: API_BASE_URL,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    // Add error interceptor
    this.instance.interceptors.response.use(
      (response) => response,
      (error) => {
        console.error('API Error:', error);
        return Promise.reject(error);
      }
    );
  }

  // ==================== PRODUCTS ====================

  createProduct(data: CreateProductRequest): Promise<Product> {
    return this.instance.post('/products', data).then((res) => res.data);
  }

  getProduct(id: number): Promise<Product> {
    return this.instance.get(`/products/${id}`).then((res) => res.data);
  }

  listProducts(filters: {
    category?: ProductCategory;
    cookingNeed?: CookingNeed;
    vegan?: boolean;
    noGluten?: boolean;
    noSugar?: boolean;
    search?: string;
    sortBy?: string;
    sortDir?: 'asc' | 'desc';
  }): Promise<Product[]> {
    const params = new URLSearchParams();

    if (filters.category) {
      params.append('category', filters.category);
    }
    if (filters.cookingNeed) {
      params.append('cookingNeed', filters.cookingNeed);
    }
    if (filters.vegan !== undefined) {
      params.append('vegan', String(filters.vegan));
    }
    if (filters.noGluten !== undefined) {
      params.append('noGluten', String(filters.noGluten));
    }
    if (filters.noSugar !== undefined) {
      params.append('noSugar', String(filters.noSugar));
    }
    if (filters.search) {
      params.append('search', filters.search);
    }
    if (filters.sortBy) {
      params.append('sortBy', filters.sortBy);
    }
    if (filters.sortDir) {
      params.append('sortDir', filters.sortDir);
    }

    return this.instance
      .get('/products', { params })
      .then((res) => res.data);
  }

  updateProduct(id: number, data: CreateProductRequest): Promise<Product> {
    return this.instance.put(`/products/${id}`, data).then((res) => res.data);
  }

  deleteProduct(id: number): Promise<void> {
    return this.instance.delete(`/products/${id}`).then(() => {});
  }

  // ==================== DISHES ====================

  createDish(data: CreateDishRequest): Promise<Dish> {
    return this.instance.post('/dishes', data).then((res) => res.data);
  }

  getDish(id: number): Promise<Dish> {
    return this.instance.get(`/dishes/${id}`).then((res) => res.data);
  }

  listDishes(filters: {
    category?: DishCategory;
    vegan?: boolean;
    noGluten?: boolean;
    noSugar?: boolean;
    search?: string;
  }): Promise<Dish[]> {
    const params = new URLSearchParams();

    if (filters.category) {
      params.append('category', filters.category);
    }
    if (filters.vegan !== undefined) {
      params.append('vegan', String(filters.vegan));
    }
    if (filters.noGluten !== undefined) {
      params.append('noGluten', String(filters.noGluten));
    }
    if (filters.noSugar !== undefined) {
      params.append('noSugar', String(filters.noSugar));
    }
    if (filters.search) {
      params.append('search', filters.search);
    }

    return this.instance
      .get('/dishes', { params })
      .then((res) => res.data);
  }

  updateDish(id: number, data: CreateDishRequest): Promise<Dish> {
    return this.instance.put(`/dishes/${id}`, data).then((res) => res.data);
  }

  deleteDish(id: number): Promise<void> {
    return this.instance.delete(`/dishes/${id}`).then(() => {});
  }
}

export const apiClient = new ApiClient();
